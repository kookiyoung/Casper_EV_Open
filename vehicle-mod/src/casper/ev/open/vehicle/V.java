package casper.ev.open.vehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import java.io.File;

/* loaded from: classes.dex */
class V extends BroadcastReceiver {
    final /* synthetic */ File a;
    final /* synthetic */ File b;

    V(File file, File file2) {
        this.a = file;
        this.b = file2;
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int a = W.a(intent);
        if (a < 0) {
            return;
        }
        boolean z = (a == 2 || a == 6 || a == 255) ? false : true;
        if (W.e && !z) {
            String c = W.c(this.a);
            String c2 = W.c(this.b);
            if (c != null) {
                C0022l.f("persist.sys.evl.cpmusic", c);
            }
            if (c2 != null) {
                C0022l.f("persist.sys.evl.cpscreen", c2);
            }
            C0022l.f("sys.evl.acc", "0");
            Q.c("vehicle: car switched off (ACC " + a + "), CarPlay last audio kept as " + c + ", screen " + c2);
        } else if (!W.e && z) {
            C0022l.f("sys.evl.acc", "1");
            String b = C0022l.b("persist.sys.evl.cpmusic");
            String b2 = C0022l.b("persist.sys.evl.cpscreen");
            if ("T".equals(b) || "F".equals(b)) {
                W.d(this.a, b);
            }
            if ("T".equals(b2) || "F".equals(b2)) {
                W.d(this.b, b2);
            }
            Q.c("vehicle: car on again (ACC " + a + "), CarPlay last audio put back to " + b + ", screen " + b2);
        }
        W.e = z;
    }
}
