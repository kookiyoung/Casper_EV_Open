package casper.ev.open.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class NavLongReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Intent intent2 = new Intent(context, (Class<?>) VehicleActivity.class);
        intent2.addFlags(268566528);
        try {
            context.startActivity(intent2);
        } catch (Throwable unused) {
        }
    }
}
