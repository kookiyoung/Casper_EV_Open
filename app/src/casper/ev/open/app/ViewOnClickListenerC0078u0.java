package casper.ev.open.app;

import android.content.Intent;
import android.view.View;

/* renamed from: casper.ev.open.app.u0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0078u0 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ StatusActivity f176a;

    ViewOnClickListenerC0078u0(StatusActivity statusActivity) {
        this.f176a = statusActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intent intent = new Intent(this.f176a, (Class<?>) VehicleActivity.class);
        if (this.f176a.z() != null) {
            intent.putExtra("demo", this.f176a.z());
        }
        this.f176a.startActivity(intent);
    }
}
