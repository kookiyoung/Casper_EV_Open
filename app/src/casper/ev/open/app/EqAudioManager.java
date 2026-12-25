package casper.ev.open.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.media.audiofx.AudioEffect;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.media.audiofx.Virtualizer;
import android.os.Build;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Locale;
import java.util.UUID;

/**
 * Multi-backend 10-band EQ & Sound Engine inspired by:
 *  - alexkozler/Gen5W-EQ-Engine (auto anti-clipping preamp headroom, native effect UUID detection)
 *  - nococn/seltos-convenience-suite (A/B Flat bypass, door-resonance 250Hz notch & 6-speaker voicing)
 *
 * Safe on Android 4.4.2 (API 19):
 *  - Zero /system writes, zero mediaserver restarts (100% rear-camera safe).
 *  - Persists settings in SharedPreferences ("eq_engine"), NOT *.conf (so casper.sh never flushes wlan0).
 */
final class EqAudioManager {

    private static final String TAG = "CasperEQ";
    private static final String PREF = "eq_engine";
    private static final UUID GEN5W_EQ_ENGINE_UUID = UUID.fromString("64b3439e-9662-4040-9fd1-83f116f74988");

    static final int BAND_COUNT = 10;
    static final float MIN_DB = -12.0f;
    static final float MAX_DB = 12.0f;
    static final float MIN_PREAMP_DB = -12.0f;
    static final float MAX_PREAMP_DB = 6.0f;

    static final String[] BAND_LABELS = {"31", "63", "125", "250", "500", "1k", "2k", "4k", "8k", "16k"};
    static final float[] BAND_FREQS_HZ = {31.5f, 63f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f};

    static final String[] PRESET_NAMES = {
        "순정 플랫",
        "캐스퍼 6스피커",
        "보컬 선명",
        "베이스 펀치",
        "심야 라운지",
        "사용자 설정"
    };

    // dB values tuned per band: [31.5, 63, 125, 250, 500, 1k, 2k, 4k, 8k, 16k]
    static final float[][] PRESET_CURVES = {
        { 0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f}, // Flat
        {-3.5f,  2.5f,  1.5f, -3.0f,  0.5f,  1.5f,  2.5f,  2.0f,  3.0f,  3.5f}, // Casper 6-spk (door-boom notch + air)
        {-1.5f, -0.5f,  0.0f, -1.5f,  1.5f,  3.5f,  3.0f,  1.5f,  1.0f,  0.5f}, // Vocal Clarity
        {-2.0f,  4.5f,  3.5f, -2.0f, -0.5f,  0.5f,  1.0f,  1.5f,  2.0f,  1.5f}, // Bass Punch (sub-guard at 31Hz)
        { 1.0f,  2.0f,  1.5f, -1.5f,  0.0f,  1.0f,  0.5f, -1.0f, -0.5f,  0.5f}, // Late-night Warm
        { 0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f,  0.0f}  // User custom (loaded from prefs)
    };

    private static volatile EqAudioManager sInstance = null;

    private final Context appCtx;
    private final SharedPreferences prefs;

    private boolean enabled = false;
    private boolean abBypassFlat = false;
    private boolean autoHeadroom = true;
    private int presetIndex = 1; // Casper 6-speaker recommended default
    private float userPreampDb = 0.0f;
    private int bassBoostPct = 20;     // 0..100
    private int spatialPct = 15;       // 0..100
    private int loudnessPct = 10;      // 0..100
    private final float[] bandsDb = new float[BAND_COUNT];
    private final float[] customBandsDb = new float[BAND_COUNT];

    private Equalizer eqFx = null;
    private BassBoost bassFx = null;
    private Virtualizer virtFx = null;
    private LoudnessEnhancer loudFx = null;
    private boolean nativeGen5wEqFound = false;
    private boolean externalEqEngineInstalled = false;
    private String externalEqEngineVersion = "";
    private String backendStatus = "초기화 대기";

    static EqAudioManager get(Context ctx) {
        EqAudioManager inst = sInstance;
        if (inst == null) {
            synchronized (EqAudioManager.class) {
                inst = sInstance;
                if (inst == null) {
                    inst = new EqAudioManager(ctx.getApplicationContext());
                    sInstance = inst;
                }
            }
        }
        return inst;
    }

    private EqAudioManager(Context appCtx) {
        this.appCtx = appCtx;
        this.prefs = appCtx.getSharedPreferences(PREF, 0);
        loadState();
        probeBackends();
        if (enabled) {
            applyToAudio();
        }
    }

    private void loadState() {
        enabled = prefs.getBoolean("enabled", false);
        autoHeadroom = prefs.getBoolean("auto_headroom", true);
        presetIndex = clampInt(prefs.getInt("preset", 1), 0, PRESET_NAMES.length - 1);
        userPreampDb = clampFloat(prefs.getFloat("preamp_db", 0.0f), MIN_PREAMP_DB, MAX_PREAMP_DB);
        bassBoostPct = clampInt(prefs.getInt("bass_pct", 20), 0, 100);
        spatialPct = clampInt(prefs.getInt("spatial_pct", 15), 0, 100);
        loudnessPct = clampInt(prefs.getInt("loudness_pct", 10), 0, 100);
        for (int i = 0; i < BAND_COUNT; i++) {
            customBandsDb[i] = clampFloat(prefs.getFloat("custom_b" + i, 0.0f), MIN_DB, MAX_DB);
            bandsDb[i] = clampFloat(prefs.getFloat("b" + i, PRESET_CURVES[presetIndex][i]), MIN_DB, MAX_DB);
        }
    }

    private void saveState() {
        SharedPreferences.Editor ed = prefs.edit();
        ed.putBoolean("enabled", enabled);
        ed.putBoolean("auto_headroom", autoHeadroom);
        ed.putInt("preset", presetIndex);
        ed.putFloat("preamp_db", userPreampDb);
        ed.putInt("bass_pct", bassBoostPct);
        ed.putInt("spatial_pct", spatialPct);
        ed.putInt("loudness_pct", loudnessPct);
        for (int i = 0; i < BAND_COUNT; i++) {
            ed.putFloat("b" + i, bandsDb[i]);
            ed.putFloat("custom_b" + i, customBandsDb[i]);
        }
        ed.apply();
    }

    synchronized void reprobeBackends() {
        probeBackends();
    }

    private void probeBackends() {
        nativeGen5wEqFound = false;
        externalEqEngineInstalled = false;
        externalEqEngineVersion = "";
        try {
            AudioEffect.Descriptor[] descs = AudioEffect.queryEffects();
            if (descs != null) {
                for (AudioEffect.Descriptor d : descs) {
                    if (d != null && GEN5W_EQ_ENGINE_UUID.equals(d.uuid)) {
                        nativeGen5wEqFound = true;
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        String[] nemesisPaths = {
            "/data/nemesis/apps/eqengine/NEMESIS.data",
            "/data/nemesis/storage/apps/eqengine/NEMESIS.data"
        };
        for (String p : nemesisPaths) {
            File f = new File(p);
            if (!f.exists()) {
                continue;
            }
            externalEqEngineInstalled = true;
            if (f.canRead()) {
                BufferedReader br = null;
                try {
                    br = new BufferedReader(new FileReader(f));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String trimmed = line.trim();
                        if (trimmed.startsWith("package-version=")) {
                            externalEqEngineVersion = trimmed.substring("package-version=".length()).trim();
                            break;
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (br != null) {
                        try {
                            br.close();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            break;
        }
        try {
            PackageInfo pi = appCtx.getPackageManager().getPackageInfo("com.eqengine.app", 0);
            if (pi != null) {
                externalEqEngineInstalled = true;
                if (externalEqEngineVersion.length() == 0 && pi.versionName != null) {
                    externalEqEngineVersion = pi.versionName.trim();
                }
            }
        } catch (Throwable ignored) {
        }
        if (nativeGen5wEqFound || externalEqEngineInstalled) {
            String ver = externalEqEngineVersion.length() > 0 ? " v" + externalEqEngineVersion : "";
            String state = nativeGen5wEqFound ? " 네이티브 활성" : " 설치 감지";
            backendStatus = "Gen5W-EQ-Engine" + ver + state + " · 48kHz 공존 모드";
        } else {
            backendStatus = "AudioFlinger 48kHz 글로벌 세션 (Equalizer + Bass/Spatial/Loudness)";
        }
    }

    private void ensureEffects() {
        if (eqFx == null) {
            try {
                eqFx = new Equalizer(0, 0);
            } catch (Throwable t) {
                Log.w(TAG, "Equalizer(0,0) unavailable: " + t.getClass().getSimpleName());
            }
        }
        if (bassFx == null) {
            try {
                bassFx = new BassBoost(0, 0);
            } catch (Throwable ignored) {
            }
        }
        if (virtFx == null) {
            try {
                virtFx = new Virtualizer(0, 0);
            } catch (Throwable ignored) {
            }
        }
        if (loudFx == null && Build.VERSION.SDK_INT >= 19) {
            try {
                loudFx = new LoudnessEnhancer(0);
            } catch (Throwable ignored) {
            }
        }
    }

    synchronized boolean isEnabled() { return enabled; }
    synchronized boolean isAbBypassFlat() { return abBypassFlat; }
    synchronized boolean isAutoHeadroom() { return autoHeadroom; }
    synchronized int getPresetIndex() { return presetIndex; }
    synchronized float getUserPreampDb() { return userPreampDb; }
    synchronized int getBassBoostPct() { return bassBoostPct; }
    synchronized int getSpatialPct() { return spatialPct; }
    synchronized int getLoudnessPct() { return loudnessPct; }

    synchronized float[] getBandsCopy() {
        float[] copy = new float[BAND_COUNT];
        System.arraycopy(bandsDb, 0, copy, 0, BAND_COUNT);
        return copy;
    }

    synchronized float getMaxBoostDb() {
        float max = 0f;
        for (int i = 0; i < BAND_COUNT; i++) {
            if (bandsDb[i] > max) {
                max = bandsDb[i];
            }
        }
        return max;
    }

    synchronized float getEffectivePreampDb() {
        if (!enabled || abBypassFlat) {
            return 0.0f;
        }
        float target = userPreampDb;
        if (autoHeadroom) {
            float guard = -getMaxBoostDb();
            if (guard < target) {
                target = guard;
            }
        }
        return clampFloat(target, MIN_PREAMP_DB, MAX_PREAMP_DB);
    }

    synchronized String getBackendStatus() {
        int fxBands = 0;
        if (eqFx != null) {
            try {
                fxBands = eqFx.getNumberOfBands();
            } catch (Throwable ignored) {
            }
        }
        if (fxBands > 0) {
            return backendStatus + " (" + fxBands + "밴드 HW/DSP)";
        }
        return backendStatus;
    }

    synchronized void setEnabled(boolean on) {
        enabled = on;
        if (on) {
            abBypassFlat = false;
        }
        saveState();
        applyToAudio();
    }

    synchronized void toggleAbBypass() {
        abBypassFlat = !abBypassFlat;
        applyToAudio();
    }

    synchronized void setAutoHeadroom(boolean on) {
        autoHeadroom = on;
        saveState();
        applyToAudio();
    }

    synchronized void selectPreset(int idx) {
        int safe = clampInt(idx, 0, PRESET_NAMES.length - 1);
        presetIndex = safe;
        float[] src = (safe == PRESET_NAMES.length - 1) ? customBandsDb : PRESET_CURVES[safe];
        System.arraycopy(src, 0, bandsDb, 0, BAND_COUNT);
        abBypassFlat = false;
        saveState();
        applyToAudio();
    }

    synchronized void setBandDb(int bandIdx, float db) {
        if (bandIdx < 0 || bandIdx >= BAND_COUNT) {
            return;
        }
        float v = clampFloat(Math.round(db * 2f) / 2f, MIN_DB, MAX_DB);
        bandsDb[bandIdx] = v;
        customBandsDb[bandIdx] = v;
        presetIndex = PRESET_NAMES.length - 1; // Switch to Custom
        abBypassFlat = false;
        saveState();
        applyToAudio();
    }

    synchronized void setUserPreampDb(float db) {
        userPreampDb = clampFloat(Math.round(db * 2f) / 2f, MIN_PREAMP_DB, MAX_PREAMP_DB);
        saveState();
        applyToAudio();
    }

    synchronized void setBassBoostPct(int pct) {
        bassBoostPct = clampInt(pct, 0, 100);
        saveState();
        applyToAudio();
    }

    synchronized void setSpatialPct(int pct) {
        spatialPct = clampInt(pct, 0, 100);
        saveState();
        applyToAudio();
    }

    synchronized void setLoudnessPct(int pct) {
        loudnessPct = clampInt(pct, 0, 100);
        saveState();
        applyToAudio();
    }

    synchronized void applyToAudio() {
        if (!enabled && eqFx == null && bassFx == null && virtFx == null && loudFx == null) {
            return;
        }
        ensureEffects();
        boolean active = enabled && !abBypassFlat;

        if (eqFx != null) {
            try {
                eqFx.setEnabled(active);
                if (active) {
                    short numBands = eqFx.getNumberOfBands();
                    short[] range = eqFx.getBandLevelRange();
                    int minMb = (range != null && range.length >= 2) ? range[0] : -1200;
                    int maxMb = (range != null && range.length >= 2) ? range[1] : 1200;
                    for (short b = 0; b < numBands; b++) {
                        float freqHz = Math.max(20f, eqFx.getCenterFreq(b) / 1000f);
                        float db = sampleCurveAtFreq(freqHz);
                        int mb = clampInt(Math.round(db * 100f), minMb, maxMb);
                        eqFx.setBandLevel(b, (short) mb);
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "Equalizer apply err: " + t.getClass().getSimpleName());
            }
        }

        if (bassFx != null) {
            try {
                bassFx.setEnabled(active && bassBoostPct > 0);
                if (active && bassFx.getStrengthSupported()) {
                    bassFx.setStrength((short) (bassBoostPct * 10));
                }
            } catch (Throwable ignored) {
            }
        }

        if (virtFx != null) {
            try {
                virtFx.setEnabled(active && spatialPct > 0);
                if (active && virtFx.getStrengthSupported()) {
                    virtFx.setStrength((short) (spatialPct * 10));
                }
            } catch (Throwable ignored) {
            }
        }

        if (loudFx != null && Build.VERSION.SDK_INT >= 19) {
            try {
                float effPreamp = getEffectivePreampDb();
                // Combine loudness compensation boost (0..+4.0dB) with anti-clipping preamp headroom
                float loudDb = (loudnessPct / 100f) * 4.0f;
                int targetMb = Math.round((effPreamp + loudDb) * 100f);
                boolean needLoud = active && targetMb != 0;
                loudFx.setEnabled(needLoud);
                if (needLoud) {
                    // API 19 LoudnessEnhancer expects gain >= 0 on some stock builds; clamp safely
                    loudFx.setTargetGain(Math.max(0, Math.min(800, targetMb)));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    /** Log-frequency interpolation across the 10-band curve. */
    float sampleCurveAtFreq(float freqHz) {
        if (freqHz <= BAND_FREQS_HZ[0]) {
            return bandsDb[0];
        }
        int last = BAND_COUNT - 1;
        if (freqHz >= BAND_FREQS_HZ[last]) {
            return bandsDb[last];
        }
        double logF = Math.log(freqHz);
        for (int i = 0; i < last; i++) {
            double f0 = Math.log(BAND_FREQS_HZ[i]);
            double f1 = Math.log(BAND_FREQS_HZ[i + 1]);
            if (logF >= f0 && logF <= f1) {
                float t = (float) ((logF - f0) / Math.max(0.0001, f1 - f0));
                return bandsDb[i] + (bandsDb[i + 1] - bandsDb[i]) * t;
            }
        }
        return 0f;
    }

    synchronized String getSummaryText() {
        boolean extEq = nativeGen5wEqFound || externalEqEngineInstalled;
        if (!enabled) {
            return extEq
                    ? "내장 EQ 꺼짐 (Gen5W-EQ-Engine 단독 동작 유지)"
                    : "EQ 꺼짐 (순정 출력 유지)";
        }
        if (abBypassFlat) {
            return "A/B 비교 중: 순정 플랫 (Flat Bypass)";
        }
        return String.format(Locale.US, "%s  ·  프리앰프 %+.1f dB%s  ·  저음 %d%% · 입체 %d%%%s",
                PRESET_NAMES[presetIndex],
                Float.valueOf(getEffectivePreampDb()),
                autoHeadroom ? " (자동보호)" : "",
                Integer.valueOf(bassBoostPct),
                Integer.valueOf(spatialPct),
                extEq ? " · [외부 EQ 공존 주의]" : "");
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float clampFloat(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
