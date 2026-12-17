package casper.ev.open.vehicle;

import android.content.ContentResolver;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.SystemClock;
import android.provider.Settings;

/* loaded from: classes.dex */
class C0 extends ContentObserver {
    final /* synthetic */ ContentResolver a;
    final /* synthetic */ Runnable b;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    C0(Handler handler, ContentResolver contentResolver, Runnable runnable) {
        super(handler);
        this.a = contentResolver;
        this.b = runnable;
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean z) {
        G0.f.a(Settings.System.getInt(this.a, "androidauto_ss_osd", -1), SystemClock.uptimeMillis());
        G0.g.removeCallbacks(this.b);
        G0.g.postDelayed(this.b, 2100L);
    }
}
