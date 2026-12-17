package casper.ev.open.app;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.audiofx.Visualizer;
import android.os.IBinder;
import android.os.Process;
import android.os.SystemClock;
import java.lang.reflect.Method;
import java.util.Calendar;

/* loaded from: classes.dex */
public class AmbientService extends Service {
    // Simplified 4 core curated moods
    static final String[] f = {"시티 라운지", "오로라", "스포츠", "미드나잇"};
    static final String[] g = {"주황 → 하늘 → 파랑", "초록 → 청록 → 하늘", "흰색 → 주황 → 레드", "보라 → 남색 → 블루"};
    static final float[][] h = {
        new float[]{1.0f, 0.85f, 0.65f, 0.45f, 0.30f},
        new float[]{0.95f, 0.80f, 0.62f, 0.45f, 0.30f},
        new float[]{0.80f, 0.85f, 0.90f, 0.95f, 1.00f},
        new float[]{0.80f, 0.62f, 0.45f, 0.32f, 0.20f}
    };
    static final int[][] i = {
        new int[]{0xFFA646, 0xFFE55C, 0x10D2FC, 0x108AFC, 0x1043F4},
        new int[]{0x47E785, 0x2CFABD, 0x19FAED, 0x10D2FC, 0x521CEF},
        new int[]{0xFFFFFF, 0xFFC04F, 0xFF6930, 0xFF321D, 0xFE0145},
        new int[]{0xB723EA, 0x781CEF, 0x401CEF, 0x1043F4, 0x1020EF}
    };
    static final int[] j = {5, 30, 60, 90};

    // Live UI preview state
    static volatile boolean sReverseOffActive = false;
    static volatile int sMusicPreviewColor = 0xFF2CFABD;
    static volatile float sMusicPreviewBright = 0.80f;
    static volatile String sMusicSourceLabel = "내부 오디오";
    static volatile String sMusicMoodLabel = "자동(BPM) · 대기";
    private static volatile boolean sUnlinkedThisBoot = false;
    private static volatile Method sSysPropGet = null;

    volatile boolean f4a;
    Thread b;
    int c = -1;
    int d = -1;
    long e = 0L;

    static boolean a(Context context) {
        SharedPreferences sp = h(context);
        return sp.getBoolean("on", false)
            || sp.getBoolean("custom_play", false)
            || sp.getBoolean("music", false)
            || sp.getBoolean("rev_off", false);
    }

    static void b(Context context) {
        context.startService(new Intent(context, (Class<?>) AmbientService.class));
    }

    /** Ensures stock drive-mode color lock is unlinked per boot so custom RGB always applies. */
    static void ensureUnlinked(Context context) {
        if (!sUnlinkedThisBoot) {
            if (AbstractC0024g.r(false)) {
                sUnlinkedThisBoot = true;
                h(context).edit().putBoolean("link_off", true).apply();
            }
        }
    }

    static int c(int speed, int prevStage) {
        if (prevStage < 0 || prevStage > 4) {
            int idx = 0;
            while (idx < j.length && speed >= j[idx]) {
                idx++;
            }
            return idx;
        }
        while (prevStage < 4 && speed >= j[prevStage] + 4) {
            prevStage++;
        }
        while (prevStage > 0) {
            if (speed >= j[prevStage - 1] - (prevStage == 1 ? 2 : 4)) {
                break;
            }
            prevStage--;
        }
        return prevStage;
    }

    static int d(int preset, int stage) {
        if (preset < 0 || preset >= i.length) {
            preset = 0;
        }
        int[] arr = i[preset];
        if (arr == null) {
            return -1;
        }
        return arr[Math.max(0, Math.min(4, stage))];
    }

    static int e(int baseLevel, int preset, int stage) {
        if (preset < 0 || preset >= h.length) {
            preset = 0;
        }
        return Math.max(2, Math.min(11, Math.round(baseLevel * h[preset][Math.max(0, Math.min(4, stage))])));
    }

    static boolean g() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 18 || hour < 6;
    }

    static SharedPreferences h(Context context) {
        return context.getSharedPreferences("mood", 0);
    }

    private static String getSysProp(String key) {
        try {
            Method m = sSysPropGet;
            if (m == null) {
                m = Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class);
                sSysPropGet = m;
            }
            return (String) m.invoke(null, key, "");
        } catch (Throwable unused) {
            return "";
        }
    }

    /** Checks if media or CarPlay/Android Auto audio is active (and not explicitly paused). */
    private static boolean isMediaPlaying(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.isMusicActive()) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        boolean explicitlyPaused = false;
        try {
            SharedPreferences np = ctx.getSharedPreferences("nowplaying", 0);
            long t = np.getLong("time", 0L);
            if (t > 0L && System.currentTimeMillis() - t < 900000L) {
                int playState = np.getInt("playState", -1);
                int playPause = np.getInt("playPause", -1);
                if (playState == 10 || playPause == 1) {
                    return true;
                }
                if ((playState != -1 && playState != 10) || playPause == 0) {
                    explicitlyPaused = true;
                }
            }
        } catch (Throwable ignored) {
        }
        if (!explicitlyPaused) {
            if ("1".equals(getSysProp("sys.evl.cp")) || "1".equals(getSysProp("sys.evl.aa"))) {
                return true;
            }
        }
        return false;
    }

    private static void releaseRecorder(AudioRecord rec) {
        if (rec != null) {
            try {
                if (rec.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
                    rec.stop();
                }
            } catch (Throwable ignored) {
            }
            try {
                rec.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void releaseVisualizer(Visualizer vis) {
        if (vis != null) {
            try {
                vis.setEnabled(false);
            } catch (Throwable ignored) {
            }
            try {
                vis.release();
            } catch (Throwable ignored) {
            }
        }
    }

    void f() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT);
        } catch (Throwable ignored) {
        }

        SharedPreferences sp = h(this);
        SharedPreferences chgSp = ChargeService.d(this);

        boolean revMuted = false;
        int preRevLevel = 9;
        int preRevRgb = -1;
        long lastRevCheck = 0L;

        int customIdx = -1;
        long lastCustomMs = 0L;

        long lastSpeedMs = 0L;
        long lastProbeMs = 0L;
        int probeCount = 0;

        Visualizer vis = null;
        byte[] visFft = null;
        double visRateHz = 44100.0;
        long visRetryAfterMs = 0L;
        long lastVisSignalMs = 0L;

        AudioRecord mic = null;
        short[] samples = null;
        long micRetryAfterMs = 0L;

        MusicBandAnalyzer analyzer = null;
        int lastMusicLvl = -1;
        int lastMusicBand = -1;
        long lastMusicLvlMs = 0L;
        long lastMusicColMs = 0L;

        try {
            while (this.f4a) {
                long nowElapsed = SystemClock.elapsedRealtime();
                boolean revEnabled = sp.getBoolean("rev_off", false);
                boolean musicEnabled = sp.getBoolean("music", false);
                boolean hybridEnabled = sp.getBoolean("music_hybrid", false);
                boolean customEnabled = sp.getBoolean("custom_play", false);
                boolean speedEnabled = sp.getBoolean("on", false);

                if (musicEnabled || customEnabled || speedEnabled) {
                    ensureUnlinked(this);
                }

                // 1) Fast 120ms Reverse-Gear / Rear-Camera Auto-Off Override (highest priority)
                if (revEnabled) {
                    if (nowElapsed - lastRevCheck >= 120L) {
                        lastRevCheck = nowElapsed;
                        boolean inReverse = AbstractC0024g.isReverseActive();
                        if (inReverse && !revMuted) {
                            int cur = this.d;
                            if (cur <= 1) cur = sp.getInt("sent", -1);
                            if (cur <= 1) cur = chgSp.getInt("sml_level", -1);
                            if (cur <= 1) cur = sp.getInt("base", 9);
                            preRevLevel = Math.max(2, Math.min(11, cur <= 1 ? 9 : cur));
                            preRevRgb = sp.getInt("rgb", -1);
                            revMuted = true;
                            sReverseOffActive = true;
                            if (mic != null) {
                                releaseRecorder(mic);
                                mic = null;
                            }
                            if (vis != null) {
                                releaseVisualizer(vis);
                                vis = null;
                            }
                            lastMusicLvl = -1;
                            lastMusicBand = -1;
                            AbstractC0024g.o(1);
                            sp.edit().putInt("sent", 1).putLong("sent_t", System.currentTimeMillis()).apply();
                            this.d = 1;
                        } else if (!inReverse && revMuted) {
                            revMuted = false;
                            sReverseOffActive = false;
                            if (AbstractC0024g.o(preRevLevel)) {
                                sp.edit().putInt("sent", preRevLevel).putLong("sent_t", System.currentTimeMillis()).apply();
                                this.d = preRevLevel;
                            }
                            if (preRevRgb != -1) {
                                AbstractC0024g.p(preRevRgb);
                            }
                            customIdx = -1;
                        }
                    }
                } else if (revMuted) {
                    revMuted = false;
                    sReverseOffActive = false;
                    if (AbstractC0024g.o(preRevLevel)) {
                        sp.edit().putInt("sent", preRevLevel).putLong("sent_t", System.currentTimeMillis()).apply();
                        this.d = preRevLevel;
                    }
                    if (preRevRgb != -1) {
                        AbstractC0024g.p(preRevRgb);
                    }
                }

                if (revMuted || ChargeService.c(this)) {
                    if (mic != null) {
                        releaseRecorder(mic);
                        mic = null;
                    }
                    if (vis != null) {
                        releaseVisualizer(vis);
                        vis = null;
                    }
                    lastMusicLvl = -1;
                    lastMusicBand = -1;
                    try {
                        Thread.sleep(120L);
                    } catch (InterruptedException unused) {
                        return;
                    }
                    continue;
                }

                // 2) Real-Time 110ms Music Sync Mode (~9 Hz beat-reactive)
                if (musicEnabled) {
                    if (analyzer == null) {
                        analyzer = new MusicBandAnalyzer();
                    }

                    // Step 2a: Internal audio mix via Visualizer(0)
                    if (vis == null && nowElapsed >= visRetryAfterMs) {
                        try {
                            Visualizer v = new Visualizer(0);
                            int[] range = Visualizer.getCaptureSizeRange();
                            int cap = Math.min(1024, Math.max(range[0], range[1]));
                            v.setCaptureSize(cap);
                            v.setEnabled(true);
                            vis = v;
                            visFft = new byte[cap];
                            int sr = v.getSamplingRate();
                            visRateHz = sr > 0 ? (sr / 1000.0) : 44100.0;
                        } catch (Throwable ignored) {
                            visRetryAfterMs = nowElapsed + 4000L;
                        }
                    }

                    boolean internalActive = false;
                    if (vis != null && visFft != null) {
                        try {
                            if (vis.getFft(visFft) == Visualizer.SUCCESS) {
                                if (analyzer.analyzeVisualizerFft(visFft, visRateHz)) {
                                    internalActive = true;
                                    lastVisSignalMs = nowElapsed;
                                    sMusicSourceLabel = "내부 오디오 실시간";
                                    if (mic != null) {
                                        releaseRecorder(mic);
                                        mic = null;
                                    }
                                    int effStyle = analyzer.resolveStyle(0);
                                    sMusicMoodLabel = analyzer.moodLabel(0, effStyle);
                                    int nextLvl = analyzer.brightnessForStyle(analyzer.lastVisBrightness, effStyle);
                                    int band = analyzer.lastVisBand;
                                    int targetRgb = analyzer.colorForStyle(band, effStyle);
                                    long colInterval = analyzer.colorIntervalMs(effStyle);
                                    sMusicPreviewBright = Math.max(0.22f, Math.min(1.0f, nextLvl / 10.0f));
                                    if (band >= 0) {
                                        sMusicPreviewColor = 0xFF000000 | targetRgb;
                                    }
                                    int micomLvl = Math.max(2, Math.min(11, nextLvl + 1));
                                    if (micomLvl != lastMusicLvl && (lastMusicLvl < 0 || nowElapsed - lastMusicLvlMs >= 110L)) {
                                        if (AbstractC0024g.o(micomLvl)) {
                                            this.d = micomLvl;
                                        }
                                        lastMusicLvl = micomLvl;
                                        lastMusicLvlMs = nowElapsed;
                                    }
                                    if (band >= 0 && band != lastMusicBand && (lastMusicBand < 0 || nowElapsed - lastMusicColMs >= colInterval)) {
                                        int applied = AbstractC0024g.p(targetRgb);
                                        if (applied != -1) {
                                            sp.edit().putInt("rgb", applied).apply();
                                        }
                                        lastMusicBand = band;
                                        lastMusicColMs = nowElapsed;
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                            releaseVisualizer(vis);
                            vis = null;
                            visRetryAfterMs = nowElapsed + 3000L;
                        }
                    }

                    if (internalActive) {
                        try {
                            Thread.sleep(75L);
                        } catch (InterruptedException unused) {
                            return;
                        }
                        continue;
                    }

                    // Step 2b: No internal AudioFlinger signal (e.g. CarPlay/BT DSP direct output)
                    if (!hybridEnabled) {
                        if (mic != null) {
                            releaseRecorder(mic);
                            mic = null;
                        }
                        sMusicSourceLabel = isMediaPlaying(this)
                            ? "내부 신호 없음 · 하이브리드를 켜 주세요"
                            : "내부 오디오 대기 중";
                        try {
                            Thread.sleep(120L);
                        } catch (InterruptedException unused) {
                            return;
                        }
                        continue;
                    }

                    // Mode 2 (Hybrid): 64ms low-latency Mic FFT while media / CarPlay / AA is active
                    boolean silentLongEnough = (lastVisSignalMs == 0L) || (nowElapsed - lastVisSignalMs >= 1200L);
                    if (!silentLongEnough || !isMediaPlaying(this)) {
                        if (mic != null) {
                            releaseRecorder(mic);
                            mic = null;
                        }
                        sMusicSourceLabel = "재생 대기 중 (하이브리드)";
                        try {
                            Thread.sleep(120L);
                        } catch (InterruptedException unused) {
                            return;
                        }
                        continue;
                    }

                    if (mic == null) {
                        if (nowElapsed < micRetryAfterMs) {
                            try {
                                Thread.sleep(120L);
                            } catch (InterruptedException unused) {
                                return;
                            }
                            continue;
                        }
                        try {
                            int rate = 16000;
                            int minBuf = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
                            if (minBuf > 0) {
                                AudioRecord rec = new AudioRecord(
                                    MediaRecorder.AudioSource.MIC,
                                    rate,
                                    AudioFormat.CHANNEL_IN_MONO,
                                    AudioFormat.ENCODING_PCM_16BIT,
                                    Math.max(minBuf, rate)
                                );
                                if (rec.getState() == AudioRecord.STATE_INITIALIZED) {
                                    rec.startRecording();
                                    if (rec.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
                                        mic = rec;
                                        if (samples == null || samples.length != MusicBandAnalyzer.N) {
                                            samples = new short[MusicBandAnalyzer.N];
                                        }
                                        lastMusicLvl = -1;
                                        lastMusicBand = -1;
                                    } else {
                                        releaseRecorder(rec);
                                        micRetryAfterMs = nowElapsed + 2500L;
                                    }
                                } else {
                                    releaseRecorder(rec);
                                    micRetryAfterMs = nowElapsed + 2500L;
                                }
                            } else {
                                micRetryAfterMs = nowElapsed + 4000L;
                            }
                        } catch (Throwable ignored) {
                            micRetryAfterMs = nowElapsed + 4000L;
                        }
                    }

                    if (mic != null && samples != null) {
                        sMusicSourceLabel = "하이브리드 실시간 반응";
                        int count = 0;
                        boolean readOk = true;
                        while (count < samples.length && this.f4a && sp.getBoolean("music", false) && sp.getBoolean("music_hybrid", false)) {
                            int n = mic.read(samples, count, samples.length - count);
                            if (n <= 0) {
                                readOk = false;
                                break;
                            }
                            count += n;
                        }
                        if (!readOk) {
                            releaseRecorder(mic);
                            mic = null;
                            micRetryAfterMs = SystemClock.elapsedRealtime() + 1500L;
                            continue;
                        }
                        long squares = 0L;
                        for (int k = 0; k < count; k++) {
                            long s = samples[k];
                            squares += s * s;
                        }
                        double rms = Math.sqrt((double) squares / Math.max(1, count));
                        if (rms >= 24.0) {
                            long tNow = SystemClock.elapsedRealtime();
                            int effStyle = analyzer.resolveStyle(0);
                            sMusicMoodLabel = analyzer.moodLabel(0, effStyle);
                            int nextLvl = analyzer.brightnessForStyle(analyzer.brightness(rms), effStyle);
                            int band = analyzer.band(samples, rms);
                            int targetRgb = analyzer.colorForStyle(band, effStyle);
                            long colInterval = analyzer.colorIntervalMs(effStyle);
                            sMusicPreviewBright = Math.max(0.22f, Math.min(1.0f, nextLvl / 10.0f));
                            if (band >= 0) {
                                sMusicPreviewColor = 0xFF000000 | targetRgb;
                            }
                            int micomLvl = Math.max(2, Math.min(11, nextLvl + 1));
                            if (micomLvl != lastMusicLvl && (lastMusicLvl < 0 || tNow - lastMusicLvlMs >= 110L)) {
                                if (AbstractC0024g.o(micomLvl)) {
                                    this.d = micomLvl;
                                }
                                lastMusicLvl = micomLvl;
                                lastMusicLvlMs = tNow;
                            }
                            if (band >= 0 && band != lastMusicBand && (lastMusicBand < 0 || tNow - lastMusicColMs >= colInterval)) {
                                int applied = AbstractC0024g.p(targetRgb);
                                if (applied != -1) {
                                    sp.edit().putInt("rgb", applied).apply();
                                }
                                lastMusicBand = band;
                                lastMusicColMs = tNow;
                            }
                        }
                        continue;
                    }
                } else {
                    if (mic != null) {
                        releaseRecorder(mic);
                        mic = null;
                    }
                    if (vis != null) {
                        releaseVisualizer(vis);
                        vis = null;
                    }
                    lastMusicLvl = -1;
                    lastMusicBand = -1;
                }

                // 3) Fast Custom Multi-Color Alternating Mode (120ms tick precision)
                if (customEnabled) {
                    long nowMs = System.currentTimeMillis();
                    int cMs = Math.max(500, Math.min(60000, sp.getInt("custom_ms", 3000)));
                    if (customIdx < 0 || nowMs - lastCustomMs >= cMs) {
                        String raw = sp.getString("custom_colors", "FF4D94,38BDF8,34D399");
                        String[] parts = raw.split(",");
                        int[] parsed = new int[parts.length];
                        int cnt = 0;
                        for (int pi = 0; pi < parts.length; pi++) {
                            String hex = parts[pi].trim().replace("#", "");
                            if (hex.length() == 6) {
                                try {
                                    parsed[cnt++] = Integer.parseInt(hex, 16) & 0xFFFFFF;
                                } catch (Exception ignored) {
                                }
                            }
                        }
                        if (cnt > 0) {
                            int wakeLvl = Math.max(2, Math.min(11, this.d > 1 ? this.d : Math.max(8, sp.getInt("base", 9))));
                            if (customIdx < 0 || this.d <= 1) {
                                AbstractC0024g.r(false);
                                if (AbstractC0024g.o(wakeLvl)) {
                                    this.d = wakeLvl;
                                    sp.edit().putInt("sent", wakeLvl).putLong("sent_t", nowMs).apply();
                                }
                            }
                            int nextIdx = (customIdx + 1) % cnt;
                            int applied = AbstractC0024g.p(parsed[nextIdx]);
                            AbstractC0024g.o(wakeLvl);
                            if (applied != -1) {
                                sp.edit().putInt("rgb", applied).apply();
                            }
                            customIdx = nextIdx;
                            lastCustomMs = nowMs;
                        }
                    }
                    try {
                        Thread.sleep(120L);
                    } catch (InterruptedException unused) {
                        return;
                    }
                    continue;
                }

                // 4) Responsive 250ms Speed Ambient Mode
                if (speedEnabled) {
                    long nowMs = System.currentTimeMillis();
                    if (nowMs - lastSpeedMs >= 250L) {
                        lastSpeedMs = nowMs;
                        int speed = AbstractC0024g.u();
                        if (speed >= 0) {
                            int base = sp.getInt("base", -1);
                            int smlLvl = chgSp.getInt("sml_level", -1);
                            long smlTime = chgSp.getLong("sml_level_t", 0L);
                            if (smlLvl > 1 && smlTime > sp.getLong("sent_t", 0L) + 2500L
                                    && smlLvl != sp.getInt("sent", -1) && smlLvl != base) {
                                sp.edit().putInt("base", smlLvl).apply();
                                base = smlLvl;
                            }
                            if (base <= 1) {
                                if (nowMs - lastProbeMs > (probeCount < 6 ? 4000L : 60000L)) {
                                    probeCount++;
                                    lastProbeMs = nowMs;
                                    AbstractC0024g.j();
                                }
                                base = 10; // Immediate fallback brightness (level 9/10) so Speed Ambient works right away
                            }

                            int preset = Math.max(0, Math.min(f.length - 1, sp.getInt("preset", 0)));
                            int stage = c(speed, this.c);
                            if (stage != this.c) {
                                if (stage == 0 || this.c < 0 || nowMs - this.e >= 2000L) {
                                    this.c = stage;
                                    this.e = nowMs;
                                }
                            }
                            int targetLvl = e(base, preset, this.c);
                            int curLvl = this.d >= 2 ? this.d : (sp.getInt("sent", -1) >= 2 ? sp.getInt("sent", -1) : base);
                            int nextLvl = curLvl + Integer.signum(targetLvl - curLvl);
                            if (nextLvl != this.d && AbstractC0024g.o(nextLvl)) {
                                sp.edit().putInt("sent", nextLvl).putLong("sent_t", nowMs).apply();
                                this.d = nextLvl;
                            }
                            int col = d(preset, this.c);
                            if (col != -1) {
                                int snapped = AbstractC0024g.t(col) & 0xFFFFFF;
                                if (snapped != sp.getInt("rgb", -1)) {
                                    int applied = AbstractC0024g.p(col);
                                    if (applied != -1) {
                                        sp.edit().putInt("rgb", applied).apply();
                                    }
                                }
                            }
                        }
                    }
                }

                try {
                    Thread.sleep(120L);
                } catch (InterruptedException unused) {
                    return;
                }
            }
        } finally {
            releaseRecorder(mic);
            releaseVisualizer(vis);
            sReverseOffActive = false;
        }
    }

    void i() {
        SharedPreferences sp = h(this);
        int base = sp.getInt("base", -1);
        if (base >= 2 && sp.getInt("sent", -1) != -1 && sp.getInt("sent", -1) != base) {
            AbstractC0024g.o(base);
        }
        int rgb = sp.getInt("rgb", -1);
        int stockRgb = sp.getInt("stock_rgb", -1);
        int preset = Math.max(0, Math.min(f.length - 1, sp.getInt("preset", 0)));
        if (stockRgb == -1) {
            stockRgb = d(preset, 0);
        }
        if (rgb != -1 && stockRgb != -1 && rgb != (AbstractC0024g.t(stockRgb) & 0xFFFFFF)) {
            AbstractC0024g.p(stockRgb);
        }
        if (sp.getBoolean("link_off", false)) {
            AbstractC0024g.r(true);
            sUnlinkedThisBoot = false;
        }
        sp.edit().remove("sent").remove("rgb").remove("link_off").apply();
    }

    void j() {
        this.f4a = false;
        Thread thread = this.b;
        if (thread != null) {
            thread.interrupt();
        }
        this.b = null;
        sReverseOffActive = false;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onDestroy() {
        j();
        super.onDestroy();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!a(this)) {
            j();
            i();
            stopSelf();
            return 2;
        }
        ensureUnlinked(this);
        if (this.b == null) {
            this.c = -1;
            this.d = -1;
            this.f4a = true;
            Thread thread = new Thread(new RunnableC0000a(this), "evl-mood");
            this.b = thread;
            thread.start();
        }
        return 1;
    }
}
