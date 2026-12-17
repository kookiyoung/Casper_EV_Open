package casper.ev.open.vehicle;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.Set;

/* renamed from: casper.ev.open.vehicle.v, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0038v {
    static final String a = "com.hkmc.bluetooth";
    static final long b = 180000;
    static final long c = 10000;
    static final long d = 15000;
    static final int e = 3;
    static boolean f;
    static boolean g;
    static volatile boolean h;

    private C0038v() {
    }

    static int a() {
        Set<BluetoothDevice> bondedDevices;
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter == null || !defaultAdapter.isEnabled() || (bondedDevices = defaultAdapter.getBondedDevices()) == null) {
                return 0;
            }
            return bondedDevices.size();
        } catch (Throwable unused) {
            return 0;
        }
    }

    static void b(ClassLoader classLoader) throws Exception {
        Method method;
        Class<?> cls = Class.forName("com.broadcom.bt.service.btcmservice.HfDeviceBTCMService", false, classLoader);
        Method method2 = cls.getMethod("btcmIsReady", null);
        Method method3 = cls.getMethod("btcmGetCountConnectedDevices", null);
        Method method4 = cls.getMethod("btcmGetConnectingDevice", null);
        Method method5 = cls.getMethod("btcmConnect", String.class);
        try {
            method = cls.getMethod("btcmDoDriveAutoConnection", null);
        } catch (Throwable unused) {
            method = null;
        }
        Method method6 = Class.forName("hmgapi.hook.Bridge", false, C0038v.class.getClassLoader()).getMethod("hookMethod", Member.class, MethodHook.class);
        try {
            method6.invoke(null, cls.getMethod("btcmCancelConnection", null), new C0035s(method4));
        } catch (Throwable th) {
            c("vehicle: switch cancel guard " + th);
        }
        method6.invoke(null, cls.getDeclaredMethod("onCreate", null), new C0037u(method2, method3, method4, method5, method));
    }

    static void c(String str) {
        try {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log(str);
            }
        } catch (Throwable unused) {
        }
    }

    static String d() {
        Set<BluetoothDevice> bondedDevices;
        try {
            BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            if (defaultAdapter != null && defaultAdapter.isEnabled() && (bondedDevices = defaultAdapter.getBondedDevices()) != null && bondedDevices.size() == 1) {
                return bondedDevices.iterator().next().getAddress();
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    static void e(Context context) {
        if (f || context == null) {
            return;
        }
        f = true;
        try {
            Intent intent = new Intent("com.broadcom.bt.hfdevice.IBluetoothHfDevice");
            intent.setPackage("com.android.bluetooth");
            boolean bindService = context.getApplicationContext().bindService(intent, new r(), 1);
            StringBuilder sb = new StringBuilder();
            sb.append("vehicle: Bluetooth service early start ");
            sb.append(bindService ? "asked" : "not possible");
            c(sb.toString());
        } catch (Throwable th) {
            c("vehicle: Bluetooth early start failed " + th);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:22:0x0050, code lost:
    
        if (r8 <= 0) goto L84;
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0052, code lost:
    
        c("vehicle: Bluetooth phone connected after " + r8 + " retry(s)");
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x0067, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:25:?, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:37:0x009f, code lost:
    
        if (((java.lang.Integer) r24.invoke(r22, null)).intValue() <= 0) goto L42;
     */
    /* JADX WARN: Code restructure failed: missing block: B:39:0x00bf, code lost:
    
        if (r25.invoke(r22, null) != null) goto L52;
     */
    /* JADX WARN: Code restructure failed: missing block: B:40:0x00c1, code lost:
    
        r4 = a();
     */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x00c5, code lost:
    
        if (r4 != r3) goto L47;
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x00c7, code lost:
    
        r14 = d();
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x00cd, code lost:
    
        if (r14 != null) goto L53;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x00cf, code lost:
    
        if (r4 <= r3) goto L52;
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x00d1, code lost:
    
        if (r27 == null) goto L52;
     */
    /* JADX WARN: Code restructure failed: missing block: B:48:0x00d8, code lost:
    
        if (r8 < casper.ev.open.vehicle.C0038v.e) goto L56;
     */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x00db, code lost:
    
        r8 = r8 + r3;
     */
    /* JADX WARN: Code restructure failed: missing block: B:50:0x00dc, code lost:
    
        if (r14 == null) goto L59;
     */
    /* JADX WARN: Code restructure failed: missing block: B:51:0x00de, code lost:
    
        r12 = new java.lang.Object[r3];
        r12[0] = r14;
        r11 = r11.equals(r26.invoke(r22, r12));
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x00f7, code lost:
    
        r12 = new java.lang.StringBuilder();
        r12.append("vehicle: Bluetooth phone not connected after boot, ");
     */
    /* JADX WARN: Code restructure failed: missing block: B:53:0x0101, code lost:
    
        if (r14 == null) goto L63;
     */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x0103, code lost:
    
        r3 = "connect";
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:0x0108, code lost:
    
        r12.append(r3);
        r12.append(" asked again (");
        r12.append(r8);
        r12.append("/");
        r12.append(casper.ev.open.vehicle.C0038v.e);
        r12.append(", ");
        r12.append(r11);
        r12.append(")");
        c(r12.toString());
     */
    /* JADX WARN: Code restructure failed: missing block: B:60:0x0106, code lost:
    
        r3 = "priority auto-connection";
     */
    /* JADX WARN: Code restructure failed: missing block: B:61:0x00ed, code lost:
    
        r11 = r11.equals(r27.invoke(r22, null));
     */
    /* JADX WARN: Code restructure failed: missing block: B:63:?, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:64:0x00cc, code lost:
    
        r14 = null;
     */
    /* JADX WARN: Code restructure failed: missing block: B:67:0x00a1, code lost:
    
        if (r8 <= 0) goto L85;
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x00a3, code lost:
    
        c("vehicle: Bluetooth phone connected after " + r8 + " retry(s)");
     */
    /* JADX WARN: Code restructure failed: missing block: B:69:0x00b8, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:70:?, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static void f(Object obj, Method method, Method method2, Method method3, Method method4, Method method5) {
        try {
            Thread.sleep(d);
            long deadline = 0L;
            long usbWait = 0L;
            int retries = 0;
            while (true) {
                boolean ready = Boolean.TRUE.equals(method.invoke(obj, (Object[]) null));
                if (ready && deadline == 0L) {
                    deadline = System.currentTimeMillis() + b;
                }
                if (deadline != 0L && System.currentTimeMillis() > deadline) {
                    return;
                }
                boolean usbProj = C0022l.j();
                boolean wlOn = C0022l.g();
                if ((!wlOn && !usbProj) || h) {
                    if (retries > 0) {
                        c("vehicle: Bluetooth phone connected after " + retries + " retry(s)");
                    }
                    return;
                }
                if (usbProj && !wlOn && usbWait < 90000L) {
                    if (usbWait == 0L) {
                        c("vehicle: USB projection on the port: Bluetooth phone retry waits for its session");
                    }
                    usbWait += c;
                    if (deadline != 0L) {
                        deadline += c;
                    }
                    Thread.sleep(c);
                    continue;
                }
                if (ready) {
                    int cnt = ((Integer) method2.invoke(obj, (Object[]) null)).intValue();
                    if (cnt > 0) {
                        if (retries > 0) {
                            c("vehicle: Bluetooth phone connected after " + retries + " retry(s)");
                        }
                        return;
                    }
                    if (method3.invoke(obj, (Object[]) null) == null) {
                        int pairedCnt = a();
                        String addr = (pairedCnt == 1) ? d() : null;
                        if (addr != null || (pairedCnt > 1 && method5 != null)) {
                            if (retries >= e) {
                                return;
                            }
                            retries++;
                            boolean asked;
                            if (addr != null) {
                                asked = Boolean.TRUE.equals(method4.invoke(obj, new Object[]{addr}));
                            } else {
                                asked = Boolean.TRUE.equals(method5.invoke(obj, (Object[]) null));
                            }
                            c("vehicle: Bluetooth phone not connected after boot, "
                                + (addr != null ? "connect" : "priority auto-connection")
                                + " asked again (" + retries + "/" + e + ", " + asked + ")");
                        }
                    }
                }
                Thread.sleep(c);
            }
        } catch (Throwable th) {
            c("vehicle: Bluetooth retry stopped " + th);
        }
    }
}
