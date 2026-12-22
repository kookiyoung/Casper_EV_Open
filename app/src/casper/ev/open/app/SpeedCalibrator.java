package casper.ev.open.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import java.util.Locale;

/**
 * Unified 20Hz cluster speed reader + steady-speed ("등속 운전") GPS speed calibrator.
 * - Prefers vehicle-mod op=13 (cluster display speed getter if exposed), falls back to
 *   ISystemService tx=33.
 * - Passively listens to GPS/PASSIVE LocationManager speed (same GNSS source used by Android Auto).
 * - Collects (clusterKmh, gpsKmh) pairs ONLY during steady-speed cruising (3s stability window).
 * - Never auto-applies calibration; Admin Mode (HudTestActivity) applies scale or fixed offset
 *   so BOTH Casper EV Open and Casper-S9-HUD display the exact same calibrated speed.
 *
 * Strictly Android 4.4.2 (API 19) / Java 7-8 compatible.
 */
final class SpeedCalibrator {

    private static final String PREF = "speed_cal";
    private static final int RING_LEN = 6; // ~3s window at 500ms sampling
    private static final long SAMPLE_SPACING_MS = 500L;
    private static final long RECORD_COOLDOWN_MS = 2000L;
    private static final long GPS_STALE_MS = 2500L;
    private static final float MIN_CLUSTER_KMH = 30.0f;
    private static final float MIN_GPS_KMH = 25.0f;
    private static final float MAX_GAP_KMH = 15.0f;
    private static final float MAX_CLUSTER_SPAN = 2.0f;
    private static final float MAX_GPS_SPAN = 2.5f;
    private static final float MAX_GPS_ACC_M = 15.0f;

    private static final float MIN_SCALE = 0.85f;
    private static final float MAX_SCALE = 1.15f;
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
        boolean calEnabled;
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

    // Persisted calibration parameters
    private volatile boolean calEnabled = false;
    private volatile float calScale = 1.0f;
    private volatile float calOffset = 0.0f;

    // Persisted steady-speed sample accumulators
    private int sampleCount = 0;
    private double sumCluster = 0.0;
    private double sumGps = 0.0;
    private double sumDiff = 0.0;
    private final int[] bandCount = new int[3];     // 30-59, 60-89, 90+
    private final double[] bandDiffSum = new double[3];
    private int unsavedSamples = 0;

    // Live shared speed cache (consumed by both VehicleActivity 20Hz & HudBridgeService 15-20Hz)
    private volatile int latestRawKmh = -1;
    private volatile int latestCalibratedKmh = -1;
    private volatile long latestSpeedMs = 0L;
    private volatile String speedSource = "MICOM_TX33";

    // vehicle-mod op=13 availability cache
    private volatile long lastClusterProbeMs = 0L;
    private volatile boolean clusterOpSupported = true;

    // GPS speed state
    private LocationManager locMgr;
    private boolean gpsRegistered = false;
    private volatile float lastGpsKmh = -1f;
    private volatile float lastGpsAccM = -1f;
    private volatile long lastGpsElapsedMs = 0L;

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

    private void loadPrefs() {
        synchronized (lock) {
            calEnabled = prefs.getBoolean("cal_enabled", false);
            calScale = clamp(prefs.getFloat("cal_scale", 1.0f), MIN_SCALE, MAX_SCALE);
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
        SharedPreferences.Editor ed = prefs.edit();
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
        unsavedSamples = 0;
    }

    private final LocationListener gpsListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location loc) {
            if (loc == null) {
                return;
            }
            if (loc.hasSpeed()) {
                float kmh = loc.getSpeed() * 3.6f;
                if (!Float.isNaN(kmh) && kmh >= 0.0f && kmh <= 399.0f) {
                    lastGpsKmh = kmh;
                    lastGpsAccM = loc.hasAccuracy() ? loc.getAccuracy() : -1f;
                    lastGpsElapsedMs = SystemClock.elapsedRealtime();
                }
            }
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

    void startGps(Context ctx) {
        synchronized (lock) {
            if (gpsRegistered) {
                return;
            }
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
            if (unsavedSamples > 0) {
                savePrefsLocked();
            }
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
     * Reads raw speed (prefers vehicle-mod op=13 cluster display speed, falls back to ISystemService tx=33),
     * feeds steady-speed GPS collector, updates shared 20Hz cache, and returns calibrated speed.
     */
    int sampleAndGetCalibratedSpeed() {
        int raw = readRawClusterSpeedKmh();
        int cal = applyCalibration(raw);
        if (raw >= 0) {
            latestRawKmh = raw;
            latestCalibratedKmh = cal;
            latestSpeedMs = SystemClock.elapsedRealtime();
            onSteadySampleCandidate(raw, lastGpsKmh, lastGpsAccM, lastGpsElapsedMs, latestSpeedMs);
        }
        return cal;
    }

    int readRawClusterSpeedKmh() {
        long now = SystemClock.elapsedRealtime();
        // Periodically try vehicle-mod op=13 cluster display speed if supported
        if (clusterOpSupported || (now - lastClusterProbeMs) >= 15000L) {
            lastClusterProbeMs = now;
            int clu = queryClusterSpeedOp13();
            if (clu >= 0 && clu <= 399) {
                clusterOpSupported = true;
                speedSource = "CLUSTER";
                return clu;
            }
            clusterOpSupported = false;
        }
        int tx33 = AbstractC0024g.c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 33, null, true, -1);
        speedSource = "MICOM_TX33";
        if (tx33 < 0) {
            return -1;
        }
        return Math.min(399, tx33);
    }

    private static int queryClusterSpeedOp13() {
        IBinder v = AbstractC0024g.n("casper.ev.open.vehicle");
        if (v == null) {
            return -1;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            if (!v.transact(13, data, reply, 0)) {
                return -1;
            }
            String s = reply.readString();
            if (s == null || s.length() == 0 || s.startsWith("none=") || "refused".equals(s) || s.startsWith("error:")) {
                return -1;
            }
            int eq = s.indexOf('=');
            if (eq < 0 || eq + 1 >= s.length()) {
                return -1;
            }
            float val = Float.parseFloat(s.substring(eq + 1).trim());
            if (Float.isNaN(val) || val < 0.0f || val > 399.0f) {
                return -1;
            }
            return Math.round(val);
        } catch (Throwable ignored) {
            return -1;
        } finally {
            data.recycle();
            reply.recycle();
        }
    }

    int applyCalibration(int rawKmh) {
        return applyCalibrationMath(rawKmh, calEnabled, calScale, calOffset);
    }

    static int applyCalibrationMath(int rawKmh, boolean enabled, float scale, float offset) {
        if (rawKmh <= 0) {
            return rawKmh;
        }
        if (!enabled) {
            return rawKmh;
        }
        int out = Math.round((rawKmh * scale) + offset);
        if (out < 0) return 0;
        if (out > 399) return 399;
        return out;
    }

    /**
     * Pure steady-speed filter logic (exposed package-private for standalone JVM unit testing).
     * Returns true if a new steady-speed calibration sample was recorded.
     */
    boolean onSteadySampleCandidate(int rawClusterKmh, float gpsKmh, float gpsAccM, long gpsElapsedMs, long nowMs) {
        if ((nowMs - lastRingSampleMs) < SAMPLE_SPACING_MS) {
            return false;
        }
        lastRingSampleMs = nowMs;

        boolean valid = (rawClusterKmh >= MIN_CLUSTER_KMH)
                && (gpsElapsedMs > 0L)
                && ((nowMs - gpsElapsedMs) <= GPS_STALE_MS)
                && (gpsKmh >= MIN_GPS_KMH)
                && (gpsAccM < 0f || gpsAccM <= MAX_GPS_ACC_M)
                && (Math.abs(rawClusterKmh - gpsKmh) <= MAX_GAP_KMH);

        if (!valid) {
            synchronized (lock) {
                ringCount = 0;
                ringIdx = 0;
            }
            return false;
        }

        synchronized (lock) {
            ringCluster[ringIdx] = rawClusterKmh;
            ringGps[ringIdx] = gpsKmh;
            ringIdx = (ringIdx + 1) % RING_LEN;
            if (ringCount < RING_LEN) {
                ringCount++;
            }
            if (ringCount < RING_LEN) {
                return false;
            }
            if ((nowMs - lastRecordMs) < RECORD_COOLDOWN_MS) {
                return false;
            }

            float minC = Float.MAX_VALUE, maxC = -Float.MAX_VALUE, sumC = 0f;
            float minG = Float.MAX_VALUE, maxG = -Float.MAX_VALUE, sumG = 0f;
            for (int i = 0; i < RING_LEN; i++) {
                float c = ringCluster[i];
                float g = ringGps[i];
                if (c < minC) minC = c;
                if (c > maxC) maxC = c;
                if (g < minG) minG = g;
                if (g > maxG) maxG = g;
                sumC += c;
                sumG += g;
            }
            if ((maxC - minC) > MAX_CLUSTER_SPAN || (maxG - minG) > MAX_GPS_SPAN) {
                return false;
            }

            float avgC = sumC / RING_LEN;
            float avgG = sumG / RING_LEN;
            float diff = avgG - avgC;
            sampleCount++;
            sumCluster += avgC;
            sumGps += avgG;
            sumDiff += diff;
            int band = avgC < 60f ? 0 : (avgC < 90f ? 1 : 2);
            bandCount[band]++;
            bandDiffSum[band] += diff;
            lastRecordMs = nowMs;
            unsavedSamples++;
            if (unsavedSamples >= 5) {
                savePrefsLocked();
            }
            return true;
        }
    }

    String applyCollectedScale() {
        synchronized (lock) {
            if (sampleCount < MIN_SAMPLES_APPLY || sumCluster <= 0.0) {
                return "등속 샘플 부족 (" + sampleCount + "/" + MIN_SAMPLES_APPLY + "건)";
            }
            float rec = clamp((float) (sumGps / sumCluster), MIN_SCALE, MAX_SCALE);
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
            return "속도 보정 해제됨 (원본 계기판 속도 사용)";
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
            savePrefsLocked();
            return "등속 운전 수집 샘플 초기화 완료";
        }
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
        synchronized (lock) {
            s.calEnabled = calEnabled;
            s.calScale = calScale;
            s.calOffset = calOffset;
            s.sampleCount = sampleCount;
            s.recScale = (sampleCount > 0 && sumCluster > 0.0)
                    ? clamp((float) (sumGps / sumCluster), MIN_SCALE, MAX_SCALE) : 1.0f;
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
