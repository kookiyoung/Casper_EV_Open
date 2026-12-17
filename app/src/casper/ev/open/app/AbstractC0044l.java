package casper.ev.open.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Locale;

/* renamed from: casper.ev.open.app.l, reason: case insensitive filesystem */
/* loaded from: classes.dex */
abstract class AbstractC0044l {

    /* renamed from: a, reason: collision with root package name */
    static volatile boolean f140a = false;
    static volatile long b = 0;
    static volatile Thread c = null;
    static volatile int d = -99;
    static volatile int e = -1;

    static int a() {
        int i;
        int[] d2 = AbstractC0024g.d("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 47);
        if (d2 == null || d2.length <= 2 || (i = d2[2]) < 0 || i >= 20000) {
            return -1;
        }
        return i;
    }

    static void b(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("cond", 0);
        if (f140a || !sharedPreferences.getBoolean("run", false)) {
            return;
        }
        new Thread(new RunnableC0040k(context.getApplicationContext(), sharedPreferences), "evl-cond-clean").start();
    }

    static void c(Context context, int i) {
        AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 65, 2047);
        AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 66, 1023);
        AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 62, 0, 0);
        if (i != 2) {
            AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 61, 1);
        }
        context.getSharedPreferences("cond", 0).edit().putBoolean("run", false).apply();
    }

    static String d(int i) {
        if (i >= 1000) {
            return String.format(Locale.US, "히터 %.1f kW", Float.valueOf(i / 1000.0f));
        }
        return "히터 " + i + " W";
    }

    static long e() {
        if (f140a) {
            return Math.max(0L, (b + 1800000) - System.currentTimeMillis());
        }
        return 0L;
    }

    static void f(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("cond", 0);
        int c2 = AbstractC0024g.c("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 3, 94, true, -1);
        sharedPreferences.edit().putBoolean("run", true).putInt("prev", c2 == 2 ? 2 : 1).apply();
        if (c2 != 2) {
            try {
                AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 61, 2);
                Thread.sleep(1500L);
            } catch (InterruptedException unused) {
            }
        }
        g();
        AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 62, 2, 2);
        long currentTimeMillis = System.currentTimeMillis();
        loop0: while (true) {
            currentTimeMillis += 45000;
            while (f140a && e() > 0) {
                try {
                    Thread.sleep(5000L);
                } catch (InterruptedException unused2) {
                }
                if (!f140a) {
                    break loop0;
                }
                g();
                if (System.currentTimeMillis() >= currentTimeMillis) {
                    break;
                }
            }
            AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 62, 2, 2);
        }
        f140a = false;
        c(context, c2 == 2 ? 2 : 1);
    }

    static void g() {
        AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 65, 6);
        AbstractC0024g.e("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", 66, 13);
    }

    static synchronized void h(Context context) {
        synchronized (AbstractC0044l.class) {
            if (f140a) {
                return;
            }
            Context applicationContext = context.getApplicationContext();
            f140a = true;
            b = System.currentTimeMillis();
            c = new Thread(new RunnableC0036j(applicationContext), "evl-cond");
            c.start();
        }
    }

    static synchronized void i() {
        synchronized (AbstractC0044l.class) {
            f140a = false;
            Thread thread = c;
            if (thread != null) {
                thread.interrupt();
            }
        }
    }
}
