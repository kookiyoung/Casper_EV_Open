package casper.ev.open.app;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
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

    static File logDir(Context ctx) {
        File d = new File(ctx.getFilesDir(), DIR_NAME);
        if (!d.exists()) {
            d.mkdirs();
        }
        return d;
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

    static String resolveLastKnownLocation(Context ctx) {
        try {
            LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return "";
            Location best = null;
            for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                try {
                    Location l = lm.getLastKnownLocation(p);
                    if (l != null && (best == null || l.getTime() > best.getTime())) {
                        best = l;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (best == null) return "";
            try {
                if (Geocoder.isPresent()) {
                    Geocoder geo = new Geocoder(ctx, Locale.KOREA);
                    List<Address> list = geo.getFromLocation(best.getLatitude(), best.getLongitude(), 1);
                    if (list != null && !list.isEmpty()) {
                        Address a = list.get(0);
                        StringBuilder sb = new StringBuilder();
                        if (a.getLocality() != null) sb.append(a.getLocality());
                        if (a.getSubLocality() != null) {
                            if (sb.length() > 0) sb.append(' ');
                            sb.append(a.getSubLocality());
                        }
                        if (a.getThoroughfare() != null) {
                            if (sb.length() > 0) sb.append(' ');
                            sb.append(a.getThoroughfare());
                        }
                        if (sb.length() > 0) return sb.toString();
                    }
                }
            } catch (Throwable ignored) {
            }
            return String.format(Locale.US, "%.4f,%.4f", best.getLatitude(), best.getLongitude());
        } catch (Throwable ignored) {
            return "";
        }
    }
}
