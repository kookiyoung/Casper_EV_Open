package casper.ev.open.vehicle;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.Settings;
import hmgapi.hook.ModContext;
import java.io.BufferedReader;
import java.io.FileReader;

/* renamed from: casper.ev.open.vehicle.g0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0013g0 {
    static final String a = "/data/data/casper.ev.open.app/files/ppfull.conf";
    static final String[] b = {"casper.ev.open.app.StatusActivity", "casper.ev.open.app.VehicleActivity"};
    static final String[] c = {"carplay_ss_osd", "carplay_ss_osd_dr1", "carplay_ss_osd_dr2", "androidauto_ss_osd", "androidauto_ss_osd_dr1", "androidauto_ss_osd_dr2"};
    static Context d;
    static Handler e;

    private C0013g0() {
    }

    static void a(ContentResolver contentResolver, boolean z, boolean z2) {
        int i = !z ? 1 : 0;
        int i2 = 0;
        for (String str : c) {
            if (Settings.System.getInt(contentResolver, str, -1) != i && Settings.System.putInt(contentResolver, str, i)) {
                i2++;
            }
        }
        if (z2 || i2 > 0) {
            ModContext modContext = Entry.t;
            StringBuilder sb = new StringBuilder();
            sb.append("vehicle: projection full screen ");
            sb.append(z ? "on" : "off (분할 버튼 표시)");
            sb.append(i2 > 0 ? ", stock option set " + i : "");
            modContext.log(sb.toString());
        }
    }

    static void b(Context context, boolean z, int i) {
        for (int i2 = 0; i2 < i; i2++) {
            try {
                Class<?> cls = Class.forName("com.hkmc.split.manager.SplitScreenManager");
                Object invoke = cls.getMethod("getInstance", Context.class).invoke(null, context);
                if (invoke != null) {
                    for (String str : b) {
                        cls.getMethod(z ? "addBtnOffScreen" : "removeBtnOffScreen", String.class).invoke(invoke, str);
                    }
                    return;
                }
            } catch (Throwable unused) {
            }
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException unused2) {
                return;
            }
        }
    }

    static void c(Context context) {
        Thread thread = new Thread(new RunnableC0011f0(context), "evl-fullscreen-panel");
        thread.setDaemon(true);
        thread.start();
    }

    static void d() {
        Handler handler = e;
        if (handler == null) {
            return;
        }
        handler.post(new RunnableC0009e0());
    }

    static synchronized void e(Context context) {
        synchronized (C0013g0.class) {
            try {
                if (e != null) {
                    return;
                }
                d = context;
                HandlerThread handlerThread = new HandlerThread("evl-fullscreen");
                handlerThread.start();
                e = new Handler(handlerThread.getLooper());
                C0007d0 c0007d0 = new C0007d0(e);
                ContentResolver contentResolver = context.getContentResolver();
                for (String str : c) {
                    contentResolver.registerContentObserver(Settings.System.getUriFor(str), false, c0007d0);
                }
                d();
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    static boolean f() {
        String readLine;
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader(a));
            while (true) {
                boolean z = true;
                do {
                    readLine = bufferedReader.readLine();
                    if (readLine == null) {
                        bufferedReader.close();
                        return z;
                    }
                    if (readLine.trim().equals("full=0")) {
                        z = false;
                    }
                } while (!readLine.trim().equals("full=1"));
            }
        } catch (Throwable unused) {
            return true;
        }
    }
}
