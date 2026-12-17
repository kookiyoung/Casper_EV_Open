package casper.ev.open.vehicle;

import android.view.View;
import android.view.ViewTreeObserver;

/* renamed from: casper.ev.open.vehicle.c, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewTreeObserverOnGlobalLayoutListenerC0004c implements ViewTreeObserver.OnGlobalLayoutListener {
    final /* synthetic */ View a;

    ViewTreeObserverOnGlobalLayoutListenerC0004c(View view) {
        this.a = view;
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public void onGlobalLayout() {
        C0006d.b(this.a);
    }
}
