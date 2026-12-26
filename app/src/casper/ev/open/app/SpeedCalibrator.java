package casper.ev.open.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import java.util.Locale;

/**
 * Unified 20Hz vehicle speed reader + spike-proof GPS auto-calibrator.
 * - Uses ONLY verified ISystemService tx=33 (km/h) as vehicle speed source.
 *   (Removed vehicle-mod op=13 reflection probe which returned 2x scaled HSCAN raw values.)
 * - Always outputs a single calibrated speed strictly clamped to [0, 399] km/h.
 * - Passively listens to GPS/PASSIVE LocationManager speed (same GNSS source used by Android Auto).
 * - Smoothly auto-learns scale ratio (gps / vehicle) ONLY during steady cruising with clean GPS
 *   accuracy and bounded slew-rate (MAX_SCALE_STEP = 0.015 per 2s window), rejecting tunnel freezes,
 *   bridge/multipath spikes, and accel/decel lag.
 * - When GPS drops (tunnels, underground, bridges), retains the last learned scale factor seamlessly.
 *
 * Strictly Android 4.4.2 (API 19) / Java 7-8 compatible.
 */
final class SpeedCalibrator {

    private static final String PREF = "speed_cal";
    private static final int SCHEMA_VER = 2;

    private static final int RING_LEN = 6; // 3.0s steady window at 500ms spacing
    private static final long SAMPLE_SPACING_MS = 500L;
    private static final long RECORD_COOLDOWN_MS = 2000L;
    private static final long GPS_STALE_MS = 2000L;
    private static final long GPS_REG_RETRY_MS = 10000L;
    private static final long LAST_SPEED_HOLD_MS = 1000L;

    private static final int MIN_VEHICLE_KMH = 30;
    private static final float MIN_GPS_KMH = 30.0f;
    private static final float MAX_GPS_ACC_M = 12.0f;
    private static final float MAX_GPS_ACCEL_KMH_PER_SEC = 12.0f;
    private static final float MAX_VEHICLE_SPAN = 2.0f;
    private static final float MAX_GPS_SPAN = 2.0f;

    private static final float MIN_RATIO = 0.88f;
    private static final float MAX_RATIO = 1.15f;
    private static final float EMA_ALPHA_INIT = 0.25f;   // First 5 steady windows
    private static final float EMA_ALPHA_STEADY = 0.08f; // Smooth long-term tracking
    private static final float MAX_SCALE_STEP = 0.015f;  // Hard slew-rate guard per 2s window

    private static final float MIN_OFFSET = -15.0f;
    private static final float MAX_OFFSET = 15.0f;
    private static final int MIN_SAMPLES_APPLY = 3;

    private static volatile SpeedCalibrator sInstance = null;

    static final class Snapshot {
        int rawKmh;
        int calibratedKmh;
        String source = "MICOM_TX33";
        float gpsKmh = -1f;
        float gpsAccM = -1f;
        boolean gpsFresh;
        String gpsStatus = "터널/GPS 대기 (직전 보정 유지)";
        boolean calEnabled = true;
        float calScale = 1.0f;
        float calOffset = 0.0f;
        int sampleCount;
        float recScale = 1.0f;
        float recOffset = 0.0f;
        String bandSummary = "";
    }

    private final Context appCtx;
    private final SharedPreferences prefs;
    private final Object lock = new Object();

    // Persisted calibration parameters (auto-cal ON by default, neutral 1.0x until GPS teaches)
    private volatile boolean calEnabled = true;
    private volatile float calScale = 1.0f;
    private volatile float calOffset = 0.0f;

    // Persisted steady-speed sample accumulators
    private int sampleCount = 0;
    private double sumCluster = 0.0;
    private double sumGps = 0.0;
    private double sumDiff = 0.0;
    private final int[] bandCount = new int[3];     // 30-59, 60-89, 90+
    private final double[] bandDiffSum = new double[3];

    // Live shared speed cache (consumed by both VehicleActivity 20Hz & HudBridgeService 10-20Hz)
    private volatile int latestRawKmh = -1;
    private volatile int latestCalibratedKmh = -1;
    private volatile long latestSpeedMs = 0L;
    private volatile String speedSource = "MICOM_TX33";

    // GPS speed & spike-filter state
    private LocationManager locMgr;
    private boolean gpsRegistered = false;
    private volatile long lastGpsRegAttemptMs = 0L;
    private volatile float lastGpsKmh = -1f;
    private volatile float lastGpsAccM = -1f;
    private volatile long lastGpsElapsedMs = 0L;
    private volatile float prevGpsKmh = -1f;
    private volatile long prevGpsElapsedMs = 0L;
    private volatile long lastSpikeBlockedMs = 0L;
    private volatile String lastGpsStatus = "터널/GPS 대기 (직전 보정 유지)";

    // Steady-speed ring buffer
    private final float[] ringCluster = new float[RING_LEN];
    private final float[] ringGps = new float[RING_LEN];
    private int ringIdx = 0;
    private int ringCount = 0;
    private long lastRingSampleMs = 0L;
    private long lastRecordMs = 0L;

    static SpeedCalibrator get(Context ctx) {
        SpeedCalibrator inst = sInstance;
        if (inst == null) {
            synchronized (SpeedCalibrator.class) {
                inst = sInstance;
                if (inst == null) {
                    inst = new SpeedCalibrator(ctx.getApplicationContext());
                    sInstance = inst;
                }
            }
        }
        return inst;
    }

    private SpeedCalibrator(Context appCtx) {
        this.appCtx = appCtx;
        this.prefs = appCtx.getSharedPreferences(PREF, 0);
        loadPrefs();
    }

    /**
     * Package-private constructor for standalone JVM unit tests (no SharedPreferences/Context).
     */
    SpeedCalibrator(SharedPreferences prefsForTest) {
        this.appCtx = null;
        this.prefs = prefsForTest;
        if (prefsForTest != null) {
            loadPrefs();
        }
    }

    private void loadPrefs() {
        synchronized (lock) {
            int ver = prefs.getInt("cal_schema_ver", 0);
            if (ver < SCHEMA_VER) {
                // Reset any v1 data polluted by the removed op=13 2x HSCAN probe
                calEnabled = true;
                calScale = 1.0f;
                calOffset = 0.0f;
                sampleCount = 0;
                sumCluster = 0.0;
                sumGps = 0.0;
                sumDiff = 0.0;
                for (int i = 0; i < 3; i++) {
                    bandCount[i] = 0;
                    bandDiffSum[i] = 0.0;
                }
                savePrefsLocked();
                return;
            }
            calEnabled = prefs.getBoolean("cal_enabled", true);
            calScale = clamp(prefs.getFloat("cal_scale", 1.0f), MIN_RATIO, MAX_RATIO);
            calOffset = clamp(prefs.getFloat("cal_offset", 0.0f), MIN_OFFSET, MAX_OFFSET);
            sampleCount = prefs.getInt("sample_count", 0);
            sumCluster = Double.longBitsToDouble(prefs.getLong("sum_cluster_bits", Double.doubleToRawLongBits(0.0)));
            sumGps = Double.longBitsToDouble(prefs.getLong("sum_gps_bits", Double.doubleToRawLongBits(0.0)));
            sumDiff = Double.longBitsToDouble(prefs.getLong("sum_diff_bits", Double.doubleToRawLongBits(0.0)));
            for (int i = 0; i < 3; i++) {
                bandCount[i] = prefs.getInt("band_cnt_" + i, 0);
                bandDiffSum[i] = Double.longBitsToDouble(prefs.getLong("band_diff_" + i, Double.doubleToRawLongBits(0.0)));
            }
        }
    }

    private void savePrefsLocked() {
        if (prefs == null) {
            return;
        }
        SharedPreferences.Editor ed = prefs.edit();
        ed.putInt("cal_schema_ver", SCHEMA_VER);
        ed.putBoolean("cal_enabled", calEnabled);
        ed.putFloat("cal_scale", calScale);
        ed.putFloat("cal_offset", calOffset);
        ed.putInt("sample_count", sampleCount);
        ed.putLong("sum_cluster_bits", Double.doubleToRawLongBits(sumCluster));
        ed.putLong("sum_gps_bits", Double.doubleToRawLongBits(sumGps));
        ed.putLong("sum_diff_bits", Double.doubleToRawLongBits(sumDiff));
        for (int i = 0; i < 3; i++) {
            ed.putInt("band_cnt_" + i, bandCount[i]);
            ed.putLong("band_diff_" + i, Double.doubleToRawLongBits(bandDiffSum[i]));
        }
        ed.apply();
    }

    private final LocationListener gpsListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location loc) {
            if (loc == null || !loc.hasSpeed()) {
                return;
            }
            float kmh = loc.getSpeed() * 3.6f;
            float accM = loc.hasAccuracy() ? loc.getAccuracy() : -1f;
            onGpsSample(kmh, accM, SystemClock.elapsedRealtime());
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }

        @Override
        public void onProviderEnabled(String provider) {
        }

        @Override
        public void onProviderDisabled(String provider) {
        }
    };

    /**
     * Pure GPS ingestion & multipath spike guard (package-private for JVM unit tests).
     * Returns true if the GPS sample was accepted, false if rejected as noisy/spike.
     */
    boolean onGpsSample(float kmh, float accM, long nowMs) {
        if (Float.isNaN(kmh) || Float.isInfinite(kmh) || kmh < 0.0f || kmh > 399.0f) {
            return false;
        }
        if (accM >= 0.0f && accM > MAX_GPS_ACC_M) {
            // Poor accuracy (tunnel/underpass/urban canyon): do NOT refresh lastGpsElapsedMs
            synchronized (lock) {
                ringCount = 0;
                ringIdx = 0;
            }
            lastGpsStatus = "터널/GPS 정밀도 낮음 (직전 보정 유지)";
            return false;
        }

        long prevMs = prevGpsElapsedMs;
        float prevK = prevGpsKmh;
        if (prevMs > 0L) {
            long dtMs = nowMs - prevMs;
            if (dtMs >= 50L && dtMs <= 3000L) {
                float dtSec = dtMs / 1000.0f;
                float accel = Math.abs(kmh - prevK) / dtSec;
                if (accel > MAX_GPS_ACCEL_KMH_PER_SEC) {
                    synchronized (lock) {
                        ringCount = 0;
                        ringIdx = 0;
                    }
                    lastSpikeBlockedMs = nowMs;
                    lastGpsStatus = "GPS 튐 차단";
                    return false;
                }
            } else if (dtMs > 3000L && latestRawKmh >= MIN_VEHICLE_KMH) {
                float ratio = kmh / (float) latestRawKmh;
                if (ratio < MIN_RATIO || ratio > MAX_RATIO) {
                    synchronized (lock) {
                        ringCount = 0;
                        ringIdx = 0;
                    }
                    lastSpikeBlockedMs = nowMs;
                    lastGpsStatus = "GPS 튐 차단";
                    return false;
                }
            }
        }

        prevGpsKmh = kmh;
        prevGpsElapsedMs = nowMs;
        lastGpsKmh = kmh;
        lastGpsAccM = accM;
        lastGpsElapsedMs = nowMs;
        return true;
    }

    void startGps(Context ctx) {
        if (appCtx == null) {
            return;
        }
        synchronized (lock) {
            if (gpsRegistered) {
                return;
            }
            lastGpsRegAttemptMs = SystemClock.elapsedRealtime();
            try {
                locMgr = (LocationManager) appCtx.getSystemService(Context.LOCATION_SERVICE);
                if (locMgr == null) {
                    return;
                }
                Looper looper = Looper.getMainLooper();
                boolean any = false;
                try {
                    if (locMgr.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        locMgr.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500L, 0.0f, gpsListener, looper);
                        any = true;
                    }
                } catch (Throwable ignored) {
                }
                try {
                    locMgr.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 500L, 0.0f, gpsListener, looper);
                    any = true;
                } catch (Throwable ignored) {
                }
                gpsRegistered = any;
            } catch (Throwable ignored) {
            }
        }
    }

    void stopGps() {
        synchronized (lock) {
            savePrefsLocked();
            if (!gpsRegistered || locMgr == null) {
                return;
            }
            try {
                locMgr.removeUpdates(gpsListener);
            } catch (Throwable ignored) {
            }
            gpsRegistered = false;
        }
    }

    int getLatestRawKmh() {
        return latestRawKmh;
    }

    int getLatestCalibratedKmh() {
        return latestCalibratedKmh;
    }

    long getLatestSpeedAgeMs() {
        long t = latestSpeedMs;
        return t > 0L ? Math.max(0L, SystemClock.elapsedRealtime() - t) : Long.MAX_VALUE;
    }

    /**
     * Reads verified vehicle speed (ISystemService tx=33), updates GPS auto-calibration during
     * steady cruising, and always returns a single calibrated non-negative speed [0, 399].
     */
    int sampleAndGetCalibratedSpeed() {
        long now = SystemClock.elapsedRealtime();
        if (!gpsRegistered && appCtx != null && (now - lastGpsRegAttemptMs) >= GPS_REG_RETRY_MS) {
            startGps(appCtx);
        }
        int raw = readRawVehicleSpeedKmh();
        if (raw < 0) {
            int hold = latestCalibratedKmh;
            if (hold >= 0 && latestSpeedMs > 0L && (now - latestSpeedMs) <= LAST_SPEED_HOLD_MS) {
                return hold;
            }
            return 0;
        }
        int cal = applyCalibration(raw);
        latestRawKmh = raw;
        latestCalibratedKmh = cal;
        latestSpeedMs = now;
        onSteadySampleCandidate(raw, lastGpsKmh, lastGpsAccM, lastGpsElapsedMs, now);
        return cal;
    }

    int readRawVehicleSpeedKmh() {
        speedSource = "MICOM_TX33";
        int tx33 = AbstractC0024g.c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 33, null, true, -1);
        if (tx33 < 0 || tx33 > 399) {
            return -1;
        }
        return tx33;
    }

    int applyCalibration(int rawKmh) {
        return applyCalibrationMath(rawKmh, calEnabled, calScale, calOffset);
    }

    static int applyCalibrationMath(int rawKmh, boolean enabled, float scale, float offset) {
        if (rawKmh <= 0) {
            return 0;
        }
        if (!enabled) {
            return Math.min(399, rawKmh);
        }
        int out = Math.round((rawKmh * scale) + offset);
        if (out < 0) return 0;
        if (out > 399) return 399;
        return out;
    }

    /**
     * Pure steady-speed filter & smooth EMA auto-calibration (package-private for JVM unit tests).
     * Returns true if a new steady-speed calibration window was recorded and applied.
     */
    boolean onSteadySampleCandidate(int rawVehKmh, float gpsKmh, float gpsAccM, long gpsElapsedMs, long nowMs) {
        if ((nowMs - lastRingSampleMs) < SAMPLE_SPACING_MS) {
            return false;
        }
        lastRingSampleMs = nowMs;

        boolean gpsFresh = (gpsElapsedMs > 0L) && ((nowMs - gpsElapsedMs) <= GPS_STALE_MS);
        boolean spikeRecent = (lastSpikeBlockedMs > 0L) && ((nowMs - lastSpikeBlockedMs) <= 2000L);
        if (rawVehKmh < MIN_VEHICLE_KMH) {
            synchronized (lock) {
                ringCount = 0;
                ringIdx = 0;
            }
            if (!spikeRecent) {
                lastGpsStatus = gpsFresh ? "저속 (<30)" : "터널/GPS 대기 (직전 보정 유지)";
            }
            return false;
        }

        if (!gpsFresh || gpsKmh < MIN_GPS_KMH || (gpsAccM >= 0f && gpsAccM > MAX_GPS_ACC_M)) {
            synchronized (lock) {
                ringCount = 0;
                ringIdx = 0;
            }
            if (!spikeRecent) {
                lastGpsStatus = "터널/GPS 대기 (직전 보정 유지)";
            }
            return false;
        }

        float ratio = gpsKmh / (float) rawVehKmh;
        if (Float.isNaN(ratio) || ratio < MIN_RATIO || ratio > MAX_RATIO) {
            synchronized (lock) {
                ringCount = 0;
                ringIdx = 0;
            }
            lastGpsStatus = "GPS 튐 차단";
            lastSpikeBlockedMs = nowMs;
            return false;
        }

        synchronized (lock) {
            ringCluster[ringIdx] = rawVehKmh;
            ringGps[ringIdx] = gpsKmh;
            ringIdx = (ringIdx + 1) % RING_LEN;
            if (ringCount < RING_LEN) {
                ringCount++;
            }
            if (ringCount < RING_LEN) {
                if (!spikeRecent) {
                    lastGpsStatus = "등속 확인 중 (" + ringCount + "/" + RING_LEN + ")";
                }
                return false;
            }
            if ((nowMs - lastRecordMs) < RECORD_COOLDOWN_MS) {
                return false;
            }

            float minV = Float.MAX_VALUE, maxV = -Float.MAX_VALUE, sumV = 0f;
            float minG = Float.MAX_VALUE, maxG = -Float.MAX_VALUE, sumG = 0f;
            for (int i = 0; i < RING_LEN; i++) {
                float v = ringCluster[i];
                float g = ringGps[i];
                if (v < minV) minV = v;
                if (v > maxV) maxV = v;
                if (g < minG) minG = g;
                if (g > maxG) maxG = g;
                sumV += v;
                sumG += g;
            }
            if ((maxV - minV) > MAX_VEHICLE_SPAN || (maxG - minG) > MAX_GPS_SPAN) {
                lastGpsStatus = "가감속 대기 (보정 보류)";
                return false;
            }

            float avgV = sumV / RING_LEN;
            float avgG = sumG / RING_LEN;
            float diff = avgG - avgV;
            float windowRatio = clamp(avgG / avgV, MIN_RATIO, MAX_RATIO);

            sampleCount++;
            sumCluster += avgV;
            sumGps += avgG;
            sumDiff += diff;
            int band = avgV < 60f ? 0 : (avgV < 90f ? 1 : 2);
            bandCount[band]++;
            bandDiffSum[band] += diff;

            if (calEnabled) {
                float alpha = (sampleCount <= 5) ? EMA_ALPHA_INIT : EMA_ALPHA_STEADY;
                float target = calScale + alpha * (windowRatio - calScale);
                float step = clamp(target - calScale, -MAX_SCALE_STEP, MAX_SCALE_STEP);
                calScale = clamp(calScale + step, MIN_RATIO, MAX_RATIO);
                lastGpsStatus = "정상 보정중";
            } else {
                lastGpsStatus = "보정 해제됨 (학습만 기록)";
            }

            lastRecordMs = nowMs;
            savePrefsLocked();
            return true;
        }
    }

    String enableAutoCalibration() {
        synchronized (lock) {
            calEnabled = true;
            calScale = clamp(calScale, MIN_RATIO, MAX_RATIO);
            savePrefsLocked();
            return String.format(Locale.US, "자동 GPS 보정 ON (×%.4f %+.1f km/h)", Float.valueOf(calScale), Float.valueOf(calOffset));
        }
    }

    String applyCollectedScale() {
        synchronized (lock) {
            if (sampleCount < MIN_SAMPLES_APPLY || sumCluster <= 0.0) {
                return "등속 샘플 부족 (" + sampleCount + "/" + MIN_SAMPLES_APPLY + "건)";
            }
            float rec = clamp((float) (sumGps / sumCluster), MIN_RATIO, MAX_RATIO);
            calEnabled = true;
            calScale = rec;
            calOffset = 0.0f;
            savePrefsLocked();
            return String.format(Locale.US, "배율 보정 적용됨: ×%.4f (샘플 %d건)", Float.valueOf(rec), Integer.valueOf(sampleCount));
        }
    }

    String applyCollectedOffset() {
        synchronized (lock) {
            if (sampleCount < MIN_SAMPLES_APPLY) {
                return "등속 샘플 부족 (" + sampleCount + "/" + MIN_SAMPLES_APPLY + "건)";
            }
            float rec = clamp((float) (sumDiff / sampleCount), MIN_OFFSET, MAX_OFFSET);
            calEnabled = true;
            calScale = 1.0f;
            calOffset = rec;
            savePrefsLocked();
            return String.format(Locale.US, "고정 오프셋 적용됨: %+.1f km/h (샘플 %d건)", Float.valueOf(rec), Integer.valueOf(sampleCount));
        }
    }

    String adjustManualOffset(float deltaKmh) {
        synchronized (lock) {
            calEnabled = true;
            calOffset = clamp(calOffset + deltaKmh, MIN_OFFSET, MAX_OFFSET);
            savePrefsLocked();
            return String.format(Locale.US, "보정 수동 조정: ×%.4f %+.1f km/h", Float.valueOf(calScale), Float.valueOf(calOffset));
        }
    }

    String disableCalibration() {
        synchronized (lock) {
            calEnabled = false;
            calScale = 1.0f;
            calOffset = 0.0f;
            savePrefsLocked();
            return "속도 보정 해제됨 (원본 차량 속도 tx=33 1.0× 사용)";
        }
    }

    String resetSamples() {
        synchronized (lock) {
            sampleCount = 0;
            sumCluster = 0.0;
            sumGps = 0.0;
            sumDiff = 0.0;
            for (int i = 0; i < 3; i++) {
                bandCount[i] = 0;
                bandDiffSum[i] = 0.0;
            }
            ringCount = 0;
            ringIdx = 0;
            calScale = 1.0f;
            calOffset = 0.0f;
            calEnabled = true;
            prevGpsKmh = -1f;
            prevGpsElapsedMs = 0L;
            lastSpikeBlockedMs = 0L;
            lastGpsStatus = "초기화됨 (자동 보정 1.0× 대기)";
            savePrefsLocked();
            return "등속 학습 샘플 및 보정계수 초기화 완료 (1.0×)";
        }
    }

    float getFreshGpsSpeedKmh() {
        long now = SystemClock.elapsedRealtime();
        float g = lastGpsKmh;
        if (g >= 0f && lastGpsElapsedMs > 0L && (now - lastGpsElapsedMs) <= GPS_STALE_MS) {
            return g;
        }
        return -1f;
    }

    Snapshot getSnapshot() {
        Snapshot s = new Snapshot();
        long now = SystemClock.elapsedRealtime();
        s.rawKmh = latestRawKmh;
        s.calibratedKmh = latestCalibratedKmh;
        s.source = speedSource;
        s.gpsKmh = lastGpsKmh;
        s.gpsAccM = lastGpsAccM;
        s.gpsFresh = (lastGpsElapsedMs > 0L && (now - lastGpsElapsedMs) <= GPS_STALE_MS);
        s.gpsStatus = lastGpsStatus;
        synchronized (lock) {
            s.calEnabled = calEnabled;
            s.calScale = calScale;
            s.calOffset = calOffset;
            s.sampleCount = sampleCount;
            s.recScale = (sampleCount > 0 && sumCluster > 0.0)
                    ? clamp((float) (sumGps / sumCluster), MIN_RATIO, MAX_RATIO) : 1.0f;
            s.recOffset = (sampleCount > 0)
                    ? clamp((float) (sumDiff / sampleCount), MIN_OFFSET, MAX_OFFSET) : 0.0f;
            s.bandSummary = String.format(Locale.US, "30-60:%d(%+.1f) 60-90:%d(%+.1f) 90+:%d(%+.1f)",
                    Integer.valueOf(bandCount[0]), Float.valueOf(bandCount[0] > 0 ? (float) (bandDiffSum[0] / bandCount[0]) : 0f),
                    Integer.valueOf(bandCount[1]), Float.valueOf(bandCount[1] > 0 ? (float) (bandDiffSum[1] / bandCount[1]) : 0f),
                    Integer.valueOf(bandCount[2]), Float.valueOf(bandCount[2] > 0 ? (float) (bandDiffSum[2] / bandCount[2]) : 0f));
        }
        return s;
    }

    private static float clamp(float v, float lo, float hi) {
        if (v < lo) return lo;
        if (v > hi) return hi;
        return v;
    }
}
