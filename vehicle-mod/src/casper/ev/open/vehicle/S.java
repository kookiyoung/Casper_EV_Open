package casper.ev.open.vehicle;

import android.app.Dialog;

/* loaded from: classes.dex */
class S implements Runnable {
    final /* synthetic */ Dialog a;
    final /* synthetic */ T b;

    S(T t, Dialog dialog) {
        this.b = t;
        this.a = dialog;
    }

    @Override // java.lang.Runnable
    public void run() {
        U.a(this.a);
    }
}
