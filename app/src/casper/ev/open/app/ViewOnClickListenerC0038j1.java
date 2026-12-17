package casper.ev.open.app;

import android.content.Intent;
import android.view.View;

/* renamed from: casper.ev.open.app.j1, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class ViewOnClickListenerC0038j1 implements View.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f134a;

    ViewOnClickListenerC0038j1(VehicleActivity vehicleActivity) {
        this.f134a = vehicleActivity;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intent intent = new Intent(this.f134a, (Class<?>) StatusActivity.class);
        intent.putExtra("settings", true);
        if (VehicleActivity.A7) {
            intent.putExtra("demo", this.f134a.getIntent().getStringExtra("demo"));
        }
        intent.addFlags(603979776);
        this.f134a.startActivity(intent);
    }
}
