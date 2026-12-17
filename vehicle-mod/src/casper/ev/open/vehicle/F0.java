package casper.ev.open.vehicle;

import android.bluetooth.BluetoothAdapter;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
class F0 implements Runnable {
    final /* synthetic */ String a;

    F0(String str) {
        this.a = str;
    }

    @Override // java.lang.Runnable
    public void run() {
        try {
            Object obj = G0.b;
            if (obj != null) {
                for (Method method : obj.getClass().getDeclaredMethods()) {
                    if (method.getName().equals("setHUDisconnectAA") && method.getParameterTypes().length == 1) {
                        method.setAccessible(true);
                        method.invoke(obj, Boolean.FALSE);
                    }
                }
            }
            Class<?> cls = Class.forName("com.google.android.projection.protocol.WirelessExplorer", false, G0.i);
            Method method2 = null;
            Object invoke = cls.getMethod("getInstance", null).invoke(null, null);
            for (Method method3 : cls.getDeclaredMethods()) {
                if (method3.getName().equals("startRfcommNego") && method3.getParameterTypes().length == 1) {
                    method2 = method3;
                }
            }
            method2.setAccessible(true);
            G0.e = true;
            method2.invoke(invoke, BluetoothAdapter.getDefaultAdapter().getRemoteDevice(this.a));
            Entry.t.log("vehicle: AA reconnect started");
            G0.g.postDelayed(new E0(this), 20000L);
        } catch (Throwable th) {
            Entry.t.error("vehicle: AA reconnect start", th);
        }
    }
}
