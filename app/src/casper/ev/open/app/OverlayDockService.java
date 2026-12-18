package casper.ev.open.app;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Persistent left-edge vertical overlay dock providing 1-tap switching across
 * Wireless Android Auto (Map), Home Music Card, YouTube (SmartTube / WebView),
 * Climate Quick Panel, and Vehicle Launcher, with touch pass-through and reverse-gear safety hide.
 */
public class OverlayDockService extends Service {

    private static final String PREF = "overlay_dock";
    private static final String KEY_ENABLED = "enabled";
    private static final String AA_PKG = "com.google.android.projection.sink";
    private static final String AA_ACT = "com.google.android.projection.sink.ui.MainActivity";
    private static final String[] CLIMATE_PKGS = {
            "com.hkmc.app.climate",
            "com.daudio.app.climate",
            "com.mobis.app.climate"
    };

    private static volatile boolean sLauncherForeground = false;
    private static volatile long sUserAppLaunchAt = 0L;

    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private LinearLayout root;
    private LinearLayout itemsBox;
    private TextView toggleBtn;
    private LinearLayout climatePanel;
    private TextView climateSummaryTv;
    private boolean collapsed = false;
    private float density = 1.0f;
    private PowerManager powerMgr;
    private HandlerThread guardThread;
    private Handler guardHandler;
    private volatile boolean lastReverseHide = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideClimateTask = new Runnable() {
        @Override
        public void run() {
            hideClimatePanel();
        }
    };

    static boolean isEnabled(Context ctx) {
        return ctx != null && ctx.getSharedPreferences(PREF, 0).getBoolean(KEY_ENABLED, true);
    }

    static void start(Context ctx) {
        if (ctx == null || !isEnabled(ctx)) return;
        try {
            ctx.startService(new Intent(ctx, OverlayDockService.class));
        } catch (Throwable ignored) {
        }
    }

    static void stop(Context ctx) {
        if (ctx == null) return;
        try {
            ctx.stopService(new Intent(ctx, OverlayDockService.class));
        } catch (Throwable ignored) {
        }
    }

    static void setLauncherForeground(boolean fg) {
        sLauncherForeground = fg;
    }

    static void markUserAppLaunch() {
        sUserAppLaunchAt = SystemClock.elapsedRealtime();
    }

    static boolean isUserAppRecentlyLaunched() {
        return (SystemClock.elapsedRealtime() - sUserAppLaunchAt) < 15000L;
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    private GradientDrawable pillBg(int fill, int stroke, int radDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(radDp));
        if (stroke != 0) {
            gd.setStroke(Math.max(1, dp(1)), stroke);
        }
        return gd;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        density = getResources().getDisplayMetrics().density;
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        powerMgr = (PowerManager) getSystemService(Context.POWER_SERVICE);
        buildOverlay();
        guardThread = new HandlerThread("ceo-dock-guard", Process.THREAD_PRIORITY_BACKGROUND);
        guardThread.start();
        guardHandler = new Handler(guardThread.getLooper());
        guardHandler.post(guardTick);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!isEnabled(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (guardHandler != null) {
            guardHandler.removeCallbacks(guardTick);
        }
        if (guardThread != null) {
            try {
                guardThread.quitSafely();
            } catch (Throwable ignored) {
            }
            guardThread = null;
            guardHandler = null;
        }
        handler.removeCallbacks(hideClimateTask);
        hideClimatePanel();
        if (wm != null && root != null) {
            try {
                wm.removeView(root);
            } catch (Throwable ignored) {
            }
            root = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void buildOverlay() {
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int safeH = Math.max(dp(260), screenH - dp(68)); // Leave bottom 68dp safe for AA taskbar

        lp = new WindowManager.LayoutParams(
                dp(68),
                safeH,
                WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        lp.gravity = Gravity.LEFT | Gravity.TOP;
        lp.x = 0;
        lp.y = 0;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(4), dp(8), dp(4), dp(8));
        root.setBackgroundDrawable(pillBg(0xD80A111E, 0x4438BDF8, 12));

        toggleBtn = new TextView(this);
        toggleBtn.setText("◀");
        toggleBtn.setTextColor(0xFF94A3B8);
        toggleBtn.setTextSize(13.0f);
        toggleBtn.setGravity(Gravity.CENTER);
        toggleBtn.setBackgroundDrawable(pillBg(0x331E293B, 0x33FFFFFF, 8));
        toggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleCollapse();
            }
        });
        root.addView(toggleBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(30)));

        itemsBox = new LinearLayout(this);
        itemsBox.setOrientation(LinearLayout.VERTICAL);
        itemsBox.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams lpBox = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        lpBox.topMargin = dp(6);
        root.addView(itemsBox, lpBox);

        addDockButton(DockIconDrawable.ICON_HOME, "홈", 0xFF34D399, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                launchLauncherTab(0);
            }
        });
        addDockButton(DockIconDrawable.ICON_MAP, "지도", 0xFF38BDF8, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                launchAndroidAuto();
            }
        });
        addDockButton(DockIconDrawable.ICON_YOUTUBE, "유튜브", 0xFFFB7185, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                YouTubeLauncher.launch(OverlayDockService.this);
            }
        });
        addDockButton(DockIconDrawable.ICON_CLIMATE, "공조", 0xFF60A5FA, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                launchLauncherTab(2);
            }
        });
        addDockButton(DockIconDrawable.ICON_VEHICLE, "차량", 0xFFFBBF24, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                launchLauncherTab(1);
            }
        });

        try {
            wm.addView(root, lp);
        } catch (Throwable ignored) {
            root = null;
        }
    }

    private void addDockButton(int iconKind, String label, int accentColor, View.OnClickListener onClick) {
        LinearLayout btn = new LinearLayout(this);
        btn.setOrientation(LinearLayout.VERTICAL);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(2), dp(2), dp(2), dp(2));
        btn.setBackgroundDrawable(pillBg(0x441E293B, (accentColor & 0x00FFFFFF) | 0x88000000, 10));
        btn.setOnClickListener(onClick);

        ImageView iv = new ImageView(this);
        iv.setImageDrawable(new DockIconDrawable(iconKind, accentColor));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        btn.addView(iv, new LinearLayout.LayoutParams(dp(36), dp(36)));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(0xFFE2E8F0);
        tv.setTextSize(10.0f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(2);
        btn.addView(tv, tlp);

        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        blp.topMargin = dp(4);
        itemsBox.addView(btn, blp);
    }

    private void toggleClimatePanel() {
        if (climatePanel != null) {
            hideClimatePanel();
            return;
        }
        showClimatePanel();
    }

    private void showClimatePanel() {
        if (wm == null) return;
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(14), dp(12), dp(14), dp(12));
        panel.setBackgroundDrawable(pillBg(0xEE0F172A, 0x8860A5FA, 14));

        TextView header = new TextView(this);
        header.setText("공조 빠른 보기");
        header.setTextColor(0xFF93C5FD);
        header.setTextSize(13.0f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(header);

        climateSummaryTv = new TextView(this);
        climateSummaryTv.setText(readClimateSummary());
        climateSummaryTv.setTextColor(0xFFE2E8F0);
        climateSummaryTv.setTextSize(12.0f);
        climateSummaryTv.setLineSpacing(dp(3), 1.0f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(6);
        panel.addView(climateSummaryTv, slp);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(10);

        TextView nativeBtn = makePanelAction("순정 공조", 0xFF2563EB, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                launchNativeClimate();
            }
        });
        actions.addView(nativeBtn, new LinearLayout.LayoutParams(0, dp(34), 1.0f));

        TextView detailBtn = makePanelAction("차량 · 공조 상세", 0xFF334155, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideClimatePanel();
                launchLauncherTab(2);
            }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, dp(34), 1.0f);
        dlp.leftMargin = dp(8);
        actions.addView(detailBtn, dlp);

        panel.addView(actions, alp);

        WindowManager.LayoutParams plp = new WindowManager.LayoutParams(
                dp(256),
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        plp.gravity = Gravity.LEFT | Gravity.TOP;
        plp.x = collapsed ? dp(30) : dp(74);
        plp.y = dp(96);

        try {
            wm.addView(panel, plp);
            climatePanel = panel;
            handler.removeCallbacks(hideClimateTask);
            handler.postDelayed(hideClimateTask, 7000L);
        } catch (Throwable ignored) {
            climatePanel = null;
        }
    }

    private TextView makePanelAction(String text, int bgColor, View.OnClickListener onClick) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundDrawable(pillBg(bgColor, 0x44FFFFFF, 8));
        tv.setOnClickListener(onClick);
        return tv;
    }

    private void hideClimatePanel() {
        handler.removeCallbacks(hideClimateTask);
        if (wm != null && climatePanel != null) {
            try {
                wm.removeView(climatePanel);
            } catch (Throwable ignored) {
            }
            climatePanel = null;
            climateSummaryTv = null;
        }
    }

    private String readClimateSummary() {
        String dump = null;
        IBinder v = AbstractC0024g.n("casper.ev.open.vehicle");
        if (v != null) {
            Parcel data = Parcel.obtain();
            Parcel reply = Parcel.obtain();
            try {
                if (v.transact(1, data, reply, 0)) {
                    dump = reply.readString();
                }
            } catch (Throwable ignored) {
            } finally {
                data.recycle();
                reply.recycle();
            }
        }
        if (dump == null || dump.length() == 0) {
            return "설정 온도: --°C  ·  풍량: --\n핸들 열선: --  ·  뒷유리: --";
        }
        String temp = extractDumpVal(dump, "mDrTempC", "--");
        String blower = extractDumpVal(dump, "mMainBlowerLevel", "--");
        String ac = "1".equals(extractDumpVal(dump, "mAcOnOff", "0")) ? "ON" : "OFF";
        String wheel = "1".equals(extractDumpVal(dump, "wheelHeat", "0")) ? "켜짐" : "꺼짐";
        String rear = "1".equals(extractDumpVal(dump, "rearDefog", "0")) ? "켜짐" : "꺼짐";
        return "설정 " + temp + "°C  ·  풍량 " + blower + "단  ·  A/C " + ac
                + "\n핸들 열선: " + wheel + "  ·  뒷유리: " + rear;
    }

    private static String extractDumpVal(String dump, String key, String fallback) {
        String prefix = key + "=";
        int start = 0;
        while (start < dump.length()) {
            int nl = dump.indexOf('\n', start);
            int end = (nl < 0) ? dump.length() : nl;
            if (dump.regionMatches(start, prefix, 0, prefix.length())) {
                return dump.substring(start + prefix.length(), end).trim();
            }
            if (nl < 0) break;
            start = nl + 1;
        }
        return fallback;
    }

    private void launchNativeClimate() {
        PackageManager pm = getPackageManager();
        for (String pkg : CLIMATE_PKGS) {
            try {
                Intent i = pm.getLaunchIntentForPackage(pkg);
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        Toast.makeText(this, "순정 공조 앱을 찾지 못해 차량 · 공조 화면으로 이동합니다.", Toast.LENGTH_SHORT).show();
        launchLauncherTab(2);
    }

    private void toggleCollapse() {
        collapsed = !collapsed;
        if (itemsBox != null) {
            itemsBox.setVisibility(collapsed ? View.GONE : View.VISIBLE);
        }
        if (toggleBtn != null) {
            toggleBtn.setText(collapsed ? "▶" : "◀");
        }
        if (wm != null && root != null && lp != null) {
            lp.width = collapsed ? dp(24) : dp(68);
            try {
                wm.updateViewLayout(root, lp);
            } catch (Throwable ignored) {
            }
        }
    }

    private void launchLauncherTab(int tab) {
        markUserAppLaunch();
        if (sLauncherForeground && VehicleActivity.switchTabIfActive(tab)) {
            return;
        }
        Intent i = new Intent(this, VehicleActivity.class);
        i.putExtra("tab", tab);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    private void launchAndroidAuto() {
        try {
            // Request Gen5W mode 116 (Android Auto) with proper AIDL interface token
            IBinder modeSvc = AbstractC0024g.n("com.hkmc.micom.mode");
            if (modeSvc != null) {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                try {
                    String desc = AbstractC0024g.getCachedDescriptor("com.hkmc.micom.mode", modeSvc);
                    if (desc != null) {
                        data.writeInterfaceToken(desc);
                    }
                    data.writeInt(116);
                    data.writeInt(0);
                    data.writeString(getPackageName());
                    data.writeString(getPackageName() + ".focus");
                    modeSvc.transact(1, data, reply, 0);
                } finally {
                    data.recycle();
                    reply.recycle();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Intent aa = new Intent();
            aa.setComponent(new ComponentName(AA_PKG, AA_ACT));
            aa.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(aa);
        } catch (Throwable ignored) {
            Toast.makeText(this, "Android Auto가 연결되어 있지 않습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressWarnings("deprecation")
    private boolean isScreenInteractive() {
        return powerMgr == null || powerMgr.isScreenOn();
    }

    private final Runnable applyReverseUiTask = new Runnable() {
        @Override
        public void run() {
            if (root == null) return;
            boolean hide = lastReverseHide;
            int want = hide ? View.GONE : View.VISIBLE;
            if (hide) {
                hideClimatePanel();
            }
            if (root.getVisibility() != want) {
                root.setVisibility(want);
            }
        }
    };

    private final Runnable guardTick = new Runnable() {
        @Override
        public void run() {
            long nextMs = 350L;
            if (!isScreenInteractive()) {
                nextMs = 1500L;
            } else if (root != null) {
                boolean hide = false;
                try {
                    hide = AbstractC0024g.isReverseActive();
                } catch (Throwable ignored) {
                }
                if (hide != lastReverseHide) {
                    lastReverseHide = hide;
                    handler.post(applyReverseUiTask);
                }
            }
            Handler gh = guardHandler;
            if (gh != null) {
                gh.postDelayed(this, nextMs);
            }
        }
    };
}
