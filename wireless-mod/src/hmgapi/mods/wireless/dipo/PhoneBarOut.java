package hmgapi.mods.wireless.dipo;

import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
final class PhoneBarOut {
    static final String ACTION = "hmgapi.mods.wireless.PHONE_BAR";
    static final String EXTRA_BAR = "bar";
    static final int NONE = -1;
    static final long RESEND_MS = 10000;
    private long at;
    private int last = Integer.MIN_VALUE;

    PhoneBarOut() {
    }

    boolean due(int i, long j) {
        if (i == this.last && (i == -1 || j - this.at < 10000)) {
            return false;
        }
        this.last = i;
        this.at = j;
        return true;
    }

    boolean send(Context context, int i, long j) {
        if (context == null || !due(i, j)) {
            return false;
        }
        try {
            Intent intent = new Intent("hmgapi.mods.wireless.PHONE_BAR");
            intent.addFlags(268435456);
            intent.putExtra("bar", i);
            context.sendBroadcast(intent);
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }
}
