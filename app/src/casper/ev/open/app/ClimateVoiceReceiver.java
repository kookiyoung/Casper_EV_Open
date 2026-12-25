package casper.ev.open.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.Parcel;

/**
 * Exported broadcast bridge allowing phone automations / Gemini Routine webhooks / ADB
 * to run the same Korean HVAC voice parser via system_server (Binder op=14).
 */
public final class ClimateVoiceReceiver extends BroadcastReceiver {
    public static final String ACTION = "casper.ev.open.app.VOICE_CLIMATE";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ACTION.equals(intent.getAction())) {
            return;
        }
        String query = intent.getStringExtra("query");
        if (query == null || query.length() == 0) {
            query = intent.getStringExtra("text");
        }
        if (query == null || query.length() == 0) {
            query = intent.getStringExtra("cmd");
        }
        if (query == null || query.trim().length() == 0) {
            return;
        }
        boolean fromVr = intent.getBooleanExtra("from_vr", false);
        boolean showToast = !fromVr;

        IBinder svc = AbstractC0024g.n("casper.ev.open.vehicle");
        if (svc == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeString(query);
            data.writeInt(showToast ? 1 : 0);
            svc.transact(14, data, reply, 0);
            reply.readString();
        } catch (Throwable unused) {
        } finally {
            data.recycle();
            reply.recycle();
        }
    }
}
