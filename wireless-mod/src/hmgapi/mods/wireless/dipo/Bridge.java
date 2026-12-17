package hmgapi.mods.wireless.dipo;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.wifi.WifiConfiguration;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;
import com.broadcom.bt.hfdevice.hfbtcm.HfDeviceBTCMManager;
import com.broadcom.bt.hfdevice.hfbtcm.HfDeviceStatusListener;
import com.tcc.iap2.IIap2Listener;
import com.tcc.iap2.IIap2Service;
import com.tcc.iap2.Iap2ListenerInfo;
import com.tcc.iap2.Iap2NotiMsg;
import hmgapi.hook.Points;
import hmgapi.mods.wireless.PhoneBar;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.TreeMap;

/* loaded from: classes.dex */
final class Bridge {
    static final String ACTION_ATTACH = "cs.evlink.cpwl.BT_ATTACHED";
    static final String ACTION_DETACH = "cs.evlink.cpwl.BT_DETACHED";
    static final int APPLE_VENDOR_ID = 76;
    static final long BOOT_PREF_MS = 120000;
    static final long BT_BACK_CHECK_MS = 3000;
    static final long CHANNEL_DEAD_MS = 60000;
    static final int COMPONENT_BT_CARPLAY = 4;
    static final int COMPONENT_CARPLAY_CLIENT = 5;
    static final int COMPONENT_USB = 1;
    static final int EVENT_BTCM_CONNECTED = 2;
    static final String IAP2_PKG = "com.tcc.iap2server";
    static final long LAST_AA_WAIT_MS = 30000;
    static final int LISTENER_EXTERNAL_BT_TRANSPORT = 1024;
    static final int LISTENER_EXTERNAL_CARPLAY_TRANSPORT = 2048;
    static final int MAX_PENDING = 64;
    static final int NOTI_BT_TRANSPORT_DATA = 80;
    static final int NOTI_CARPLAY_CLIENT_TRANSPORT_DATA = 81;
    static final int NOTI_IDENTIFICATION_ACCEPTED = 0;
    static final int NOTI_TRANSPORT_IDENTIFIER = 24;
    static final int OBJ_BLOB = 11;
    static final long RESET_GAP_MS = 15000;
    static final int RESET_MAX = 3;
    static final long RESET_WINDOW_MS = 300000;
    static final long SEND_STUCK_MS = 2000;
    static final long SEND_STUCK_RESET_MS = 10000;
    static final int SPP_CONNECTED = 2;
    static final long SPP_CONNECT_DELAY_MS = 3000;
    static final int SPP_DISCONNECTED = 0;
    static final long SPP_RETRY_MS = 5000;
    static final int SPP_TRIES = 3;
    static final long SPP_WAIT_MS = 10000;
    static final long SWITCH_BLOCK_MS = 90000;
    static final long USB_POLL_MS = 2000;
    static ClassLoader cl;
    static Context context;
    static boolean sA2dpLoop;
    static volatile boolean sAaSinceSwitch;
    static volatile String sAddr;
    static volatile long sAliveAt;
    static volatile long sBlockUntil;
    private static BtListener sBt;
    static volatile HfDeviceBTCMManager sBtcm;
    static volatile Object sCp;
    static volatile boolean sCpClient;
    static volatile boolean sCpConnected;
    private static int sCpFail;
    private static int sCpSent;
    private static Handler sCpTx;
    static volatile boolean sCpWireless;
    private static Handler sHandler;
    static volatile IIap2Service sIap2;
    static volatile boolean sKeptLogged;
    static volatile String sLastBtId;
    static long sLastReset;
    static volatile boolean sLockLogged;
    private static Method sNativeSend;
    static long sResetWindow;
    static int sResets;
    static volatile long sSendingSince;
    static volatile boolean sSession;
    static volatile boolean sShutTest;
    private static int sSppRound;
    static volatile long sTroubleAt;
    private static TxListener sTx;
    static volatile int sTxGen;
    static volatile boolean sUsb;
    private static final ArrayList<byte[]> sPendingIn = new ArrayList<>();
    static volatile long sAaWaitUntil = -1;
    static volatile long sUsbWaitUntil = -1;
    static final LinkedHashSet<String> sA2dpOff = new LinkedHashSet<>();

    static /* synthetic */ int access$408() {
        int i = sCpSent;
        sCpSent = i + COMPONENT_USB;
        return i;
    }

    static /* synthetic */ int access$508() {
        int i = sCpFail;
        sCpFail = i + COMPONENT_USB;
        return i;
    }

    private Bridge() {
    }

    static void log(String str) {
        Dipo.log("bridge: " + str);
    }

    static void error(String str, Throwable th) {
        Dipo.error("bridge: " + str, th);
    }

    static void onBtcmReady(HfDeviceBTCMManager hfDeviceBTCMManager) {
        if (hfDeviceBTCMManager == null) {
            return;
        }
        try {
            sBtcm = hfDeviceBTCMManager;
            synchronized (Bridge.class) {
                if (sBt == null) {
                    sBt = new BtListener();
                }
            }
            hfDeviceBTCMManager.registerHfDeviceStatusListener(sBt);
            log("BTCM listener registered");
            publishOrder(hfDeviceBTCMManager);
            BluetoothDevice IbtcmGetHfpConnectedDevice = hfDeviceBTCMManager.IbtcmGetHfpConnectedDevice();
            if (IbtcmGetHfpConnectedDevice == null || !isApple(IbtcmGetHfpConnectedDevice)) {
                return;
            }
            scheduleSppConnect(IbtcmGetHfpConnectedDevice.getAddress());
        } catch (Throwable th) {
            error("onBtcmReady", th);
        }
    }

    static boolean isOurs(Object obj) {
        return obj != null && obj == sBt;
    }

    static void onIap2Bound(IIap2Service iIap2Service) {
        if (iIap2Service == null) {
            return;
        }
        try {
            sIap2 = iIap2Service;
            synchronized (Bridge.class) {
                if (sTx == null) {
                    sTx = new TxListener();
                }
            }
            Iap2ListenerInfo iap2ListenerInfo = new Iap2ListenerInfo();
            iap2ListenerInfo.onSetSupportType(3072);
            iap2ListenerInfo.onSetListenerName("CPWL_BT");
            log("Iap2SvcInit(CPWL_BT, 0xc00) = " + iIap2Service.Iap2SvcInit(sTx, iap2ListenerInfo));
        } catch (Throwable th) {
            error("onIap2Bound", th);
        }
    }

    static boolean enabled() {
        return !"0".equals(prop("persist.evl.cpwl.enable", "1"));
    }

    static String prop(String str, String str2) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, str2);
        } catch (Throwable unused) {
            return str2;
        }
    }

    static synchronized Handler handler() {
        Handler handler;
        synchronized (Bridge.class) {
            if (sHandler == null) {
                HandlerThread handlerThread = new HandlerThread("hmgapi-cpwl");
                handlerThread.start();
                sHandler = new Handler(handlerThread.getLooper());
            }
            handler = sHandler;
        }
        return handler;
    }

    static boolean isApple(BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice == null) {
            return false;
        }
        try {
            Object invoke = BluetoothDevice.class.getMethod("getVendor", null).invoke(bluetoothDevice, null);
            if (invoke instanceof Integer) {
                return ((Integer) invoke).intValue() == APPLE_VENDOR_ID;
            }
        } catch (Throwable unused) {
        }
        try {
            String name = bluetoothDevice.getName();
            if (name == null) {
                return false;
            }
            if (!name.contains("iPhone")) {
                if (!name.contains("iPad")) {
                    return false;
                }
            }
            return true;
        } catch (Throwable unused2) {
            return false;
        }
    }

    static void scheduleSppConnect(String str) {
        int i;
        if (str == null || !enabled() || sUsb || sSession || sCpWireless) {
            return;
        }
        if (blocked()) {
            log("SPP connect for " + str + " held back (switched to another phone / Android Auto)");
            return;
        }
        synchronized (Bridge.class) {
            i = sSppRound + COMPONENT_USB;
            sSppRound = i;
        }
        sppTry(str, i, 0, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void sppTry(final String str, final int i, final int i2, long j) {
        handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.1
            @Override // java.lang.Runnable
            public void run() {
                String str2;
                try {
                    synchronized (Bridge.class) {
                        if (i != Bridge.sSppRound) {
                            return;
                        }
                        HfDeviceBTCMManager hfDeviceBTCMManager = Bridge.sBtcm;
                        if (hfDeviceBTCMManager != null && !Bridge.sUsb && !Bridge.sSession && !Bridge.sCpWireless && !Bridge.sCpClient && Bridge.enabled()) {
                            if (hfDeviceBTCMManager.IbtcmIsSppConnectedDevice(str)) {
                                StringBuilder sb = new StringBuilder("SPP already up for ");
                                sb.append(str);
                                sb.append(Bridge.blocked() ? "" : ": CarPlay starts");
                                Bridge.log(sb.toString());
                                if (Bridge.blocked()) {
                                    return;
                                }
                                Bridge.onSppUp(str);
                                return;
                            }
                            if (i2 > 0 && !Bridge.hfpUp(hfDeviceBTCMManager, str)) {
                                Bridge.log("SPP retry ended: the phone's Bluetooth is gone");
                                return;
                            }
                            if (i2 >= 3) {
                                Bridge.log("SPP not up after " + i2 + " tries, waiting for the next Bluetooth connection");
                                return;
                            }
                            boolean IbtcmSppConnect = hfDeviceBTCMManager.IbtcmSppConnect(str);
                            StringBuilder sb2 = new StringBuilder("IbtcmSppConnect(");
                            sb2.append(str);
                            sb2.append(") = ");
                            sb2.append(IbtcmSppConnect);
                            if (i2 > 0) {
                                str2 = " (try " + (i2 + Bridge.COMPONENT_USB) + ")";
                            } else {
                                str2 = "";
                            }
                            sb2.append(str2);
                            Bridge.log(sb2.toString());
                            Bridge.sppTry(str, i, i2 + Bridge.COMPONENT_USB, IbtcmSppConnect ? PhoneBar.RESEND_MS : Bridge.SPP_RETRY_MS);
                        }
                    }
                } catch (Throwable th) {
                    Bridge.error("sppConnect", th);
                }
            }
        }, j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean hfpUp(HfDeviceBTCMManager hfDeviceBTCMManager, String str) {
        try {
            BluetoothDevice IbtcmGetHfpConnectedDevice = hfDeviceBTCMManager.IbtcmGetHfpConnectedDevice();
            if (IbtcmGetHfpConnectedDevice != null) {
                if (str.equals(IbtcmGetHfpConnectedDevice.getAddress())) {
                    return true;
                }
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    static void onSppUp(final String str) {
        if (str == null || sSession) {
            return;
        }
        sAddr = str;
        if (sCpClient || sCpWireless || !enabled() || sUsb) {
            return;
        }
        if (blocked()) {
            log("BT CarPlay for " + str + " held back (switched to another phone / Android Auto)");
            return;
        }
        if (waitForUsb(str) || waitForAa(str)) {
            return;
        }
        sSession = true;
        handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Context context2 = Bridge.context;
                    if (context2 == null) {
                        Bridge.log("no context, cannot start session");
                        Bridge.sSession = false;
                        return;
                    }
                    Bridge.ensureHotspot(context2);
                    Bridge.switchedFromAa(context2);
                    Intent intent = new Intent(Bridge.ACTION_ATTACH);
                    intent.setPackage(Bridge.IAP2_PKG);
                    intent.addFlags(268435456);
                    intent.putExtra("component", Bridge.COMPONENT_BT_CARPLAY);
                    intent.putExtra("serial", str);
                    context2.sendBroadcast(intent);
                    Bridge.log("BT_ATTACHED sent for " + str);
                } catch (Throwable th) {
                    Bridge.sSession = false;
                    Bridge.error("onSppUp", th);
                }
            }
        });
    }

    static void onUsbGone() {
        final String str = sAddr;
        if (str == null || sSession) {
            return;
        }
        handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    HfDeviceBTCMManager hfDeviceBTCMManager = Bridge.sBtcm;
                    if (hfDeviceBTCMManager == null || Bridge.sUsb || Bridge.sSession || !str.equals(Bridge.sAddr) || !hfDeviceBTCMManager.IbtcmIsSppConnectedDevice(str)) {
                        return;
                    }
                    Bridge.onSppUp(str);
                } catch (Throwable th) {
                    Bridge.error("onUsbGone", th);
                }
            }
        }, 3000L);
    }

    static void channelAlive() {
        sAliveAt = SystemClock.elapsedRealtime();
        if (sTroubleAt != 0) {
            log("CarPlay channel back, session kept");
            sTroubleAt = 0L;
        }
        sKeptLogged = false;
    }

    static boolean channelDead(long j, final String str) {
        if (sTroubleAt == 0 || sTroubleAt < sAliveAt) {
            sTroubleAt = j;
        }
        long max = j - Math.max(sAliveAt, 0L);
        if (sAliveAt == 0 || max >= CHANNEL_DEAD_MS) {
            return true;
        }
        if (sKeptLogged) {
            return false;
        }
        sKeptLogged = true;
        log("CarPlay session kept (" + str + "): last iAP2 send " + (max / 1000) + " s ago, reconnect only after 60 s without one");
        final long j2 = sTroubleAt;
        handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.4
            @Override // java.lang.Runnable
            public void run() {
                if (!Bridge.sCpWireless || Bridge.sTroubleAt != j2 || Bridge.sAliveAt >= j2) {
                    Bridge.sKeptLogged = false;
                    return;
                }
                Bridge.resetSession(str + ", channel dead");
            }
        }, ((sAliveAt + CHANNEL_DEAD_MS) - j) + 500);
        return false;
    }

    static void installReset(Context context2) {
        try {
            context2.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.dipo.Bridge.5
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context3, Intent intent) {
                    if ("1".equals(intent.getStringExtra("shut"))) {
                        Bridge.sShutTest = true;
                    }
                    Bridge.resetSession(String.valueOf(intent.getStringExtra("why")));
                }
            }, new IntentFilter("cs.evlink.cpwl.CP_RESET"), "android.permission.BLUETOOTH_PRIVILEGED", null);
            context2.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.dipo.Bridge.6
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context3, Intent intent) {
                    Bridge.switchAway(String.valueOf(intent.getStringExtra("to")));
                }
            }, new IntentFilter("cs.evlink.cpwl.CP_SWITCH"), "android.permission.BLUETOOTH_PRIVILEGED", null);
            context2.registerReceiver(new BroadcastReceiver() { // from class: hmgapi.mods.wireless.dipo.Bridge.7
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context3, Intent intent) {
                    Bridge.handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Bridge.afterAa();
                        }
                    }, 1500L);
                }
            }, new IntentFilter("cs.evlink.cpwl.AA_ENDED"), "android.permission.BLUETOOTH_PRIVILEGED", null);
        } catch (Throwable th) {
            error("installReset", th);
        }
    }

    static void afterAa() {
        Object obj;
        try {
            if (!"0".equals(prop("sys.evl.acc", "1")) && !sSession && !sCpWireless && !sUsb && !blocked()) {
                HfDeviceBTCMManager hfDeviceBTCMManager = sBtcm;
                String str = sAddr;
                if (hfDeviceBTCMManager != null && str != null) {
                    sAaWaitUntil = 0L;
                    if (hfDeviceBTCMManager.IbtcmIsSppConnectedDevice(str)) {
                        log("Android Auto ended: CarPlay for " + str + " starts");
                        onSppUp(str);
                        return;
                    }
                    if (hfpUp(hfDeviceBTCMManager, str)) {
                        log("Android Auto ended: SPP asked for " + str);
                        scheduleSppConnect(str);
                        return;
                    }
                    try {
                        obj = hfDeviceBTCMManager.getClass().getMethod("IbtcmConnect", String.class).invoke(hfDeviceBTCMManager, str);
                    } catch (NoSuchMethodException unused) {
                        obj = null;
                    }
                    log("Android Auto ended: phone Bluetooth asked back for " + str + " (" + obj + ")");
                }
            }
        } catch (Throwable th) {
            error("afterAa", th);
        }
    }

    static boolean blocked() {
        if ("1".equals(prop("sys.evl.aa", "0"))) {
            sAaSinceSwitch = true;
            return true;
        }
        if (sAaSinceSwitch) {
            sAaSinceSwitch = false;
            sBlockUntil = 0L;
            try {
                Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "sys.evl.cphold", "0");
            } catch (Throwable unused) {
            }
        }
        return SystemClock.elapsedRealtime() < sBlockUntil;
    }

    static void publishOrder(HfDeviceBTCMManager hfDeviceBTCMManager) {
        try {
            String str = (String) hfDeviceBTCMManager.getClass().getMethod("IbtcmGetAutoConnectionPriorityOrder", null).invoke(hfDeviceBTCMManager, null);
            if (str == null) {
                return;
            }
            Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "sys.evl.order", str.length() > 91 ? str.substring(0, 91) : str);
            log("device list order: " + str);
        } catch (Throwable th) {
            log("device list order not readable: " + th);
        }
    }

    static boolean aaFirst(String str) {
        String prop = prop("persist.sys.evl.aaaddr", "");
        try {
            HfDeviceBTCMManager hfDeviceBTCMManager = sBtcm;
            String str2 = null;
            if (hfDeviceBTCMManager != null) {
                str2 = (String) hfDeviceBTCMManager.getClass().getMethod("IbtcmGetAutoConnectionPriorityOrder", null).invoke(hfDeviceBTCMManager, null);
            }
            if (str2 != null && prop.length() >= 17) {
                String[] split = str2.split(";");
                int length = split.length;
                for (int i = 0; i < length; i += COMPONENT_USB) {
                    String trim = split[i].trim();
                    if (trim.length() >= 17) {
                        boolean equalsIgnoreCase = trim.equalsIgnoreCase(prop);
                        StringBuilder sb = new StringBuilder();
                        sb.append("start-up choice by the device list: first ");
                        sb.append(trim);
                        sb.append(equalsIgnoreCase ? " (Android Auto phone)" : "");
                        log(sb.toString());
                        if (equalsIgnoreCase) {
                            if (!trim.equalsIgnoreCase(str)) {
                                return true;
                            }
                        }
                        return false;
                    }
                }
            }
        } catch (Throwable th) {
            log("device list order not readable: " + th);
        }
        return "aa".equals(prop("persist.sys.evl.lastpp", ""));
    }

    static long usbWaitMs() {
        try {
            return Math.max(0, Math.min(300, Dipo.mod.settingInt("usb_carplay_wait", 90))) * 1000;
        } catch (Throwable unused) {
            return SWITCH_BLOCK_MS;
        }
    }

    static boolean usbFirstOn() {
        try {
            return Dipo.mod.settingBoolean("usb_carplay_first", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    static String readSmall(String str) {
        String str2 = "";
        BufferedReader bufferedReader = null;
        try {
            BufferedReader bufferedReader2 = new BufferedReader(new FileReader(str));
            try {
                String readLine = bufferedReader2.readLine();
                if (readLine != null) {
                    str2 = readLine.trim().toLowerCase(Locale.US);
                }
                try {
                    bufferedReader2.close();
                } catch (Throwable unused) {
                }
                return str2;
            } catch (Throwable unused2) {
                bufferedReader = bufferedReader2;
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable unused3) {
                    }
                }
                return "";
            }
        } catch (Throwable unused4) {
            return "";
        }
    }

    static boolean usbDevice() {
        String prop = prop("sys.usb.config", "");
        if (prop.contains("iap2") || prop.contains("carplay")) {
            return true;
        }
        File[] listFiles = new File("/sys/bus/usb/devices").listFiles();
        if (listFiles != null) {
            int length = listFiles.length;
            for (int i = 0; i < length; i += COMPONENT_USB) {
                File file = listFiles[i];
                String readSmall = readSmall(file.getPath() + "/idVendor");
                if (!readSmall.equals("05ac")) {
                    if (readSmall.equals("18d1")) {
                        if (readSmall(file.getPath() + "/idProduct").startsWith("2d0")) {
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }

    static boolean usbSession() {
        return sUsb || "1".equals(prop("sys.evl.cp", "0")) || "1".equals(prop("sys.evl.aa", "0"));
    }

    static boolean waitForUsb(final String str) {
        if (sUsbWaitUntil == 0) {
            return false;
        }
        long elapsedRealtime = SystemClock.elapsedRealtime();
        long usbWaitMs = usbWaitMs();
        if (sUsbWaitUntil != -1) {
            return true;
        }
        boolean usbDevice = usbDevice();
        boolean equals = "1".equals(prop("persist.sys.evl.usbpp", "0"));
        if (!usbFirstOn() || elapsedRealtime >= usbWaitMs || (!usbDevice && !equals)) {
            sUsbWaitUntil = 0L;
            return false;
        }
        sUsbWaitUntil = usbWaitMs;
        StringBuilder sb = new StringBuilder("USB projection first (");
        sb.append(usbDevice ? "device on the port" : "last projection over USB");
        sb.append("): wireless CarPlay for ");
        sb.append(str);
        sb.append(" waits up to ");
        sb.append((usbWaitMs - elapsedRealtime) / 1000);
        sb.append(" s");
        log(sb.toString());
        handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.8
            @Override // java.lang.Runnable
            public void run() {
                if (Bridge.sUsbWaitUntil == 0) {
                    return;
                }
                if (Bridge.usbSession()) {
                    Bridge.sUsbWaitUntil = 0L;
                    Bridge.log("USB projection came first: wireless CarPlay stays off (Bluetooth stays connected)");
                    return;
                }
                if (SystemClock.elapsedRealtime() < Bridge.sUsbWaitUntil && Bridge.usbFirstOn()) {
                    Bridge.handler().postDelayed(this, 2000L);
                    return;
                }
                Bridge.sUsbWaitUntil = 0L;
                String str2 = Bridge.sAddr != null ? Bridge.sAddr : str;
                Bridge.log("no USB projection by " + (SystemClock.elapsedRealtime() / 1000) + " s: wireless CarPlay goes on for " + str2);
                Bridge.onSppUp(str2);
            }
        }, 2000L);
        return true;
    }

    static boolean waitForAa(final String str) {
        if (sAaWaitUntil != 0 && aaFirst(str)) {
            long elapsedRealtime = SystemClock.elapsedRealtime();
            if (sAaWaitUntil == -1 && elapsedRealtime > BOOT_PREF_MS) {
                sAaWaitUntil = 0L;
                return false;
            }
            if (sAaWaitUntil == -1) {
                sAaWaitUntil = elapsedRealtime + LAST_AA_WAIT_MS;
                log("last projection was Android Auto: CarPlay for " + str + " waits up to 30 s for it");
                handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.9
                    @Override // java.lang.Runnable
                    public void run() {
                        Bridge.sAaWaitUntil = 0L;
                        if ("1".equals(Bridge.prop("sys.evl.aa", "0"))) {
                            Bridge.log("Android Auto came first: CarPlay stays held back");
                            return;
                        }
                        Bridge.log("Android Auto did not come: CarPlay goes on for " + str);
                        Bridge.onSppUp(str);
                    }
                }, LAST_AA_WAIT_MS);
            }
            if (elapsedRealtime < sAaWaitUntil) {
                return true;
            }
        }
        return false;
    }

    static void switchedFromAa(Context context2) {
        try {
            if ("aa".equals(prop("persist.sys.evl.lastpp", ""))) {
                long elapsedRealtime = SystemClock.elapsedRealtime();
                if (elapsedRealtime < BOOT_PREF_MS) {
                    return;
                }
                String prop = prop("sys.evl.cpreset", "");
                if (prop.length() <= 0 || elapsedRealtime - Long.parseLong(prop) >= CHANNEL_DEAD_MS) {
                    String[] strArr = {"Audio", "Screen"};
                    for (int i = 0; i < 2; i += COMPONENT_USB) {
                        FileOutputStream fileOutputStream = new FileOutputStream(new File(context2.getFilesDir(), strArr[i]));
                        try {
                            fileOutputStream.write(84);
                            fileOutputStream.close();
                        } catch (Throwable th) {
                            fileOutputStream.close();
                            throw th;
                        }
                    }
                    log("switched from Android Auto: the iPhone takes screen and audio (last-mode T)");
                }
            }
        } catch (Throwable th2) {
            error("switchedFromAa", th2);
        }
    }

    static void switchAway(String str) {
        sBlockUntil = SystemClock.elapsedRealtime() + SWITCH_BLOCK_MS;
        sAaSinceSwitch = false;
        try {
            Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "sys.evl.cphold", String.valueOf(sBlockUntil));
        } catch (Throwable unused) {
        }
        final Object obj = sCp;
        log("switch to another phone (" + str + "): CarPlay ends, this iPhone held back 90 s");
        if (obj == null || !sCpWireless) {
            return;
        }
        sTxGen += COMPONENT_USB;
        sSendingSince = 0L;
        handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.10
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Method method = null;
                    for (Class<?> cls = obj.getClass(); cls != null && method == null; cls = cls.getSuperclass()) {
                        try {
                            method = cls.getDeclaredMethod("TccCarPlayNativeMethod_DisconnectCarPlay", null);
                        } catch (NoSuchMethodException unused2) {
                        }
                    }
                    if (method == null) {
                        Bridge.log("switch: DisconnectCarPlay not found");
                        return;
                    }
                    method.setAccessible(true);
                    Bridge.log("switch: CarPlay session closed, result " + method.invoke(obj, null));
                } catch (Throwable th) {
                    Bridge.error("switch", th);
                }
            }
        });
    }

    static synchronized void resetSession(String str) {
        final Object obj;
        long elapsedRealtime;
        synchronized (Bridge.class) {
            obj = sCp;
            elapsedRealtime = SystemClock.elapsedRealtime();
            if (obj != null && sCpWireless) {
                if ("0".equals(prop("sys.evl.acc", "1"))) {
                    if (!sLockLogged) {
                        sLockLogged = true;
                        log("CarPlay reconnect asked (" + str + ") with the car off, left alone");
                    }
                    return;
                }
                if (sShutTest || channelDead(elapsedRealtime, str)) {
                    if (elapsedRealtime - sResetWindow > RESET_WINDOW_MS) {
                        sResetWindow = elapsedRealtime;
                        sResets = 0;
                    }
                    long j = sLastReset;
                    long j2 = 0;
                    if ((j != 0 && elapsedRealtime - j < RESET_GAP_MS) || sResets >= 3) {
                        if (!sLockLogged) {
                            sLockLogged = true;
                            log("CarPlay reconnect asked again too soon (" + str + ", " + sResets + " in this window), waiting");
                        }
                        return;
                    }
                    sLockLogged = false;
                    sResets += COMPONENT_USB;
                    sLastReset = elapsedRealtime;
                    try {
                        Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "sys.evl.cpreset", String.valueOf(elapsedRealtime));
                    } catch (Throwable unused) {
                    }
                    sTxGen += COMPONENT_USB;
                    sSendingSince = 0L;
                    final String str2 = sAddr;
                    handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.11
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                Method method = null;
                                for (Class<?> cls = obj.getClass(); cls != null && method == null; cls = cls.getSuperclass()) {
                                    try {
                                        method = cls.getDeclaredMethod("TccCarPlayNativeMethod_DisconnectCarPlay", null);
                                    } catch (NoSuchMethodException unused2) {
                                    }
                                }
                                if (method == null) {
                                    Bridge.log("CarPlay reconnect: DisconnectCarPlay not found");
                                    return;
                                }
                                method.setAccessible(true);
                                Bridge.log("CarPlay session closed for reconnect, result " + method.invoke(obj, null));
                            } catch (Throwable th) {
                                Bridge.error("CarPlay reconnect", th);
                            }
                        }
                    });
                    log("CarPlay session reconnect (" + str + ")");
                    noteLibLog();
                    if (!sShutTest) {
                        j2 = 1500;
                    }
                    sShutTest = false;
                    handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.12
                        @Override // java.lang.Runnable
                        public void run() {
                            if (Bridge.sCpWireless) {
                                Bridge.shutPhoneSockets("reconnect");
                            }
                        }
                    }, j2);
                    final long elapsedRealtime2 = SystemClock.elapsedRealtime() + 45000;
                    handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.13
                        @Override // java.lang.Runnable
                        public void run() {
                            Object obj2;
                            try {
                                HfDeviceBTCMManager hfDeviceBTCMManager = Bridge.sBtcm;
                                if (Bridge.sCpWireless && !Bridge.sUsb && SystemClock.elapsedRealtime() < elapsedRealtime2) {
                                    Bridge.handler().postDelayed(this, 2000L);
                                    return;
                                }
                                if (str2 != null && hfDeviceBTCMManager != null && !Bridge.sSession && !Bridge.sCpWireless && !Bridge.sUsb) {
                                    if (hfDeviceBTCMManager.IbtcmIsSppConnectedDevice(str2)) {
                                        Bridge.onSppUp(str2);
                                        return;
                                    }
                                    if (Bridge.hfpUp(hfDeviceBTCMManager, str2)) {
                                        Bridge.scheduleSppConnect(str2);
                                        return;
                                    }
                                    try {
                                        obj2 = hfDeviceBTCMManager.getClass().getMethod("IbtcmConnect", String.class).invoke(hfDeviceBTCMManager, str2);
                                    } catch (NoSuchMethodException unused2) {
                                        Bridge.log("CarPlay reconnect: no IbtcmConnect on this build");
                                        obj2 = null;
                                    }
                                    Bridge.log("CarPlay reconnect: phone Bluetooth asked back (" + obj2 + ")");
                                    return;
                                }
                                Bridge.log("CarPlay reconnect: Bluetooth check skipped (session " + Bridge.sSession + ", wireless " + Bridge.sCpWireless + ")");
                            } catch (Throwable th) {
                                Bridge.error("CarPlay reconnect bluetooth", th);
                            }
                        }
                    }, 3000L);
                    return;
                }
                return;
            }
            log("CarPlay reconnect asked (" + str + "), no wireless session");
        }
    }

    static void noteLibLog() {
        new Thread(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.14
            @Override // java.lang.Runnable
            public void run() {
                try {
                    java.lang.Process exec = Runtime.getRuntime().exec(new String[]{"logcat", "-d", "-v", "time", "-t", "1500"});
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(exec.getInputStream()));
                    ArrayList arrayList = new ArrayList();
                    while (true) {
                        try {
                            String readLine = bufferedReader.readLine();
                            if (readLine == null) {
                                break;
                            }
                            if (!readLine.contains("HMG-API") && (readLine.contains("###") || readLine.contains("AirPlay") || readLine.contains("Waking") || readLine.contains("KeepAlive") || readLine.contains("keepAlive") || readLine.contains("HTTPMessage") || readLine.contains("CarPlay") || readLine.contains("iAP2"))) {
                                if (readLine.length() > 220) {
                                    readLine = readLine.substring(0, 220);
                                }
                                arrayList.add(readLine);
                                if (arrayList.size() > 60) {
                                    arrayList.remove(0);
                                }
                            }
                        } catch (Throwable th) {
                            bufferedReader.close();
                            exec.destroy();
                            throw th;
                        }
                    }
                    bufferedReader.close();
                    exec.destroy();
                    Bridge.log("CarPlay reconnect: " + arrayList.size() + " CarPlay library line(s) before it");
                    Iterator it = arrayList.iterator();
                    while (it.hasNext()) {
                        Bridge.log("  lib: " + ((String) it.next()));
                    }
                } catch (Throwable th2) {
                    Bridge.error("noteLibLog", th2);
                }
            }
        }, "hmgapi-cp-liblog").start();
    }

    /* JADX WARN: Removed duplicated region for block: B:86:0x0241 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static void shutPhoneSockets(String str) {
        Method method;
        BufferedReader bufferedReader;
        boolean isPrivateHex;
        try {
            new HashSet();
            Object obj = Class.forName("libcore.io.Libcore").getField("os").get(null);
            int i = 0;
            int i2 = COMPONENT_USB;
            try {
                method = obj.getClass().getMethod("readlink", String.class);
            } catch (NoSuchMethodException unused) {
                method = null;
            }
            HashMap hashMap = new HashMap();
            if (method != null) {
                String[] list = new File("/proc/self/fd").list();
                if (list != null) {
                    int length = list.length;
                    for (int i3 = 0; i3 < length; i3 += COMPONENT_USB) {
                        String str2 = list[i3];
                        try {
                            String str3 = (String) method.invoke(obj, "/proc/self/fd/" + str2);
                            if (str3 != null && str3.startsWith("socket:[")) {
                                hashMap.put(str3.substring(8, str3.length() - COMPONENT_USB), Integer.valueOf(str2));
                            }
                        } catch (Throwable unused2) {
                        }
                    }
                }
            } else {
                java.lang.Process exec = Runtime.getRuntime().exec(new String[]{"ls", "-l", "/proc/" + Process.myPid() + "/fd"});
                BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(exec.getInputStream()));
                while (true) {
                    try {
                        String readLine = bufferedReader2.readLine();
                        if (readLine == null) {
                            break;
                        }
                        int indexOf = readLine.indexOf(" -> socket:[");
                        if (indexOf >= 0) {
                            String trim = readLine.substring(0, indexOf).trim();
                            try {
                                hashMap.put(readLine.substring(indexOf + 12, readLine.indexOf(93, indexOf)), Integer.valueOf(trim.substring(trim.lastIndexOf(32) + COMPONENT_USB)));
                            } catch (NumberFormatException unused3) {
                            }
                        }
                    } finally {
                        bufferedReader2.close();
                        exec.destroy();
                    }
                }
            }
            TreeMap treeMap = new TreeMap();
            String[] strArr = {"/proc/self/net/tcp6", "/proc/self/net/tcp"};
            int i4 = 0;
            int i5 = 0;
            int i6 = 0;
            int i7 = 0;
            while (i4 < 2) {
                String str4 = strArr[i4];
                Throwable th = null;
                try {
                    bufferedReader = new BufferedReader(new FileReader(str4));
                    try {
                        bufferedReader.readLine();
                        while (true) {
                            String readLine2 = bufferedReader.readLine();
                            if (readLine2 == null) {
                                break;
                            }
                            String[] split = readLine2.trim().split(" +");
                            if (split.length >= 10) {
                                String str5 = split[2];
                                String substring = str5.substring(i, str5.indexOf(58));
                                if (str4.endsWith("6")) {
                                    if (!substring.startsWith("000080FE") && (!substring.startsWith("0000000000000000FFFF0000") || !isPrivateHex(substring.substring(NOTI_TRANSPORT_IDENTIFIER)))) {
                                        isPrivateHex = false;
                                    } else {
                                        isPrivateHex = true;
                                    }
                                } else {
                                    isPrivateHex = isPrivateHex(substring);
                                }
                                if (isPrivateHex) {
                                    i6 += COMPONENT_USB;
                                    Integer num = (Integer) treeMap.get(split[3]);
                                    treeMap.put(split[3], Integer.valueOf(num == null ? COMPONENT_USB : num.intValue() + i2));
                                    if ("01".equals(split[3]) || "08".equals(split[3])) {
                                        Integer num2 = (Integer) hashMap.get(split[9]);
                                        if (num2 == null) {
                                            i7 += COMPONENT_USB;
                                        } else {
                                            FileDescriptor fileDescriptor = new FileDescriptor();
                                            try {
                                                Class[] clsArr = new Class[i2];
                                                clsArr[0] = Integer.TYPE;
                                                Method method2 = FileDescriptor.class.getMethod("setInt$", clsArr);
                                                num2.intValue();
                                                Object[] objArr = new Object[i2];
                                                objArr[0] = num2;
                                                method2.invoke(fileDescriptor, objArr);
                                                try {
                                                    obj.getClass().getMethod("shutdown", FileDescriptor.class, Integer.TYPE).invoke(obj, fileDescriptor, Integer.valueOf(Class.forName("libcore.io.OsConstants").getField("SHUT_RDWR").getInt(null)));
                                                    i5 += COMPONENT_USB;
                                                    i = 0;
                                                    i2 = COMPONENT_USB;
                                                } catch (Throwable thInner) {
                                                    th = thInner;
                                                    try {
                                                        log("phone sockets " + str4 + ": " + th);
                                                        if (bufferedReader == null) {
                                                            i4 += COMPONENT_USB;
                                                            i = 0;
                                                            i2 = COMPONENT_USB;
                                                        }
                                                        bufferedReader.close();
                                                        i4 += COMPONENT_USB;
                                                        i = 0;
                                                        i2 = COMPONENT_USB;
                                                    } catch (Throwable th2) {
                                                        if (bufferedReader != null) {
                                                            try {
                                                                bufferedReader.close();
                                                            } catch (Throwable unused4) {
                                                            }
                                                        }
                                                        throw th2;
                                                    }
                                                }
                                            } catch (Throwable th3) {
                                                th = th3;
                                                log("phone sockets " + str4 + ": " + th);
                                                if (bufferedReader == null) {
                                                }
                                                bufferedReader.close();
                                                i4 += COMPONENT_USB;
                                                i = 0;
                                                i2 = COMPONENT_USB;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Throwable th4) {
                        th = th4;
                    }
                } catch (Throwable th5) {
                    th = th5;
                    bufferedReader = null;
                }
                try {
                    bufferedReader.close();
                } catch (Throwable unused5) {
                }
                i4 += COMPONENT_USB;
                i = 0;
                i2 = COMPONENT_USB;
            }
            log("CarPlay " + str + ": " + i5 + " TCP connection(s) to the phone shut down so the session can end (phone sockets " + i6 + " by state " + treeMap + ", " + i7 + " not in this process)");
        } catch (Throwable th6) {
            error("shutPhoneSockets", th6);
        }
    }

    static boolean isPrivateHex(String str) {
        try {
            long parseLong = Long.parseLong(str, 16);
            int i = (int) (parseLong & 255);
            int i2 = (int) ((parseLong >> 8) & 255);
            if (i == 10) {
                return true;
            }
            if (i == 192 && i2 == 168) {
                return true;
            }
            return i == 172 && i2 >= 16 && i2 < 32;
        } catch (Throwable unused) {
            return false;
        }
    }

    static void onCpSessionCreated(final Object obj) {
        if (obj != null) {
            sCp = obj;
        }
        log("CarPlay session created (usb=" + sUsb + " btAddr=" + sAddr + ")");
        if (!sUsb && blocked() && obj != null) {
            handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.15
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Method method = null;
                        for (Class<?> cls = obj.getClass(); cls != null && method == null; cls = cls.getSuperclass()) {
                            try {
                                method = cls.getDeclaredMethod("TccCarPlayNativeMethod_DisconnectCarPlay", null);
                            } catch (NoSuchMethodException unused) {
                            }
                        }
                        if (method == null) {
                            return;
                        }
                        method.setAccessible(true);
                        Bridge.log("CarPlay session from the held-back iPhone ended at once, result " + method.invoke(obj, null));
                    } catch (Throwable th) {
                        Bridge.error("held-back session", th);
                    }
                }
            });
        } else {
            if (!"created".equals(prop("persist.evl.cpwl.handover", "data")) || sUsb || sAddr == null) {
                return;
            }
            startCpClient("session created");
        }
    }

    static void onCpSessionStarted(int i) {
        sCpWireless = i == COMPONENT_USB && !sUsb;
        try {
            Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "sys.evl.cpaddr", sAddr == null ? "" : sAddr);
            if (sCpWireless || sUsb) {
                Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "persist.sys.evl.lastpp", "cp");
            }
            if (sCpWireless && sAddr != null) {
                Class.forName("android.os.SystemProperties").getMethod("set", String.class, String.class).invoke(null, "persist.sys.evl.cpphone", sAddr);
            }
        } catch (Throwable unused) {
        }
        log("CarPlay session started transport=" + i + " wireless=" + sCpWireless);
        if (sCpWireless) {
            sTroubleAt = 0L;
            sKeptLogged = false;
            sAliveAt = SystemClock.elapsedRealtime();
            a2dpGuard();
        }
    }

    static boolean otherPhone(String str, String str2) {
        if (str == null || str.length() <= 0) {
            return false;
        }
        if (str2 == null) {
            str2 = "";
        }
        return !str.equalsIgnoreCase(str2);
    }

    static void a2dpGuard() {
        if (sA2dpLoop) {
            return;
        }
        sA2dpLoop = true;
        handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.16
            @Override // java.lang.Runnable
            public void run() {
                if (!Bridge.sCpWireless) {
                    Bridge.sA2dpLoop = false;
                    return;
                }
                try {
                    HfDeviceBTCMManager hfDeviceBTCMManager = Bridge.sBtcm;
                    if (hfDeviceBTCMManager != null) {
                        String[] strArr = {"IbtcmGetA2dpConnectedDevice1", "IbtcmGetA2dpConnectedDevice2"};
                        for (int i = 0; i < 2; i += Bridge.COMPONENT_USB) {
                            String str = null;
                            BluetoothDevice bluetoothDevice = (BluetoothDevice) hfDeviceBTCMManager.getClass().getMethod(strArr[i], null).invoke(hfDeviceBTCMManager, null);
                            if (bluetoothDevice != null) {
                                str = bluetoothDevice.getAddress();
                            }
                            if (Bridge.otherPhone(str, Bridge.sAddr)) {
                                Object invoke = hfDeviceBTCMManager.getClass().getMethod("IbtcmOnlyA2dpDisconnect", String.class).invoke(hfDeviceBTCMManager, str);
                                synchronized (Bridge.sA2dpOff) {
                                    Bridge.sA2dpOff.add(str);
                                }
                                Bridge.log("wireless CarPlay up: Bluetooth audio of the other phone " + str + " disconnected (hands-free kept) = " + invoke);
                            }
                        }
                    }
                } catch (Throwable th) {
                    Bridge.error("a2dpGuard", th);
                }
                Bridge.handler().postDelayed(this, PhoneBar.RESEND_MS);
            }
        });
    }

    static void a2dpRestoreLater() {
        handler().postDelayed(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.17
            @Override // java.lang.Runnable
            public void run() {
                String[] strArr;
                if (Bridge.sCpWireless) {
                    return;
                }
                synchronized (Bridge.sA2dpOff) {
                    strArr = (String[]) Bridge.sA2dpOff.toArray(new String[0]);
                    Bridge.sA2dpOff.clear();
                }
                HfDeviceBTCMManager hfDeviceBTCMManager = Bridge.sBtcm;
                if (hfDeviceBTCMManager == null) {
                    return;
                }
                int length = strArr.length;
                for (int i = 0; i < length; i += Bridge.COMPONENT_USB) {
                    String str = strArr[i];
                    try {
                        Bridge.log("CarPlay ended: Bluetooth audio of " + str + " connected again = " + hfDeviceBTCMManager.getClass().getMethod("IbtcmOnlyA2dpConnect", String.class).invoke(hfDeviceBTCMManager, str));
                    } catch (Throwable th) {
                        Bridge.error("a2dpRestore", th);
                    }
                }
            }
        }, 20000L);
    }

    static void onCpIapIn(Object obj, byte[] bArr, int i) {
        if (obj != null) {
            try {
                sCp = obj;
            } catch (Throwable th) {
                error("onCpIapIn", th);
                return;
            }
        }
        if (bArr != null && i > 0 && !sUsb) {
            if (i >= bArr.length) {
                i = bArr.length;
            }
            byte[] bArr2 = new byte[i];
            System.arraycopy(bArr, 0, bArr2, 0, i);
            if (!sCpClient) {
                startCpClient("iAP2 data from CarPlay channel");
            }
            IIap2Service iIap2Service = sIap2;
            if (sCpConnected && iIap2Service != null) {
                try {
                    flushPending(iIap2Service);
                    iIap2Service.Iap2SvcTransportReadDone(bArr2, i);
                } catch (Throwable th) {
                    error("onCpIapIn", th);
                }
            } else {
                ArrayList<byte[]> arrayList = sPendingIn;
                synchronized (arrayList) {
                    if (arrayList.size() < MAX_PENDING) {
                        arrayList.add(bArr2);
                    }
                }
            }
        }
    }

    static void onCpSessionFinalized(int i) {
        try {
            log("CarPlay session finalized type=" + i + " cpClient=" + sCpClient);
            boolean z = sCpClient;
            boolean z2 = sCpWireless;
            sCpWireless = false;
            sCpClient = false;
            sCpConnected = false;
            ArrayList<byte[]> arrayList = sPendingIn;
            synchronized (arrayList) {
                arrayList.clear();
            }
            if (z) {
                sendDetach();
            }
            if (z || z2) {
                onUsbGone();
            }
            if (z2) {
                a2dpRestoreLater();
            }
        } catch (Throwable th) {
            error("onCpSessionFinalized", th);
        }
    }

    static boolean dipoIgnoreDisconnect(int i) {
        boolean z = (sCpClient || sCpWireless) && (i == COMPONENT_BT_CARPLAY || i == COMPONENT_CARPLAY_CLIENT);
        if (z) {
            log("DiPO: ignoring iAP2 disconnect comp=" + i + " (wireless CarPlay up)");
        }
        return z;
    }

    static boolean dipoDropNoti(int i) {
        boolean z = sCpClient && (i == 0 || i == NOTI_TRANSPORT_IDENTIFIER);
        if (z) {
            log("DiPO: dropping iAP2 noti " + i + " from the CarPlay-channel session");
        }
        return z;
    }

    static void startCpClient(final String str) {
        if (sCpClient) {
            return;
        }
        sCpClient = true;
        sCpConnected = false;
        final String str2 = sAddr;
        handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.18
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Context context2 = Bridge.context;
                    if (context2 == null) {
                        return;
                    }
                    Intent intent = new Intent(Bridge.ACTION_ATTACH);
                    intent.setPackage(Bridge.IAP2_PKG);
                    intent.addFlags(268435456);
                    intent.putExtra("component", Bridge.COMPONENT_CARPLAY_CLIENT);
                    intent.putExtra("serial", str2);
                    context2.sendBroadcast(intent);
                    Bridge.log("iAP2 handover to CarPlay channel requested (" + str + ")");
                } catch (Throwable th) {
                    Bridge.error("startCpClient", th);
                }
            }
        });
    }

    static void onCpClientConnected() {
        sCpConnected = true;
        IIap2Service iIap2Service = sIap2;
        if (iIap2Service != null) {
            flushPending(iIap2Service);
        }
    }

    private static void flushPending(IIap2Service iIap2Service) {
        ArrayList<byte[]> arrayList = sPendingIn;
        synchronized (arrayList) {
            if (arrayList.isEmpty()) {
                return;
            }
            ArrayList arrayList2 = new ArrayList(arrayList);
            arrayList.clear();
            Iterator it = arrayList2.iterator();
            while (it.hasNext()) {
                byte[] bArr = (byte[]) it.next();
                try {
                    iIap2Service.Iap2SvcTransportReadDone(bArr, bArr.length);
                } catch (Throwable th) {
                    error("flushPending", th);
                }
            }
            log("flushed " + arrayList2.size() + " buffered CarPlay-channel packets");
        }
    }

    private static synchronized Handler cpTx() {
        Handler handler;
        synchronized (Bridge.class) {
            if (sCpTx == null) {
                HandlerThread handlerThread = new HandlerThread("hmgapi-cp-tx");
                handlerThread.start();
                sCpTx = new Handler(handlerThread.getLooper());
            }
            handler = sCpTx;
        }
        return handler;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Method nativeSend() {
        if (sNativeSend == null) {
            sNativeSend = Points.method(cl, "dipo.carplay.native_iap_send");
        }
        return sNativeSend;
    }

    static void writeCp(byte[] bArr) {
        final Object obj = sCp;
        if (obj == null || bArr == null || bArr.length == 0 || !sCpClient) {
            return;
        }
        long j = sSendingSince;
        if (j != 0 && sCpWireless && SystemClock.elapsedRealtime() - j > PhoneBar.RESEND_MS) {
            int i = sTxGen;
            resetSession("iAP2 send stuck " + (SystemClock.elapsedRealtime() - j) + " ms");
            if (i != sTxGen) {
                return;
            }
        }
        final byte[] bArr2 = (byte[]) bArr.clone();
        final int i2 = sTxGen;
        cpTx().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.19
            @Override // java.lang.Runnable
            public void run() {
                if (i2 != Bridge.sTxGen) {
                    return;
                }
                try {
                    long elapsedRealtime = SystemClock.elapsedRealtime();
                    Bridge.sSendingSince = elapsedRealtime;
                    Method nativeSend = Bridge.nativeSend();
                    Object obj2 = obj;
                    byte[] bArr3 = bArr2;
                    Object invoke = nativeSend.invoke(obj2, bArr3, Integer.valueOf(bArr3.length));
                    long elapsedRealtime2 = SystemClock.elapsedRealtime() - elapsedRealtime;
                    Bridge.sSendingSince = 0L;
                    if (elapsedRealtime2 > 2000) {
                        Bridge.log("CarPlay-channel iAP2 send took " + elapsedRealtime2 + " ms");
                    }
                    int intValue = invoke instanceof Integer ? ((Integer) invoke).intValue() : -1;
                    if (intValue == 0) {
                        if (i2 == Bridge.sTxGen) {
                            Bridge.channelAlive();
                        }
                        Bridge.access$408();
                        if (Bridge.sCpSent <= 3 || Bridge.sCpSent % 200 == 0) {
                            Bridge.log("CarPlay-channel iAP2 sent " + bArr2.length + " bytes (#" + Bridge.sCpSent + ")");
                            return;
                        }
                        return;
                    }
                    Bridge.access$508();
                    if (Bridge.sCpFail <= Bridge.COMPONENT_CARPLAY_CLIENT || Bridge.sCpFail % 50 == 0) {
                        Bridge.log("CarPlay-channel iAP2 send failed rc=" + intValue + " len=" + bArr2.length);
                    }
                } catch (Throwable th) {
                    Bridge.sSendingSince = 0L;
                    Bridge.error("writeCp native", th);
                }
            }
        });
    }

    static void onSppDown(String str) {
        if (str == null || !str.equals(sAddr)) {
            return;
        }
        if (sCpWireless) {
            sSession = false;
            startCpClient("bluetooth dropped during wireless CarPlay");
            return;
        }
        sAddr = null;
        if (sSession) {
            sSession = false;
            sendDetach();
        }
    }

    static void sendDetach() {
        handler().post(new Runnable() { // from class: hmgapi.mods.wireless.dipo.Bridge.20
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Context context2 = Bridge.context;
                    if (context2 == null) {
                        return;
                    }
                    Intent intent = new Intent(Bridge.ACTION_DETACH);
                    intent.setPackage(Bridge.IAP2_PKG);
                    intent.addFlags(268435456);
                    context2.sendBroadcast(intent);
                    Bridge.log("BT_DETACHED sent");
                } catch (Throwable th) {
                    Bridge.error("sendDetach", th);
                }
            }
        });
    }

    static void onSppData(BluetoothDevice bluetoothDevice, byte[] bArr, int i) {
        try {
            String str = sAddr;
            IIap2Service iIap2Service = sIap2;
            if (str != null && iIap2Service != null && bluetoothDevice != null && bArr != null && i > 0 && sSession && str.equals(bluetoothDevice.getAddress())) {
                if (i >= bArr.length) {
                    i = bArr.length;
                }
                if (i != bArr.length) {
                    byte[] bArr2 = new byte[i];
                    System.arraycopy(bArr, 0, bArr2, 0, i);
                    bArr = bArr2;
                }
                iIap2Service.Iap2SvcTransportReadDone(bArr, i);
            }
        } catch (Throwable th) {
            error("onSppData", th);
        }
    }

    static void writeSpp(byte[] bArr) {
        try {
            String str = sAddr;
            HfDeviceBTCMManager hfDeviceBTCMManager = sBtcm;
            if (str == null || hfDeviceBTCMManager == null || bArr == null || bArr.length == 0 || !sSession || hfDeviceBTCMManager.IbtcmSppOutPutStreamWrite(str, bArr)) {
                return;
            }
            log("SPP write failed, " + bArr.length + " bytes");
        } catch (Throwable th) {
            error("writeSpp", th);
        }
    }

    static void ensureHotspot(Context context2) {
        boolean z;
        int i;
        try {
            Object systemService = context2.getSystemService("wifi");
            if (systemService != null) {
                Class<?> cls = systemService.getClass();
                try {
                    z = ((Boolean) cls.getMethod("isWifiApEnabled", null).invoke(systemService, null)).booleanValue();
                } catch (Throwable unused) {
                    z = false;
                }
                try {
                    i = ((Integer) cls.getMethod("getWifiApMode", null).invoke(systemService, null)).intValue();
                } catch (Throwable unused2) {
                    i = -1;
                }
                if (z && i == 2) {
                    log("hotspot already up (mode 2)");
                } else {
                    log("setWifiApEnabledForConnectivity -> " + cls.getMethod("setWifiApEnabledForConnectivity", WifiConfiguration.class, Boolean.TYPE).invoke(systemService, cls.getMethod("getWifiApConfiguration", null).invoke(systemService, null), true) + " (was on=" + z + " mode=" + i + ")");
                }
            }
        } catch (Throwable th) {
            error("ensureHotspot", th);
        }
    }

    static final class BtListener extends HfDeviceStatusListener {
        BtListener() {
        }

        public void onBTCMDeviceConnectionEventChanged(BluetoothDevice bluetoothDevice, int i, boolean[] zArr) {
            if (i != 2) {
                return;
            }
            try {
                if (Bridge.isApple(bluetoothDevice)) {
                    Bridge.log("iPhone BT connected: " + bluetoothDevice.getAddress());
                    Bridge.scheduleSppConnect(bluetoothDevice.getAddress());
                }
            } catch (Throwable th) {
                Bridge.error("connEvent", th);
            }
        }

        public void onBTCMSppStatusChanged(BluetoothDevice bluetoothDevice, int i) {
            if (bluetoothDevice == null) {
                return;
            }
            try {
                if (Bridge.isApple(bluetoothDevice)) {
                    String address = bluetoothDevice.getAddress();
                    Bridge.log("SPP status " + i + " for " + address);
                    if (i == 2) {
                        Bridge.onSppUp(address);
                    } else if (i == 0) {
                        Bridge.onSppDown(address);
                    }
                }
            } catch (Throwable th) {
                Bridge.error("sppStatus", th);
            }
        }

        public void onBTCMSppInPutStreamChanged(BluetoothDevice bluetoothDevice, byte[] bArr, int i) {
            Bridge.onSppData(bluetoothDevice, bArr, i);
        }
    }

    static final class TxListener extends IIap2Listener.Stub {
        TxListener() {
        }

        public void connected(int i, String str) {
            Bridge.log("iAP2 connected comp=" + i);
            if ((i == Bridge.COMPONENT_USB || i == Bridge.COMPONENT_BT_CARPLAY) && str != null && str.contains(":")) {
                Bridge.sLastBtId = str;
            }
            if (i == Bridge.COMPONENT_USB) {
                Bridge.sUsb = true;
            } else if (i == Bridge.COMPONENT_CARPLAY_CLIENT) {
                Bridge.onCpClientConnected();
            }
        }

        public void disconnected(int i) {
            Bridge.log("iAP2 disconnected comp=" + i);
            if (i == Bridge.COMPONENT_USB) {
                Bridge.sUsb = false;
                Bridge.onUsbGone();
            } else if (i == Bridge.COMPONENT_BT_CARPLAY) {
                Bridge.sSession = false;
            } else if (i == Bridge.COMPONENT_CARPLAY_CLIENT) {
                Bridge.sCpConnected = false;
            }
        }

        public void notify(int i, int i2, int i3, Iap2NotiMsg iap2NotiMsg) {
            if ((i == Bridge.NOTI_BT_TRANSPORT_DATA || i == Bridge.NOTI_CARPLAY_CLIENT_TRANSPORT_DATA) && iap2NotiMsg != null) {
                try {
                    Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg.getItemGroup();
                    if (itemGroup == null) {
                        return;
                    }
                    for (int i4 = 0; i4 < itemGroup.getItemCnt(); i4 += Bridge.COMPONENT_USB) {
                        Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i4);
                        if (objItem != null && objItem.getItemParamType() == Bridge.OBJ_BLOB) {
                            if (i == Bridge.NOTI_CARPLAY_CLIENT_TRANSPORT_DATA) {
                                Bridge.writeCp(objItem.getItemByteArray());
                            } else {
                                Bridge.writeSpp(objItem.getItemByteArray());
                            }
                        }
                    }
                } catch (Throwable th) {
                    Bridge.error("notify", th);
                }
            }
        }
    }
}
