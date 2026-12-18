package casper.ev.open.app;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Zero-maintenance Google Sheets Apps Script Webhook transport for driving logs.
 * Handles API 19 TLS 1.2, offline skip, and pre-sync RTC clock guard.
 */
final class GoogleAppsScriptTransport implements CloudSyncTransport {

    static final String PREF = "cloud_sync";
    static final String KEY_URL = "webhook_url";

    @Override
    public boolean isConfigured(Context ctx) {
        if (ctx == null) return false;
        String url = ctx.getSharedPreferences(PREF, 0).getString(KEY_URL, "");
        return url != null && url.startsWith("https://");
    }

    private static boolean isNetworkReady(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            NetworkInfo ni = cm.getActiveNetworkInfo();
            return ni != null && ni.isConnected();
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public SyncResult uploadBatch(Context ctx, List<DrivingLogStore.SessionRecord> batch) {
        if (ctx == null || batch == null || batch.isEmpty()) {
            return new SyncResult(true, "empty");
        }
        String urlStr = ctx.getSharedPreferences(PREF, 0).getString(KEY_URL, "");
        if (urlStr == null || !urlStr.startsWith("https://")) {
            return new SyncResult(false, "unconfigured");
        }
        // Guard against pre-NTP/GPS RTC clock skew (e.g., 1970/2019) breaking TLS cert validation
        if (Calendar.getInstance().get(Calendar.YEAR) < 2024) {
            return new SyncResult(false, "clock-not-synced");
        }
        if (!isNetworkReady(ctx)) {
            return new SyncResult(false, "offline");
        }

        HttpURLConnection conn = null;
        try {
            JSONObject payload = new JSONObject();
            payload.put("source", "CasperEVOpen");
            payload.put("version", "1.0");
            JSONArray arr = new JSONArray();
            for (DrivingLogStore.SessionRecord r : batch) {
                arr.put(r.toJson());
            }
            payload.put("sessions", arr);

            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            if (conn instanceof HttpsURLConnection) {
                ((HttpsURLConnection) conn).setSSLSocketFactory(C0064q.a());
            }
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            byte[] body = payload.toString().getBytes("UTF-8");
            OutputStream os = conn.getOutputStream();
            os.write(body);
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            if (code >= 200 && code < 400) {
                return new SyncResult(true, "HTTP " + code);
            }
            return new SyncResult(false, "HTTP " + code);
        } catch (Throwable t) {
            return new SyncResult(false, String.valueOf(t.getMessage()));
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }
}
