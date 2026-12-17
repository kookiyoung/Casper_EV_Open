package casper.ev.open.app;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;

/* renamed from: casper.ev.open.app.l1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnLayoutChangeListenerC0046l1 implements View.OnLayoutChangeListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f142a;

    ViewOnLayoutChangeListenerC0046l1(VehicleActivity vehicleActivity) {
        this.f142a = vehicleActivity;
    }

    @Override // android.view.View.OnLayoutChangeListener
    public void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        TextView textView = (TextView) view;
        Drawable drawable = textView.getCompoundDrawables()[1];
        int height = (i4 - i2) - ((((drawable != null ? drawable.getBounds().height() : 0) + textView.getCompoundDrawablePadding()) + textView.getPaint().getFontMetricsInt().bottom) - textView.getPaint().getFontMetricsInt().top);
        int max = Math.max(this.f142a.n0(4.0f), height / 2);
        if (textView.getPaddingTop() != max) {
            textView.setPadding(this.f142a.n0(2.0f), max, this.f142a.n0(2.0f), Math.max(0, height - max));
        }
    }
}
