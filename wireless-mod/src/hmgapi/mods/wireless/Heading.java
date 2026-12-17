package hmgapi.mods.wireless;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.SystemClock;
import android.util.Log;

/* loaded from: classes.dex */
public final class Heading {
    public static final String ACTION = "hmgapi.mods.wireless.HEADING";
    static final long FRESH_MS = 10000;
    static volatile long at = 0;
    static volatile float deg = -1.0f;
    static int logs = 0;
    static boolean registered = false;
    static long sentAt = 0;
    static float sentDeg = -1000.0f;

    private Heading() {
    }

    static void fromNavigation(Context context, float f) {
        if (context == null || f < 0.0f || f > 360.0f) {
            return;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        if (Math.abs(f - sentDeg) >= 1.0f || elapsedRealtime - sentAt >= 5000) {
            if (Math.abs(f - sentDeg) >= 10.0f) {
                int i = logs;
                logs = i + 1;
                if (i < 200) {
                    Log.i("HMG-API", "[wireless-carplay-aa] navigation heading " + f);
                }
            }
            sentDeg = f;
            sentAt = elapsedRealtime;
            try {
                Intent intent = new Intent(ACTION);
                intent.putExtra("deg", f);
                context.sendBroadcast(intent);
            } catch (Throwable unused) {
            }
        }
    }

    public static synchronized float get(Context context) {
        float f;
        synchronized (Heading.class) {
            if (!registered && context != null) {
                registered = true;
                try {
                    context.getApplicationContext().registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.Heading.1
                        @Override // android.content.BroadcastReceiver
                        public void onReceive(Context context2, Intent intent) {
                            Heading.deg = intent.getFloatExtra("deg", -1.0f);
                            Heading.at = SystemClock.elapsedRealtime();
                        }
                    }, new IntentFilter(ACTION));
                } catch (Throwable unused) {
                }
            }
            f = (at == 0 || SystemClock.elapsedRealtime() - at >= 10000) ? -1.0f : deg;
        }
        return f;
    }
}
