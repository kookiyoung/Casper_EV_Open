package hmgapi.mods.wireless;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.SystemClock;
import hmgapi.hook.Car;
import hmgapi.hook.Hooks;
import hmgapi.hook.LoadedApp;
import hmgapi.hook.MethodHook;
import hmgapi.hook.ModContext;
import hmgapi.hook.Points;
import hmgapi.mods.wireless.PhoneBar;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
final class TrapBar {
    static final int LOGS_MAX = 30;
    static final long MIN_GAP_MS = 200;
    private final LoadedApp app;
    private Field barField;
    private boolean barPosted;
    private boolean failSend;
    private boolean failStock;
    private final Handler handler;
    private int logs;
    private final ModContext mod;
    private int pendingBar;
    private boolean sendPosted;
    private long seq;
    private final Slot slotInt;
    private final Slot slotNew;
    private final PhoneBar.Navi navi = new PhoneBar.Navi();
    private final ThreadLocal<Integer> sentBar = new ThreadLocal<>();
    private long lastSendAt = -200;
    private final Runnable barRun = new Runnable() { // from class: hmgapi.mods.wireless.TrapBar.1
        @Override // java.lang.Runnable
        public void run() {
            int i;
            Integer onBar;
            synchronized (TrapBar.this) {
                TrapBar.this.barPosted = false;
                i = TrapBar.this.pendingBar;
            }
            boolean phoneGuiding = Car.phoneGuiding(TrapBar.this.app.context);
            synchronized (TrapBar.this) {
                onBar = TrapBar.this.navi.onBar(i, phoneGuiding, TrapBar.now());
            }
            if (onBar != null) {
                TrapBar.this.send();
            }
            TrapBar.this.handler.removeCallbacks(TrapBar.this.expireRun);
            if (i != -1) {
                TrapBar.this.handler.postDelayed(TrapBar.this.expireRun, 180500L);
            }
        }
    };
    private final Runnable expireRun = new Runnable() { // from class: hmgapi.mods.wireless.TrapBar.2
        @Override // java.lang.Runnable
        public void run() {
            TrapBar trapBar = TrapBar.this;
            trapBar.check(Car.phoneGuiding(trapBar.app.context));
        }
    };
    private final Runnable sendRun = new Runnable() { // from class: hmgapi.mods.wireless.TrapBar.3
        @Override // java.lang.Runnable
        public void run() {
            synchronized (TrapBar.this) {
                TrapBar.this.sendPosted = false;
            }
            TrapBar.this.send();
        }
    };

    private static final class Slot {
        Object[] args;
        Method method;
        Object target;

        private Slot() {
        }
    }

    private TrapBar(ModContext modContext, LoadedApp loadedApp, Handler handler) {
        this.slotInt = new Slot();
        this.slotNew = new Slot();
        this.mod = modContext;
        this.app = loadedApp;
        this.handler = handler;
    }

    static TrapBar install(ModContext modContext, LoadedApp loadedApp) {
        int i;
        try {
            Class cls = Points.cls((ClassLoader) null, "framework.navigation_cluster");
            final TrapBar trapBar = new TrapBar(modContext, loadedApp, Wireless.replayHandler());
            try {
                loadedApp.context.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.TrapBar.4
                    @Override // android.content.BroadcastReceiver
                    public void onReceive(Context context, Intent intent) {
                        trapBar.onBar(intent.getIntExtra(PhoneBar.EXTRA_BAR, -1));
                    }
                }, new IntentFilter(PhoneBar.ACTION));
                try {
                    Object[] objArr = new Object[18];
                    for (int i2 = 0; i2 < 17; i2++) {
                        objArr[i2] = Integer.TYPE;
                    }
                    objArr[17] = trapBar.hook(false);
                    Hooks.findAndHookMethod(cls, "updateTBTTrapInfo", objArr);
                    i = 1;
                } catch (Throwable th) {
                    modContext.log("navigation: no updateTBTTrapInfo(17 ints) (" + th.getClass().getSimpleName() + ")");
                    i = 0;
                }
                try {
                    Class<?> cls2 = null;
                    for (Method method : cls.getDeclaredMethods()) {
                        if ("updateTBTTrapInfoNew".equals(method.getName()) && method.getParameterTypes().length == 1) {
                            cls2 = method.getParameterTypes()[0];
                        }
                    }
                    if (cls2 == null) {
                        throw new NoSuchMethodException("updateTBTTrapInfoNew");
                    }
                    Field barField = TrapArgs.barField(cls2);
                    if (barField == null) {
                        throw new NoSuchFieldException("not all public int");
                    }
                    cls2.getConstructor(null);
                    trapBar.barField = barField;
                    Hooks.findAndHookMethod(cls, "updateTBTTrapInfoNew", new Object[]{cls2, trapBar.hook(true)});
                    int i3 = i + 1;
                    modContext.log("navigation: phone turn bar goes into the stock trap frame (" + i3 + " hooks)");
                    if (i3 == 0) {
                        return null;
                    }
                    return trapBar;
                } catch (Throwable th2) {
                    modContext.log("navigation: updateTBTTrapInfoNew not used for the turn bar (" + th2.getClass().getSimpleName() + ")");
                    if (i == 0) {
                        return null;
                    }
                    return trapBar;
                }
            } catch (Throwable th3) {
                modContext.log("navigation: turn bar receiver not registered (" + th3.getClass().getSimpleName() + ")");
                return null;
            }
        } catch (Throwable th4) {
            modContext.log("navigation: no NavigationCluster for the turn bar (" + th4.getClass().getSimpleName() + ")");
            return null;
        }
    }

    private MethodHook hook(final boolean z) {
        return new MethodHook() { // from class: hmgapi.mods.wireless.TrapBar.5
            protected void beforeHookedMethod(MethodHook.Param param) {
                if (Wireless.REPLAYING.get() != null) {
                    return;
                }
                TrapBar.this.sentBar.remove();
                try {
                    TrapBar.this.stock(param, z);
                } catch (Throwable th) {
                    if (TrapBar.this.failStock) {
                        return;
                    }
                    TrapBar.this.failStock = true;
                    TrapBar.this.mod.log("navigation: stock trap frame not handled (" + th.getClass().getSimpleName() + ")");
                }
            }

            protected void afterHookedMethod(MethodHook.Param param) {
                boolean z2;
                Integer num = (Integer) TrapBar.this.sentBar.get();
                if (num == null) {
                    return;
                }
                TrapBar.this.sentBar.remove();
                synchronized (TrapBar.this) {
                    z2 = num.intValue() != TrapBar.this.navi.current();
                }
                if (z2) {
                    TrapBar.this.postSend(TrapBar.MIN_GAP_MS);
                }
            }
        };
    }

    public static long now() {
        return SystemClock.elapsedRealtime();
    }

    public void stock(MethodHook.Param param, boolean z) throws Exception {
        int intBar;
        boolean z2;
        int onStock;
        Field field;
        if (z) {
            if (param.args == null || param.args.length != 1 || param.args[0] == null || (field = this.barField) == null) {
                return;
            } else {
                intBar = field.getInt(param.args[0]);
            }
        } else {
            intBar = TrapArgs.intBar(param.args);
            if (intBar < 0) {
                return;
            }
        }
        Member member = param.method;
        if (member instanceof Method) {
            Object[] objArr = z ? new Object[]{TrapArgs.copy(param.args[0])} : (Object[]) param.args.clone();
            Slot slot = z ? this.slotNew : this.slotInt;
            if (intBar < 0 || intBar > 100) {
                synchronized (this) {
                    slot.target = param.thisObject;
                    slot.method = (Method) member;
                    slot.args = objArr;
                    this.seq++;
                }
                return;
            }
            synchronized (this) {
                z2 = this.navi.phoneBar != -1;
            }
            boolean z3 = z2 && Car.phoneGuiding(this.app.context);
            synchronized (this) {
                slot.target = param.thisObject;
                slot.method = (Method) member;
                slot.args = objArr;
                this.seq++;
                onStock = this.navi.onStock(intBar, z3, now());
            }
            this.sentBar.set(Integer.valueOf(onStock));
            if (onStock == intBar) {
                return;
            }
            Object[] withBar = TrapArgs.withBar(param.args, z, this.barField, onStock);
            param.args[0] = withBar[0];
            if (!z) {
                param.args[11] = withBar[11];
            }
            log("stock trap frame: bar " + intBar + " -> " + onStock);
        }
    }

    void onBar(int i) {
        synchronized (this) {
            this.pendingBar = i;
            if (this.barPosted) {
                return;
            }
            this.barPosted = true;
            this.handler.post(this.barRun);
        }
    }

    void check(boolean z) {
        Integer check;
        synchronized (this) {
            check = this.navi.check(z, now());
        }
        if (check != null) {
            postSend(0L);
        }
    }

    public void postSend(long j) {
        synchronized (this) {
            if (this.sendPosted) {
                return;
            }
            this.sendPosted = true;
            this.handler.postDelayed(this.sendRun, j);
        }
    }

    public void send() {
        Object[] objArr = new Object[2];
        Method[] methodArr = new Method[2];
        Object[][] objArr2 = new Object[2][];
        synchronized (this) {
            if (this.slotInt.method == null && this.slotNew.method == null) {
                return;
            }
            long now = (this.lastSendAt + MIN_GAP_MS) - now();
            boolean z = true;
            if (now > 0) {
                if (!this.sendPosted) {
                    this.sendPosted = true;
                    this.handler.postDelayed(this.sendRun, now);
                }
                return;
            }
            long j = this.seq;
            int current = this.navi.current();
            Slot[] slotArr = {this.slotInt, this.slotNew};
            for (int i = 0; i < 2; i++) {
                Slot slot = slotArr[i];
                if (slot.method != null && slot.args != null) {
                    try {
                        objArr2[i] = TrapArgs.withBar(slot.args, i == 1, this.barField, current);
                        objArr[i] = slot.target;
                        methodArr[i] = slot.method;
                    } catch (Throwable th) {
                        fail(th);
                    }
                }
            }
            this.lastSendAt = now();
            boolean z2 = Wireless.REPLAYING.get() != null;
            Wireless.REPLAYING.set(Boolean.TRUE);
            for (int i2 = 0; i2 < 2; i2++) {
                try {
                    Method method = methodArr[i2];
                    if (method != null) {
                        try {
                            method.invoke(objArr[i2], objArr2[i2]);
                            log("trap frame resent with bar " + current);
                        } catch (Throwable th2) {
                            fail(th2);
                        }
                    }
                } finally {
                    if (!z2) {
                        Wireless.REPLAYING.remove();
                    }
                }
            }
            synchronized (this) {
                boolean z3 = this.seq != j;
                if (z3) {
                    postSend(MIN_GAP_MS);
                }
            }
        }
    }

    private void fail(Throwable th) {
        if (this.failSend) {
            return;
        }
        this.failSend = true;
        this.mod.log("navigation: trap frame resend failed (" + th.getClass().getSimpleName() + ")");
    }

    private void log(String str) {
        int i = this.logs;
        if (i >= LOGS_MAX) {
            return;
        }
        this.logs = i + 1;
        this.mod.log("navigation: " + str);
    }
}
