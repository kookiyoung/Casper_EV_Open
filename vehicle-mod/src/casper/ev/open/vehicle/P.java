package casper.ev.open.vehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
class P extends BroadcastReceiver {
    P() {
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String stringExtra = intent.getStringExtra("key");
        if ("ask".equals(stringExtra)) {
            if (Q.d != null) {
                new Thread(new N(this), "evl-cp-nowplaying").start();
                return;
            }
            return;
        }
        try {
            Q.f(stringExtra);
        } catch (Throwable th) {
            Q.c("vehicle: CarPlay key failed " + th);
        }
        new Thread(new O(this), "evl-cp-np-key").start();
    }
}
