package casper.ev.open.vehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import java.util.Map;

/* renamed from: casper.ev.open.vehicle.a0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0001a0 extends BroadcastReceiver {
    C0001a0() {
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("time=");
            sb.append(System.currentTimeMillis());
            sb.append('\n');
            Bundle extras = intent.getExtras();
            if (extras != null) {
                ClassLoader classLoader = Entry.m;
                if (classLoader != null) {
                    extras.setClassLoader(classLoader);
                }
                for (String str : extras.keySet()) {
                    Entry.e(sb, str, extras.get(str), 0);
                }
            }
            Map<String, String> map = Entry.l;
            synchronized (map) {
                map.put(intent.getAction(), sb.toString());
            }
        } catch (Throwable th) {
            Map<String, String> map2 = Entry.l;
            synchronized (map2) {
                map2.put(intent.getAction(), "error=" + th + "\n");
            }
        }
    }
}
