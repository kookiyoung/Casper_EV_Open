package casper.ev.open.app;

import android.content.DialogInterface;

/* renamed from: casper.ev.open.app.j2, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class DialogInterfaceOnClickListenerC0039j2 implements DialogInterface.OnClickListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ VehicleActivity f135a;

    DialogInterfaceOnClickListenerC0039j2(VehicleActivity vehicleActivity) {
        this.f135a = vehicleActivity;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public void onClick(DialogInterface dialogInterface, int i) {
        int c = AbstractC0024g.c("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 58, 2, false, -1);
        this.f135a.S1.setText(c == 0 ? "켜는 중…" : "명령을 보내지 못했습니다.");
        this.f135a.S1.setTextColor(c == 0 ? VehicleActivity.m7 : VehicleActivity.o7);
    }
}
