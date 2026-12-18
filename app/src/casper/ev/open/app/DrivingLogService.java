package casper.ev.open.app;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import android.os.SystemClock;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/**
 * Low-overhead background Driving & Charging Log Service.
 * - Polls at 200ms (5Hz) only while driving; backs off to 3000ms when parked/idle.
 * - Buffers CSV rows in memory and flushes to GZIP every 5s (25 samples) on a background thread.
 * - Records trip summaries (start/end time & location, distance, efficiency) and charging sessions.
 */
public class DrivingLogService extends Service {
    private static final String PREF = "driving_log";
    private static volatile DrivingLogService sInstance = null;
    private static volatile Map<String, String> sLatestFullMap = null;
    private static volatile long sLatestFullMapMs = 0L;

    private HandlerThread workerThread;
    private Handler workerHandler;
    private volatile boolean running = false;

    // Active trip state
    private DrivingLogStore.SessionRecord activeTrip = null;
    private GZIPOutputStream tripGzip = null;
    private StringBuilder sampleBuf = new StringBuilder(2048);
    private int bufferedRows = 0;
    private long idleSinceMs = 0L;
    private long lastFullPollMs = 0L;
    private final CloudSyncTransport cloudTransport = new GoogleAppsScriptTransport();
    private long lastSyncCheckMs = 0L;
    private double lastTripKm = 0.0;
    private double lastUsedKwh = 0.0;
    private double lastRegenKwh = 0.0;
    private long lastTripSec = 0L;
    private int lastSoc = -1;
    private double lastCapaKwh = 49.0;

    // Active charge state
    private DrivingLogStore.SessionRecord activeCharge = null;
    private long lastAlarmMs = 0L;
    private ToneGenerator toneGen = null;

    static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF, 0);
    }

    static boolean isEnabled(Context ctx) {
        return prefs(ctx).getBoolean("enabled", true);
    }

    static void setEnabled(Context ctx, boolean on) {
        prefs(ctx).edit().putBoolean("enabled", on).apply();
        if (on) {
            start(ctx);
        } else {
            ctx.stopService(new Intent(ctx, DrivingLogService.class));
        }
    }

    static boolean isGAlarmEnabled(Context ctx) {
        return prefs(ctx).getBoolean("g_alarm", false);
    }

    static void setGAlarmEnabled(Context ctx, boolean on) {
        prefs(ctx).edit().putBoolean("g_alarm", on).apply();
    }

    static float getGAlarmThreshold(Context ctx) {
        return prefs(ctx).getFloat("g_thresh", 0.40f);
    }

    static void setGAlarmThreshold(Context ctx, float thresh) {
        prefs(ctx).edit().putFloat("g_thresh", thresh).apply();
    }

    static void start(Context ctx) {
        try {
            ctx.startService(new Intent(ctx, DrivingLogService.class));
        } catch (Throwable ignored) {
        }
    }

    static boolean isActiveTrip() {
        DrivingLogService inst = sInstance;
        return inst != null && inst.activeTrip != null;
    }

    /** Allows VehicleActivity to share already-fetched x() data to avoid duplicate CAN/Binder calls. */
    static void onVehicleSnapshot(Map<String, String> map) {
        if (map != null && !map.isEmpty()) {
            sLatestFullMap = map;
            sLatestFullMapMs = SystemClock.elapsedRealtime();
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        workerThread = new HandlerThread("evl-drvlog", Process.THREAD_PRIORITY_BACKGROUND);
        workerThread.start();
        workerHandler = new Handler(workerThread.getLooper());
        running = true;
        workerHandler.post(new Runnable() {
            @Override
            public void run() {
                DrivingLogStore.pruneOldLogs(DrivingLogService.this, DrivingLogStore.DEFAULT_RETENTION_DAYS);
            }
        });
        workerHandler.post(tickRunnable);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!isEnabled(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        sInstance = null;
        if (workerHandler != null) {
            workerHandler.removeCallbacks(tickRunnable);
            workerHandler.post(new Runnable() {
                @Override
                public void run() {
                    finishTrip();
                    finishCharge();
                    if (toneGen != null) {
                        try { toneGen.release(); } catch (Throwable ignored) {}
                        toneGen = null;
                    }
                    if (workerThread != null) {
                        workerThread.quitSafely();
                    }
                }
            });
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            if (!running || !isEnabled(DrivingLogService.this)) {
                return;
            }
            long nextDelayMs = 3000L;
            try {
                nextDelayMs = step();
            } catch (Throwable ignored) {
            }
            if (running && workerHandler != null) {
                workerHandler.postDelayed(this, nextDelayMs);
            }
        }
    };

    private long step() {
        long nowWall = System.currentTimeMillis();
        long nowMono = SystemClock.elapsedRealtime();

        // 1. Reuse VehicleActivity's x() map if fresh (< 4s), otherwise poll x() every 4s
        Map<String, String> full = sLatestFullMap;
        if (full == null || (nowMono - sLatestFullMapMs) > 4000L) {
            if (nowMono - lastFullPollMs >= 4000L) {
                lastFullPollMs = nowMono;
                String raw = queryVehicle(1);
                if (raw != null && raw.length() > 0) {
                    full = parseKv(raw);
                    sLatestFullMap = full;
                    sLatestFullMapMs = nowMono;
                }
            }
        }

        boolean evRdy = getInt(full, "evRdy", 0) == 1;
        boolean fastChg = getInt(full, "fastCharging", 0) == 1;
        boolean stdChg = getInt(full, "mStdCha", 0) == 1;
        int chgSts = getInt(full, "mChgSts", 0);
        boolean charging = fastChg || stdChg || (chgSts != 0 && chgSts != 255);

        int rawSoc = getInt(full, "mDisplaySoc", -1);
        if (rawSoc >= 0 && rawSoc <= 200) {
            lastSoc = Math.round(rawSoc / 2.0f);
        }
        int capa = getInt(full, "BmsEvEnergyCapa", -1);
        if (capa > 1000 && capa < 200000) {
            lastCapaKwh = capa / 1000.0;
        }

        // Update charging session tracking
        if (charging) {
            if (activeCharge == null) {
                activeCharge = new DrivingLogStore.SessionRecord();
                activeCharge.id = "chg_" + nowWall;
                activeCharge.type = "charge";
                activeCharge.startMs = nowWall;
                activeCharge.startSoc = lastSoc;
                activeCharge.chargeMode = fastChg ? "급속 충전" : stdChg ? "완속 충전" : "충전";
                activeCharge.startLoc = DrivingLogStore.resolveLastKnownLocation(this);
            }
            double pwr = getDouble(full, "VCMS_PWRDIS", -1.0);
            if (pwr > 0 && pwr < 3000) {
                double kw = pwr / 10.0;
                if (kw > activeCharge.maxPowerKw) activeCharge.maxPowerKw = kw;
            }
            activeCharge.endMs = nowWall;
            activeCharge.endSoc = lastSoc;
        } else if (activeCharge != null) {
            finishCharge();
        }

        // 2. Fast telemetry when driving (or check speed/gear)
        int spd = AbstractC0024g.c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 33, null, true, 0);
        if (spd < 0) spd = 0;

        boolean drivingNow = evRdy || spd > 0 || (activeTrip != null);
        if (!drivingNow) {
            if (nowMono - lastSyncCheckMs >= 15000L) {
                lastSyncCheckMs = nowMono;
                DrivingLogStore.flushSyncQueue(this, cloudTransport, 5);
            }
            return 3000L; // Idle backoff: zero bus load when parked
        }

        String fastRaw = queryVehicle(9);
        Map<String, String> fast = parseKv(fastRaw);
        int gear = getInt(fast, "gear", getInt(full, "gear", -1));
        double pedal = getDouble(fast, "pedal", 0.0);
        double brake = getDouble(fast, "brake", 0.0);
        double longg = getDouble(fast, "longg", 0.0);
        double sas = getDouble(fast, "sas", 0.0);
        if (Math.abs(longg) > 10.0) longg = 0.0; // guard sentinel

        boolean movingOrActive = evRdy || spd > 0 || (gear > 0 && gear != 0);
        if (movingOrActive) {
            idleSinceMs = 0L;
            if (activeTrip == null) {
                startTrip(nowWall);
            }
            appendSample(nowWall, spd, pedal, brake, longg, sas);
            updateTripMetrics(full, spd, longg, nowWall);
            checkGAlarm(longg, nowMono);
            return 200L; // 5Hz smooth logging while driving
        } else {
            if (activeTrip != null) {
                if (idleSinceMs == 0L) {
                    idleSinceMs = nowMono;
                } else if (nowMono - idleSinceMs >= 15000L) {
                    finishTrip();
                    return 3000L;
                }
                return 1000L;
            }
            return 3000L;
        }
    }

    private void startTrip(long nowWall) {
        activeTrip = new DrivingLogStore.SessionRecord();
        activeTrip.id = "trip_" + nowWall;
        activeTrip.type = "trip";
        activeTrip.startMs = nowWall;
        activeTrip.endMs = nowWall;
        activeTrip.startSoc = lastSoc;
        activeTrip.telemetryFile = activeTrip.id + ".csv.gz";
        activeTrip.startLoc = DrivingLogStore.resolveLastKnownLocation(this);
        lastTripKm = 0.0;
        lastUsedKwh = 0.0;
        lastRegenKwh = 0.0;
        lastTripSec = 0L;
        sampleBuf.setLength(0);
        bufferedRows = 0;
        try {
            File f = new File(DrivingLogStore.logDir(this), activeTrip.telemetryFile);
            tripGzip = new GZIPOutputStream(new BufferedOutputStream(new FileOutputStream(f), 8192));
            sampleBuf.append("ts,spd,pedal,brake,longg,sas\n");
        } catch (Throwable ignored) {
            tripGzip = null;
        }
    }

    private void appendSample(long ts, int spd, double pedal, double brake, double longg, double sas) {
        if (activeTrip == null) return;
        activeTrip.sampleCount++;
        sampleBuf.append(ts).append(',')
                .append(spd).append(',')
                .append(String.format(Locale.US, "%.1f", pedal)).append(',')
                .append(String.format(Locale.US, "%.1f", brake)).append(',')
                .append(String.format(Locale.US, "%.3f", longg)).append(',')
                .append(String.format(Locale.US, "%.1f", sas)).append('\n');
        bufferedRows++;
        if (bufferedRows >= 25) {
            flushSamples();
        }
    }

    private void flushSamples() {
        if (tripGzip != null && sampleBuf.length() > 0) {
            try {
                tripGzip.write(sampleBuf.toString().getBytes("UTF-8"));
                sampleBuf.setLength(0);
                bufferedRows = 0;
            } catch (Throwable ignored) {
            }
        }
    }

    private void updateTripMetrics(Map<String, String> full, int spd, double longg, long nowWall) {
        if (activeTrip == null) return;
        activeTrip.endMs = nowWall;
        if (spd > activeTrip.maxSpeedKmh) activeTrip.maxSpeedKmh = spd;
        if (longg > activeTrip.maxAccelG) activeTrip.maxAccelG = longg;
        if (longg < 0 && (-longg) > activeTrip.maxDecelG) activeTrip.maxDecelG = -longg;
        if (lastSoc >= 0) activeTrip.endSoc = lastSoc;

        if (full != null) {
            double km = getDouble(full, "tripKm", -1.0);
            if (km >= 0) lastTripKm = km;
            long sec = (long) getDouble(full, "tripSec", -1.0);
            if (sec >= 0) lastTripSec = sec;
            double mot = getDouble(full, "tripMotWh", -1.0);
            double clim = getDouble(full, "tripClimWh", -1.0);
            double ldc = getDouble(full, "tripLdcWh", -1.0);
            double gen = getDouble(full, "tripGenWh", -1.0);
            if (mot >= 0 && clim >= 0 && ldc >= 0) {
                lastUsedKwh = (mot + clim + ldc) / 1000.0;
            }
            if (gen >= 0) {
                lastRegenKwh = gen / 1000.0;
            }
        }
    }

    private void finishTrip() {
        if (activeTrip == null) return;
        flushSamples();
        if (tripGzip != null) {
            try {
                tripGzip.finish();
                tripGzip.close();
            } catch (Throwable ignored) {
            }
            tripGzip = null;
        }
        long durSec = Math.max(lastTripSec, (activeTrip.endMs - activeTrip.startMs) / 1000L);
        activeTrip.durationSec = durSec;
        activeTrip.distanceKm = lastTripKm;
        activeTrip.usedKwh = lastUsedKwh;
        activeTrip.regenKwh = lastRegenKwh;
        if (activeTrip.distanceKm >= 0.1 || activeTrip.sampleCount >= 25) {
            activeTrip.endLoc = DrivingLogStore.resolveLastKnownLocation(this);
            DrivingLogStore.saveSession(this, activeTrip);
            DrivingLogStore.pruneOldLogs(this, DrivingLogStore.DEFAULT_RETENTION_DAYS);
        } else if (activeTrip.telemetryFile != null && activeTrip.telemetryFile.length() > 0) {
            new File(DrivingLogStore.logDir(this), activeTrip.telemetryFile).delete();
        }
        activeTrip = null;
    }

    private void finishCharge() {
        if (activeCharge == null) return;
        activeCharge.durationSec = Math.max(0L, (activeCharge.endMs - activeCharge.startMs) / 1000L);
        if (activeCharge.startSoc >= 0 && activeCharge.endSoc > activeCharge.startSoc) {
            double deltaPct = (activeCharge.endSoc - activeCharge.startSoc) / 2.0;
            activeCharge.addedKwh = (deltaPct / 100.0) * lastCapaKwh;
        }
        if (activeCharge.durationSec >= 30 || activeCharge.addedKwh >= 0.1) {
            activeCharge.endLoc = DrivingLogStore.resolveLastKnownLocation(this);
            DrivingLogStore.saveSession(this, activeCharge);
        }
        activeCharge = null;
    }

    private void checkGAlarm(double longg, long nowMono) {
        if (!isGAlarmEnabled(this)) return;
        float thresh = getGAlarmThreshold(this);
        if (Math.abs(longg) >= thresh && (nowMono - lastAlarmMs) >= 3000L) {
            lastAlarmMs = nowMono;
            try {
                if (toneGen == null) {
                    toneGen = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85);
                }
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 220);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String queryVehicle(int code) {
        IBinder v = AbstractC0024g.n("casper.ev.open.vehicle");
        if (v == null) return null;
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            if (v.transact(code, data, reply, 0)) {
                return reply.readString();
            }
        } catch (Throwable ignored) {
        } finally {
            data.recycle();
            reply.recycle();
        }
        return null;
    }

    private static Map<String, String> parseKv(String raw) {
        Map<String, String> m = new HashMap<String, String>();
        if (raw == null) return m;
        for (String line : raw.split("\n")) {
            int eq = line.indexOf('=');
            if (eq > 0) {
                m.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            }
        }
        return m;
    }

    private static int getInt(Map<String, String> m, String k, int def) {
        if (m == null) return def;
        String v = m.get(k);
        if (v == null) return def;
        try {
            return Integer.parseInt(v);
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static double getDouble(Map<String, String> m, String k, double def) {
        if (m == null) return def;
        String v = m.get(k);
        if (v == null) return def;
        try {
            return Double.parseDouble(v);
        } catch (Throwable ignored) {
            return def;
        }
    }
}
