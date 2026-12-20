package casper.ev.open.app;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Persistent store for Driving Log sessions (trips & charging) and 7-day GZIP telemetry files.
 */
final class DrivingLogStore {
    static final int DEFAULT_RETENTION_DAYS = 7;
    private static final String DIR_NAME = "driving_logs";
    private static final String INDEX_NAME = "sessions.json";
    private static final Object LOCK = new Object();

    static final class SessionRecord {
        String id;
        String type; // "trip" or "charge"
        long startMs;
        long endMs;
        String startLoc = "";
        String endLoc = "";
        double distanceKm;
        long durationSec;
        double usedKwh;
        double regenKwh;
        int maxSpeedKmh;
        double maxAccelG;
        double maxDecelG;
        int startSoc = -1;
        int endSoc = -1;
        int sampleCount;
        String telemetryFile = "";
        String chargeMode = "";
        double addedKwh;
        double maxPowerKw;

        double efficiencyKmKwh() {
            return (usedKwh > 0.01 && distanceKm > 0.01) ? (distanceKm / usedKwh) : 0.0;
        }

        String titleText() {
            SimpleDateFormat fmt = new SimpleDateFormat("MM-dd HH:mm", Locale.KOREA);
            String startStr = fmt.format(new Date(startMs));
            if ("charge".equals(type)) {
                String mode = (chargeMode != null && chargeMode.length() > 0) ? chargeMode : "충전";
                return startStr + " · " + mode + (startLoc != null && startLoc.length() > 0 ? " (" + startLoc + ")" : "");
            }
            String locPart = "";
            boolean hasS = startLoc != null && startLoc.length() > 0;
            boolean hasE = endLoc != null && endLoc.length() > 0;
            if (hasS && hasE) {
                locPart = startLoc + " → " + endLoc;
            } else if (hasS) {
                locPart = startLoc;
            } else if (hasE) {
                locPart = endLoc;
            }
            return locPart.length() > 0 ? (startStr + " · " + locPart) : (startStr + " · 주행 기록");
        }

        JSONObject toJson() {
            JSONObject o = new JSONObject();
            try {
                o.put("id", id);
                o.put("type", type);
                o.put("startMs", startMs);
                o.put("endMs", endMs);
                o.put("startLoc", startLoc != null ? startLoc : "");
                o.put("endLoc", endLoc != null ? endLoc : "");
                o.put("distanceKm", distanceKm);
                o.put("durationSec", durationSec);
                o.put("usedKwh", usedKwh);
                o.put("regenKwh", regenKwh);
                o.put("maxSpeedKmh", maxSpeedKmh);
                o.put("maxAccelG", maxAccelG);
                o.put("maxDecelG", maxDecelG);
                o.put("startSoc", startSoc);
                o.put("endSoc", endSoc);
                o.put("sampleCount", sampleCount);
                o.put("telemetryFile", telemetryFile != null ? telemetryFile : "");
                o.put("chargeMode", chargeMode != null ? chargeMode : "");
                o.put("addedKwh", addedKwh);
                o.put("maxPowerKw", maxPowerKw);
            } catch (Throwable ignored) {
            }
            return o;
        }

        static SessionRecord fromJson(JSONObject o) {
            SessionRecord r = new SessionRecord();
            r.id = o.optString("id", "");
            r.type = o.optString("type", "trip");
            r.startMs = o.optLong("startMs", 0L);
            r.endMs = o.optLong("endMs", 0L);
            r.startLoc = o.optString("startLoc", "");
            r.endLoc = o.optString("endLoc", "");
            r.distanceKm = o.optDouble("distanceKm", 0.0);
            r.durationSec = o.optLong("durationSec", 0L);
            r.usedKwh = o.optDouble("usedKwh", 0.0);
            r.regenKwh = o.optDouble("regenKwh", 0.0);
            r.maxSpeedKmh = o.optInt("maxSpeedKmh", 0);
            r.maxAccelG = o.optDouble("maxAccelG", 0.0);
            r.maxDecelG = o.optDouble("maxDecelG", 0.0);
            r.startSoc = o.optInt("startSoc", -1);
            r.endSoc = o.optInt("endSoc", -1);
            r.sampleCount = o.optInt("sampleCount", 0);
            r.telemetryFile = o.optString("telemetryFile", "");
            r.chargeMode = o.optString("chargeMode", "");
            r.addedKwh = o.optDouble("addedKwh", 0.0);
            r.maxPowerKw = o.optDouble("maxPowerKw", 0.0);
            return r;
        }
    }

    static final class PeriodStats {
        int tripCount;
        int chargeCount;
        double totalKm;
        double totalUsedKwh;
        double totalRegenKwh;
        double totalChargedKwh;

        double cumulativeEfficiency() {
            return (totalUsedKwh > 0.01 && totalKm > 0.01) ? (totalKm / totalUsedKwh) : 0.0;
        }
    }

    static final class TelemetryStats {
        int rows;
        int maxSpeed;
        double maxPedal;
        double maxBrake;
        double maxAccelG;
        double maxDecelG;
        long fileBytes;
    }

    static final class PeakEvent {
        float timeSec;
        float longg;
        int speedKmh;
        boolean isAccel;
        boolean overThreshold;
    }

    static final class TelemetrySeries {
        int totalRows;
        int count;
        long startEpochMs;
        float totalSec;
        float[] relSec = new float[0];
        float[] spd = new float[0];
        float[] pedal = new float[0];
        float[] brake = new float[0];
        float[] longg = new float[0];
        float maxBrake = 10.0f;
        float maxAbsG = 0.5f;
        final List<PeakEvent> peaks = new ArrayList<PeakEvent>();
    }

    static File logDir(Context ctx) {
        File internal = new File(ctx.getFilesDir(), DIR_NAME);
        try {
            if (android.os.Environment.MEDIA_MOUNTED.equals(android.os.Environment.getExternalStorageState())) {
                File ext = new File(new File(android.os.Environment.getExternalStorageDirectory(), "CasperEVOpen"), DIR_NAME);
                if (!ext.exists()) {
                    ext.mkdirs();
                }
                if (ext.isDirectory() && ext.canWrite()) {
                    if (internal.isDirectory()) {
                        File[] oldFiles = internal.listFiles();
                        if (oldFiles != null) {
                            for (File src : oldFiles) {
                                File dst = new File(ext, src.getName());
                                if (src.isFile() && !dst.exists()) {
                                    src.renameTo(dst);
                                }
                            }
                        }
                    }
                    return ext;
                }
            }
        } catch (Throwable ignored) {
        }
        if (!internal.exists()) {
            internal.mkdirs();
        }
        return internal;
    }

    static List<SessionRecord> loadSessions(Context ctx) {
        synchronized (LOCK) {
            List<SessionRecord> list = new ArrayList<SessionRecord>();
            File f = new File(logDir(ctx), INDEX_NAME);
            if (!f.isFile()) {
                return list;
            }
            try {
                byte[] buf = new byte[(int) Math.min(f.length(), 2 * 1024 * 1024)];
                FileInputStream fis = new FileInputStream(f);
                int off = 0;
                while (off < buf.length) {
                    int n = fis.read(buf, off, buf.length - off);
                    if (n <= 0) break;
                    off += n;
                }
                fis.close();
                JSONArray arr = new JSONArray(new String(buf, 0, off, "UTF-8"));
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj != null) {
                        list.add(SessionRecord.fromJson(obj));
                    }
                }
                Collections.sort(list, new Comparator<SessionRecord>() {
                    @Override
                    public int compare(SessionRecord a, SessionRecord b) {
                        return Long.compare(b.startMs, a.startMs);
                    }
                });
            } catch (Throwable ignored) {
            }
            return list;
        }
    }

    private static void writeSessionsLocked(Context ctx, List<SessionRecord> list) {
        File dir = logDir(ctx);
        File tmp = new File(dir, INDEX_NAME + ".tmp");
        File dst = new File(dir, INDEX_NAME);
        try {
            JSONArray arr = new JSONArray();
            for (SessionRecord r : list) {
                arr.put(r.toJson());
            }
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(arr.toString().getBytes("UTF-8"));
            fos.close();
            tmp.renameTo(dst);
        } catch (Throwable ignored) {
            tmp.delete();
        }
    }

    static void saveSession(Context ctx, SessionRecord rec) {
        if (rec == null || rec.id == null || rec.id.length() == 0) {
            return;
        }
        synchronized (LOCK) {
            List<SessionRecord> list = loadSessions(ctx);
            boolean replaced = false;
            for (int i = 0; i < list.size(); i++) {
                if (rec.id.equals(list.get(i).id)) {
                    list.set(i, rec);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                list.add(0, rec);
            }
            writeSessionsLocked(ctx, list);
            enqueueSyncLocked(ctx, rec.id);
        }
    }

    private static final String SYNC_QUEUE_NAME = "sync_queue.json";

    private static List<String> loadSyncQueueLocked(Context ctx) {
        List<String> ids = new ArrayList<String>();
        File f = new File(logDir(ctx), SYNC_QUEUE_NAME);
        if (!f.isFile()) return ids;
        try {
            byte[] buf = new byte[(int) Math.min(f.length(), 256 * 1024)];
            FileInputStream fis = new FileInputStream(f);
            int n = fis.read(buf);
            fis.close();
            if (n > 0) {
                JSONArray arr = new JSONArray(new String(buf, 0, n, "UTF-8"));
                for (int i = 0; i < arr.length(); i++) {
                    String id = arr.optString(i, "");
                    if (id.length() > 0 && !ids.contains(id)) ids.add(id);
                }
            }
        } catch (Throwable ignored) {
        }
        return ids;
    }

    private static void writeSyncQueueLocked(Context ctx, List<String> ids) {
        File dir = logDir(ctx);
        File tmp = new File(dir, SYNC_QUEUE_NAME + ".tmp");
        File dst = new File(dir, SYNC_QUEUE_NAME);
        try {
            JSONArray arr = new JSONArray();
            for (String id : ids) arr.put(id);
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(arr.toString().getBytes("UTF-8"));
            fos.close();
            tmp.renameTo(dst);
        } catch (Throwable ignored) {
            tmp.delete();
        }
    }

    private static void enqueueSyncLocked(Context ctx, String id) {
        if (ctx == null || id == null || id.length() == 0) return;
        List<String> ids = loadSyncQueueLocked(ctx);
        if (!ids.contains(id)) {
            ids.add(id);
            writeSyncQueueLocked(ctx, ids);
        }
    }

    static void flushSyncQueue(Context ctx, CloudSyncTransport transport, int maxBatch) {
        if (ctx == null || transport == null || !transport.isConfigured(ctx)) {
            return;
        }
        android.content.SharedPreferences sp = ctx.getSharedPreferences(GoogleAppsScriptTransport.PREF, 0);
        long now = System.currentTimeMillis();
        if (now < sp.getLong("next_retry_ms", 0L)) {
            return;
        }
        List<SessionRecord> batch = new ArrayList<SessionRecord>();
        List<String> queuedIds;
        synchronized (LOCK) {
            queuedIds = loadSyncQueueLocked(ctx);
            if (queuedIds.isEmpty()) return;
            List<SessionRecord> all = loadSessions(ctx);
            for (String qid : queuedIds) {
                for (SessionRecord r : all) {
                    if (qid.equals(r.id)) {
                        batch.add(r);
                        break;
                    }
                }
                if (batch.size() >= Math.max(1, maxBatch)) break;
            }
            if (batch.isEmpty()) {
                writeSyncQueueLocked(ctx, new ArrayList<String>());
                return;
            }
        }

        CloudSyncTransport.SyncResult res = transport.uploadBatch(ctx, batch);
        if (res.ok) {
            synchronized (LOCK) {
                List<String> latest = loadSyncQueueLocked(ctx);
                for (SessionRecord sent : batch) {
                    latest.remove(sent.id);
                }
                writeSyncQueueLocked(ctx, latest);
            }
            sp.edit().putInt("fail_count", 0).putLong("next_retry_ms", 0L).apply();
        } else {
            int fails = Math.min(8, sp.getInt("fail_count", 0) + 1);
            long backoffMs = Math.min(3600000L, 15000L * (1L << Math.min(fails, 6)));
            sp.edit().putInt("fail_count", fails).putLong("next_retry_ms", now + backoffMs).apply();
        }
    }

    static void deleteSession(Context ctx, String id) {
        if (id == null) return;
        synchronized (LOCK) {
            List<SessionRecord> list = loadSessions(ctx);
            List<SessionRecord> next = new ArrayList<SessionRecord>();
            for (SessionRecord r : list) {
                if (id.equals(r.id)) {
                    if (r.telemetryFile != null && r.telemetryFile.length() > 0) {
                        new File(logDir(ctx), r.telemetryFile).delete();
                    }
                } else {
                    next.add(r);
                }
            }
            writeSessionsLocked(ctx, next);
        }
    }

    static void clearAll(Context ctx) {
        synchronized (LOCK) {
            File dir = logDir(ctx);
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    f.delete();
                }
            }
            writeSessionsLocked(ctx, new ArrayList<SessionRecord>());
        }
    }

    static void pruneOldLogs(Context ctx, int keepDays) {
        long cutoff = System.currentTimeMillis() - (keepDays * 86400000L);
        synchronized (LOCK) {
            List<SessionRecord> list = loadSessions(ctx);
            List<SessionRecord> kept = new ArrayList<SessionRecord>();
            boolean changed = false;
            for (SessionRecord r : list) {
                if (r.startMs > 0 && r.startMs < cutoff) {
                    changed = true;
                    if (r.telemetryFile != null && r.telemetryFile.length() > 0) {
                        new File(logDir(ctx), r.telemetryFile).delete();
                    }
                } else {
                    kept.add(r);
                }
            }
            if (changed) {
                writeSessionsLocked(ctx, kept);
            }
            // Remove orphan telemetry files older than cutoff
            File[] files = logDir(ctx).listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".csv.gz") && f.lastModified() > 0 && f.lastModified() < cutoff) {
                        f.delete();
                    }
                }
            }
        }
    }

    static PeriodStats computePeriodStats(List<SessionRecord> all, int daysFilter) {
        PeriodStats st = new PeriodStats();
        long minMs = 0L;
        if (daysFilter == 0) {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            minMs = cal.getTimeInMillis();
        } else if (daysFilter > 0) {
            minMs = System.currentTimeMillis() - (daysFilter * 86400000L);
        }
        for (SessionRecord r : all) {
            if (minMs > 0 && r.startMs < minMs) {
                continue;
            }
            if ("charge".equals(r.type)) {
                st.chargeCount++;
                st.totalChargedKwh += Math.max(0.0, r.addedKwh);
            } else {
                st.tripCount++;
                st.totalKm += Math.max(0.0, r.distanceKm);
                st.totalUsedKwh += Math.max(0.0, r.usedKwh);
                st.totalRegenKwh += Math.max(0.0, r.regenKwh);
            }
        }
        return st;
    }

    static TelemetryStats readTelemetryStats(Context ctx, String filename) {
        TelemetryStats ts = new TelemetryStats();
        if (filename == null || filename.length() == 0) {
            return ts;
        }
        File f = new File(logDir(ctx), filename);
        if (!f.isFile()) {
            return ts;
        }
        ts.fileBytes = f.length();
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new GZIPInputStream(new FileInputStream(f)), "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.length() == 0 || line.startsWith("ts,")) continue;
                String[] parts = line.split(",");
                if (parts.length < 5) continue;
                ts.rows++;
                try {
                    int spd = Integer.parseInt(parts[1]);
                    double ped = Double.parseDouble(parts[2]);
                    double brk = Double.parseDouble(parts[3]);
                    double lg = Double.parseDouble(parts[4]);
                    if (spd > ts.maxSpeed) ts.maxSpeed = spd;
                    if (ped > ts.maxPedal) ts.maxPedal = ped;
                    if (brk > ts.maxBrake) ts.maxBrake = brk;
                    if (lg > ts.maxAccelG) ts.maxAccelG = lg;
                    if (lg < 0 && (-lg) > ts.maxDecelG) ts.maxDecelG = -lg;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (br != null) {
                try { br.close(); } catch (Throwable ignored) {}
            }
        }
        return ts;
    }

    static TelemetrySeries readTelemetrySeries(Context ctx, String filename, double gThreshold) {
        TelemetrySeries out = new TelemetrySeries();
        if (filename == null || filename.length() == 0) {
            return out;
        }
        File f = new File(logDir(ctx), filename);
        if (!f.isFile()) {
            return out;
        }
        List<Long> tsList = new ArrayList<Long>();
        List<Integer> spdList = new ArrayList<Integer>();
        List<Float> pedList = new ArrayList<Float>();
        List<Float> brkList = new ArrayList<Float>();
        List<Float> lgList = new ArrayList<Float>();
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new GZIPInputStream(new FileInputStream(f)), "UTF-8"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.length() == 0 || line.startsWith("ts,")) continue;
                int c1 = line.indexOf(',');
                if (c1 <= 0) continue;
                int c2 = line.indexOf(',', c1 + 1);
                if (c2 <= c1) continue;
                int c3 = line.indexOf(',', c2 + 1);
                if (c3 <= c2) continue;
                int c4 = line.indexOf(',', c3 + 1);
                if (c4 <= c3) continue;
                int c5 = line.indexOf(',', c4 + 1);
                int end4 = (c5 > c4) ? c5 : line.length();
                try {
                    long ts = Long.parseLong(line.substring(0, c1));
                    int spd = Integer.parseInt(line.substring(c1 + 1, c2));
                    float ped = Float.parseFloat(line.substring(c2 + 1, c3));
                    float brk = Float.parseFloat(line.substring(c3 + 1, c4));
                    float lg = Float.parseFloat(line.substring(c4 + 1, end4));
                    tsList.add(ts);
                    spdList.add(spd);
                    pedList.add(ped);
                    brkList.add(brk);
                    lgList.add(lg);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (br != null) {
                try { br.close(); } catch (Throwable ignored) {}
            }
        }
        int n = tsList.size();
        out.totalRows = n;
        if (n < 2) {
            return out;
        }

        long baseTs = tsList.get(0);
        out.startEpochMs = baseTs;
        // Peak-preserving downsampling to max 2400 points
        int maxPts = 2400;
        int stride = (n <= maxPts) ? 1 : ((n + maxPts - 1) / maxPts);
        List<Integer> picked = new ArrayList<Integer>(Math.min(n, maxPts));
        if (stride == 1) {
            for (int i = 0; i < n; i++) picked.add(i);
        } else {
            for (int i = 0; i < n; i += stride) {
                int end = Math.min(n, i + stride);
                int bestIdx = i;
                float bestAbs = Math.abs(lgList.get(i));
                for (int j = i + 1; j < end; j++) {
                    float a = Math.abs(lgList.get(j));
                    if (a > bestAbs) {
                        bestAbs = a;
                        bestIdx = j;
                    }
                }
                picked.add(bestIdx);
            }
            if (picked.get(picked.size() - 1) != n - 1) {
                picked.add(n - 1);
            }
        }

        int m = picked.size();
        out.count = m;
        out.relSec = new float[m];
        out.spd = new float[m];
        out.pedal = new float[m];
        out.brake = new float[m];
        out.longg = new float[m];
        float maxBrk = 10.0f;
        float maxG = Math.max(0.45f, (float) gThreshold + 0.10f);
        for (int i = 0; i < m; i++) {
            int idx = picked.get(i);
            float sec = Math.max(0.0f, (tsList.get(idx) - baseTs) / 1000.0f);
            out.relSec[i] = sec;
            out.spd[i] = spdList.get(idx);
            out.pedal[i] = Math.max(0.0f, Math.min(100.0f, pedList.get(idx)));
            float b = Math.max(0.0f, brkList.get(idx));
            out.brake[i] = b;
            if (b > maxBrk) maxBrk = b;
            float g = lgList.get(idx);
            out.longg[i] = g;
            if (Math.abs(g) > maxG) maxG = Math.abs(g);
        }
        out.totalSec = Math.max(1.0f, out.relSec[m - 1]);
        out.maxBrake = maxBrk;
        out.maxAbsG = maxG;

        // Detect meaningful accel/decel peaks on full resolution with 3.0s cooldown
        double thr = Math.max(0.15, gThreshold);
        long lastAccelPeakTs = -10000L;
        long lastDecelPeakTs = -10000L;
        int bestAccelIdx = -1;
        float bestAccelG = 0.20f;
        int bestDecelIdx = -1;
        float bestDecelG = -0.20f;
        for (int i = 1; i < n - 1; i++) {
            float g = lgList.get(i);
            float prev = lgList.get(i - 1);
            float next = lgList.get(i + 1);
            long t = tsList.get(i);
            if (g > bestAccelG) {
                bestAccelG = g;
                bestAccelIdx = i;
            }
            if (g < bestDecelG) {
                bestDecelG = g;
                bestDecelIdx = i;
            }
            if (g >= thr && g >= prev && g >= next && (t - lastAccelPeakTs) >= 3000L) {
                PeakEvent pe = new PeakEvent();
                pe.timeSec = (t - baseTs) / 1000.0f;
                pe.longg = g;
                pe.speedKmh = spdList.get(i);
                pe.isAccel = true;
                pe.overThreshold = true;
                out.peaks.add(pe);
                lastAccelPeakTs = t;
            } else if (g <= -thr && g <= prev && g <= next && (t - lastDecelPeakTs) >= 3000L) {
                PeakEvent pe = new PeakEvent();
                pe.timeSec = (t - baseTs) / 1000.0f;
                pe.longg = g;
                pe.speedKmh = spdList.get(i);
                pe.isAccel = false;
                pe.overThreshold = true;
                out.peaks.add(pe);
                lastDecelPeakTs = t;
            }
        }
        // If no sample exceeded threshold, still highlight top notable accel/decel peaks (>= 0.20G)
        if (out.peaks.isEmpty()) {
            if (bestAccelIdx >= 0) {
                PeakEvent pe = new PeakEvent();
                pe.timeSec = (tsList.get(bestAccelIdx) - baseTs) / 1000.0f;
                pe.longg = bestAccelG;
                pe.speedKmh = spdList.get(bestAccelIdx);
                pe.isAccel = true;
                pe.overThreshold = false;
                out.peaks.add(pe);
            }
            if (bestDecelIdx >= 0) {
                PeakEvent pe = new PeakEvent();
                pe.timeSec = (tsList.get(bestDecelIdx) - baseTs) / 1000.0f;
                pe.longg = bestDecelG;
                pe.speedKmh = spdList.get(bestDecelIdx);
                pe.isAccel = false;
                pe.overThreshold = false;
                out.peaks.add(pe);
            }
        }
        Collections.sort(out.peaks, new Comparator<PeakEvent>() {
            @Override
            public int compare(PeakEvent a, PeakEvent b) {
                return Float.compare(a.timeSec, b.timeSec);
            }
        });
        return out;
    }

    private static final Pattern COORD_PATTERN = Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*$");
    private static final String GEO_CACHE_NAME = "geo_cache.json";
    private static volatile boolean sEmdLoaded = false;
    private static float[] sEmdLat = new float[0];
    private static float[] sEmdLon = new float[0];
    private static String[] sEmdName = new String[0];

    private static synchronized void ensureOfflineEmdLoaded(Context ctx) {
        if (sEmdLoaded || ctx == null) return;
        sEmdLoaded = true;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(ctx.getAssets().open("kr_emd.tsv"), "UTF-8"));
            List<Float> lats = new ArrayList<Float>(3600);
            List<Float> lons = new ArrayList<Float>(3600);
            List<String> names = new ArrayList<String>(3600);
            String line;
            while ((line = br.readLine()) != null) {
                int t1 = line.indexOf('\t');
                if (t1 <= 0) continue;
                int t2 = line.indexOf('\t', t1 + 1);
                if (t2 <= t1) continue;
                try {
                    lats.add(Float.parseFloat(line.substring(0, t1)));
                    lons.add(Float.parseFloat(line.substring(t1 + 1, t2)));
                    names.add(line.substring(t2 + 1).trim());
                } catch (Throwable ignored) {
                }
            }
            int n = lats.size();
            sEmdLat = new float[n];
            sEmdLon = new float[n];
            sEmdName = new String[n];
            for (int i = 0; i < n; i++) {
                sEmdLat[i] = lats.get(i);
                sEmdLon[i] = lons.get(i);
                sEmdName[i] = names.get(i);
            }
        } catch (Throwable ignored) {
        } finally {
            if (br != null) {
                try { br.close(); } catch (Throwable ignored) {}
            }
        }
    }

    static String lookupOfflineEmd(Context ctx, double lat, double lon) {
        // Rough bounding box for South Korea (including Jeju/Ulleung/Dokdo)
        if (lat < 33.0 || lat > 38.7 || lon < 124.5 || lon > 132.0) {
            return "";
        }
        ensureOfflineEmdLoaded(ctx);
        int n = sEmdLat.length;
        if (n == 0) return "";
        double cosLat = Math.cos(Math.toRadians(lat));
        double bestD2 = Double.MAX_VALUE;
        int bestIdx = -1;
        for (int i = 0; i < n; i++) {
            double dLat = sEmdLat[i] - lat;
            double dLon = (sEmdLon[i] - lon) * cosLat;
            double d2 = (dLat * dLat) + (dLon * dLon);
            if (d2 < bestD2) {
                bestD2 = d2;
                bestIdx = i;
            }
        }
        // Only match if within ~0.25 deg (~27 km)
        if (bestIdx >= 0 && bestD2 < 0.0625) {
            return sEmdName[bestIdx];
        }
        return "";
    }

    static boolean isCoordString(String s) {
        return s != null && COORD_PATTERN.matcher(s).matches();
    }

    private static String formatKoreanAddress(String city, String borough, String county, String town, String village, String suburb, String quarter, String neighbourhood) {
        String region = "";
        if (borough != null && borough.length() > 0) {
            region = borough;
        } else if (city != null && city.length() > 0) {
            region = city;
        } else if (county != null && county.length() > 0) {
            region = county;
        }
        String[] candidates = {quarter, suburb, village, town, neighbourhood};
        String emd = "";
        for (String c : candidates) {
            if (c != null && c.length() > 0 && (c.endsWith("동") || c.endsWith("읍") || c.endsWith("면") || c.endsWith("리"))) {
                emd = c;
                break;
            }
        }
        if (emd.length() == 0) {
            for (String c : candidates) {
                if (c != null && c.length() > 0 && !c.equals(region)) {
                    emd = c;
                    break;
                }
            }
        }
        if (region.length() > 0 && emd.length() > 0 && !region.equals(emd)) {
            return region + " " + emd;
        }
        return emd.length() > 0 ? emd : region;
    }

    private static String lookupGeoCache(Context ctx, String key) {
        File f = new File(logDir(ctx), GEO_CACHE_NAME);
        if (!f.isFile()) return null;
        try {
            byte[] buf = new byte[(int) Math.min(f.length(), 256 * 1024)];
            FileInputStream fis = new FileInputStream(f);
            int n = fis.read(buf);
            fis.close();
            if (n <= 0) return null;
            JSONObject obj = new JSONObject(new String(buf, 0, n, "UTF-8"));
            String val = obj.optString(key, "");
            return val.length() > 0 ? val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void saveGeoCache(Context ctx, String key, String addr) {
        if (addr == null || addr.length() == 0) return;
        synchronized (LOCK) {
            File f = new File(logDir(ctx), GEO_CACHE_NAME);
            JSONObject obj = new JSONObject();
            if (f.isFile()) {
                try {
                    byte[] buf = new byte[(int) Math.min(f.length(), 256 * 1024)];
                    FileInputStream fis = new FileInputStream(f);
                    int n = fis.read(buf);
                    fis.close();
                    if (n > 0) obj = new JSONObject(new String(buf, 0, n, "UTF-8"));
                } catch (Throwable ignored) {
                }
            }
            try {
                obj.put(key, addr);
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(obj.toString().getBytes("UTF-8"));
                fos.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean hasActiveNetwork(Context ctx) {
        if (ctx == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        } catch (Throwable ignored) {
            return false;
        }
    }

    static String reverseGeocode(Context ctx, double lat, double lon) {
        String gridKey = String.format(Locale.US, "%.3f,%.3f", Double.valueOf(lat), Double.valueOf(lon));
        String cached = lookupGeoCache(ctx, gridKey);
        if (cached != null) return cached;

        // 1) Offline built-in Korean 읍/면/동/리 lookup first (<1ms, zero network timeout stall)
        String offline = lookupOfflineEmd(ctx, lat, lon);
        if (offline.length() > 0) {
            saveGeoCache(ctx, gridKey, offline);
            return offline;
        }

        if (!hasActiveNetwork(ctx)) {
            return "";
        }

        // 2) Try platform Geocoder if present and online
        try {
            if (Geocoder.isPresent()) {
                Geocoder geo = new Geocoder(ctx, Locale.KOREA);
                List<Address> list = geo.getFromLocation(lat, lon, 1);
                if (list != null && !list.isEmpty()) {
                    Address a = list.get(0);
                    String res = formatKoreanAddress(a.getLocality(), a.getSubLocality(), a.getSubAdminArea(), null, null, a.getThoroughfare(), null, null);
                    if (res.length() > 0) {
                        saveGeoCache(ctx, gridKey, res);
                        return res;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 3) Try Nominatim via vehicle network (TLS 1.2) with tight timeout
        HttpURLConnection conn = null;
        try {
            String url = String.format(Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%.5f&lon=%.5f&accept-language=ko&addressdetails=1",
                    Double.valueOf(lat), Double.valueOf(lon));
            conn = (HttpURLConnection) new URL(url).openConnection();
            if (conn instanceof HttpsURLConnection) {
                ((HttpsURLConnection) conn).setSSLSocketFactory(C0064q.a());
            }
            conn.setConnectTimeout(2500);
            conn.setReadTimeout(2500);
            conn.setRequestProperty("User-Agent", "CasperEVOpen/1.21");
            if (conn.getResponseCode() == 200) {
                InputStream is = conn.getInputStream();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buf = new byte[2048];
                int r;
                while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
                is.close();
                JSONObject root = new JSONObject(baos.toString("UTF-8"));
                JSONObject addr = root.optJSONObject("address");
                if (addr != null) {
                    String formatted = formatKoreanAddress(
                            addr.optString("city", ""),
                            addr.optString("borough", ""),
                            addr.optString("county", ""),
                            addr.optString("town", ""),
                            addr.optString("village", ""),
                            addr.optString("suburb", ""),
                            addr.optString("quarter", ""),
                            addr.optString("neighbourhood", ""));
                    if (formatted.length() > 0) {
                        saveGeoCache(ctx, gridKey, formatted);
                        return formatted;
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
        return "";
    }

    private static String getTmuLocTitle() {
        try {
            String v3 = VehicleActivity.v2(3);
            if (v3 != null && v3.length() > 0) {
                String t = VehicleActivity.t1(v3, "res_weather_info_from_cds_to_tmu", "currentLocTitle");
                if (t != null && t.trim().length() > 0) {
                    return t.trim();
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    static void resolveSessionCoordsAsync(final Context ctx, final SessionRecord rec, final Runnable onUpdated) {
        if (ctx == null || rec == null) return;
        final boolean needStart = isCoordString(rec.startLoc);
        final boolean needEnd = isCoordString(rec.endLoc);
        if (!needStart && !needEnd) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean changed = false;
                if (needStart) {
                    Matcher m = COORD_PATTERN.matcher(rec.startLoc);
                    if (m.matches()) {
                        String addr = reverseGeocode(ctx, Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)));
                        if (addr.length() > 0) {
                            rec.startLoc = addr;
                            changed = true;
                        }
                    }
                }
                if (needEnd) {
                    Matcher m = COORD_PATTERN.matcher(rec.endLoc);
                    if (m.matches()) {
                        String addr = reverseGeocode(ctx, Double.parseDouble(m.group(1)), Double.parseDouble(m.group(2)));
                        if (addr.length() > 0) {
                            rec.endLoc = addr;
                            changed = true;
                        }
                    }
                }
                if (changed) {
                    saveSession(ctx, rec);
                    if (onUpdated != null) {
                        onUpdated.run();
                    }
                }
            }
        }, "evl-geocoder").start();
    }

    static String resolveLastKnownLocation(Context ctx) {
        try {
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            Location best = null;
            if (lm != null) {
                for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                    try {
                        Location l = lm.getLastKnownLocation(p);
                        if (l != null && (best == null || l.getTime() > best.getTime())) {
                            best = l;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (best != null) {
                String addr = reverseGeocode(ctx, best.getLatitude(), best.getLongitude());
                if (addr.length() > 0) return addr;
                String tmu = getTmuLocTitle();
                if (tmu.length() > 0) return tmu;
                return String.format(Locale.US, "%.4f,%.4f", best.getLatitude(), best.getLongitude());
            }
            return getTmuLocTitle();
        } catch (Throwable ignored) {
            return "";
        }
    }
}
