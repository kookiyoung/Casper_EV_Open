package hmgapi.mods.wireless;

import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public final class PhoneBar {
    public static final String ACTION = "hmgapi.mods.wireless.PHONE_BAR";
    public static final long EXPIRE_MS = 180000;
    public static final String EXTRA_BAR = "bar";
    public static final int MAX = 100;
    public static final int NONE = -1;
    public static final long RESEND_MS = 10000;

    private PhoneBar() {
    }

    public static final class Sender {
        private long at;
        private int last = Integer.MIN_VALUE;

        public boolean due(int i, long j) {
            if (i == this.last && (i == -1 || j - this.at < PhoneBar.RESEND_MS)) {
                return false;
            }
            this.last = i;
            this.at = j;
            return true;
        }
    }

    public static boolean send(Context context, Sender sender, int i, long j) {
        if (context == null || sender == null || !sender.due(i, j)) {
            return false;
        }
        try {
            Intent intent = new Intent(ACTION);
            intent.addFlags(268435456);
            intent.putExtra(EXTRA_BAR, i);
            context.sendBroadcast(intent);
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static final class Navi {
        long barAt;
        boolean overriding;
        int phoneBar = -1;
        boolean seen;
        int stockBar;

        boolean active(boolean z, long j) {
            return z && this.phoneBar != -1 && j - this.barAt < PhoneBar.EXPIRE_MS;
        }

        public int onStock(int i, boolean z, long j) {
            this.seen = true;
            this.stockBar = i;
            boolean active = active(z, j);
            this.overriding = active;
            return active ? this.phoneBar : i;
        }

        public Integer onBar(int i, boolean z, long j) {
            if (i != -1 && (i < 0 || i > 100)) {
                i = -1;
            }
            boolean z2 = i != this.phoneBar;
            this.phoneBar = i;
            this.barAt = j;
            if (!this.seen) {
                return null;
            }
            if (active(z, j)) {
                if (!z2 && this.overriding) {
                    return null;
                }
                this.overriding = true;
                return Integer.valueOf(i);
            }
            return restore();
        }

        public Integer check(boolean z, long j) {
            if (!this.overriding || active(z, j)) {
                return null;
            }
            return restore();
        }

        public int current() {
            return this.overriding ? this.phoneBar : this.stockBar;
        }

        private Integer restore() {
            if (!this.overriding) {
                return null;
            }
            this.overriding = false;
            return Integer.valueOf(this.stockBar);
        }
    }
}
