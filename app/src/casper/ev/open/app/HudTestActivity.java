package casper.ev.open.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;

/**
 * Admin-only S9 HUD live monitor, hud.conf editor, and simulation preset screen.
 * - Suppresses soft keyboard auto-popup (SOFT_INPUT_STATE_ALWAYS_HIDDEN).
 * - Reserves left margin (OverlayDockService.DOCK_WIDTH_DP + 4 (84dp)) for the persistent floating dock.
 */
public class HudTestActivity extends Activity {

    private static final String SIM_LANES_4 =
            "[{\"dirs\":[\"LEFT\"],\"rec\":true},{\"dirs\":[\"LEFT\",\"STRAIGHT\"],\"rec\":true},"
                    + "{\"dirs\":[\"STRAIGHT\"],\"rec\":false},{\"dirs\":[\"RIGHT\"],\"rec\":false}]";

    private float density = 1.0f;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private TextView liveTv;
    private TextView calTv;
    private TextView simStatusTv;
    private Button enabledBtn;
    private Button hzBtn;
    private Button idMatchBtn;
    private Button aaReconnectBtn;
    private Button hudMirrorHBtn;
    private Button hudMirrorVBtn;
    private Button hudDayNightBtn;
    private Button hudNightBrightBtn;
    private Button hudTunnelBtn;
    private Button hudHbmBtn;
    private Button hudCamViewBtn;
    private Button hudFilmModeBtn;
    private Button hudTtcBtn;
    private Button hudDesignStyleBtn;
    private Button hudSyncNowBtn;
    private Button scenarioBtn;
    private boolean cfgEnabled = true;
    private boolean cfgIdMatch = true;
    private boolean cfgAaReconnect = true;
    private int cfgHz = HudSender.DEFAULT_HZ;
    private int cfgRemoteVer = 0;
    private boolean cfgHudMirrorH = true;
    private boolean cfgHudMirrorV = false;
    private int cfgHudDayNight = 0;
    private int cfgHudNightBrightPct = 70;
    private boolean cfgHudTunnelFast = true;
    private boolean cfgHudDayHbm = false;
    private boolean cfgHudCamView = false;
    private boolean cfgHudFilmMode = false;
    private int cfgHudTbtTtcSec = 30;
    private int cfgHudDesignStyle = HudSender.DEFAULT_DESIGN_STYLE;
    private byte[] cachedSimArt;

    private final Runnable refreshTask = new Runnable() {
        @Override
        public void run() {
            updateLiveView();
            uiHandler.postDelayed(this, 500L);
        }
    };

    private int dp(float v) {
        return Math.round(v * density);
    }

    private GradientDrawable boxBg(int fill, int stroke, int radDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(radDp));
        if (stroke != 0) {
            gd.setStroke(Math.max(1, dp(1)), stroke);
        }
        return gd;
    }

    private StateListDrawable btnBg(int fill, int stroke, int radDp) {
        int a = Color.alpha(fill);
        int r = Math.min(255, Color.red(fill) + 52);
        int g = Math.min(255, Color.green(fill) + 52);
        int b = Math.min(255, Color.blue(fill) + 52);
        int pressedFill = Color.argb(a, r, g, b);
        StateListDrawable sld = new StateListDrawable();
        sld.addState(new int[]{android.R.attr.state_pressed}, boxBg(pressedFill, 0xCCFFFFFF, radDp));
        sld.addState(new int[]{}, boxBg(fill, stroke, radDp));
        return sld;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        density = getResources().getDisplayMetrics().density;

        HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(this);
        cfgEnabled = snap.enabled;
        cfgIdMatch = snap.idMatchRequired;
        cfgAaReconnect = snap.aaAutoReconnect;
        cfgHz = Math.max(HudSender.MIN_HZ, Math.min(HudSender.MAX_HZ, snap.hz));
        cfgRemoteVer = snap.hudRemoteCfgVer;
        cfgHudMirrorH = snap.hudMirrorH;
        cfgHudMirrorV = snap.hudMirrorV;
        cfgHudDayNight = snap.hudDayNight;
        cfgHudNightBrightPct = HudSender.snapNightBrightPct(snap.hudNightBrightPct);
        cfgHudTunnelFast = snap.hudTunnelFast;
        cfgHudDayHbm = snap.hudDayHbm;
        cfgHudCamView = snap.hudCamView;
        cfgHudDesignStyle = HudSender.clampDesignStyle(snap.hudDesignStyle);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0A0F1A);
        root.setPadding(dp(OverlayDockService.DOCK_WIDTH_DP + 4), dp(14), dp(18), dp(14));
        root.setFocusableInTouchMode(true);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("S9 HUD 테스트 · 설정 (관리자 전용)");
        title.setTextColor(0xFFF8FAFC);
        title.setTextSize(18.0f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        Button closeBtn = makeBtn("닫기", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(84), dp(36)));
        root.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 2-column body
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        bodyLp.topMargin = dp(10);

        // Left column: live monitor + hud.conf editor
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setPadding(dp(12), dp(10), dp(12), dp(10));
        left.setBackgroundDrawable(boxBg(0xFF111827, 0xFF1E3A5F, 12));

        TextView liveHdr = makeSectionTitle("실시간 송신 모니터");
        left.addView(liveHdr);

        liveTv = new TextView(this);
        liveTv.setTextColor(0xFFE2E8F0);
        liveTv.setTextSize(12.0f);
        liveTv.setLineSpacing(dp(2), 1.0f);
        LinearLayout.LayoutParams liveLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        liveLp.topMargin = dp(4);
        left.addView(liveTv, liveLp);

        TextView confHdr = makeSectionTitle("USB 직결 제어 (비-AOA · 단방향 L2)");
        LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chLp.topMargin = dp(10);
        left.addView(confHdr, chLp);

        ScrollView confScroll = new ScrollView(this);
        LinearLayout confBox = new LinearLayout(this);
        confBox.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toggleRow = new LinearLayout(this);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        enabledBtn = makeBtn("", 0xFF065F46, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgEnabled = !cfgEnabled;
                updateToggleLabels();
                saveConf();
            }
        });
        hzBtn = makeBtn("", 0xFF1E3A5F, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cfgHz <= 5) {
                    cfgHz = 10;
                } else if (cfgHz <= 10) {
                    cfgHz = 20;
                } else {
                    cfgHz = 5;
                }
                updateToggleLabels();
                saveConf();
            }
        });
        LinearLayout safetyRow = new LinearLayout(this);
        safetyRow.setOrientation(LinearLayout.HORIZONTAL);
        idMatchBtn = makeBtn("", 0xFF065F46, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgIdMatch = !cfgIdMatch;
                updateToggleLabels();
                saveConf();
            }
        });
        aaReconnectBtn = makeBtn("", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgAaReconnect = !cfgAaReconnect;
                updateToggleLabels();
                saveConf();
            }
        });
        updateToggleLabels();
        toggleRow.addView(enabledBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        trLp.leftMargin = dp(8);
        toggleRow.addView(hzBtn, trLp);
        confBox.addView(toggleRow, marginTop(8));

        safetyRow.addView(idMatchBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        srLp.leftMargin = dp(8);
        safetyRow.addView(aaReconnectBtn, srLp);
        confBox.addView(safetyRow, marginTop(8));

        LinearLayout usbRow = new LinearLayout(this);
        usbRow.setOrientation(LinearLayout.HORIZONTAL);
        Button usbPermBtn = makeBtn("USB 권한 · 연결", 0xFF0F766E, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(HudBridgeService.requestUsbPermissionAndConnect(HudTestActivity.this));
                updateLiveView();
            }
        });
        Button usbScanBtn = makeBtn("USB 장치 스캔 (ID 대조)", 0xFF1E3A5F, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(HudBridgeService.inspectUsbDevices(HudTestActivity.this));
            }
        });
        usbRow.addView(usbPermBtn, new LinearLayout.LayoutParams(0, dp(40), 1.0f));
        LinearLayout.LayoutParams us2Lp = new LinearLayout.LayoutParams(0, dp(40), 1.0f);
        us2Lp.leftMargin = dp(8);
        usbRow.addView(usbScanBtn, us2Lp);
        confBox.addView(usbRow, marginTop(8));

        Button camLabBtn = makeBtn("카메라 · 제로카피 전송 · CAN 검증 열기", 0xFF4338CA, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(HudTestActivity.this, CameraLabActivity.class));
                } catch (Throwable ignored) {
                }
            }
        });
        confBox.addView(camLabBtn, marginTopHeight(8, dp(42)));

        TextView remoteHdr = makeSectionTitle("S9 HUD 원격 옵션 제어 (Gen5W → S9 실시간 반영)");
        confBox.addView(remoteHdr, marginTop(10));

        LinearLayout remoteRow1 = new LinearLayout(this);
        remoteRow1.setOrientation(LinearLayout.HORIZONTAL);
        hudMirrorHBtn = makeBtn("", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudMirrorH = !cfgHudMirrorH;
                saveRemoteHudOpts("좌우 반전=" + (cfgHudMirrorH ? "ON" : "OFF"));
            }
        });
        hudMirrorVBtn = makeBtn("", 0xFF475569, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudMirrorV = !cfgHudMirrorV;
                saveRemoteHudOpts("상하 반전=" + (cfgHudMirrorV ? "ON" : "OFF"));
            }
        });
        remoteRow1.addView(hudMirrorHBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams rr1b = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        rr1b.leftMargin = dp(8);
        remoteRow1.addView(hudMirrorVBtn, rr1b);
        confBox.addView(remoteRow1, marginTop(6));

        LinearLayout remoteRow2 = new LinearLayout(this);
        remoteRow2.setOrientation(LinearLayout.HORIZONTAL);
        hudDayNightBtn = makeBtn("", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudDayNight = (cfgHudDayNight + 1) % 3;
                String lbl = cfgHudDayNight == 1 ? "주간" : (cfgHudDayNight == 2 ? "야간" : "자동");
                saveRemoteHudOpts("주·야간=" + lbl);
            }
        });
        hudNightBrightBtn = makeBtn("", 0xFF1E3A5F, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cfgHudNightBrightPct < 60) {
                    cfgHudNightBrightPct = 70;
                } else if (cfgHudNightBrightPct < 78) {
                    cfgHudNightBrightPct = 85;
                } else {
                    cfgHudNightBrightPct = 50;
                }
                saveRemoteHudOpts("야간 오렌지=" + cfgHudNightBrightPct + "% (백라이트 100%)");
            }
        });
        remoteRow2.addView(hudDayNightBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams rr2b = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        rr2b.leftMargin = dp(8);
        remoteRow2.addView(hudNightBrightBtn, rr2b);
        confBox.addView(remoteRow2, marginTop(6));

        LinearLayout remoteRow3 = new LinearLayout(this);
        remoteRow3.setOrientation(LinearLayout.HORIZONTAL);
        hudTunnelBtn = makeBtn("", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudTunnelFast = !cfgHudTunnelFast;
                saveRemoteHudOpts("터널 야간=" + (cfgHudTunnelFast ? "2.5s" : "5s"));
            }
        });
        hudHbmBtn = makeBtn("", 0xFF475569, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudDayHbm = !cfgHudDayHbm;
                saveRemoteHudOpts("주간 HBM=" + (cfgHudDayHbm ? "ON" : "OFF"));
            }
        });
        remoteRow3.addView(hudTunnelBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams rr3b = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        rr3b.leftMargin = dp(8);
        remoteRow3.addView(hudHbmBtn, rr3b);
        confBox.addView(remoteRow3, marginTop(6));

        LinearLayout remoteRow4 = new LinearLayout(this);
        remoteRow4.setOrientation(LinearLayout.HORIZONTAL);
        hudCamViewBtn = makeBtn("", 0xFF475569, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudCamView = !cfgHudCamView;
                saveRemoteHudOpts("S9 CAM 모드=" + (cfgHudCamView ? "ON" : "OFF"));
            }
        });
        hudSyncNowBtn = makeBtn("", 0xFF065F46, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveRemoteHudOpts("전체 옵션 재동기화");
            }
        });
        remoteRow4.addView(hudCamViewBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams rr4b = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        rr4b.leftMargin = dp(8);
        remoteRow4.addView(hudSyncNowBtn, rr4b);
        confBox.addView(remoteRow4, marginTop(6));

        LinearLayout remoteRow5 = new LinearLayout(this);
        remoteRow5.setOrientation(LinearLayout.HORIZONTAL);
        hudTtcBtn = makeBtn("", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudTbtTtcSec = cfgHudTbtTtcSec >= 45 ? 30 : 60;
                saveRemoteHudOpts("TBT 임박 강조=" + (cfgHudTbtTtcSec >= 45 ? "1분" : "30초"));
            }
        });
        hudFilmModeBtn = makeBtn("", 0xFF475569, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudFilmMode = !cfgHudFilmMode;
                saveRemoteHudOpts("필름부착 격자=" + (cfgHudFilmMode ? "ON (최외곽 백색+격자)" : "OFF"));
            }
        });
        remoteRow5.addView(hudTtcBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams rr5b = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        rr5b.leftMargin = dp(8);
        remoteRow5.addView(hudFilmModeBtn, rr5b);
        confBox.addView(remoteRow5, marginTop(6));

        LinearLayout remoteRow6 = new LinearLayout(this);
        remoteRow6.setOrientation(LinearLayout.HORIZONTAL);
        hudDesignStyleBtn = makeBtn("", 0xFF3730A3, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cfgHudDesignStyle = HudSender.nextDesignStyle(cfgHudDesignStyle);
                saveRemoteHudOpts("디자인 모드=" + HudSender.designStyleLabel(cfgHudDesignStyle));
            }
        });
        remoteRow6.addView(hudDesignStyleBtn, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        confBox.addView(remoteRow6, marginTop(6));
        updateToggleLabels();

        TextView calHdr = makeSectionTitle("속도 자동 보정 (차량 tx=33 × GPS 자동 학습 · 터널/튐 차단)");
        confBox.addView(calHdr, marginTop(10));

        calTv = new TextView(this);
        calTv.setTextColor(0xFFE2E8F0);
        calTv.setTextSize(11.5f);
        calTv.setLineSpacing(dp(2), 1.0f);
        calTv.setPadding(dp(8), dp(6), dp(8), dp(6));
        calTv.setBackgroundDrawable(boxBg(0xFF0B1220, 0xFF334155, 8));
        confBox.addView(calTv, marginTop(4));

        LinearLayout calRow1 = new LinearLayout(this);
        calRow1.setOrientation(LinearLayout.HORIZONTAL);
        Button applyScaleBtn = makeBtn("자동 보정 ON", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(SpeedCalibrator.get(HudTestActivity.this).enableAutoCalibration());
                updateLiveView();
            }
        });
        Button applyOffBtn = makeBtn("보정 해제 (1.0×)", 0xFF475569, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(SpeedCalibrator.get(HudTestActivity.this).disableCalibration());
                updateLiveView();
            }
        });
        calRow1.addView(applyScaleBtn, new LinearLayout.LayoutParams(0, dp(36), 1.0f));
        LinearLayout.LayoutParams c1b = new LinearLayout.LayoutParams(0, dp(36), 1.0f);
        c1b.leftMargin = dp(6);
        calRow1.addView(applyOffBtn, c1b);
        confBox.addView(calRow1, marginTop(6));

        LinearLayout calRow2 = new LinearLayout(this);
        calRow2.setOrientation(LinearLayout.HORIZONTAL);
        Button minusBtn = makeBtn("-1 km/h", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(SpeedCalibrator.get(HudTestActivity.this).adjustManualOffset(-1.0f));
                updateLiveView();
            }
        });
        Button plusBtn = makeBtn("+1 km/h", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(SpeedCalibrator.get(HudTestActivity.this).adjustManualOffset(1.0f));
                updateLiveView();
            }
        });
        Button resetCalBtn = makeBtn("보정 초기화 (1.0×)", 0xFF7F1D1D, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setStatus(SpeedCalibrator.get(HudTestActivity.this).resetSamples());
                updateLiveView();
            }
        });
        calRow2.addView(minusBtn, new LinearLayout.LayoutParams(0, dp(34), 0.9f));
        LinearLayout.LayoutParams c2b = new LinearLayout.LayoutParams(0, dp(34), 0.9f);
        c2b.leftMargin = dp(4);
        calRow2.addView(plusBtn, c2b);
        LinearLayout.LayoutParams c2d = new LinearLayout.LayoutParams(0, dp(34), 1.4f);
        c2d.leftMargin = dp(4);
        calRow2.addView(resetCalBtn, c2d);
        confBox.addView(calRow2, marginTop(6));

        confScroll.addView(confBox);
        left.addView(confScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        body.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.50f));

        // Right column: simulation presets
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(12), dp(10), dp(12), dp(10));
        right.setBackgroundDrawable(boxBg(0xFF111827, 0xFF1E3A5F, 12));
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.50f);
        rLp.leftMargin = dp(12);

        right.addView(makeSectionTitle("시뮬레이터 (5Hz 지속 송신 · 실차 주행 시 자동 정지)"));

        ScrollView simScroll = new ScrollView(this);
        LinearLayout simBox = new LinearLayout(this);
        simBox.setOrientation(LinearLayout.VERTICAL);

        scenarioBtn = makeBtn("▶ 주행 시나리오 시작 (5Hz · 30초 루프)", 0xFF059669, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(HudTestActivity.this);
                if (snap.simMode != HudBridgeService.SIM_OFF) {
                    HudBridgeService.stopSimulation();
                    setStatus("시뮬레이션 정지됨 (실차 데이터 송신 복귀)");
                } else {
                    HudBridgeService.startDrivingScenario(HudTestActivity.this);
                    HudBridgeService.sendSimulationMedia(HudTestActivity.this, "강변북로 Night Run", "Casper EV Audio", getSimArt(), true);
                    setStatus("주행 시나리오 시작됨 (30초 루프: 가속→과속50구간→우/좌회전→정차)");
                }
                updateLiveView();
            }
        });
        simBox.addView(scenarioBtn, marginTopHeight(6, dp(42)));

        simBox.addView(makeBtn("72 km/h · 우회전 150m (고정 5Hz)", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.startStaticSimulation(HudTestActivity.this, "72 km/h 우회전", 72, "RIGHT", 150, 0, 0, false, "");
                setStatus("5Hz 지속 송신 중: 72 km/h, RIGHT 150m");
                updateLiveView();
            }
        }), marginTopHeight(6, dp(38)));

        simBox.addView(makeBtn("과속카메라 50 · 구간단속 300m (고정 5Hz)", 0xFFB45309, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.startStaticSimulation(HudTestActivity.this, "과속 50 구간단속", 56, "STRAIGHT", 400, 50, 300, true, "");
                setStatus("5Hz 지속 송신 중: 과속카메라 50 km/h, 구간단속 300m");
                updateLiveView();
            }
        }), marginTopHeight(6, dp(38)));

        simBox.addView(makeBtn("4차로 + 1/2/3차 안내 (고정 5Hz)", 0xFF1D4ED8, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.startStaticSimulation(HudTestActivity.this, "4차로+1/2/3차", 60, "LEFT", 100, 60, 250, false, SIM_LANES_4,
                        "RIGHT", 500, "SLIGHT_LEFT", 1200);
                setStatus("5Hz 지속 송신 중: 4차로 + LEFT 100m → RIGHT 500m → SLIGHT_LEFT 1.2km");
                updateLiveView();
            }
        }), marginTopHeight(6, dp(38)));

        simBox.addView(makeBtn("정차 고정 (0 km/h · NONE · 5Hz)", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.startStaticSimulation(HudTestActivity.this, "정차 0 km/h", 0, "NONE", 0, 0, 0, false, "");
                setStatus("5Hz 지속 송신 중: 정차 고정 (0 km/h · NONE)");
                updateLiveView();
            }
        }), marginTopHeight(6, dp(38)));

        simBox.addView(makeBtn("미디어 전송 (160x160 아트 포함)", 0xFF065F46, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.sendSimulationMedia(HudTestActivity.this, "강변북로 Night Run", "Casper EV Audio", getSimArt(), true);
                setStatus("미디어 전송 요청됨 (앨범아트 포함)");
            }
        }), marginTopHeight(8, dp(38)));

        simBox.addView(makeBtn("동일 곡 재전송 (LRU 캐시 히트 테스트)", 0xFF047857, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.sendSimulationMedia(HudTestActivity.this, "강변북로 Night Run", "Casper EV Audio", getSimArt(), false);
                setStatus("동일 곡 재전송 요청됨 (캐시 히트 시 art_b64 생략)");
            }
        }), marginTopHeight(6, dp(38)));

        simBox.addView(makeBtn("LRU 미디어 캐시 초기화", 0xFF7F1D1D, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.clearMediaCache();
                setStatus("발신 측 64곡 LRU 캐시 초기화 완료");
            }
        }), marginTopHeight(6, dp(38)));

        simStatusTv = new TextView(this);
        simStatusTv.setText("대기 중");
        simStatusTv.setTextColor(0xFF93C5FD);
        simStatusTv.setTextSize(12.0f);
        simStatusTv.setPadding(dp(10), dp(8), dp(10), dp(8));
        simStatusTv.setBackgroundDrawable(boxBg(0xFF0B1220, 0xFF334155, 8));
        simBox.addView(simStatusTv, marginTop(8));

        simScroll.addView(simBox);
        right.addView(simScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
        body.addView(right, rLp);

        root.addView(body, bodyLp);
        setContentView(root);
        updateLiveView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(this);
        cfgEnabled = snap.enabled;
        cfgHz = Math.max(HudSender.MIN_HZ, Math.min(HudSender.MAX_HZ, snap.hz));
        cfgIdMatch = snap.idMatchRequired;
        cfgAaReconnect = snap.aaAutoReconnect;
        cfgRemoteVer = snap.hudRemoteCfgVer;
        cfgHudMirrorH = snap.hudMirrorH;
        cfgHudMirrorV = snap.hudMirrorV;
        cfgHudDayNight = snap.hudDayNight;
        cfgHudNightBrightPct = HudSender.snapNightBrightPct(snap.hudNightBrightPct);
        cfgHudTunnelFast = snap.hudTunnelFast;
        cfgHudDayHbm = snap.hudDayHbm;
        cfgHudCamView = snap.hudCamView;
        cfgHudDesignStyle = HudSender.clampDesignStyle(snap.hudDesignStyle);
        cfgHudFilmMode = snap.hudFilmMode;
        cfgHudTbtTtcSec = HudSender.snapTbtTtcSec(snap.hudTbtTtcSec);
        cfgHudDesignStyle = HudSender.clampDesignStyle(snap.hudDesignStyle);
        updateToggleLabels();
        if (cfgEnabled) {
            HudBridgeService.start(this);
        }
        uiHandler.removeCallbacks(refreshTask);
        uiHandler.post(refreshTask);
    }

    @Override
    protected void onPause() {
        uiHandler.removeCallbacks(refreshTask);
        super.onPause();
    }

    private void updateToggleLabels() {
        if (enabledBtn != null) {
            enabledBtn.setText(cfgEnabled ? "HUD 모드: ON" : "HUD 모드: OFF");
            enabledBtn.setBackgroundDrawable(btnBg(cfgEnabled ? 0xFF065F46 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hzBtn != null) {
            hzBtn.setText("주기: " + cfgHz + " Hz (" + (1000 / Math.max(1, cfgHz)) + "ms)");
        }
        if (idMatchBtn != null) {
            idMatchBtn.setText(cfgIdMatch ? "ID 일치 후 송신: ON" : "ID 일치 후 송신: OFF");
            idMatchBtn.setBackgroundDrawable(btnBg(cfgIdMatch ? 0xFF065F46 : 0xFFB45309, 0x44FFFFFF, 8));
        }
        if (aaReconnectBtn != null) {
            aaReconnectBtn.setText(cfgAaReconnect ? "무선 AA 재연결: ON" : "무선 AA 재연결: OFF");
            aaReconnectBtn.setBackgroundDrawable(btnBg(cfgAaReconnect ? 0xFF0E7490 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hudMirrorHBtn != null) {
            hudMirrorHBtn.setText(cfgHudMirrorH ? "좌우 반전: ON" : "좌우 반전: OFF");
            hudMirrorHBtn.setBackgroundDrawable(btnBg(cfgHudMirrorH ? 0xFF0E7490 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hudMirrorVBtn != null) {
            hudMirrorVBtn.setText(cfgHudMirrorV ? "상하 반전: ON" : "상하 반전: OFF");
            hudMirrorVBtn.setBackgroundDrawable(btnBg(cfgHudMirrorV ? 0xFF0E7490 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hudDayNightBtn != null) {
            String dnLabel = cfgHudDayNight == 1 ? "주간" : (cfgHudDayNight == 2 ? "야간" : "자동");
            hudDayNightBtn.setText("주·야간: " + dnLabel);
            hudDayNightBtn.setBackgroundDrawable(btnBg(cfgHudDayNight == 0 ? 0xFF1E3A5F : 0xFF0E7490, 0x44FFFFFF, 8));
        }
        if (hudNightBrightBtn != null) {
            hudNightBrightBtn.setText("야간 오렌지: " + cfgHudNightBrightPct + "%");
            hudNightBrightBtn.setBackgroundDrawable(btnBg(0xFF9A3412, 0x44FFFFFF, 8));
        }
        if (hudTtcBtn != null) {
            hudTtcBtn.setText(cfgHudTbtTtcSec >= 45 ? "임박 강조: 1분" : "임박 강조: 30초");
            hudTtcBtn.setBackgroundDrawable(btnBg(cfgHudTbtTtcSec >= 45 ? 0xFFB45309 : 0xFF0E7490, 0x44FFFFFF, 8));
        }
        if (hudTunnelBtn != null) {
            hudTunnelBtn.setText(cfgHudTunnelFast ? "터널 야간: 2.5s" : "터널 야간: 5s");
            hudTunnelBtn.setBackgroundDrawable(btnBg(cfgHudTunnelFast ? 0xFF0E7490 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hudHbmBtn != null) {
            hudHbmBtn.setText(cfgHudDayHbm ? "주간 HBM: ON" : "주간 HBM: OFF");
            hudHbmBtn.setBackgroundDrawable(btnBg(cfgHudDayHbm ? 0xFF065F46 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hudCamViewBtn != null) {
            hudCamViewBtn.setText(cfgHudCamView ? "S9 CAM 모드: ON" : "S9 CAM 모드: OFF");
            hudCamViewBtn.setBackgroundDrawable(btnBg(cfgHudCamView ? 0xFF065F46 : 0xFF475569, 0x44FFFFFF, 8));
        }
        if (hudFilmModeBtn != null) {
            hudFilmModeBtn.setText(cfgHudFilmMode ? "필름 격자: ON" : "필름 격자: OFF");
            hudFilmModeBtn.setBackgroundDrawable(btnBg(cfgHudFilmMode ? 0xFFB45309 : 0xFF334155, 0x44FFFFFF, 8));
        }
        if (hudDesignStyleBtn != null) {
            hudDesignStyleBtn.setText("디자인 모드: " + HudSender.designStyleLabel(cfgHudDesignStyle));
            hudDesignStyleBtn.setBackgroundDrawable(btnBg(cfgHudDesignStyle == 0 ? 0xFF475569 : 0xFF3730A3, 0x44FFFFFF, 8));
        }
        if (hudSyncNowBtn != null) {
            hudSyncNowBtn.setText(cfgRemoteVer > 0 ? ("S9 즉시 동기화 (v" + cfgRemoteVer + ")") : "S9 즉시 동기화");
            hudSyncNowBtn.setBackgroundDrawable(btnBg(0xFF065F46, 0x44FFFFFF, 8));
        }
    }

    private void saveRemoteHudOpts(String changedLabel) {
        boolean ok = HudBridgeService.saveRemoteHudOptions(this, cfgHudMirrorH, cfgHudMirrorV,
                cfgHudDayNight, cfgHudNightBrightPct, cfgHudTunnelFast, cfgHudDayHbm, cfgHudCamView,
                cfgHudFilmMode, cfgHudTbtTtcSec, cfgHudDesignStyle);
        HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(this);
        cfgRemoteVer = snap.hudRemoteCfgVer;
        updateToggleLabels();
        if (ok) {
            if (!snap.enabled) {
                setStatus("S9 옵션 저장됨 (v" + cfgRemoteVer + " · " + changedLabel + ") — HUD 모드 ON 시 반영");
            } else if (!snap.usbConnected) {
                setStatus("S9 옵션 저장됨 (v" + cfgRemoteVer + " · " + changedLabel + ") — S9 연결 시 자동 반영");
            } else {
                setStatus("S9 원격 옵션 전송됨 (v" + cfgRemoteVer + " · " + changedLabel + ")");
            }
        } else {
            setStatus("S9 원격 옵션 저장 실패 (" + changedLabel + ")");
        }
        updateLiveView();
    }

    private void saveConf() {
        boolean ok = HudBridgeService.saveConfig(this, cfgEnabled, cfgHz, cfgIdMatch, cfgAaReconnect);
        if (ok) {
            if (!cfgEnabled) {
                setStatus("HUD 모드 OFF 저장됨 (USB 화이트/블랙리스트 미적용 · 송신 중지)");
            } else {
                setStatus("설정 저장 완료 (HUD=ON, " + cfgHz + "Hz, ID게이트="
                        + (cfgIdMatch ? "ON" : "OFF") + ", AA재연결=" + (cfgAaReconnect ? "ON" : "OFF") + ")");
            }
        } else {
            setStatus("설정 저장 실패");
        }
        updateLiveView();
    }

    private void updateLiveView() {
        if (liveTv == null) {
            return;
        }
        HudBridgeService.LiveSnapshot s = HudBridgeService.getLiveSnapshot(this);
        boolean simActive = s.simMode != HudBridgeService.SIM_OFF;
        String simSuffix = simActive ? ("  [SIM: " + (s.simLabel != null ? s.simLabel : "ON") + "]") : "";
        if (scenarioBtn != null) {
            if (simActive) {
                scenarioBtn.setText("■ 시뮬레이션 정지 (실차 복귀)");
                scenarioBtn.setBackgroundDrawable(btnBg(0xFFDC2626, 0x33FFFFFF, 8));
            } else {
                scenarioBtn.setText("▶ 주행 시나리오 시작 (5Hz · 30초 루프)");
                scenarioBtn.setBackgroundDrawable(btnBg(0xFF059669, 0x33FFFFFF, 8));
            }
        }
        String laneInfo = (s.lanesJson != null && s.lanesJson.length() > 2) ? s.lanesJson : "(없음)";
        String gearSas = (s.gear != null && s.gear.length() > 0 ? ("기어:" + s.gear) : "기어:-")
                + " · 조향:" + (s.sasAngle != null && s.sasAngle.length() > 0 ? s.sasAngle : "-")
                + " · 방향지시:" + (s.turnSignal != null ? s.turnSignal : "NONE");
        String vidPidStr = (s.usbVidPid != null && s.usbVidPid.length() > 0) ? s.usbVidPid : "미연결";
        String epStr = (s.usbEndpointInfo != null && s.usbEndpointInfo.length() > 0) ? s.usbEndpointInfo : "미선택";
        String matchLabel;
        if (s.idMatchState == HudUsbHost.ID_MATCH_OK) {
            matchLabel = "일치 (Matched)";
        } else if (s.idMatchState == HudUsbHost.ID_MATCH_MISMATCH) {
            matchLabel = "스캔 ID 불일치 - 송신 차단됨";
        } else {
            matchLabel = "연결 안 됨";
        }
        String subTbt = "";
        if (s.nextDir != null && s.nextDir.length() > 0 && !"NONE".equals(s.nextDir)) {
            subTbt += "  ·  2차: " + s.nextDir + "/" + s.nextDistM + "m";
        }
        if (s.thirdDir != null && s.thirdDir.length() > 0 && !"NONE".equals(s.thirdDir)) {
            subTbt += "  ·  3차: " + s.thirdDir + "/" + s.thirdDistM + "m";
        }
        String permInfo = (s.usbPermPath != null && s.usbPermPath.length() > 0) ? s.usbPermPath : "NONE";
        if (s.usbPermDetail != null && s.usbPermDetail.length() > 0) {
            permInfo += " (" + s.usbPermDetail + ")";
        }
        liveTv.setText("서비스: " + (s.running ? "실행 중" : "중지") + "  ·  송신: " + (s.enabled ? "ON" : "OFF") + "  ·  " + s.hz + "Hz (" + (1000 / Math.max(1, s.hz)) + "ms)" + simSuffix
                + "\n연결: " + (s.usbConnected ? "직결됨 (" + s.usbStatus + ")" : s.usbStatus)
                + "\nID 검증: " + matchLabel + " [게이트 " + (s.idMatchRequired ? "ON" : "OFF") + "]"
                + "\n목표: " + s.targetIdSummary + "  |  감지: " + s.detectedIdSummary
                + "\nVID:PID: " + vidPidStr + "  ·  EP: " + epStr + "  ·  권한: " + permInfo
                + "\nTX: " + s.txCount + "건 (seq=" + s.seq + ")  ·  연속 에러: " + s.usbConsecutiveErrors + "/" + HudUsbHost.MAX_CONSECUTIVE_ERRORS + " (누적 " + s.txErrors + ")"
                + "\n무선 AA: " + (s.aaConnected ? "연결됨" : "미연결") + " · 자동재연결: " + (s.aaAutoReconnect ? "ON" : "OFF") + " (" + s.aaReconnectStatus + ")"
                + "\n속도: " + s.speedKmh + " km/h (원본 " + s.rawSpeedKmh + " / " + s.speedSource + ")  ·  소스: " + s.activeSource + "  ·  TBT: " + s.dir + " / " + s.distM + " m" + subTbt
                + "\n카메라: " + s.camLimit + " km/h / " + s.camDistM + " m" + (s.camSection ? " [구간]" : "")
                + "\n차로: " + (laneInfo.length() > 48 ? laneInfo.substring(0, 48) + "..." : laneInfo)
                + "\nCAN: " + gearSas
                + "\n미디어: " + s.mediaStatus + " (LRU " + s.lruCount + "/64)");
        if (calTv != null) {
            String gpsStr = s.gpsFresh && s.gpsSpeedKmh >= 0f
                    ? String.format("%.1f km/h", Float.valueOf(s.gpsSpeedKmh))
                    : "수신 대기";
            String curCal = s.calEnabled
                    ? String.format("ON (×%.4f %+.1f km/h)", Float.valueOf(s.calScale), Float.valueOf(s.calOffset))
                    : "OFF (1.0× 원본 tx=33)";
            String stStr = (s.calGpsStatus != null && s.calGpsStatus.length() > 0) ? s.calGpsStatus : "대기 중";
            calTv.setText(String.format("차량 원본(tx=33): %d km/h · GPS: %s · 최종 출력: %d km/h\n자동 보정: %s · 상태: %s\n등속 학습: %d건 (누적 평균 ×%.4f)\n%s",
                    Integer.valueOf(s.rawSpeedKmh), gpsStr, Integer.valueOf(s.speedKmh),
                    curCal, stStr, Integer.valueOf(s.calSampleCount), Float.valueOf(s.calRecScale),
                    s.calBandSummary));
        }
    }

    private void setStatus(String msg) {
        if (simStatusTv != null) {
            simStatusTv.setText(msg);
        }
    }

    private byte[] getSimArt() {
        if (cachedSimArt != null) {
            return cachedSimArt;
        }
        Bitmap bmp = null;
        try {
            bmp = Bitmap.createBitmap(160, 160, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            c.drawColor(0xFF0F172A);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFF38BDF8);
            c.drawCircle(80f, 80f, 54f, p);
            p.setColor(0xFF0A0F1A);
            c.drawCircle(80f, 80f, 22f, p);
            p.setColor(0xFFF8FAFC);
            p.setTextSize(18f);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText("EV", 80f, 86f, p);
            ByteArrayOutputStream baos = new ByteArrayOutputStream(2048);
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, baos);
            cachedSimArt = baos.toByteArray();
        } catch (Throwable ignored) {
        } finally {
            if (bmp != null && !bmp.isRecycled()) {
                bmp.recycle();
            }
        }
        return cachedSimArt;
    }

    private TextView makeSectionTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFF38BDF8);
        tv.setTextSize(13.0f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private Button makeBtn(String text, int bg, int fg, View.OnClickListener onClick) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(12.0f);
        b.setAllCaps(false);
        b.setBackgroundDrawable(btnBg(bg, 0x33FFFFFF, 8));
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setOnClickListener(onClick);
        return b;
    }

    private LinearLayout.LayoutParams marginTop(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        return lp;
    }

    private LinearLayout.LayoutParams marginTopHeight(int topDp, int heightPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, heightPx);
        lp.topMargin = dp(topDp);
        return lp;
    }
}
