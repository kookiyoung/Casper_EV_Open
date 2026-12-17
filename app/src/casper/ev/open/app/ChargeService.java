package casper.ev.open.app;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;

/* loaded from: classes.dex */
public class ChargeService extends Service {
    static final String[] e = {"waiting_display_type_g", "waiting_display_type_dr1", "waiting_display_type_dr2"};

    /* renamed from: a, reason: collision with root package name */
    final Handler f13a = new Handler();
    long b = 0;
    boolean c = false;
    final Runnable d = new RunnableC0032i(this);

    static void a(Context context, int i) {
        AmbientService.h(context).edit().putInt("sent", i).putLong("sent_t", System.currentTimeMillis()).apply();
    }

    static boolean c(Context context) {
        return d(context).getBoolean("on", false);
    }

    static SharedPreferences d(Context context) {
        return context.getSharedPreferences("charge", 0);
    }

    static void e(Context context) {
        SharedPreferences d = d(context);
        if (d.getBoolean("on", false) && AbstractC0024g.h() != 1) {
            int i = d.getInt("opt_saved", -1);
            if (i > 0) {
                AbstractC0024g.k(i);
            }
            int i2 = d.getInt("amb_saved", -1);
            if (i2 > 0) {
                AbstractC0024g.o(i2);
                a(context, i2);
            }
            SharedPreferences.Editor remove = d.edit().remove("amb_saved");
            f(context, d, remove);
            remove.putBoolean("on", false).remove("opt_saved").apply();
        }
    }

    static void f(Context context, SharedPreferences sharedPreferences, SharedPreferences.Editor editor) {
        for (String str : e) {
            int i = sharedPreferences.getInt("w_" + str, -1);
            if (i != -1) {
                Settings.System.putInt(context.getContentResolver(), str, i);
            }
            editor.remove("w_" + str);
        }
    }

    static void g(Context context, SharedPreferences.Editor editor) {
        for (String str : e) {
            int i = Settings.System.getInt(context.getContentResolver(), str, -1);
            editor.putInt("w_" + str, i);
            if (i != -1 && i != 2) {
                Settings.System.putInt(context.getContentResolver(), str, 2);
            }
        }
    }

    void b() {
        this.c = false;
        this.f13a.removeCallbacksAndMessages(null);
        SharedPreferences d = d(this);
        int i = d.getInt("opt_saved", -1);
        if (i > 0) {
            AbstractC0024g.k(i);
        }
        int i2 = d.getInt("amb_saved", -1);
        if (i2 > 0) {
            AbstractC0024g.o(i2);
            a(this, i2);
        }
        SharedPreferences.Editor remove = d.edit().remove("amb_saved");
        f(this, d, remove);
        remove.putBoolean("on", false).remove("opt_saved").apply();
        stopSelf();
    }

    void h() {
        if (this.c) {
            return;
        }
        this.c = true;
        this.f13a.postDelayed(this.d, 1000L);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.f13a.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        SharedPreferences d = d(this);
        if (intent != null && "casper.ev.open.app.CHARGE_END".equals(intent.getAction())) {
            if (d.getBoolean("on", false)) {
                AbstractC0024g.m();
                b();
            } else {
                stopSelf();
            }
            return 2;
        }
        if (intent == null || !"casper.ev.open.app.CHARGE_START".equals(intent.getAction())) {
            if (d.getBoolean("on", false)) {
                this.b = System.currentTimeMillis() - 4000;
                h();
            } else {
                stopSelf();
            }
        } else {
            if (!d.getBoolean("on", false) && !AbstractC0024g.i()) {
                stopSelf();
                return 2;
            }
            if (!d.getBoolean("on", false)) {
                SharedPreferences.Editor putInt = d.edit().putBoolean("on", true).putInt("opt_saved", AbstractC0024g.b());
                g(this, putInt);
                putInt.apply();
                AbstractC0024g.f();
                AbstractC0024g.j();
            }
            this.f13a.removeCallbacksAndMessages(null);
            this.f13a.postDelayed(new RunnableC0028h(this), 1500L);
        }
        return 1;
    }
}
