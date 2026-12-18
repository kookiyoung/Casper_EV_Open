package casper.ev.open.app;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Persistent left-edge vertical overlay dock providing 1-tap switching across
 * Wireless Android Auto (Map), Home Music Card, YouTube (SmartTube / WebView),
 * and Vehicle Launcher, with touch pass-through and reverse-gear safety hide.
 */
public class OverlayDockService extends Service {

    private static final String PREF = "overlay_dock";
    private static final String KEY_ENABLED = "enabled";
    private static final String AA_PKG = "com.google.android.projection.sink";
    private static final String AA_ACT = "com.google.android.projection.sink.ui.MainActivity";

    private static volatile boolean sLauncherForeground = false;
    private static volatile long sUserAppLaunchAt = 0L;

    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private LinearLayout root;
    private LinearLayout itemsBox;
    private TextView toggleBtn;
    private boolean collapsed = false;
    private float density = 1.0f;
    private final Handler handler = new Handler(Looper.getMainLooper());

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
        buildOverlay();
        handler.post(guardTick);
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
        handler.removeCallbacks(guardTick);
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

        addDockButton("지도", 0xFF38BDF8, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchAndroidAuto();
            }
        });
        addDockButton("음악", 0xFF34D399, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchLauncherTab(0);
            }
        });
        addDockButton("유튜브", 0xFFFB7185, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                YouTubeLauncher.launch(OverlayDockService.this);
            }
        });
        addDockButton("차량", 0xFFFBBF24, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launchLauncherTab(2);
            }
        });

        try {
            wm.addView(root, lp);
        } catch (Throwable ignored) {
            root = null;
        }
    }

    private void addDockButton(String label, int accentColor, View.OnClickListener onClick) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12.5f);
        btn.setGravity(Gravity.CENTER);
        btn.setBackgroundDrawable(pillBg(0x441E293B, (accentColor & 0x00FFFFFF) | 0x88000000, 10));
        btn.setOnClickListener(onClick);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        blp.topMargin = dp(6);
        itemsBox.addView(btn, blp);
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
        Intent i = new Intent(this, VehicleActivity.class);
        i.putExtra("tab", tab);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
    }

    private void launchAndroidAuto() {
        try {
            // Request Gen5W mode 116 (Android Auto) if service is available
            IBinder modeSvc = (IBinder) Class.forName("android.os.ServiceManager")
                    .getMethod("getService", String.class).invoke(null, "com.hkmc.micom.mode");
            if (modeSvc != null) {
                Parcel data = Parcel.obtain();
                Parcel reply = Parcel.obtain();
                try {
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

    private final Runnable guardTick = new Runnable() {
        @Override
        public void run() {
            if (root != null) {
                boolean hide = sLauncherForeground;
                if (!hide) {
                    try {
                        hide = AbstractC0024g.isReverseActive();
                    } catch (Throwable ignored) {
                    }
                }
                int want = hide ? View.GONE : View.VISIBLE;
                if (root.getVisibility() != want) {
                    root.setVisibility(want);
                }
            }
            handler.postDelayed(this, 350L);
        }
    };
}
