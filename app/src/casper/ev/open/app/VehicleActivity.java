package casper.ev.open.app;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Parcel;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes.dex */
public class VehicleActivity extends Activity {
    static boolean A7;
    static boolean C7;
    C0063p2 A;
    TextView A0;
    TextView A1;
    Button[] A2;
    TextView A3;
    TextView A4;
    TextView A5;
    TextView A6;
    TextView B;
    TextView B0;
    TextView B1;
    long B2;
    TextView B3;
    TextView B4;
    TextView B5;
    TextView B6;
    TextView C;
    TextView C0;
    TextView C1;
    TextView C3;
    TextView C4;
    TextView C5;
    volatile boolean C6;
    ImageView D;
    TextView D0;
    C0063p2 D3;
    TextView D4;
    TextView[][] D5;
    long D6;
    TextView E0;
    int[] E1;
    float E2;
    C0063p2 E3;
    TextView E4;
    TextView[][] E5;
    long E6;
    TextView F0;
    boolean F1;
    boolean F2;
    w2 F3;
    TextView F4;
    TextView F5;
    ImageView G;
    TextView G0;
    long G2;
    float G3;
    TextView G4;
    TextView G5;
    TextView H;
    TextView H0;
    Bitmap H2;
    TextView H4;
    TextView H5;
    TextView I;
    TextView I0;
    ImageView I2;
    TextView[] I3;
    TextView I4;
    TextView I5;
    TextView J;
    J2 J0;
    View J2;
    TextView J3;
    TextView J4;
    TextView J5;
    TextView K;
    TextView K0;
    v2 K1;
    Button K2;
    TextView K3;
    TextView K4;
    TextView K5;
    TextView L;
    TextView L0;
    TextView L1;
    s2 L2;
    TextView L3;
    TextView L4;
    TextView L5;
    TextView M;
    B2 M0;
    TextView M1;
    TextView M2;
    TextView M3;
    TextView M4;
    TextView M5;
    TextView N;
    B2 N0;
    TextView N1;
    TextView N2;
    TextView[] N3;
    TextView N4;
    View N5;
    TextView O;
    B2 O0;
    TextView O1;
    TextView O4;
    C0063p2 O5;
    long O6;
    TextView P;
    boolean P0;
    TextView P1;
    E2 P2;
    TextView P4;
    long P6;
    long Q;
    boolean Q0;
    TextView Q1;
    E2 Q2;
    View Q3;
    TextView Q4;
    volatile boolean Q6;
    String R;
    boolean R0;
    TextView R1;
    E2 R2;
    TextView R3;
    TextView R4;
    volatile boolean R5;
    volatile boolean R6;
    TextView S;
    long S0;
    TextView S1;
    E2 S2;
    TextView S3;
    TextView S4;
    long S5;
    boolean S6;
    TextView T;
    long T0;
    TextView T1;
    TextView T3;
    TextView T4;
    TextView T5;
    boolean T6;
    w2 U;
    long U0;
    TextView U1;
    TextView U2;
    TextView U3;
    TextView U4;
    TextView U5;
    long U6;
    w2 V;
    TextView V1;
    SeekBar V2;
    TextView V3;
    TextView V4;
    TextView W;
    C0063p2 W1;
    TextView W2;
    TextView W3;
    TextView W4;
    volatile boolean W6;
    TextView X;
    t2 X1;
    TextView X3;
    TextView X4;
    boolean X6;
    TextView Y;
    Button Y1;
    Drawable Y3;
    F2 Y4;
    TextView Z;
    Button Z1;
    LinearLayout Z2;
    TextView Z3;
    F2 Z4;
    String Z6;
    TextView a0;
    Button a2;
    LinearLayout a3;
    TextView a4;
    F2 a5;
    String a7;
    volatile boolean b;
    TextView b0;
    TextView b1;
    Button b2;
    LinearLayout b3;
    TextView b4;
    F2 b5;
    boolean c;
    TextView c0;
    TextView c1;
    View c2;
    LinearLayout c3;
    F2 c5;
    long d;
    TextView d0;
    TextView d1;
    View d2;
    LinearLayout d3;
    View d4;
    TextView[] d5;
    View e;
    TextView e0;
    TextView e1;
    TextView e2;
    TextView e3;
    Button e4;
    TextView[] e5;
    View f;
    View eqPage;
    EqCurveView eqCurveView;
    Button eqEnableBtn;
    Button eqAbBtn;
    Button eqAutoHeadBtn;
    Button[] eqPresetBtns = new Button[EqAudioManager.PRESET_NAMES.length];
    SeekBar[] eqBandBars = new SeekBar[EqAudioManager.BAND_COUNT];
    TextView[] eqBandVals = new TextView[EqAudioManager.BAND_COUNT];
    TextView eqSummaryTv;
    TextView eqBackendTv;
    TextView eqPreampValTv;
    SeekBar eqPreampBar;
    TextView eqBassValTv;
    SeekBar eqBassBar;
    TextView eqSpatialValTv;
    SeekBar eqSpatialBar;
    TextView eqLoudValTv;
    SeekBar eqLoudBar;
    Button eqTabBtn;
    View inspectPage;
    View logPage;
    int logPeriodDays = 7;
    Button logToggleBtn;
    Button logAlarmBtn;
    Button logThreshBtn;
    Button[] logPeriodBtns = new Button[4];
    TextView logSummaryEff;
    TextView logSummaryDetail;
    LinearLayout logListContainer;
    TextView f0;
    TextView f1;
    TextView f2;
    TextView f3;
    TextView f4;
    TextView[] f5;
    C0012d f6;
    View g;
    TextView g0;
    TextView g1;
    TextView g2;
    TextView g3;
    TextView g4;
    TextView[] g5;
    Button h;
    TextView h0;
    TextView h1;
    TextView h2;
    View h3;
    TextView h4;
    TextView[] h5;
    Button i;
    TextView i0;
    TextView i1;
    TextView i2;
    int i3;
    TextView i4;
    TextView[] i5;
    Button j;
    TextView j0;
    TextView j1;
    boolean j2;
    View j3;
    TextView j4;
    TextView[] j5;
    int k;
    TextView k0;
    TextView k1;
    ImageView k3;
    TextView k4;
    TextView[] k5;
    TextView l;
    C0063p2 l0;
    TextView l1;
    C0067q2 l2;
    ImageView l3;
    TextView l4;
    TextView[] l5;
    LinearLayout l6;
    TextView m;
    C0063p2 m0;
    TextView m1;
    TextView m2;
    TextView m3;
    TextView m4;
    TextView[] m5;
    TextView[] m6;
    TextView n;
    C0063p2 n0;
    TextView n1;
    TextView n2;
    TextView n3;
    TextView n4;
    TextView[] n5;
    TextView o;
    R2 o0;
    TextView o1;
    TextView o2;
    TextView o3;
    TextView o4;
    TextView o5;
    View o6;
    TextView p;
    TextView p1;
    TextView p2;
    TextView p3;
    TextView p4;
    TextView p5;
    Button p6;
    TextView q;
    TextView q0;
    TextView q1;
    TextView q2;
    TextView q3;
    TextView q4;
    TextView q5;
    H2 q6;
    TextView r;
    TextView r0;
    TextView r1;
    TextView r2;
    TextView r3;
    TextView r4;
    TextView r5;
    H2 r6;
    TextView s;
    TextView s0;
    TextView s1;
    TextView s2;
    TextView s3;
    TextView s5;
    H2 s6;
    TextView t;
    TextView t0;
    TextView t1;
    TextView t2;
    TextView t3;
    I2 t4;
    TextView t5;
    H2 t6;
    TextView u;
    TextView u0;
    TextView u1;
    TextView u2;
    TextView u3;
    Q2 u4;
    TextView u5;
    H2 u6;
    TextView v;
    TextView v0;
    TextView v1;
    y2 v2;
    TextView v3;
    View v4;
    TextView v5;
    O2 v6;
    TextView w;
    TextView w0;
    TextView w1;
    TextView w3;
    Button w4;
    x2 w5;
    O2 w6;
    TextView x;
    TextView x0;
    TextView x1;
    boolean x2;
    TextView x3;
    w2 x4;
    TextView x5;
    TextView x6;
    TextView y;
    TextView y0;
    TextView y1;
    boolean y2;
    TextView y3;
    TextView y4;
    TextView y5;
    TextView y6;
    C0063p2 z;
    TextView z0;
    TextView z1;
    TextView z3;
    TextView z4;
    TextView z5;
    TextView z6;
    static int d7 = StatusActivity.I0;
    static int e7 = StatusActivity.J0;
    static int f7 = StatusActivity.K0;
    static int g7 = StatusActivity.L0;
    static int h7 = StatusActivity.M0;
    static int i7 = StatusActivity.N0;
    static int j7 = StatusActivity.O0;
    static int k7 = StatusActivity.P0;
    static int l7 = StatusActivity.R0;
    static int m7 = StatusActivity.S0;
    static int n7 = StatusActivity.T0;
    static int o7 = StatusActivity.U0;
    static final String[] p7 = {"운전석", "조수석", "뒤 왼쪽", "뒤 가운데", "뒤 오른쪽"};
    static final String[] q7 = {"홈", "주행 정보", "차량 · 편의", "주행 요약", "앰비언트", "EQ", "EV 설정", "충전 모드", "유틸리티", "배터리", "드라이빙 로그", "설정", "닫기"};
    static final String[] r7 = {"홈", "주행", "차량", "요약", "무드", "EQ", "EV", "충전", "차박", "배터리", "로그", "설정", "닫기"};
    static int s7 = -14736341;
    static final String[] t7 = {"", "주행 정보", "차량 · 편의", "주행 요약", "앰비언트", "이퀄라이저 · 사운드 엔진", "EV 설정", "충전 모드", "휴식 · 차박 · 유틸리티 모드", "고전압 배터리", "드라이빙 로그"};
    static final int[] u7 = {31, 33, 36, 5};
    static final int[] v7 = {-20378, -8462176, -42406, -5665793};
    static final String[] w7 = {"구동", "공조", "전장", "배터리 관리"};
    static final String[] x7 = {"n_sleep", "n_dim", "n_amb"};
    static final int[] y7 = {2, 1, 3};
    static final int[] z7 = {3, 2, 1, 6};
    static String B7 = "";
    static final int[] D7 = {-11886849, -11939458, -875718, -5014529};
    static int E7 = 12;
    static int F7 = 620756991;

    /* renamed from: a, reason: collision with root package name */
    final Handler f84a = new Handler();
    long E = -1;
    int F = -1;
    String p0 = "—";
    int V0 = -1;
    float W0 = -1.0f;
    float X0 = -1.0f;
    float Y0 = -1.0f;
    int Z0 = -1;
    int a1 = -1;
    String D1 = "—";
    String G1 = "—";
    String H1 = "";
    String I1 = "";
    String J1 = "";
    float k2 = -1.0f;
    int w2 = -1;
    float z2 = -1.0f;
    String C2 = "";
    float D2 = -1.0f;
    LinearLayout[] O2 = new LinearLayout[AmbientService.f.length];
    final View[] T2 = new View[3];
    int X2 = -1;
    int Y2 = 0;
    List H3 = new ArrayList();
    TextView[] O3 = new TextView[8];
    TextView[] P3 = new TextView[8];
    List c4 = new ArrayList();
    TextView[] s4 = new TextView[4];
    final LinearLayout[] P5 = new LinearLayout[4];
    final TextView[] Q5 = new TextView[4];
    final ArrayDeque V5 = new ArrayDeque();
    int W5 = -1;
    long X5 = 0;
    float Y5 = -1.0f;
    long Z5 = 0;
    long a6 = -1;
    int b6 = -1;
    int c6 = -1;
    float d6 = -1.0f;
    final ArrayDeque e6 = new ArrayDeque();
    final TextView[] g6 = new TextView[3];
    final TextView[] h6 = new TextView[3];
    final C0004b[] i6 = new C0004b[3];
    final C0016e[] j6 = new C0016e[4];
    final C0008c[] k6 = new C0008c[4];
    final TextView[] n6 = new TextView[6];
    int F6 = -1;
    final Runnable G6 = new Q1(this);
    int H6 = -1;
    boolean[] I6 = new boolean[8];
    int J6 = -1;
    int K6 = -1;
    int L6 = -1;
    int M6 = -1;
    int N6 = -1;
    final Runnable V6 = new RunnableC0011c2(this);
    static volatile VehicleActivity activeInstance = null;
    static android.os.Handler sFastWorker = null;
    static android.os.Handler sSpeedWorker = null;
    static android.os.Handler sBgWorker = null;
    static android.os.Handler sSnapWorker = null;

    static synchronized android.os.Handler speedWorker() {
        if (sSpeedWorker == null) {
            android.os.HandlerThread ht = new android.os.HandlerThread("evl-speed-20hz", android.os.Process.THREAD_PRIORITY_DISPLAY);
            ht.start();
            sSpeedWorker = new android.os.Handler(ht.getLooper());
        }
        return sSpeedWorker;
    }

    static synchronized android.os.Handler fastWorker() {
        if (sFastWorker == null) {
            android.os.HandlerThread ht = new android.os.HandlerThread("evl-fast-worker", android.os.Process.THREAD_PRIORITY_MORE_FAVORABLE);
            ht.start();
            sFastWorker = new android.os.Handler(ht.getLooper());
        }
        return sFastWorker;
    }

    static synchronized android.os.Handler bgWorker() {
        if (sBgWorker == null) {
            android.os.HandlerThread ht = new android.os.HandlerThread("evl-bg-worker", android.os.Process.THREAD_PRIORITY_BACKGROUND);
            ht.start();
            sBgWorker = new android.os.Handler(ht.getLooper());
        }
        return sBgWorker;
    }

    static synchronized android.os.Handler snapWorker() {
        if (sSnapWorker == null) {
            android.os.HandlerThread ht = new android.os.HandlerThread("evl-snap-worker", android.os.Process.THREAD_PRIORITY_MORE_FAVORABLE);
            ht.start();
            sSnapWorker = new android.os.Handler(ht.getLooper());
        }
        return sSnapWorker;
    }

    C0059o2 bgDrawable = null;
    AmbientSparkleView sparkleView = null;
    int pendingNewTab = -1;

    static boolean switchTabIfActive(final int tab) {
        final VehicleActivity act = activeInstance;
        if (act == null || tab < 0 || tab > 10) {
            return false;
        }
        act.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (act.S6) {
                    act.Z1(tab);
                } else {
                    act.pendingNewTab = tab;
                }
            }
        });
        return true;
    }
    int lastSnapC = -1;
    int lastSnapSpd = -1;
    Map lastSnapMap = null;
    SpeedGraphView tripSpeedGraphCompact = null;
    SpeedGraphView tripSpeedGraphFull = null;
    final int[] speedBuf = new int[180];
    int speedBufCount = 0;
    long lastSpeedSampleAt = 0L;
    TextView[] lampPills = null;
    static final String[] CUSTOM_AMBIENT_HEX = {
        "FFFFFF", "FEF08A", "F59E0B", "FB7185", "FF4D94", "D946EF",
        "A855F7", "6366F1", "38BDF8", "2DD4BF", "34D399", "EF4444"
    };
    static final int[] CUSTOM_SPEED_MS = {
        500, 1000, 2000, 3000, 5000, 10000, 15000, 20000, 30000, 45000, 60000
    };
    TextView customPlayBtn = null;
    TextView customSpeedLabel = null;
    View[] customSwatchViews = null;

    void recordSpeedSample(int spd) {
        if (spd < 0) return;
        long now = System.currentTimeMillis();
        if (this.speedBufCount >= 2 && now - this.lastSpeedSampleAt < 2000L) {
            return;
        }
        this.lastSpeedSampleAt = now;
        if (this.speedBufCount < this.speedBuf.length) {
            this.speedBuf[this.speedBufCount++] = spd;
        } else {
            System.arraycopy(this.speedBuf, 1, this.speedBuf, 0, this.speedBuf.length - 1);
            this.speedBuf[this.speedBuf.length - 1] = spd;
        }
        syncSpeedGraphs();
    }

    void syncSpeedGraphs() {
        int[] copy = new int[this.speedBufCount];
        System.arraycopy(this.speedBuf, 0, copy, 0, this.speedBufCount);
        if (this.tripSpeedGraphCompact != null && this.k == 1) {
            this.tripSpeedGraphCompact.setData(copy, true);
        }
        if (this.tripSpeedGraphFull != null && this.k == 3) {
            this.tripSpeedGraphFull.setData(copy, false);
        }
    }
    int lastFastSpd = -999;
    String lastFastData = null;
    volatile boolean fastBusy = false;
    volatile boolean speedBusy = false;
    // Dedicated 20Hz (50ms) calibrated speedometer loop (decoupled from slow CAN dumps)
    final Runnable speedTick = new Runnable() {
        @Override
        public void run() {
            if (!VehicleActivity.this.b || !VehicleActivity.this.S6) {
                return;
            }
            final int page = VehicleActivity.this.k;
            if (page != 0 && page != 1) {
                return;
            }
            if (!VehicleActivity.this.speedBusy) {
                VehicleActivity.this.speedBusy = true;
                speedWorker().post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            final int spd;
                            if (A7) {
                                int raw = j0() ? (int) x1(k0("drive-speed.txt"), 0.0d) : 0;
                                spd = SpeedCalibrator.get(VehicleActivity.this).applyCalibration(raw);
                            } else {
                                SpeedCalibrator cal = SpeedCalibrator.get(VehicleActivity.this);
                                int cached = cal.getLatestCalibratedKmh();
                                if (cached >= 0 && cal.getLatestSpeedAgeMs() <= 60L) {
                                    spd = cached;
                                } else {
                                    spd = cal.sampleAndGetCalibratedSpeed();
                                }
                            }
                            VehicleActivity.this.f84a.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (!VehicleActivity.this.b || !VehicleActivity.this.S6) {
                                        return;
                                    }
                                    VehicleActivity.this.applySpeedOnlyUpdate(spd);
                                }
                            });
                        } catch (Throwable ignored) {
                        } finally {
                            VehicleActivity.this.speedBusy = false;
                        }
                    }
                });
            }
            VehicleActivity.this.f84a.removeCallbacks(this);
            VehicleActivity.this.f84a.postDelayed(this, 50L); // 20Hz
        }
    };
    final Runnable fastTick = new Runnable() {
        @Override
        public void run() {
            if (!VehicleActivity.this.b || !VehicleActivity.this.S6) {
                return;
            }
            final int page = VehicleActivity.this.k;
            if (page == 4) {
                VehicleActivity.this.o1(VehicleActivity.this.Y2);
                VehicleActivity.this.f84a.removeCallbacks(this);
                VehicleActivity.this.f84a.postDelayed(this, 150L);
                return;
            }
            if (page != 1 && page != 2) {
                return;
            }
            if (!VehicleActivity.this.fastBusy) {
                VehicleActivity.this.fastBusy = true;
                fastWorker().post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            final String fastData = !A7 ? v2(9) : null;
                            VehicleActivity.this.f84a.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (!VehicleActivity.this.b || !VehicleActivity.this.S6) {
                                        return;
                                    }
                                    VehicleActivity.this.applyFastUpdate(-1, fastData);
                                }
                            });
                        } catch (Throwable unused) {
                        } finally {
                            VehicleActivity.this.fastBusy = false;
                        }
                    }
                });
            }
            VehicleActivity.this.f84a.removeCallbacks(this);
            VehicleActivity.this.f84a.postDelayed(this, page == 1 ? 100L : 150L);
        }
    };

    void cacheSnapshot(int c, int spd, Map map) {
        this.lastSnapC = c;
        this.lastSnapSpd = spd;
        this.lastSnapMap = map;
    }

    void showThemePicker() {
        final android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout rootBox = new LinearLayout(this);
        rootBox.setOrientation(1);
        rootBox.setPadding(n0(20.0f), n0(14.0f), n0(20.0f), n0(16.0f));
        rootBox.setBackgroundDrawable(J1(e7, i7, 18));

        ExternalThemeManager.reload(this);
        String[] ids = casper.ev.open.app.M0.f49a;
        LinearLayout head = new LinearLayout(this);
        head.setGravity(16);
        TextView title = m2(18.0f, f7, true);
        title.setText("콕핏 테마 선택 (" + ids.length + "종)");
        head.addView(title, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView closeBtn = m2(13.0f, g7, true);
        closeBtn.setText("닫기");
        closeBtn.setPadding(n0(12.0f), n0(4.0f), n0(12.0f), n0(4.0f));
        closeBtn.setBackgroundDrawable(J1(d7, i7, 10));
        closeBtn.setClickable(true);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        head.addView(closeBtn);
        rootBox.addView(head, new LinearLayout.LayoutParams(-1, -2));

        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(1);
        for (int r = 0; r < ids.length; r += 2) {
            LinearLayout pairRow = new LinearLayout(this);
            pairRow.setOrientation(0);
            for (int c = 0; c < 2; c++) {
                int idx = r + c;
                LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
                if (c == 1) {
                    cellLp.leftMargin = n0(10.0f);
                }
                if (idx >= ids.length) {
                    pairRow.addView(new View(this), cellLp);
                    continue;
                }
                final String tid = ids[idx];
                boolean sel = tid.equals(casper.ev.open.app.M0.c);
                LinearLayout row = new LinearLayout(this);
                row.setGravity(16);
                row.setPadding(n0(12.0f), n0(8.0f), n0(14.0f), n0(8.0f));
                row.setBackgroundDrawable(J1(sel ? j7 : d7, sel ? m7 : i7, 12));

                View dot = new View(this);
                dot.setBackgroundDrawable(J1(casper.ev.open.app.M0.swatch[idx], 0x44FFFFFF, 9));
                LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(n0(16.0f), n0(16.0f));
                dp.rightMargin = n0(10.0f);
                row.addView(dot, dp);

                LinearLayout col = new LinearLayout(this);
                col.setOrientation(1);
                TextView tvName = m2(15.0f, f7, true);
                tvName.setText(casper.ev.open.app.M0.b[idx]);
                tvName.setSingleLine(true);
                tvName.setEllipsize(TextUtils.TruncateAt.END);
                TextView tvDesc = m2(11.5f, g7, false);
                tvDesc.setText(casper.ev.open.app.M0.desc[idx]);
                tvDesc.setSingleLine(true);
                tvDesc.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(tvName);
                col.addView(tvDesc);
                row.addView(col, new LinearLayout.LayoutParams(0, -2, 1.0f));

                TextView chk = m2(16.0f, m7, true);
                chk.setText(sel ? "✓" : "");
                chk.setPadding(n0(6.0f), 0, 0, 0);
                row.addView(chk);

                row.setClickable(true);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        boolean hasExt = (ExternalThemeManager.get(tid) != null)
                                || ExternalThemeManager.hasSdImageOverride(tid);
                        if (!tid.equals(casper.ev.open.app.M0.c) || hasExt) {
                            casper.ev.open.app.M0.f(VehicleActivity.this, tid);
                            if (VehicleActivity.this.bgDrawable != null) {
                                VehicleActivity.this.bgDrawable.releaseCache();
                            }
                            if (getIntent() != null) {
                                getIntent().removeExtra("theme");
                            }
                            recreate();
                        }
                    }
                });
                pairRow.addView(row, cellLp);
            }
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(-1, -2);
            prLp.topMargin = n0(8.0f);
            grid.addView(pairRow, prLp);
        }
        sv.addView(grid);
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int maxSvH = Math.min(n0(300.0f), (int) (dm.heightPixels * 0.68f));
        LinearLayout.LayoutParams svp = new LinearLayout.LayoutParams(-1, -2);
        svp.topMargin = n0(6.0f);
        sv.setOverScrollMode(2);
        rootBox.addView(sv, svp);

        TextView extHint = m2(10.5f, h7, false);
        extHint.setText("외부 테마: /sdcard/CasperThemes/<ID>/theme.json (열 때마다 자동 스캔)");
        extHint.setGravity(17);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = n0(8.0f);
        rootBox.addView(extHint, hintLp);

        dialog.setContentView(rootBox);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            int dlgW = Math.min(n0(820.0f), (int) (dm.widthPixels * 0.86f));
            dialog.getWindow().setLayout(dlgW, -2);
            dialog.getWindow().setGravity(17);
        }
        dialog.show();
    }

    void updateCarTopXray(Map map) {
        if (map == null || this.x4 == null) {
            return;
        }
        int blower = V0(map, "mMainBlowerLevel", 0);
        int acOn = V0(map, "mAcOnOff", 0);
        float drTemp = v0(map, "mDrTempC", 22.0f);
        float ambTemp = v0(map, "mAmbientTempC", -99.0f);
        float outC = (ambTemp > -90.0f) ? ambTemp : Float.NaN;
        int hvacMode = casper.ev.open.app.w2.HVAC_OFF;
        if (blower > 1) {
            if (acOn == 1) {
                hvacMode = casper.ev.open.app.w2.HVAC_COOL;
            } else if (drTemp >= 23.0f || (!Float.isNaN(outC) && drTemp > outC + 2.0f)) {
                hvacMode = casper.ev.open.app.w2.HVAC_HEAT;
            } else {
                hvacMode = casper.ev.open.app.w2.HVAC_VENT;
            }
        }
        boolean driverOnly = V0(map, "mDriverOnly", 0) == 1;
        boolean wheelHeat = V0(map, "wheelHeat", 0) == 1;
        int sDrv = V0(map, "seatDrv", -1);
        int sPas = V0(map, "seatPas", -1);
        int drvHeat = (sDrv == 6) ? 1 : (sDrv == 7 || sDrv == 8) ? 2 : 0;
        int pasHeat = (sPas == 6) ? 1 : (sPas == 7 || sPas == 8) ? 2 : 0;
        int drvVent = (sDrv == 3) ? 1 : (sDrv == 4 || sDrv == 5) ? 2 : 0;
        int pasVent = (sPas == 3) ? 1 : (sPas == 4 || sPas == 5) ? 2 : 0;
        boolean lowBeam = V0(map, "lowL", 0) == 1 || V0(map, "lowR", 0) == 1;
        boolean highBeam = V0(map, "highL", 0) == 1 || V0(map, "highR", 0) == 1;
        boolean brakeOn = V0(map, "stopL", 0) == 1 || V0(map, "stopR", 0) == 1 || v0(map, "brake", 0.0f) > 0.5f;
        boolean charging = V0(map, "fastCharging", 0) == 1 || V0(map, "mChgSts", 0) == 1 || V0(map, "mStdCha", 0) == 1;
        boolean rearDefog = V0(map, "rearDefog", 0) == 1;
        w2[] views = {this.x4, this.V, this.F3};
        for (int vi = 0; vi < views.length; vi++) {
            if (views[vi] != null) {
                views[vi].h(hvacMode, driverOnly, wheelHeat, drvHeat, pasHeat, drvVent, pasVent, outC, lowBeam, highBeam, brakeOn, charging, rearDefog);
            }
        }
        if (this.lampPills != null && this.lampPills.length == 3) {
            boolean[] states = {brakeOn, rearDefog, charging};
            int[] cols = {0xFFEF4444, 0xFFF59E0B, 0xFF22C55E};
            for (int li = 0; li < 3; li++) {
                boolean on = states[li];
                this.lampPills[li].setTextColor(on ? cols[li] : h7);
                this.lampPills[li].setBackgroundDrawable(J1(on ? ((cols[li] & 0x00FFFFFF) | 0x26000000) : j7, on ? ((cols[li] & 0x00FFFFFF) | 0x88000000) : i7, 8));
            }
        }
    }

    void applySpeedOnlyUpdate(int spd) {
        if (spd < 0) {
            return;
        }
        if (this.k == 0) {
            if (spd != this.lastFastSpd) {
                this.lastFastSpd = spd;
                String spdStr = String.valueOf(spd);
                this.W.setText(spdStr);
                this.I.setText(spdStr + " km/h");
            }
            return;
        }
        if (this.k == 1) {
            if (spd != this.lastFastSpd) {
                this.lastFastSpd = spd;
                this.W.setText(String.valueOf(spd));
                this.v2.a(spd);
            }
            recordSpeedSample(spd);
        }
    }

    void applyFastUpdate(int spd, String fastData) {
        if (this.k == 0) {
            if (spd >= 0 && spd != this.lastFastSpd) {
                this.lastFastSpd = spd;
                String spdStr = String.valueOf(spd);
                this.W.setText(spdStr);
                this.I.setText(spdStr + " km/h");
            }
            return;
        }
        if (this.k == 2) {
            if (fastData != null && fastData.length() > 0 && !fastData.equals(this.lastFastData)) {
                this.lastFastData = fastData;
                Map fm = c1(fastData);
                float brk = v0(fm, "brake", -1.0f);
                if (brk >= 0.0f) {
                    boolean brkOn = brk > 0.5f;
                    if (this.x4 != null && this.x4.brakeLight != brkOn) {
                        this.x4.brakeLight = brkOn;
                        this.x4.invalidate();
                    }
                    if (this.lampPills != null && this.lampPills.length >= 1 && this.lampPills[0] != null) {
                        int col = 0xFFEF4444;
                        this.lampPills[0].setTextColor(brkOn ? col : h7);
                        this.lampPills[0].setBackgroundDrawable(J1(brkOn ? ((col & 0x00FFFFFF) | 0x26000000) : j7, brkOn ? ((col & 0x00FFFFFF) | 0x88000000) : i7, 8));
                    }
                }
            }
            return;
        }
        if (this.k != 1) {
            return;
        }
        if (spd >= 0 && spd != this.lastFastSpd) {
            this.lastFastSpd = spd;
            this.W.setText(String.valueOf(spd));
            this.v2.a(spd);
        }
        if (spd >= 0) {
            recordSpeedSample(spd);
        }
        if (fastData == null || fastData.length() == 0 || fastData.equals(this.lastFastData)) {
            return;
        }
        this.lastFastData = fastData;
        Map fm = c1(fastData);
        float pedal = v0(fm, "pedal", -1.0f);
        float brake = v0(fm, "brake", -1.0f);
        float longg = v0(fm, "longg", 99.0f);
        float sas = v0(fm, "sas", 9999.0f);
        if (pedal >= 0.0f) {
            this.Y.setText(String.format(Locale.US, "%.0f %%", Float.valueOf(pedal)));
            this.l0.a(pedal / 100.0f);
        }
        if (brake >= 0.0f) {
            this.Z.setText(String.format(Locale.US, "%.1f bar", Float.valueOf(brake)));
            this.m0.a(brake / 40.0f);
        }
        if (longg < 90.0f) {
            this.a0.setText(String.format(Locale.US, "%.2f G", Float.valueOf(Math.abs(longg) < 0.005f ? 0.0f : longg)));
        }
        if (sas < 9000.0f) {
            this.o0.a(-sas);
            float abs = Math.abs(sas);
            this.b0.setText(abs < 0.5f ? "0°" : String.format(Locale.US, "%s %.0f°", sas > 0.0f ? "Left" : "Right", Float.valueOf(abs)));
        }
        String gStr = G0(V0(fm, "gear", -1));
        if (gStr != null && this.lastSnapC != 1) {
            this.Z6 = gStr;
            this.X.setText(H0(gStr));
        }
    }

    static void onNowPlayingPush() {
        final VehicleActivity act = activeInstance;
        if (act == null || !act.b || !act.S6) {
            return;
        }
        act.f84a.post(new Runnable() {
            @Override
            public void run() {
                if (!act.b || !act.S6) {
                    return;
                }
                if (act.k == 0 || act.k == 3) {
                    act.X1(act.lastSnapC, act.lastSnapMap);
                    if (act.k == 0) {
                        act.P0();
                    }
                }
            }
        });
    }
    int Y6 = -1;
    String b7 = "";
    String c7 = "";

    static void A2(StringBuilder sb, String str) {
        if (str.length() > 0) {
            sb.append(sb.length() > 0 ? " · " : "");
            sb.append(str);
        }
    }

    static String C2(int i) {
        return (i <= 0 || i >= 9) ? "" : new String[]{"", "맑음", "구름 조금", "구름 많음", "흐림", "비", "비 또는 눈", "눈", "소나기"}[i];
    }

    static String E2(int i) {
        return i < 0 ? "—" : i == 0 ? "닫힘" : i >= 3 ? "많이 열림" : "조금 열림";
    }

    static String F0(int i) {
        if (i < 60000) {
            int i2 = i % 1000;
            if (i2 == 0) {
                return (i / 1000) + "초";
            }
            return (i / 1000) + "." + (i2 / 100) + "초";
        }
        int i3 = i / 60000;
        int i4 = (i % 60000) / 1000;
        if (i4 == 0) {
            return i3 + "분";
        }
        return i3 + "분 " + i4 + "초";
    }

    static String G0(int i) {
        if (i == 0) {
            return "P";
        }
        if (i == 5) {
            return "D";
        }
        if (i == 6) {
            return "N";
        }
        if (i != 7) {
            return null;
        }
        return "R";
    }

    static String G2(String str) {
        if (str == null) {
            return "";
        }
        String trim = str.trim();
        String[][] strArr = {new String[]{"RAILWAY CROSSING", "철도 건널목"}, new String[]{"SCHOOL ZONE", "어린이 보호구역"}, new String[]{"SPEED BUMP", "과속방지턱"}, new String[]{"FALLING ROCKS", "낙석 주의"}, new String[]{"FOGY AREA", "안개 구간"}, new String[]{"DOWN HILL", "내리막길"}, new String[]{"TRAFFIC CAMERA", "교통 감시 카메라"}, new String[]{"RED LIGHT TRAP", "신호 단속"}, new String[]{"BUS ONLY TRAP", "버스전용차로 단속"}, new String[]{"SHOULDER TRAP", "갓길 단속"}, new String[]{"OVERLOADED TRAP", "과적 단속"}, new String[]{"PARKING STOPPING TRAP", "주정차 단속"}, new String[]{"LEFT CURVE CONTINUOUSLY", "연속 굽은 길"}, new String[]{"RIGHT CURVE CONTINUOUSLY", "연속 굽은 길"}};
        for (int i = 0; i < 14; i++) {
            String[] strArr2 = strArr[i];
            if (trim.startsWith(strArr2[0])) {
                return strArr2[1];
            }
        }
        return "";
    }

    static String H0(String str) {
        return "P".equals(str) ? "주차" : "N".equals(str) ? "중립" : "R".equals(str) ? "후진" : "D".equals(str) ? "주행" : str;
    }

    static String I1(File file) {
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            byte[] bArr = new byte[4096];
            int read = fileInputStream.read(bArr);
            fileInputStream.close();
            if (read > 0) {
                return new String(bArr, 0, read, "UTF-8");
            }
        } catch (Throwable unused) {
        }
        return "";
    }

    static void K1(TextView textView, String str) {
        Object tag = textView.getTag();
        if (tag instanceof TextView) {
            TextView textView2 = (TextView) tag;
            if (textView2.getText().toString().equals(str)) {
                return;
            }
            textView2.setText(str);
        }
    }

    static CharSequence L0(String str, String str2) {
        SpannableString spannableString = new SpannableString(str + " " + str2);
        spannableString.setSpan(new RelativeSizeSpan(0.42f), str.length(), spannableString.length(), 0);
        return spannableString;
    }

    static String M0(long j) {
        StringBuilder sb;
        long j2 = j / 60;
        long j3 = j % 60;
        if (j2 > 0) {
            sb = new StringBuilder();
            sb.append(j2);
            sb.append("시간 ");
        } else {
            sb = new StringBuilder();
        }
        sb.append(j3);
        sb.append("분");
        return sb.toString();
    }

    /* JADX WARN: Code restructure failed: missing block: B:16:0x0034, code lost:
    
        if (r6 == 3) goto L10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:6:0x0015, code lost:
    
        if (r6 == 6) goto L10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:7:0x0018, code lost:
    
        r1 = 2;
     */
    /* JADX WARN: Code restructure failed: missing block: B:8:0x0019, code lost:
    
        r4.append(r1);
        r4.append("단");
     */
    /* JADX WARN: Code restructure failed: missing block: B:9:0x0023, code lost:
    
        return r4.toString();
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static String P1(int i) {
        if (i >= 6 && i <= 8) {
            return "열선 " + (i - 5) + "단";
        }
        if (i >= 3 && i <= 5) {
            return "통풍 " + (i - 2) + "단";
        }
        return i == 2 ? "꺼짐" : "—";
    }

    static boolean[] T(Map map) {
        int V0 = V0(map, "mDrMode", -1);
        return new boolean[]{V0(map, "mAuto", -1) == 1, V0(map, "mDriverOnly", -1) == 1, V0 == 5 || V0 == 10, V0(map, "rearDefog", -1) == 1, V0 == 0 && V0(map, "mMainBlowerLevel", -1) == 0, V0(map, "mAcOnOff", -1) == 1, V0(map, "mIntake", -1) == 1, V0(map, "mArClnIND", -1) == 2};
    }

    static String U(float f) {
        return (f < 0.0f || f > 360.0f) ? "" : new String[]{"북쪽", "북동쪽", "동쪽", "남동쪽", "남쪽", "남서쪽", "서쪽", "북서쪽"}[Math.round(f / 45.0f) % 8];
    }

    static int V0(Map map, String str, int i) {
        try {
            String str2 = (String) map.get(str);
            return str2.startsWith("0x") ? Integer.parseInt(str2.substring(2), 16) : (int) Float.parseFloat(str2);
        } catch (Exception unused) {
            return i;
        }
    }

    static String W(int i, int i2, int i3, int i4) {
        if (A7) {
            return "ok";
        }
        IBinder n = AbstractC0024g.n("casper.ev.open.vehicle");
        if (n == null) {
            return null;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            obtain.writeInterfaceToken("casper.ev.open.vehicle.IVehicle");
            obtain.writeInt(i);
            obtain.writeInt(i2);
            obtain.writeInt(i3);
            obtain.writeInt(i4);
            if (n.transact(7, obtain, obtain2, 0)) {
                String readString = obtain2.readString();
                obtain.recycle();
                obtain2.recycle();
                return readString;
            }
        } catch (Exception unused) {
        } catch (Throwable th) {
            obtain.recycle();
            obtain2.recycle();
            throw th;
        }
        obtain.recycle();
        obtain2.recycle();
        return null;
    }

    static void Y1(TextView textView, String str, int i) {
        if (textView instanceof C0048m) {
            ((C0048m) textView).f(str.split(" · "), i);
        } else {
            textView.setText(str);
        }
    }

    static int Z(int i) {
        if (i <= 0) {
            return 0;
        }
        return i <= 20 ? i * 500 : i <= 70 ? ((i - 20) * 1000) + 10000 : Math.min(480000, ((i - 70) * 10000) + 60000);
    }

    static int Z0(int[] iArr, int i) {
        for (int i2 = 0; i2 < iArr.length; i2++) {
            if (iArr[i2] == i) {
                return i2;
            }
        }
        return -1;
    }

    static int b0(int i) {
        if (i <= 0) {
            return 0;
        }
        return i <= 10000 ? Math.max(1, Math.round(i / 500.0f)) : i <= 60000 ? Math.round((i - 10000) / 1000.0f) + 20 : Math.min(112, Math.round((i - 60000) / 10000.0f) + 70);
    }

    static String c(byte[] bArr) {
        if (bArr == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : bArr) {
            int i = b & 255;
            if (i >= 32 && i < 127) {
                sb.append((char) i);
            }
        }
        return sb.toString().trim();
    }

    static Map c1(String str) {
        HashMap hashMap = new HashMap();
        if (str != null) {
            for (String str2 : str.split("\n")) {
                int indexOf = str2.indexOf(61);
                if (indexOf > 0) {
                    hashMap.put(str2.substring(0, indexOf).trim(), str2.substring(indexOf + 1).trim());
                }
            }
        }
        return hashMap;
    }

    static byte[] f0(Map map, String str) {
        byte[] y2 = y2((String) map.get(str));
        if (y2 == null || y2.length < 6 || (y2[2] & 255) != 98) {
            return null;
        }
        int length = y2.length - 5;
        byte[] bArr = new byte[length];
        System.arraycopy(y2, 5, bArr, 0, length);
        return bArr;
    }

    static Bitmap g0(File file) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            int i = 1;
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getPath(), options);
            if (options.outWidth <= 0) {
                return null;
            }
            while (true) {
                int i2 = i * 2;
                if (options.outWidth / i2 < 320) {
                    BitmapFactory.Options options2 = new BitmapFactory.Options();
                    options2.inSampleSize = i;
                    return BitmapFactory.decodeFile(file.getPath(), options2);
                }
                i = i2;
            }
        } catch (Throwable unused) {
            return null;
        }
    }

    static String h0() {
        StringBuilder sb = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();
        int i = 0;
        while (true) {
            String str = "CE";
            if (i >= 32) {
                break;
            }
            if (i == 7) {
                str = "CD";
            }
            sb.append(str);
            i++;
        }
        for (int i2 = 0; i2 < 20; i2++) {
            sb2.append("CE");
        }
        return "0101=C82D620101EFFBE7EDA0000000000000120D5C080807070807070030CB17CB030000900004125400040760000158DD0001498A015984AA000155000000000BB8\n0105=C82D620105FFFB740F07D00107D01A1A161A1A191519CC25B2000050170003E801569E00BE00000000000000191A181A\n0102=C82D620102FFFFFFFF" + ((Object) sb) + "\n0103=C82D620103FFFFFFFF" + ((Object) sb) + "\n0104=C82D620104FFFFF000" + ((Object) sb2) + "000000000100010003161E00\nF187=C82D62F18733373530302D474B303030\nF189=C82D62F1894158312E3030\nF18C=C82D62F18C424D53323530313031\n";
    }

    static String i(byte[] bArr) {
        if (bArr != null && bArr.length >= 3) {
            StringBuilder sb = new StringBuilder();
            for (byte b : bArr) {
                sb.append(String.format("%02X", Integer.valueOf(b & 255)));
            }
            String sb2 = sb.toString();
            if (!sb2.matches("[0-9]+")) {
                return "";
            }
            if (sb2.length() >= 8 && sb2.startsWith("20")) {
                return sb2.substring(0, 4) + "-" + sb2.substring(4, 6) + "-" + sb2.substring(6, 8);
            }
            if (sb2.length() == 6) {
                return "20" + sb2.substring(0, 2) + "-" + sb2.substring(2, 4) + "-" + sb2.substring(4, 6);
            }
        }
        return "";
    }

    static boolean i0() {
        if (A7) {
            return "car".equals(B7) || "drive".equals(B7);
        }
        return false;
    }

    static boolean j0() {
        return A7 && "drive".equals(B7);
    }

    static String j1(int i) {
        String str;
        if (i <= 0 || i >= 65535) {
            return "—";
        }
        if (i < 60) {
            return i + "분";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(i / 60);
        sb.append("시간");
        int i2 = i % 60;
        if (i2 > 0) {
            str = " " + i2 + "분";
        } else {
            str = "";
        }
        sb.append(str);
        return sb.toString();
    }

    static String j2(String str) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, "");
        } catch (Throwable unused) {
            return "";
        }
    }

    static String k(int[] iArr) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        int i2 = 0;
        for (int i3 = 0; i3 < 5; i3++) {
            if (iArr[i3] == 3) {
                if (sb.length() > 0) {
                    sb.append(" · ");
                }
                sb.append(p7[i3]);
            }
            if (iArr[i3] == 1) {
                if (i3 < 2) {
                    i++;
                } else {
                    i2++;
                }
            }
        }
        if (sb.length() > 0) {
            return ((Object) sb) + " 미착용";
        }
        String str = "앞 " + i + " 착용";
        if (i2 <= 0) {
            return str;
        }
        return str + " · 뒤 " + i2 + " 착용";
    }

    static String k0(String str) {
        if (!i0()) {
            return null;
        }
        try {
            File file = new File("/data/local/tmp/evl-demo/" + str);
            if (!file.canRead()) {
                return null;
            }
            int length = (int) file.length();
            byte[] bArr = new byte[length];
            FileInputStream fileInputStream = new FileInputStream(file);
            int i = 0;
            while (i < length) {
                int read = fileInputStream.read(bArr, i, length - i);
                if (read <= 0) {
                    break;
                }
                i += read;
            }
            fileInputStream.close();
            return new String(bArr, 0, i, "UTF-8");
        } catch (Throwable unused) {
            return null;
        }
    }

    static int l2(float f) {
        return Math.round((f - 14.0f) * 2.0f);
    }

    static String m1(long j) {
        if (j > 36000) {
            j /= 1000;
        }
        return (j / 60) + ":" + String.format(Locale.US, "%02d", Long.valueOf(j % 60));
    }

    static String o0(String str) {
        if (str == null) {
            return "";
        }
        String upperCase = str.toUpperCase(Locale.US);
        return upperCase.startsWith("ECO") ? "ECO" : upperCase.startsWith("NORMAL") ? "NORMAL" : upperCase.startsWith("SPORT") ? "SPORT" : upperCase.startsWith("SNOW") ? "SNOW" : "";
    }

    static void r2(String str, long j) {
        Log.i("EVL_T", str + " " + (SystemClock.uptimeMillis() - j) + " ms");
    }

    static String t1(String str, String str2, String str3) {
        if (str == null) {
            return null;
        }
        for (String str4 : str.split("\n")) {
            int indexOf = str4.indexOf(124);
            int i = indexOf + 1;
            int indexOf2 = str4.indexOf(61, i);
            if (indexOf >= 0 && indexOf2 >= 0 && str4.startsWith(str2) && str4.substring(i, indexOf2).endsWith(str3)) {
                return str4.substring(indexOf2 + 1).trim();
            }
        }
        return null;
    }

    /* JADX WARN: Code restructure failed: missing block: B:19:0x000e, code lost:
    
        if (r7 == 6) goto L7;
     */
    /* JADX WARN: Code restructure failed: missing block: B:20:0x0010, code lost:
    
        r7 = 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:21:0x0012, code lost:
    
        r7 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x0017, code lost:
    
        if (r7 == 3) goto L7;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static int u1(int i, boolean z) {
        if (z) {
            if (i == 8 || i == 7) {
                return 6;
            }
            if (i == 6) {
                return 2;
            }
            return 8;
        }
        if (i == 5 || i == 4) {
            return 3;
        }
        if (i == 3) {
            return 2;
        }
        return 5;
    }

    static float v0(Map map, String str, float f) {
        try {
            return Float.parseFloat((String) map.get(str));
        } catch (Exception unused) {
            return f;
        }
    }

    static String v2(int i) {
        if (A7) {
            String k0 = k0(i == 1 ? j0() ? "drive-tx1.txt" : "tx1.txt" : i == 2 ? "tx2.txt" : "tx3.txt");
            if (k0 == null) {
                k0 = i == 1 ? "sas=6.0\npedal=0.0\nbrake=7.5\nlongg=-0.02\nrange=308\nmDrvUnlockState=1\nmPasUnlockState=0\nmRLUnlockState=0\nmRRUnlockState=0\nmDrvOpenedState=0\nmPasOpenedState=0\nmRLOpenedState=0\nmRROpenedState=0\nmTrunkOpenedState=0\nmDrMode=3\nmAcOnOff=1\nmMainBlowerLevel=2\nmDrTempC=24.0\nmAmbientTempC=3.0\nmDisplaySoc=186\nodo=12840\nbeltDrv=1\nbeltPas=0\noccPas=0\nlowL=1\nlowR=1\nhighL=0\nhighR=0\nstopL=1\nstopR=1\nwasher=0\nbeltRL=0\nbeltRC=0\nbeltRR=0\nmatRL=0\nmatRR=0\nmil=0\nbmsMil=0\nodoStart=12828.4\nodoNow=12840.7\nmNotCharQuickRemTimeEV=72\nmNotCharEVSERemTimeEV=90\nmNotCharICCBRemTimeDOM=270\ntargetSoc_slow=200\ntargetSoc_quick=200\nCHRG_V2XDISCHRGLIMSOCVAL_SYNC=40\nBmsEvEnergyCapa=49000\npower_e_comp=36\npower_OtherECU=43\nmAvgFCI=14\nspdLimit=50\ncompass=45.0\nwarnZone=SCHOOL ZONE\ntripMotWh=1035\ntripGenWh=198\ntripClimWh=65\ntripLdcWh=8\ndte_slow=385\ndte_quick=385\nXEV_BATHEATPWRMONCON_W=1200\nseatDrv=7\nseatPas=3\nwheelHeat=1\nwdwDrv=1\nwdwPas=0\nwinDrv=1\nsunroof=1\nfastCharging=0\nmChgSts=0\nmStdCha=0\nevRdy=1\nVCU_UTILMODUSMSTA=1\nCF_LDC_12VCHARGE=1\nbat12soc=0\nbat12state=0\nbat12inv=0\nbat12err=0\n" : i == 2 ? h0() : "res_weather_info_from_cds_to_tmu|x.mReadAndSaveWeatherInfoList[0].currentLocTitle=광주시 광산구\nres_weather_info_from_cds_to_tmu|x.mReadAndSavePresentWeatherInfoList[0].value=-0.3\nres_weather_info_from_cds_to_tmu|x.mReadAndSavePresentWeatherInfoList[0].icon=3\nres_weather_info_from_cds_to_tmu|x.mReadAndSaveForecastWeatherInfoList[0].valueMinTemp=1.0\nres_weather_info_from_cds_to_tmu|x.mReadAndSaveForecastWeatherInfoList[0].valueMaxTemp=15.0\nres_weather_info_from_cds_to_tmu|x.mReadAndSaveForecastWeatherInfoList[0].rainfallproability=40.0\ncom.broadcom.bt.avrcp.profile.action.PLAY_INFO|PLAYING=true\ncom.broadcom.bt.hfdevice.hfbtcm.action.BTCM_A2DP_ICON_INFO|x.BTCM_PROFILE_ICON_STATE=true\ncom.broadcom.bt.hfdevice.hfbtcm.action.BTCM_HFP_ICON_INFO|x.BTCM_PROFILE_ICON_STATE=true\n";
            }
            return (C7 && i == 1 && k0 != null) ? k0.replace("VCU_UTILMODUSMSTA=1", "VCU_UTILMODUSMSTA=2") : k0;
        }
        IBinder n = AbstractC0024g.n("casper.ev.open.vehicle");
        if (n == null) {
            return null;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            if (n.transact(i, obtain, obtain2, 0)) {
                String readString = obtain2.readString();
                obtain.recycle();
                obtain2.recycle();
                return readString;
            }
        } catch (Exception unused) {
        } catch (Throwable th) {
            obtain.recycle();
            obtain2.recycle();
            throw th;
        }
        obtain.recycle();
        obtain2.recycle();
        return null;
    }

    static float w0(int i, float f) {
        if (i <= 0 || i >= 1000) {
            return -1.0f;
        }
        return i / 10.0f;
    }

    static double x1(String str, double d) {
        try {
            return Double.parseDouble(str.trim());
        } catch (Throwable unused) {
            return d;
        }
    }

    static byte[] y2(String str) {
        if (str == null || str.length() % 2 != 0 || !str.matches("[0-9A-F]+")) {
            return null;
        }
        int length = str.length() / 2;
        byte[] bArr = new byte[length];
        for (int i = 0; i < length; i++) {
            int i2 = i * 2;
            bArr[i] = (byte) Integer.parseInt(str.substring(i2, i2 + 2), 16);
        }
        return bArr;
    }

    TextView[] A(FrameLayout frameLayout, String str, boolean z) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int i = z ? 3 : 5;
        TextView m2 = m2(12.0f, g7, false);
        m2.setText(str);
        m2.setSingleLine(true);
        m2.setGravity(i);
        TextView m22 = m2(16.0f, f7, true);
        m22.setText("—");
        m22.setSingleLine(true);
        m22.setGravity(i);
        m22.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(m2, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(m22, new LinearLayout.LayoutParams(-1, -2));
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        return new TextView[]{m2, m22};
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x042e  */
    /* JADX WARN: Removed duplicated region for block: B:105:0x0440  */
    /* JADX WARN: Removed duplicated region for block: B:113:0x046b  */
    /* JADX WARN: Removed duplicated region for block: B:120:0x0484  */
    /* JADX WARN: Removed duplicated region for block: B:123:0x04b2  */
    /* JADX WARN: Removed duplicated region for block: B:126:0x04d5  */
    /* JADX WARN: Removed duplicated region for block: B:129:0x04c8  */
    /* JADX WARN: Removed duplicated region for block: B:130:0x0498  */
    /* JADX WARN: Removed duplicated region for block: B:132:0x0452  */
    /* JADX WARN: Removed duplicated region for block: B:134:0x03b1  */
    /* JADX WARN: Removed duplicated region for block: B:136:0x0364  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x0330  */
    /* JADX WARN: Removed duplicated region for block: B:138:0x0300  */
    /* JADX WARN: Removed duplicated region for block: B:139:0x02d9  */
    /* JADX WARN: Removed duplicated region for block: B:141:0x02b0  */
    /* JADX WARN: Removed duplicated region for block: B:142:0x0284  */
    /* JADX WARN: Removed duplicated region for block: B:160:0x015e  */
    /* JADX WARN: Removed duplicated region for block: B:161:0x0133  */
    /* JADX WARN: Removed duplicated region for block: B:162:0x0112  */
    /* JADX WARN: Removed duplicated region for block: B:163:0x00eb  */
    /* JADX WARN: Removed duplicated region for block: B:26:0x00cf  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x00f7  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x011c  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x014c  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x0281  */
    /* JADX WARN: Removed duplicated region for block: B:55:0x029e  */
    /* JADX WARN: Removed duplicated region for block: B:63:0x02d7  */
    /* JADX WARN: Removed duplicated region for block: B:65:0x02dd  */
    /* JADX WARN: Removed duplicated region for block: B:68:0x02e4  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x0316  */
    /* JADX WARN: Removed duplicated region for block: B:74:0x033d  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x03af  */
    /* JADX WARN: Removed duplicated region for block: B:85:0x03ba  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void A0(Map map) {
        float f;
        float f2;
        CharSequence charSequence;
        String str;
        float f3 = 0.0f;
        float f4 = 0.0f;
        String str2 = "";
        float v0;
        float v02;
        int V0;
        float f5;
        float f6 = 0.0f;
        boolean z = false;
        float f8 = 0.0f;
        String str3 = "";
        CharSequence charSequence2 = null;
        boolean z2 = false;
        float f9 = 0.0f;
        String str4 = "";
        int i = 0;
        float f10 = 0.0f;
        if (this.f4 == null) {
            return;
        }
        float v03 = v0(map, "tripKm", -1.0f);
        float v04 = v0(map, "tripDrv", -1.0f);
        float v05 = v0(map, "tripIdle", -1.0f);
        float v06 = v0(map, "tripUsedKwh", -1.0f);
        float v07 = v0(map, "tripRegenKwh", -1.0f);
        float v08 = v0(map, "tripMotWh", -1.0f);
        float v09 = v0(map, "tripClimWh", -1.0f);
        float v010 = v0(map, "tripLdcWh", -1.0f);
        float v011 = v0(map, "tripBmsWh", 0.0f);
        TextView textView = this.f4;
        if (v03 >= 0.0f) {
            f = v03;
            f2 = v04;
            charSequence = L0(String.format(Locale.US, "%.1f", Float.valueOf(f)), "km");
        } else {
            f = v03;
            f2 = v04;
            charSequence = "—";
        }
        textView.setText(charSequence);
        float f11 = (f <= 0.0f || f2 <= 0.0f) ? -1.0f : f / (f2 / 3600.0f);
        try {
            String[] split = ((String) map.get("tripSpeedDist")).replaceAll("[\\[\\] ]", "").split(",");
            try {
                for (int min = Math.min(split.length, casper.ev.open.app.Q2.e.length) - 1; min >= 0; min--) {
                    if (Float.parseFloat(split[min]) > 0.0f) {
                        str = casper.ev.open.app.Q2.e[min];
                        break;
                    }
                }
            } catch (Throwable unused) {
                str = "";
                TextView textView2 = this.g4;
                StringBuilder sb = new StringBuilder();
                if (f2 < 0.0f) {
                }
                sb.append(str2);
                if (f3 < 0.0f) {
                }
                sb.append(f3 < 0.0f ? "  ·  평균 " + Math.round(f3) + " km/h" : "");
                if (str.length() <= 0) {
                }
                sb.append(str.length() <= 0 ? "  ·  최고 " + str + " 구간" : "");
                textView2.setText(sb.toString());
                float v012 = v0(map, "odoNow", -1.0f);
                this.h4.setText(v012 < 0.0f ? String.format(Locale.US, "%,.0f", Float.valueOf(v012)) : "—");
                v0 = v0(map, "range", -1.0f);
                v02 = v0(map, "tripRange0", -1.0f);
                if (v02 > 0.0f) {
                }
                if (v0 > 0.0f) {
                }
                this.k4.setText((v0 > 0.0f || v0 >= 2000.0f) ? "—" : Math.round(v0) + " km");
                V0 = V0(map, "mDisplaySoc", -1);
                int V02 = V0(map, "tripSoc0", -1);
                if (V0 >= 0) {
                }
                f5 = v06;
                float v013 = v0(map, "BmsEvEnergyCapa", -1.0f);
                TextView textView3 = this.i4;
                StringBuilder sb2 = new StringBuilder();
                sb2.append((Object) this.s.getText());
                sb2.append((f5 > 0.0f || v013 <= 0.0f) ? "" : String.format(Locale.US, " (−%.1f%%p)", Float.valueOf((100000.0f * f5) / v013)));
                textView3.setText(sb2.toString());
                this.i4.setTextColor(this.s.getCurrentTextColor());
                String o0 = o0(getSharedPreferences("nowplaying", 0).getString("driveMode", ""));
                TextView textView4 = this.j4;
                StringBuilder sb3 = new StringBuilder();
                String str5 = this.Z6;
                sb3.append(str5 != null ? "—" : "P".equals(str5) ? "Parking" : H0(this.Z6));
                if (o0.length() <= 0) {
                }
                sb3.append(o0.length() <= 0 ? " · " + o0 : "");
                textView4.setText(sb3.toString());
                if (f > 0.0f) {
                }
                float w0 = w0(V0(map, "mAvgFCI", -1), f6);
                if (w0 <= 0.0f) {
                }
                if (z) {
                }
                TextView textView5 = this.l4;
                if (f6 <= 0.0f) {
                }
                textView5.setText(charSequence2);
                TextView textView6 = this.m4;
                StringBuilder sb4 = new StringBuilder();
                if (f8 <= 0.0f) {
                }
                sb4.append(str4);
                if (f5 < 0.0f) {
                }
                sb4.append(f5 < 0.0f ? "  ·  사용 " + String.format(Locale.US, "%.1f kWh", Float.valueOf(f5)) : str3);
                sb4.append((f8 > 0.0f || z2) ? str3 : "  ·  추정");
                textView6.setText(sb4.toString());
                float max = Math.max(0.0f, v011);
                float[] fArr = {Math.max(0.0f, v08), Math.max(0.0f, v09), Math.max(0.0f, v010), max};
                float f12 = fArr[0] + fArr[1] + fArr[2] + max;
                this.t4.a(f12 <= 0.0f ? fArr : null);
                while (i < 4) {
                    break;
                }
                this.r4.setText((v09 > 0.0f || f8 <= 0.0f) ? str3 : String.format(Locale.US, "에어컨·히터에 약 %.1f km 분량 사용", Float.valueOf((v09 * f8) / f9)));
                if (v07 < 0.0f) {
                }
                this.n4.setText(v07 < 0.0f ? String.format(Locale.US, "%.1f", Float.valueOf(v07)) : "—");
                if (f5 > 0.0f) {
                }
                if (f10 < 0.0f) {
                }
                if (f10 < 0.0f) {
                }
                this.o4.setText(f10 < 0.0f ? Math.round(f10) + "%" : "—");
                this.u4.a((String) map.get("tripSpeedDist"));
                if (f2 < 0.0f) {
                }
                this.p4.setText(f2 < 0.0f ? Math.round(f2 / 60.0f) + "분" : "—");
                if (f4 >= 0.0f) {
                }
                this.q4.setText(f4 >= 0.0f ? Math.round(f4 / 60.0f) + "분" : "—");
            }
        } catch (Throwable unused2) {
        }
        str = "";
        TextView textView22 = this.g4;
        StringBuilder sb5 = new StringBuilder();
        if (f2 < 0.0f) {
            f3 = f11;
            StringBuilder sb6 = new StringBuilder();
            f4 = v05;
            sb6.append(Math.round(f2 / 60.0f));
            sb6.append("분 주행");
            str2 = sb6.toString();
        } else {
            f3 = f11;
            f4 = v05;
            str2 = "";
        }
        sb5.append(str2);
        sb5.append(f3 < 0.0f ? "  ·  평균 " + Math.round(f3) + " km/h" : "");
        sb5.append(str.length() <= 0 ? "  ·  최고 " + str + " 구간" : "");
        textView22.setText(sb5.toString());
        float v0122 = v0(map, "odoNow", -1.0f);
        this.h4.setText(v0122 < 0.0f ? String.format(Locale.US, "%,.0f", Float.valueOf(v0122)) : "—");
        v0 = v0(map, "range", -1.0f);
        v02 = v0(map, "tripRange0", -1.0f);
        if (v02 > 0.0f || v0 <= 0.0f || v0 >= 2000.0f) {
            this.k4.setText((v0 > 0.0f || v0 >= 2000.0f) ? "—" : Math.round(v0) + " km");
        } else {
            this.k4.setText(Math.round(v02) + " → " + Math.round(v0) + " km");
        }
        V0 = V0(map, "mDisplaySoc", -1);
        int V022 = V0(map, "tripSoc0", -1);
        if (V0 < 0 || V0 > 200 || V022 < 0 || V022 > 200) {
            f5 = v06;
            float v0132 = v0(map, "BmsEvEnergyCapa", -1.0f);
            TextView textView32 = this.i4;
            StringBuilder sb22 = new StringBuilder();
            sb22.append((Object) this.s.getText());
            sb22.append((f5 <= 0.0f || v0132 <= 0.0f) ? "" : String.format(Locale.US, " (−%.1f%%p)", Float.valueOf((100000.0f * f5) / v0132)));
            textView32.setText(sb22.toString());
        } else {
            f5 = v06;
            this.i4.setText(Math.round(V022 / 2.0f) + " → " + Math.round(V0 / 2.0f) + "%");
        }
        this.i4.setTextColor(this.s.getCurrentTextColor());
        String o02 = o0(getSharedPreferences("nowplaying", 0).getString("driveMode", ""));
        TextView textView42 = this.j4;
        StringBuilder sb32 = new StringBuilder();
        String str52 = this.Z6;
        sb32.append(str52 == null ? "—" : "P".equals(str52) ? "Parking" : H0(this.Z6));
        sb32.append(o02.length() > 0 ? " · " + o02 : "");
        textView42.setText(sb32.toString());
        f6 = (f <= 0.0f || f5 <= 0.0f) ? -1.0f : f / f5;
        float w02 = w0(V0(map, "mAvgFCI", -1), f6);
        z = w02 > 0.0f;
        if (z) {
            f6 = w02;
        }
        TextView textView52 = this.l4;
        if (f6 > 0.0f) {
            f8 = f6;
            str3 = "";
            charSequence2 = L0(String.format(Locale.US, "%.1f", Float.valueOf(f6)), "km/kWh");
        } else {
            f8 = f6;
            str3 = "";
            charSequence2 = "—";
        }
        textView52.setText(charSequence2);
        TextView textView62 = this.m4;
        StringBuilder sb42 = new StringBuilder();
        if (f8 > 0.0f) {
            z2 = z;
            f9 = 1000.0f;
            str4 = String.format(Locale.US, "%.0f Wh/km", Float.valueOf(1000.0f / f8));
        } else {
            z2 = z;
            f9 = 1000.0f;
            str4 = str3;
        }
        sb42.append(str4);
        sb42.append(f5 >= 0.0f ? "  ·  사용 " + String.format(Locale.US, "%.1f kWh", Float.valueOf(f5)) : str3);
        sb42.append((f8 <= 0.0f || z2) ? str3 : "  ·  추정");
        textView62.setText(sb42.toString());
        float max2 = Math.max(0.0f, v011);
        float[] fArr2 = {Math.max(0.0f, v08), Math.max(0.0f, v09), Math.max(0.0f, v010), max2};
        float f122 = fArr2[0] + fArr2[1] + fArr2[2] + max2;
        this.t4.a(f122 > 0.0f ? fArr2 : null);
        for (i = 0; i < 4; i++) {
            TextView textView7 = this.s4[i];
            StringBuilder sb7 = new StringBuilder();
            sb7.append(w7[i]);
            sb7.append(f122 > 0.0f ? " " + Math.round((fArr2[i] * 100.0f) / f122) + "%" : str3);
            textView7.setText(sb7.toString());
        }
        this.r4.setText((v09 <= 0.0f || f8 <= 0.0f) ? str3 : String.format(Locale.US, "에어컨·히터에 약 %.1f km 분량 사용", Float.valueOf((v09 * f8) / f9)));
        if (v07 < 0.0f) {
            float v014 = v0(map, "tripGenWh", -1.0f);
            if (v014 >= 0.0f) {
                v07 = v014 / f9;
            }
        }
        this.n4.setText(v07 >= 0.0f ? String.format(Locale.US, "%.1f", Float.valueOf(v07)) : "—");
        f10 = (f5 <= 0.0f || v07 < 0.0f) ? -1.0f : (v07 * 100.0f) / (f5 + v07);
        if (f10 < 0.0f) {
            float v015 = v0(map, "tripGenWh", -1.0f);
            if (v015 >= 0.0f && f122 > 0.0f) {
                f10 = (100.0f * v015) / (f122 + v015);
            }
        }
        this.o4.setText(f10 >= 0.0f ? Math.round(f10) + "%" : "—");
        this.u4.a((String) map.get("tripSpeedDist"));
        this.p4.setText(f2 >= 0.0f ? Math.round(f2 / 60.0f) + "분" : "—");
        this.q4.setText(f4 >= 0.0f ? Math.round(f4 / 60.0f) + "분" : "—");
    }

    void A1(float[] fArr, float f) {
        float f2;
        this.T5.setText(f > 0.0f ? String.format(Locale.US, "합계 %.2f kW", Float.valueOf(f)) : "");
        if (fArr != null) {
            f2 = 0.0f;
            for (float f3 : fArr) {
                f2 = Math.max(f2, f3);
            }
        } else {
            f2 = 0.0f;
        }
        String C1 = C1(this.K4);
        String replace = this.j0.getText().toString().replace("풍량 ", "바람 ");
        TextView textView = this.h6[0];
        if (replace.length() > 0) {
            C1 = replace + " · " + C1;
        }
        textView.setText(C1);
        this.h6[1].setText(C1(this.T4).replaceAll(" · .*", ""));
        this.h6[2].setText("대기 전력 등");
        for (int i = 0; i < 3; i++) {
            this.g6[i].setText(fArr == null ? "—" : String.format(Locale.US, "%.2f kW", Float.valueOf(fArr[i])));
            this.i6[i].a((fArr == null || f2 <= 0.0f) ? 0.0f : fArr[i] / (1.1f * f2));
        }
    }

    LinearLayout B() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundDrawable(z1());
        linearLayout.setPadding(n0(18.0f), n0(10.0f), n0(18.0f), n0(10.0f));
        return linearLayout;
    }

    /* JADX WARN: Removed duplicated region for block: B:102:0x030c  */
    /* JADX WARN: Removed duplicated region for block: B:120:0x03b2  */
    /* JADX WARN: Removed duplicated region for block: B:140:0x03e6  */
    /* JADX WARN: Removed duplicated region for block: B:142:0x0402  */
    /* JADX WARN: Removed duplicated region for block: B:164:0x027a  */
    /* JADX WARN: Removed duplicated region for block: B:165:0x0253  */
    /* JADX WARN: Removed duplicated region for block: B:166:0x0244  */
    /* JADX WARN: Removed duplicated region for block: B:168:0x018b  */
    /* JADX WARN: Removed duplicated region for block: B:170:0x0144  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x0130  */
    /* JADX WARN: Removed duplicated region for block: B:54:0x0187  */
    /* JADX WARN: Removed duplicated region for block: B:62:0x01ae  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x020c  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0237  */
    /* JADX WARN: Removed duplicated region for block: B:84:0x0248  */
    /* JADX WARN: Removed duplicated region for block: B:87:0x025d  */
    /* JADX WARN: Removed duplicated region for block: B:92:0x02dc  */
    /* JADX WARN: Removed duplicated region for block: B:96:0x02ef  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:76:0x021f -> B:71:0x01f4). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void B0(Map map) {
        long j;
        float max;
        float f = 0.0f;
        float f2 = 0.0f;
        String str = "";
        float f3;
        int i;
        float f4;
        String str2;
        long j2 = 0L;
        long[] jArr;
        long[] jArr2;
        float f5;
        float f6 = 0.0f;
        float f8;
        float f9;
        CharSequence charSequence;
        float f10 = 0.0f;
        String str3;
        float f11 = 0.0f;
        String M0;
        int i2;
        String str4;
        int i3;
        if (this.N5 == null) {
            return;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("util", 0);
        long currentTimeMillis = System.currentTimeMillis();
        int V0 = V0(map, "mDisplaySoc", -1);
        float v0 = v0(map, "BmsEvEnergyCapa", -1.0f) / 1000.0f;
        boolean z = this.w2 == 2;
        if (z && !sharedPreferences.contains("start") && V0 > 0) {
            sharedPreferences.edit().putLong("start", currentTimeMillis).putInt("soc0", V0).putLong("dis0", this.a6).apply();
        }
        int i4 = this.w2;
        if ((i4 == 1 || i4 == 0) && sharedPreferences.contains("start")) {
            sharedPreferences.edit().remove("start").remove("soc0").remove("dis0").apply();
        }
        this.F5.setVisibility(z ? 0 : 8);
        this.Y1.setVisibility(z ? 8 : 0);
        this.N5.setVisibility(z ? 0 : 8);
        this.M5.setVisibility(z ? 8 : 0);
        this.M5.setText(this.w2 == 0 ? "지금은 쓸 수 없습니다." : "켜면 남은 시간과 사용량이 나옵니다.");
        TextView[] textViewArr = this.D5[5];
        if (textViewArr != null) {
            ((View) textViewArr[0].getParent()).setVisibility(z ? 8 : 0);
        }
        if (!z) {
            return;
        }
        long j3 = sharedPreferences.getLong("start", currentTimeMillis);
        int i5 = sharedPreferences.getInt("soc0", -1);
        long j4 = sharedPreferences.getLong("dis0", -1L);
        long max2 = Math.max(0L, (currentTimeMillis - j3) / 60000);
        if (j4 > 0) {
            j = 0;
            if (this.a6 >= j4) {
                max = (this.a6 - j4) / 10.0f;
                this.J5.setText(M0(max2));
                TextView textView = this.K5;
                if (max < 0.0f) {
                    f = 200.0f;
                    f2 = 0.0f;
                    str = String.format(Locale.US, "%.1f kWh", Float.valueOf(max));
                } else {
                    f = 200.0f;
                    f2 = 0.0f;
                    str = "—";
                }
                textView.setText(str);
                TextView textView2 = this.L5;
                if (i5 > 0 || V0 <= 0) {
                    f3 = v0;
                    i = i5;
                    f4 = 2.0f;
                    str2 = "—";
                } else {
                    f4 = 2.0f;
                    f3 = v0;
                    i = i5;
                    str2 = String.format(Locale.US, "%.0f → %.0f%%", Float.valueOf(i5 / 2.0f), Float.valueOf(V0 / 2.0f));
                }
                textView2.setText(str2);
                this.O5.a(V0 <= 0 ? V0 / f : 0.0f);
                float v02 = v0(map, "tripClimWh", -1.0f);
                float v03 = v0(map, "tripLdcWh", -1.0f);
                j2 = (v02 >= f2 || v03 < f2) ? -1L : (long) (v02 + v03);
                if (j2 >= j) {
                    if (!this.e6.isEmpty() && j2 < ((long[]) this.e6.peekLast())[1]) {
                        this.e6.clear();
                    }
                    if (this.e6.isEmpty() || j2 != ((long[]) this.e6.peekLast())[1] || currentTimeMillis - ((long[]) this.e6.peekLast())[0] > 30000) {
                        i3 = 2;
                        this.e6.add(new long[]{currentTimeMillis, j2});
                        if (this.e6.size() > i3 && currentTimeMillis - ((long[]) this.e6.peekFirst())[0] > 600000) {
                            this.e6.pollFirst();
                        }
                    }
                    i3 = 2;
                    if (this.e6.size() > i3) {
                        this.e6.pollFirst();
                        i3 = 2;
                        if (this.e6.size() > i3) {
                        }
                    }
                }
                jArr = (long[]) this.e6.peekFirst();
                long[] jArr3 = (long[]) this.e6.peekLast();
                if (jArr == null) {
                    jArr2 = jArr3;
                    f5 = (jArr3[0] - jArr[0]) / 3600000.0f;
                } else {
                    jArr2 = jArr3;
                    f5 = 0.0f;
                }
                if (jArr == null) {
                    long j5 = jArr2[1];
                    long j6 = jArr[1];
                    f6 = f5;
                    f8 = j5 - j6;
                } else {
                    f6 = f5;
                    f8 = 0.0f;
                }
                f9 = this.Y5;
                String str5 = "";
                if (f9 <= 0.05f) {
                    charSequence = "—";
                    f10 = 60.0f;
                    if (currentTimeMillis - this.Z5 < 30000) {
                        str3 = String.format(Locale.US, "지금 출력 %.1f kW 기준", Float.valueOf(f9));
                        this.I5.setText(str3);
                        y0(map, currentTimeMillis, f9);
                        f11 = (V0 > 0 || f3 <= f2) ? -1.0f : (((V0 / f4) - 20.0f) / 100.0f) * f3;
                        if (V0 <= 0 && V0 / f4 <= 20.0f) {
                            this.G5.setText("20% 이하");
                            this.H5.setText("충전이 필요합니다");
                            return;
                        }
                        if (f9 > 0.005f || f11 <= f2) {
                            if (f11 > f2) {
                                this.G5.setText(String.format(Locale.US, "%.1f kWh", Float.valueOf(f11)));
                                this.H5.setText("남은 전력 · 1분 안에 시간 표시");
                                return;
                            } else {
                                this.G5.setText(charSequence);
                                this.H5.setText("");
                                return;
                            }
                        }
                        long j8 = (long) ((f11 / f9) * f10);
                        if (j8 >= 4320) {
                            this.G5.setText("3일 이상");
                            this.H5.setText("지금처럼 쓰면");
                            this.I5.setText(str3);
                            return;
                        }
                        TextView textView3 = this.G5;
                        StringBuilder sb = new StringBuilder();
                        sb.append("약 ");
                        if (j8 >= 1440) {
                            M0 = (j8 / 1440) + "일 " + ((j8 % 1440) / 60) + "시간";
                        } else {
                            M0 = M0(j8);
                        }
                        sb.append(M0);
                        textView3.setText(sb.toString());
                        Calendar calendar = Calendar.getInstance();
                        Calendar calendar2 = Calendar.getInstance();
                        calendar2.setTimeInMillis(currentTimeMillis + (j8 * 60000));
                        int i6 = calendar2.get(6) - calendar.get(6);
                        if (i6 < 0) {
                            i6 += calendar.getActualMaximum(6);
                        }
                        int i8 = calendar2.get(11);
                        int i9 = calendar2.get(12);
                        if (i6 == 0) {
                            str4 = "오늘 ";
                        } else {
                            if (i6 != 1) {
                                i2 = 2;
                                str4 = i6 == 2 ? "모레 " : "";
                                TextView textView4 = this.H5;
                                if (i6 <= i2) {
                                    Locale locale = Locale.US;
                                    String str6 = i8 < 12 ? "오전" : "오후";
                                    int i10 = i8 % 12;
                                    str5 = String.format(locale, "%s%s %d:%02d까지", str4, str6, Integer.valueOf(i10 != 0 ? i10 : 12), Integer.valueOf(i9));
                                }
                                textView4.setText(str5);
                                return;
                            }
                            str4 = "내일 ";
                        }
                        i2 = 2;
                        TextView textView42 = this.H5;
                        if (i6 <= i2) {
                        }
                        textView42.setText(str5);
                        return;
                    }
                } else {
                    charSequence = "—";
                    f10 = 60.0f;
                }
                if (i <= 0 && V0 > 0 && i - V0 >= 2 && max2 >= 10 && max > 0.05f) {
                    f9 = max / (max2 / f10);
                    str3 = String.format(Locale.US, "평균 사용 %.1f kW 기준", Float.valueOf(f9));
                } else if (3600.0f * f6 >= f10 || f8 < 1.0f) {
                    str3 = "";
                    f9 = -1.0f;
                } else {
                    f9 = (f8 / f6) / 1000.0f;
                    str3 = String.format(Locale.US, f9 < 1.0f ? "지금 사용 %.2f kW 기준" : "지금 사용 %.1f kW 기준", Float.valueOf(f9));
                }
                this.I5.setText(str3);
                y0(map, currentTimeMillis, f9);
                if (V0 > 0) {
                }
                if (V0 <= 0) {
                }
                if (f9 > 0.005f) {
                }
                if (f11 > f2) {
                }
            }
        } else {
            j = 0;
        }
        max = (i5 <= 0 || V0 <= 0 || v0 <= 0.0f) ? -1.0f : Math.max(0.0f, ((i5 - V0) / 200.0f) * v0);
        this.J5.setText(M0(max2));
        TextView textView5 = this.K5;
        if (max < 0.0f) {
        }
        textView5.setText(str);
        TextView textView22 = this.L5;
        if (i5 > 0) {
        }
        f3 = v0;
        i = i5;
        f4 = 2.0f;
        str2 = "—";
        textView22.setText(str2);
        this.O5.a(V0 <= 0 ? V0 / f : 0.0f);
        float v022 = v0(map, "tripClimWh", -1.0f);
        float v032 = v0(map, "tripLdcWh", -1.0f);
        if (v022 >= f2) {
        }
        if (j2 >= j) {
        }
        jArr = (long[]) this.e6.peekFirst();
        long[] jArr32 = (long[]) this.e6.peekLast();
        if (jArr == null) {
        }
        if (jArr == null) {
        }
        f9 = this.Y5;
        String str52 = "";
        if (f9 <= 0.05f) {
        }
        if (i <= 0) {
        }
        if (3600.0f * f6 >= f10) {
        }
        str3 = "";
        f9 = -1.0f;
        this.I5.setText(str3);
        y0(map, currentTimeMillis, f9);
        if (V0 > 0) {
        }
        if (V0 <= 0) {
        }
        if (f9 > 0.005f) {
        }
        if (f11 > f2) {
        }
    }

    void B1(View view, View[] viewArr, View[] viewArr2) {
        float width = view.getWidth();
        float height = view.getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float min = Math.min(width / 150.0f, height / 175.0f);
        float f = (height - (175.0f * min)) / 2.0f;
        float n0 = (((width - (150.0f * min)) / 2.0f) + (29.0f * min)) - n0(12.0f);
        int i = 0;
        while (i < 2) {
            View[] viewArr3 = i == 0 ? viewArr : viewArr2;
            int i2 = 0;
            while (i2 < 2) {
                View view2 = viewArr3[i2];
                float height2 = i2 == 0 ? (min * 30.0f) + f : ((136.0f * min) + f) - view2.getHeight();
                view2.setTranslationY(i2 == 0 ? Math.max(0.0f, height2) : Math.max(height2, (30.0f * min) + f + viewArr3[0].getHeight() + n0(8.0f)));
                view2.setTranslationX(i == 0 ? n0 : -n0);
                i2++;
            }
            i++;
        }
    }

    LinearLayout.LayoutParams B2(float f, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, f);
        layoutParams.leftMargin = n0(i);
        return layoutParams;
    }

    TextView[] C(LinearLayout linearLayout) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(17);
        TextView m2 = m2(9.0f, AbstractC0020f.c, false);
        m2.setText("●");
        TextView m22 = m2(12.0f, AbstractC0020f.b, false);
        m22.setText("켤 수 있는 조건");
        m22.setPadding(n0(6.0f), 0, n0(12.0f), 0);
        TextView m23 = m2(14.0f, AbstractC0020f.f116a, true);
        m23.setText("—");
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        linearLayout2.addView(m23);
        linearLayout.addView(linearLayout2, t2(8));
        return new TextView[]{m2, m23, null};
    }

    void C0(Map map) {
        String str;
        String str2;
        char c;
        String str3;
        if (this.D5 == null || this.E5 == null) {
            return;
        }
        String charSequence = this.s.getText().toString();
        String replace = this.t.getText().toString().replace("주행 가능 ", "");
        String charSequence2 = this.j1.getText().toString();
        TextView[] textViewArr = this.D5[0];
        StringBuilder sb = new StringBuilder();
        sb.append(charSequence);
        if (replace.length() > 0) {
            str = "  ·  " + replace;
        } else {
            str = "";
        }
        sb.append(str);
        P(textViewArr, sb.toString(), this.s.getCurrentTextColor() == n7 ? 2 : 1);
        P(this.D5[1], charSequence2.length() > 1 ? charSequence2.replaceAll(" · [0-9.]+ V · [0-9.]+ A$", "") : "—", 0);
        String charSequence3 = this.j0.getText().toString();
        C1(this.S4);
        TextView[] textViewArr2 = this.D5[2];
        StringBuilder sb2 = new StringBuilder();
        sb2.append(C1(this.K4));
        if (charSequence3.length() > 0) {
            str2 = " · " + charSequence3.replace("풍량 ", "");
        } else {
            str2 = "";
        }
        sb2.append(str2);
        P(textViewArr2, sb2.toString(), 0);
        P(this.D5[3], C1(this.T4), this.T4.getCurrentTextColor() == n7 ? 2 : 1);
        boolean z = this.Y6 == 1;
        boolean z2 = V0(map, "evRdy", 0) == 1;
        boolean z3 = V0(map, "mDisplaySoc", -1) > 20;
        String charSequence4 = this.g0.getText().toString();
        String str4 = this.J1;
        TextView[] textViewArr3 = this.D5[7];
        if (str4.length() > 0) {
            str3 = str4;
            c = 0;
        } else {
            c = 0;
            str3 = charSequence4.contains("잠금 해제") ? "닫힘 · 잠금 해제" : charSequence4.contains("잠김") ? "모두 잠김" : "닫힘";
        }
        P(textViewArr3, str3, str4.length() > 0 ? 2 : charSequence4.contains("잠김") ? 1 : 0);
        z2();
        c0();
        a2();
        TextView[] textViewArr4 = this.D5[6];
        int i = this.W5;
        P(textViewArr4, i >= 2 ? "사용 중" : (i == 1 || i == 0) ? "꺼짐" : "—", i >= 2 ? 2 : 0);
        TextView[] textViewArr5 = this.D5[5];
        StringBuilder sb3 = new StringBuilder();
        sb3.append(z ? "P ✓" : "P ✗");
        sb3.append("   ");
        sb3.append(z2 ? "READY ✓" : "READY ✗");
        sb3.append("   ");
        sb3.append(z3 ? "배터리 ✓" : "배터리 ✗");
        P(textViewArr5, sb3.toString(), (z && z2 && z3) ? 1 : 2);
        B0(map);
        E();
        P(this.E5[c], C1(this.e1), 0);
        P(this.E5[1], C1(this.b1), 0);
        P(this.E5[2], C1(this.c1), 0);
        P(this.E5[3], "최고 " + C1(this.Q1) + "  ·  최저 " + C1(this.R1), 0);
        P(this.E5[4], charSequence2.length() > 1 ? charSequence2.replaceAll(" · [0-9.]+ V · [0-9.]+ A$", "") : "—", 0);
    }

    String C1(TextView textView) {
        return textView == null ? "—" : textView.getText().toString().replace("\n", " · ").trim();
    }

    LinearLayout D(LinearLayout linearLayout, String str, TextView textView) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView m2 = m2(17.0f, AbstractC0020f.f116a, true);
        m2.setText(str);
        linearLayout2.addView(m2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (textView != null) {
            linearLayout2.addView(textView);
        }
        linearLayout.addView(linearLayout2);
        return linearLayout2;
    }

    TextView D0(float f, int i) {
        TextView textView = new TextView(this);
        textView.setTextSize(2, casper.ev.open.app.M0.scaleFont(f) * w2());
        textView.setTextColor(i);
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setIncludeFontPadding(true);
        textView.setTypeface(casper.ev.open.app.M0.getBoldTypeface());
        return textView;
    }

    void D1(int i, int i2, int i3, int i4) {
        this.O6 = SystemClock.uptimeMillis();
        new Thread(new V1(this, i, i2, i3, i4), "evl-control").start();
    }

    LinearLayout.LayoutParams D2(float f, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, f);
        layoutParams.leftMargin = n0(i);
        return layoutParams;
    }

    void E() {
        if (this.f6 == null) {
            return;
        }
        boolean z = this.w2 == 2;
        String str = "";
        String replace = this.t.getText().toString().replace("주행 가능 ", "");
        String replace2 = this.I5.getText().toString().replace(" 기준", "");
        if (z) {
            C0012d c0012d = this.f6;
            float f = this.O5.d;
            String charSequence = this.G5.getText().toString();
            String charSequence2 = this.H5.getText().toString();
            String charSequence3 = this.s.getText().toString();
            StringBuilder sb = new StringBuilder();
            sb.append(replace);
            if (replace.length() > 0 && replace2.length() > 0) {
                str = "  ·  ";
            }
            sb.append(str);
            sb.append(replace2);
            c0012d.b(true, f, charSequence, charSequence2, charSequence3, sb.toString());
        } else {
            this.f6.b(false, this.O5.d, this.p2.getText().toString(), this.w2 == 0 ? "지금은 쓸 수 없습니다." : "켜면 남은 시간이 나옵니다.", "", "");
        }
        this.Y1.setVisibility(z ? 8 : 0);
        this.l6.setVisibility(z ? 0 : 8);
        O1(this.m6, 18.0f);
        O1(this.n6, 16.0f);
    }

    LinearLayout.LayoutParams E0() {
        return new LinearLayout.LayoutParams(1, 0, 1.0f);
    }

    void E1(int i, int i2, int[][] iArr) {
        this.O6 = SystemClock.uptimeMillis();
        new Thread(new T1(this, iArr, i, i2), "evl-control").start();
    }

    LinearLayout F() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundDrawable(z1());
        linearLayout.setPadding(n0(18.0f), n0(14.0f), n0(18.0f), n0(14.0f));
        return linearLayout;
    }

    void F1(Button button, boolean z) {
        button.setBackgroundDrawable(J1(z ? f7 : j7, z ? 0 : k7, 12));
        button.setTextColor(z ? d7 : h7);
    }

    void F2() {
        W1 w1 = new W1(this);
        View[] viewArr = {this.p5, this.r5, this.t5, this.u5, this.v5, this.o5, this.q5, this.s5, this.Y4, this.Z4, this.a5, this.b5, this.c5};
        x2 x2Var = this.w5;
        if (x2Var != null) {
            x2Var.setOnTouchListener(new X1(this));
        }
        for (int i = 0; i < 13; i++) {
            View view = viewArr[i];
            if (view != null) {
                view.setClickable(true);
                view.setOnClickListener(w1);
            }
        }
    }

    TextView G(LinearLayout linearLayout, String str, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView m2 = m2(17.0f, g7, false);
        m2.setText(str);
        X0(m2, i);
        linearLayout2.addView(m2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m22 = m2(17.0f, f7, true);
        linearLayout2.addView(m22);
        linearLayout.addView(linearLayout2);
        return m22;
    }

    Button G1(String str) {
        Button w = w(str);
        w.setTextSize(2, 16.0f);
        w.setPadding(0, 0, 0, 0);
        w.setBackgroundColor(0);
        w.setTextColor(g7);
        return w;
    }

    z2 H(int i, int i2) {
        String str = casper.ev.open.app.M0.c;
        if (str.equals("rivian")) {
            z2 W0 = W0(i, f7, i2 + 6);
            W0.e = -2564637;
            return W0;
        }
        if (!str.equals("ccnc")) {
            return W0(i, f7, i2);
        }
        z2 W02 = W0(i, m7, i2 + 8);
        W02.f = m7;
        return W02;
    }

    void H1() {
        boolean z = true;
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader(new File(getFilesDir(), "autocharge.conf")));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    break;
                } else if (readLine.trim().equals("auto=0")) {
                    z = false;
                }
            }
            bufferedReader.close();
        } catch (Exception unused) {
        }
        this.u2.setText(z ? "켜짐" : "꺼짐");
        this.u2.setTextColor(z ? l7 : g7);
    }

    LinearLayout I(LinearLayout linearLayout) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-233564127);
        float n0 = n0(14.0f);
        gradientDrawable.setCornerRadii(new float[]{0.0f, 0.0f, 0.0f, 0.0f, n0, n0, n0, n0});
        linearLayout2.setBackgroundDrawable(gradientDrawable);
        linearLayout2.setPadding(n0(20.0f), n0(10.0f), n0(16.0f), n0(10.0f));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 0.4f));
        return linearLayout2;
    }

    GradientDrawable I0(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{i, -1944839640, -1726999520});
        gradientDrawable.setStroke(n0(1.0f), (i & 16777215) | 1711276032);
        gradientDrawable.setCornerRadius(n0(4.0f));
        return gradientDrawable;
    }

    LinearLayout J(LinearLayout linearLayout, float f, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, f);
        layoutParams.leftMargin = n0(i);
        linearLayout.addView(linearLayout2, layoutParams);
        return linearLayout2;
    }

    TextView J0(LinearLayout linearLayout, String str, int i) {
        TextView m2 = m2(13.0f, i, false);
        m2.setText(str);
        linearLayout.addView(m2);
        return m2;
    }

    GradientDrawable J1(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        if (i2 != 0) {
            gradientDrawable.setStroke(n0(1.0f), i2);
        }
        gradientDrawable.setCornerRadius(n0(i3));
        return gradientDrawable;
    }

    LinearLayout[] K(LinearLayout linearLayout, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{1932539200, -1943919059});
        gradientDrawable.setCornerRadius(n0(16.0f));
        gradientDrawable.setStroke(Math.max(1, n0(1.0f)), 872415231);
        linearLayout2.setBackgroundDrawable(gradientDrawable);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setGravity(17);
        linearLayout3.setPadding(n0(18.0f), n0(18.0f), n0(18.0f), n0(10.0f));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.05f));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(352321535);
        float n0 = n0(16.0f);
        gradientDrawable2.setCornerRadii(new float[]{0.0f, 0.0f, 0.0f, 0.0f, n0, n0, n0, n0});
        linearLayout4.setBackgroundDrawable(gradientDrawable2);
        linearLayout4.setPadding(n0(22.0f), n0(16.0f), n0(20.0f), n0(16.0f));
        linearLayout2.addView(linearLayout4, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams.leftMargin = n0(i);
        linearLayout.addView(linearLayout2, layoutParams);
        return new LinearLayout[]{linearLayout2, linearLayout3, linearLayout4};
    }

    LinearLayout.LayoutParams K0(float f, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, f);
        layoutParams.leftMargin = n0(i);
        layoutParams.topMargin = n0(i2);
        return layoutParams;
    }

    LinearLayout L(LinearLayout linearLayout, String str) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        TextView m2 = m2(19.0f, f7, true);
        m2.setText(str);
        m2.setSingleLine(true);
        m2.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(m2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        return linearLayout2;
    }

    GradientDrawable L1(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(n0(i2));
        return gradientDrawable;
    }

    TextView M(LinearLayout linearLayout, String str) {
        TextView m2 = m2(21.0f, f7, true);
        m2.setText(str);
        linearLayout.addView(m2);
        return m2;
    }

    void M1(LinearLayout linearLayout, int i, String str, int i2, int i3) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackgroundDrawable(L1(-169087247, 16));
        linearLayout2.setPadding(n0(14.0f), n0(12.0f), n0(14.0f), n0(10.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        TextView m2 = m2(12.0f, g7, false);
        m2.setText(str);
        m2.setSingleLine(true);
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        m2.setEllipsize(truncateAt);
        m2.setCompoundDrawables(H(i, 15), null, null, null);
        m2.setCompoundDrawablePadding(n0(8.0f));
        m2.setGravity(16);
        linearLayout3.addView(m2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        View view = new View(this);
        view.setBackgroundDrawable(L1(-872418, 2));
        linearLayout3.addView(view, new LinearLayout.LayoutParams(n0(16.0f), n0(4.0f)));
        linearLayout2.addView(linearLayout3);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setGravity(80);
        linearLayout2.addView(linearLayout4, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        TextView m22 = m2(17.0f, f7, true);
        m22.setSingleLine(true);
        m22.setEllipsize(truncateAt);
        linearLayout4.addView(m22);
        TextView m23 = m2(12.0f, g7, false);
        m23.setSingleLine(true);
        m23.setEllipsize(truncateAt);
        m23.setPadding(0, n0(2.0f), 0, 0);
        linearLayout4.addView(m23);
        this.O3[i2] = m22;
        this.P3[i2] = m23;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams.leftMargin = n0(i3);
        linearLayout.addView(linearLayout2, layoutParams);
    }

    FrameLayout N(LinearLayout linearLayout) {
        FrameLayout frameLayout = new FrameLayout(this);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-433442496, -434100685});
        float n0 = n0(14.0f);
        gradientDrawable.setCornerRadii(new float[]{n0, n0, n0, n0, 0.0f, 0.0f, 0.0f, 0.0f});
        frameLayout.setBackgroundDrawable(gradientDrawable);
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 0.6f));
        return frameLayout;
    }

    View N0() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(n0(6.0f), n0(4.0f), 0, n0(6.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setGravity(16);
        TextView m2 = m2(28.0f, g7, false);
        this.R3 = m2;
        linearLayout2.addView(m2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(80);
        TextView m22 = m2(96.0f, f7, false);
        this.S3 = m22;
        m22.setIncludeFontPadding(false);
        this.S3.setTypeface(casper.ev.open.app.M0.getDisplayTypeface());
        linearLayout3.addView(this.S3);
        TextView m23 = m2(24.0f, g7, true);
        this.T3 = m23;
        m23.setPadding(n0(10.0f), 0, 0, n0(12.0f));
        linearLayout3.addView(this.T3);
        linearLayout2.addView(linearLayout3, t2(4));
        TextView m24 = m2(24.0f, g7, false);
        this.U3 = m24;
        linearLayout2.addView(m24, t2(6));
        this.x3 = e1(linearLayout2, 16.0f, g7, false, 22);
        this.y3 = e1(linearLayout2, 16.0f, g7, false, 6);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(n0(420.0f), -1));
        LinearLayout[] K = K(linearLayout, 6);
        ImageView imageView = new ImageView(this);
        imageView.setImageDrawable(W0(34, -1522566, 64));
        K[1].addView(imageView, new LinearLayout.LayoutParams(n0(60.0f), n0(60.0f)));
        TextView m25 = m2(40.0f, f7, false);
        this.V3 = m25;
        m25.setGravity(17);
        LinearLayout.LayoutParams t2 = t2(0);
        t2.topMargin = -n0(4.0f);
        K[1].addView(this.V3, t2);
        TextView m26 = m2(15.0f, g7, false);
        this.X3 = m26;
        m26.setGravity(17);
        LinearLayout.LayoutParams t22 = t2(0);
        t22.topMargin = -n0(4.0f);
        t22.bottomMargin = n0(10.0f);
        K[1].addView(this.X3, t22);
        M(K[2], "날씨");
        TextView e1 = e1(K[2], 15.0f, g7, false, 6);
        this.W3 = e1;
        e1.setSingleLine(false);
        this.W3.setMaxLines(2);
        this.A3 = e1(K[2], 14.0f, h7, false, 6);
        LinearLayout[] K2 = K(linearLayout, 18);
        TextView m27 = m2(56.0f, f7, false);
        this.t3 = m27;
        m27.setGravity(17);
        K2[1].addView(this.t3);
        this.E3 = new C0063p2(this, m7);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(6.0f));
        layoutParams.topMargin = n0(14.0f);
        K2[1].addView(this.E3, layoutParams);
        M(K2[2], "배터리");
        this.u3 = e1(K2[2], 15.0f, f7, false, 6);
        this.v3 = e1(K2[2], 13.0f, g7, false, 4);
        K2[0].setClickable(true);
        K2[0].setOnClickListener(new ViewOnClickListenerC0042k1(this));
        LinearLayout[] K3 = K(linearLayout, 18);
        K3[1].setPadding(n0(16.0f), n0(16.0f), n0(16.0f), n0(10.0f));
        K3[2].setPadding(n0(22.0f), n0(16.0f), n0(20.0f), n0(12.0f));
        ImageView b = b(10);
        this.k3 = b;
        K3[1].addView(b, new LinearLayout.LayoutParams(n0(150.0f), n0(150.0f)));
        TextView M = M(K3[2], "—");
        this.m3 = M;
        M.setSingleLine(true);
        this.m3.setEllipsize(TextUtils.TruncateAt.END);
        this.n3 = e1(K3[2], 14.0f, g7, false, 4);
        this.D3 = new C0063p2(this, -1);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, n0(4.0f));
        layoutParams2.topMargin = n0(8.0f);
        K3[2].addView(this.D3, layoutParams2);
        this.p3 = e1(K3[2], 12.0f, g7, false, 4);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setGravity(16);
        n2(linearLayout4, 0, 40, 1, 0);
        n2(linearLayout4, 1, 40, 1, 12);
        n2(linearLayout4, 2, 40, 1, 12);
        K3[2].addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        K3[2].addView(linearLayout4);
        return linearLayout;
    }

    TextView N1(LinearLayout linearLayout, int i, String str) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setBackgroundDrawable(L1(-2169880, 10));
        linearLayout2.setPadding(n0(10.0f), 0, n0(14.0f), 0);
        View view = new View(this);
        view.setBackgroundDrawable(L1(-872418, 2));
        linearLayout2.addView(view, new LinearLayout.LayoutParams(n0(4.0f), n0(16.0f)));
        TextView m2 = m2(12.0f, g7, false);
        m2.setText(str);
        m2.setCompoundDrawables(H(i, 15), null, null, null);
        m2.setCompoundDrawablePadding(n0(8.0f));
        m2.setGravity(16);
        m2.setSingleLine(true);
        m2.setPadding(n0(8.0f), 0, 0, 0);
        linearLayout2.addView(m2, new LinearLayout.LayoutParams(n0(132.0f), -2));
        TextView m22 = m2(13.0f, f7, true);
        m22.setSingleLine(true);
        m22.setEllipsize(TextUtils.TruncateAt.END);
        m22.setGravity(5);
        linearLayout2.addView(m22, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams.topMargin = n0(6.0f);
        linearLayout.addView(linearLayout2, layoutParams);
        return m22;
    }

    TextView[] O(LinearLayout linearLayout, String str, boolean z) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView m2 = m2(13.0f, l7, false);
        m2.setText("●");
        TextView m22 = m2(18.0f, g7, false);
        m22.setText(str);
        m22.setPadding(n0(12.0f), 0, 0, 0);
        m22.setSingleLine(true);
        TextView m23 = m2(19.0f, f7, true);
        m23.setText("—");
        m23.setSingleLine(true);
        m23.setEllipsize(TextUtils.TruncateAt.END);
        m23.setGravity(5);
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        linearLayout2.addView(m23, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        if (!z) {
            View view = new View(this);
            view.setBackgroundColor(i7);
            linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Math.max(1, (n0(1.0f) / 2) + 1)));
        }
        return new TextView[]{m2, m23};
    }

    View O0() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout J = J(linearLayout2, 1.55f, 0);
        FrameLayout N = N(J);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setPadding(n0(16.0f), n0(16.0f), n0(16.0f), n0(10.0f));
        ImageView b = b(6);
        this.k3 = b;
        linearLayout3.addView(b, new LinearLayout.LayoutParams(n0(150.0f), -1));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(n0(16.0f), n0(4.0f), 0, 0);
        this.o3 = e1(linearLayout4, 14.0f, m7, false, 0);
        this.p3 = e1(linearLayout4, 13.0f, g7, false, 6);
        linearLayout4.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        C0063p2 c0063p2 = new C0063p2(this, m7);
        this.D3 = c0063p2;
        linearLayout4.addView(c0063p2, new LinearLayout.LayoutParams(-1, n0(4.0f)));
        linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(0, -1, 1.0f));
        N.addView(linearLayout3, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout I = I(J);
        LinearLayout L = L(I, "음악");
        this.m3 = (TextView) L.getChildAt(0);
        this.n3 = e1(L, 14.0f, g7, false, 2);
        n2(I, 0, 46, 1, 0);
        n2(I, 1, 46, 1, 10);
        n2(I, 2, 46, 1, 10);
        LinearLayout J2 = J(linearLayout2, 1.0f, 16);
        FrameLayout N2 = N(J2);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout5.setGravity(16);
        linearLayout5.setPadding(n0(22.0f), n0(10.0f), n0(22.0f), n0(10.0f));
        TextView m2 = m2(52.0f, f7, true);
        this.t3 = m2;
        linearLayout5.addView(m2);
        this.E3 = new C0063p2(this, l7);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(6.0f));
        layoutParams.topMargin = n0(10.0f);
        linearLayout5.addView(this.E3, layoutParams);
        this.v3 = e1(linearLayout5, 13.0f, g7, false, 10);
        this.L3 = e1(linearLayout5, 14.0f, f7, false, 6);
        N2.addView(linearLayout5, new FrameLayout.LayoutParams(-1, -1));
        this.u3 = e1(L(I(J2), "배터리"), 14.0f, g7, false, 2);
        LinearLayout J3 = J(linearLayout2, 1.0f, 16);
        FrameLayout N3 = N(J3);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setGravity(16);
        linearLayout6.setPadding(n0(18.0f), n0(12.0f), n0(18.0f), n0(12.0f));
        w2 w2Var = new w2(this);
        this.F3 = w2Var;
        linearLayout6.addView(w2Var, new LinearLayout.LayoutParams(n0(86.0f), -1));
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        linearLayout7.setPadding(n0(14.0f), 0, 0, 0);
        TextView m22 = m2(36.0f, f7, true);
        this.w3 = m22;
        linearLayout7.addView(m22);
        this.x3 = e1(linearLayout7, 14.0f, g7, false, 4);
        this.M3 = e1(linearLayout7, 14.0f, f7, false, 4);
        linearLayout6.addView(linearLayout7, new LinearLayout.LayoutParams(0, -2, 1.0f));
        N3.addView(linearLayout6, new FrameLayout.LayoutParams(-1, -1));
        this.y3 = e1(L(I(J3), "차량"), 14.0f, g7, false, 2);
        LinearLayout J4 = J(linearLayout2, 1.05f, 16);
        FrameLayout N4 = N(J4);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(1);
        linearLayout8.setGravity(16);
        linearLayout8.setPadding(n0(20.0f), n0(10.0f), n0(18.0f), n0(10.0f));
        TextView m23 = m2(12.0f, g7, false);
        m23.setText("주행 거리 · 이번 / 누적");
        linearLayout8.addView(m23);
        this.z3 = e1(linearLayout8, 17.0f, f7, true, 4);
        TextView m24 = m2(12.0f, g7, false);
        m24.setText("공조 · 시트");
        m24.setPadding(0, n0(14.0f), 0, 0);
        linearLayout8.addView(m24);
        TextView e1 = e1(linearLayout8, 16.0f, f7, false, 4);
        this.A3 = e1;
        e1.setSingleLine(false);
        this.A3.setMaxLines(2);
        N4.addView(linearLayout8, new FrameLayout.LayoutParams(-1, -1));
        this.B3 = e1(L(I(J4), "주행 · 상태"), 14.0f, g7, false, 2);
        TextView m25 = m2(14.0f, g7, false);
        m25.setText("━━   ─   ─");
        m25.setGravity(17);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams2.topMargin = n0(6.0f);
        linearLayout.addView(m25, layoutParams2);
        return linearLayout;
    }

    void O1(TextView[] textViewArr, float f) {
        if (textViewArr == null) {
            return;
        }
        float applyDimension = TypedValue.applyDimension(2, f * w2(), getResources().getDisplayMetrics());
        float f2 = 1.0f;
        for (TextView textView : textViewArr) {
            int width = (textView.getWidth() - textView.getPaddingLeft()) - textView.getPaddingRight();
            if (width <= 0) {
                return;
            }
            TextPaint textPaint = new TextPaint(textView.getPaint());
            textPaint.setTextSize(applyDimension);
            float measureText = textPaint.measureText(textView.getText().toString());
            float f3 = width;
            if (measureText > f3) {
                f2 = Math.min(f2, f3 / measureText);
            }
        }
        for (TextView textView2 : textViewArr) {
            textView2.setTextSize(0, applyDimension * f2 * 0.94f);
        }
    }

    void P(TextView[] textViewArr, String str, int i) {
        textViewArr[1].setText(str);
        if (textViewArr.length > 2) {
            textViewArr[0].setTextColor(i == 2 ? AbstractC0020f.f : i == 1 ? AbstractC0020f.e : AbstractC0020f.c);
            textViewArr[1].setTextColor(i == 2 ? AbstractC0020f.f : AbstractC0020f.f116a);
        } else {
            textViewArr[0].setTextColor(i == 2 ? n7 : i == 1 ? l7 : h7);
            textViewArr[1].setTextColor(i == 2 ? n7 : f7);
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:198:0x058b, code lost:
    
        if (r6 == r7) goto L215;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void P0() {
        char c;
        String str;
        char c2;
        String replace;
        int currentTextColor;
        int i;
        w2 w2Var;
        String str2;
        String charSequence = this.B.getText().toString();
        String charSequence2 = this.H.getVisibility() == 0 ? this.H.getText().toString() : "";
        String charSequence3 = this.q.getText().toString();
        String charSequence4 = this.r.getText().toString();
        TextView textView = this.o3;
        if (textView != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(charSequence);
            if (charSequence2.length() > 0) {
                c = 4;
                str2 = "  ·  " + charSequence2;
            } else {
                c = 4;
                str2 = "";
            }
            sb.append(str2);
            textView.setText(sb.toString());
        } else {
            c = 4;
        }
        TextView textView2 = this.s3;
        if (textView2 != null) {
            textView2.setText(charSequence);
        }
        TextView textView3 = this.m3;
        if (textView3 != null) {
            textView3.setText(charSequence3);
        }
        TextView textView4 = this.n3;
        if (textView4 != null) {
            textView4.setText(charSequence4);
        }
        TextView textView5 = this.q3;
        if (textView5 != null) {
            textView5.setText(charSequence3);
        }
        TextView textView6 = this.r3;
        if (textView6 != null) {
            textView6.setText(charSequence4);
        }
        TextView textView7 = this.p3;
        if (textView7 != null) {
            textView7.setText(this.C.getText());
        }
        C0063p2 c0063p2 = this.D3;
        if (c0063p2 != null) {
            c0063p2.a(this.G3);
        }
        Drawable drawable = this.D.getDrawable();
        if (drawable != this.Y3) {
            this.Y3 = drawable;
            ImageView[] imageViewArr = {this.k3, this.l3};
            for (int i2 = 0; i2 < 2; i2++) {
                ImageView imageView = imageViewArr[i2];
                if (imageView != null) {
                    if (drawable instanceof BitmapDrawable) {
                        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        imageView.setImageDrawable(new BitmapDrawable(getResources(), ((BitmapDrawable) drawable).getBitmap()));
                    } else {
                        imageView.setScaleType(ImageView.ScaleType.CENTER);
                        imageView.setImageDrawable(W0(21, g7, imageView == this.l3 ? 64 : 30));
                    }
                }
            }
        }
        String charSequence5 = this.s.getText().toString();
        String replace2 = this.t.getText().toString().replace("주행 가능 ", "");
        TextView textView8 = this.t3;
        if (textView8 != null) {
            textView8.setText(charSequence5);
            this.t3.setTextColor(casper.ev.open.app.M0.c.equals("rivian") ? -1 : this.s.getCurrentTextColor());
        }
        C0063p2 c0063p22 = this.E3;
        if (c0063p22 != null) {
            try {
                c0063p22.a(Float.parseFloat(charSequence5.replace("%", "").trim()) / 100.0f);
            } catch (Throwable unused) {
            }
        }
        TextView textView9 = this.u3;
        if (textView9 != null) {
            textView9.setText(replace2.length() > 0 ? "주행 가능 " + replace2 : "—");
        }
        TextView textView10 = this.v3;
        if (textView10 != null) {
            textView10.setText(this.v.getText());
        }
        String charSequence6 = this.w.getText().toString();
        String charSequence7 = this.I.getText().toString();
        String charSequence8 = this.t0.getText().toString();
        TextView textView11 = this.w3;
        if (textView11 != null) {
            textView11.setText((casper.ev.open.app.M0.c.equals("ccnc") && "P".equals(this.Z6)) ? "Parking" : charSequence6);
        }
        w2 w2Var2 = this.F3;
        if (w2Var2 != null && (w2Var = this.V) != null) {
            w2Var2.e(w2Var.c, w2Var.d, w2Var.e);
        }
        String trim = charSequence7.trim();
        while (trim.startsWith("·")) {
            trim = trim.substring(1).trim();
        }
        StringBuilder sb2 = new StringBuilder();
        sb2.append(this.w3 == null ? H0(charSequence6) + "  ·  " : "");
        sb2.append(trim);
        sb2.append(charSequence8.length() > 0 ? "  ·  " + charSequence8 : "");
        String sb3 = sb2.toString();
        if (casper.ev.open.app.M0.c.equals("rivian")) {
            str = ((Object) this.F0.getText()) + " · " + ((Object) this.G0.getText()) + " · " + ((Object) this.I0.getText());
        } else if (casper.ev.open.app.M0.c.equals("ccnc")) {
            str = "도어 " + ((Object) this.F0.getText()) + "  ·  타이어 " + ((Object) this.G0.getText());
        } else {
            str = "도어 " + ((Object) this.F0.getText()) + "  ·  타이어 " + ((Object) this.G0.getText()) + "  ·  보조 " + ((Object) this.I0.getText());
        }
        String replace3 = this.J.getText().toString().replace("   /   ", "  /  ");
        String str3 = "경고등 " + ((Object) this.M.getText()) + " · 안전벨트 " + this.D1;
        TextView textView12 = this.x3;
        if (textView12 != null) {
            textView12.setText(sb3);
        }
        TextView textView13 = this.y3;
        if (textView13 != null) {
            textView13.setText(str);
            this.y3.setTextColor((this.F0.getCurrentTextColor() == n7 || this.G0.getCurrentTextColor() == n7) ? n7 : g7);
        }
        TextView textView14 = this.z3;
        if (textView14 != null) {
            textView14.setText(replace3);
        }
        TextView textView15 = this.A3;
        if (textView15 != null) {
            Y1(textView15, ((Object) this.z0.getText()) + " · 시트 " + this.H1, 2);
            TextView textView16 = this.A3;
            int currentTextColor2 = this.N.getCurrentTextColor();
            int i3 = n7;
            if (currentTextColor2 != i3) {
                i3 = this.A3.getCurrentTextColor();
            }
            textView16.setTextColor(i3);
        }
        TextView textView17 = this.B3;
        if (textView17 != null) {
            Y1(textView17, str3, 2);
            TextView textView18 = this.B3;
            int currentTextColor3 = this.M.getCurrentTextColor();
            int i4 = n7;
            if (currentTextColor3 != i4) {
                i4 = g7;
            }
            textView18.setTextColor(i4);
        }
        if (this.S3 != null) {
            Date date = new Date();
            Locale locale = Locale.KOREA;
            int parseInt = Integer.parseInt(new SimpleDateFormat("H", locale).format(date));
            this.R3.setText(parseInt < 5 ? "좋은 밤입니다" : parseInt < 12 ? "좋은 아침입니다" : parseInt < 18 ? "좋은 오후입니다" : "좋은 저녁입니다");
            this.S3.setText(new SimpleDateFormat("h:mm", locale).format(date));
            this.T3.setText(new SimpleDateFormat("a", locale).format(date));
            this.U3.setText(new SimpleDateFormat("M월 d일 EEEE", locale).format(date));
            this.V3.setText(this.n.getText());
            String trim2 = this.k0.getText().toString().replace("실외", "").replace(" ℃", "").replace("℃", "").trim();
            this.X3.setText(trim2.length() > 0 ? "차량 외기온도 " + trim2 + "°" : "");
            String charSequence9 = this.p.getText().toString();
            TextView textView19 = this.W3;
            StringBuilder sb4 = new StringBuilder();
            sb4.append((Object) this.o.getText());
            sb4.append(charSequence9.length() > 0 ? "\n" + charSequence9 : "");
            textView19.setText(sb4.toString());
        }
        if (this.O3[0] != null) {
            TextView textView20 = this.F0;
            TextView textView21 = this.G0;
            TextView textView22 = this.I0;
            TextView textView23 = this.H0;
            TextView textView24 = this.z0;
            TextView textView25 = this.N;
            TextView textView26 = this.L;
            c2 = 1;
            TextView textView27 = this.M;
            TextView[] textViewArr = new TextView[8];
            textViewArr[0] = textView20;
            textViewArr[1] = textView21;
            textViewArr[2] = textView22;
            textViewArr[3] = textView23;
            textViewArr[c] = textView24;
            textViewArr[5] = textView25;
            textViewArr[6] = textView26;
            textViewArr[7] = textView27;
            for (int i5 = 0; i5 < 8; i5++) {
                TextView textView28 = textViewArr[i5];
                if (textView28 != null) {
                    String trim3 = textView28.getText().toString().replace("\n", " · ").trim();
                    int indexOf = trim3.indexOf(" · ");
                    this.O3[i5].setText(indexOf > 0 ? trim3.substring(0, indexOf) : trim3.length() > 0 ? trim3 : "—");
                    TextView textView29 = textViewArr[i5];
                    if (textView29 == this.L) {
                        j(this.O3[i5]);
                        this.P3[i5].setText("");
                    } else if (textView29 == this.N) {
                        Y1(this.P3[i5], indexOf > 0 ? trim3.substring(indexOf + 3) : "", 2);
                    } else {
                        this.P3[i5].setText(indexOf > 0 ? trim3.substring(indexOf + 3) : "");
                    }
                    int currentTextColor4 = textViewArr[i5].getCurrentTextColor();
                    TextView textView30 = this.O3[i5];
                    if (currentTextColor4 == g7 || currentTextColor4 == h7) {
                        currentTextColor4 = f7;
                    }
                    textView30.setTextColor(currentTextColor4);
                }
            }
        } else {
            c2 = 1;
        }
        TextView textView31 = this.L3;
        if (textView31 != null) {
            textView31.setText("보조 배터리  " + this.I0.getText().toString().replace("\n", " · "));
            TextView textView32 = this.L3;
            int currentTextColor5 = this.I0.getCurrentTextColor();
            int i6 = n7;
            if (currentTextColor5 != i6) {
                i6 = f7;
            }
            textView32.setTextColor(i6);
            TextView textView33 = this.r0;
            String charSequence10 = textView33 != null ? textView33.getText().toString() : "";
            TextView textView34 = this.M3;
            if (charSequence10.length() <= 0) {
                charSequence10 = "";
            }
            textView34.setText(charSequence10);
            TextView textView35 = this.M3;
            TextView textView36 = this.r0;
            if (textView36 != null) {
                int currentTextColor6 = textView36.getCurrentTextColor();
                i = n7;
            }
            i = f7;
            textView35.setTextColor(i);
        }
        if (this.I3 != null) {
            TextView textView37 = this.F0;
            TextView textView38 = this.G0;
            TextView textView39 = this.I0;
            TextView textView40 = this.z0;
            TextView textView41 = this.N;
            TextView[] textViewArr2 = new TextView[6];
            textViewArr2[0] = textView37;
            textViewArr2[c2] = textView38;
            textViewArr2[2] = textView39;
            textViewArr2[3] = null;
            textViewArr2[c] = textView40;
            textViewArr2[5] = textView41;
            for (int i8 = 0; i8 < 6; i8++) {
                TextView textView42 = textViewArr2[i8];
                if (textView42 == null) {
                    TextView textView43 = this.r0;
                    replace = textView43 != null ? textView43.getText().toString().replace("주차 브레이크 ", "") : "";
                    if (replace.length() <= 0) {
                        replace = "—";
                    }
                    TextView textView44 = this.r0;
                    currentTextColor = textView44 != null ? textView44.getCurrentTextColor() : f7;
                } else {
                    replace = textView42.getText().toString().replace("\n", " · ");
                    currentTextColor = textViewArr2[i8].getCurrentTextColor();
                }
                TextView textView45 = this.I3[i8];
                if (i8 == 5) {
                    replace = this.H1;
                } else if (replace.length() <= 0) {
                    replace = "—";
                }
                Y1(textView45, replace, 2);
                TextView textView46 = this.I3[i8];
                int i9 = n7;
                if (currentTextColor != i9) {
                    i9 = f7;
                }
                textView46.setTextColor(i9);
            }
        }
        if (this.N3 != null) {
            TextView textView47 = this.r0;
            String[] strArr = {this.F0.getText().toString(), this.G0.getText().toString(), this.I0.getText().toString(), textView47 != null ? textView47.getText().toString().replace("주차 브레이크 ", "") : ""};
            int currentTextColor7 = this.F0.getCurrentTextColor();
            int currentTextColor8 = this.G0.getCurrentTextColor();
            int currentTextColor9 = this.I0.getCurrentTextColor();
            TextView textView48 = this.r0;
            int[] iArr = {currentTextColor7, currentTextColor8, currentTextColor9, textView48 != null ? textView48.getCurrentTextColor() : f7};
            for (int i10 = 0; i10 < 4; i10++) {
                String replace4 = strArr[i10].replace("\n", " · ");
                if (replace4.contains(" · ")) {
                    replace4 = replace4.substring(0, replace4.indexOf(" · "));
                }
                TextView textView49 = this.N3[i10];
                if (replace4.length() <= 0) {
                    replace4 = "—";
                }
                textView49.setText(replace4);
                TextView textView50 = this.N3[i10];
                int i11 = iArr[i10];
                int i12 = n7;
                if (i11 != i12) {
                    i12 = f7;
                }
                textView50.setTextColor(i12);
            }
        }
        if (this.J3 != null) {
            Date date2 = new Date();
            TextView textView51 = this.J3;
            Locale locale2 = Locale.KOREA;
            textView51.setText(new SimpleDateFormat("d", locale2).format(date2));
            this.K3.setText(new SimpleDateFormat("M월 · EEEE", locale2).format(date2));
        }
        TextView textView52 = this.C3;
        if (textView52 != null) {
            StringBuilder sb5 = new StringBuilder();
            sb5.append(this.u.getText().length() > 0 ? "READY  ·  " : "");
            sb5.append(charSequence5);
            sb5.append(replace2.length() > 0 ? "  ·  " + replace2 : "");
            textView52.setText(sb5.toString());
        }
    }

    ImageView Q(int i) {
        ImageView imageView = new ImageView(this);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(s7);
        imageView.setBackgroundDrawable(gradientDrawable);
        imageView.setScaleType(ImageView.ScaleType.CENTER);
        imageView.setImageDrawable(W0(i, casper.ev.open.app.M0.c.equals("rivian") ? f7 : m7, 68));
        return imageView;
    }

    View Q0() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(0, n0(4.0f), 0, n0(2.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setBackgroundDrawable(I0(-2144375809));
        float f = 14.0f;
        linearLayout3.setPadding(n0(18.0f), n0(14.0f), n0(18.0f), n0(14.0f));
        J0(linearLayout3, "고전압 배터리", -7359233);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setGravity(80);
        TextView m2 = m2(46.0f, f7, false);
        this.t3 = m2;
        m2.setIncludeFontPadding(false);
        linearLayout4.addView(this.t3);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout5.setPadding(n0(16.0f), 0, 0, n0(2.0f));
        this.u3 = e1(linearLayout5, 17.0f, f7, false, 0);
        this.v3 = e1(linearLayout5, 12.0f, g7, false, 1);
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(0, -2, 1.0f));
        ViewGroup.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        linearLayout4.setGravity(16);
        linearLayout3.addView(linearLayout4, layoutParams);
        C0063p2 c0063p2 = new C0063p2(this, -10773505);
        this.E3 = c0063p2;
        linearLayout3.addView(c0063p2, new LinearLayout.LayoutParams(-1, n0(4.0f)));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setBackgroundDrawable(I0(1728053247));
        linearLayout6.setPadding(n0(18.0f), n0(14.0f), n0(18.0f), n0(14.0f));
        J0(linearLayout6, "주행", g7);
        linearLayout6.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        int i = 16;
        this.x3 = e1(linearLayout6, 16.0f, f7, false, 0);
        this.z3 = e1(linearLayout6, 16.0f, f7, false, 6);
        this.B3 = e1(linearLayout6, 13.0f, g7, false, 6);
        linearLayout6.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams2.topMargin = n0(14.0f);
        linearLayout2.addView(linearLayout6, layoutParams2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(n0(370.0f), -1));
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        linearLayout7.setBackgroundDrawable(I0(-1713351889));
        linearLayout7.setPadding(n0(18.0f), n0(14.0f), n0(18.0f), n0(10.0f));
        J0(linearLayout7, "차량 상태", -26000);
        CharSequence[] charSequenceArr = {"도어", "타이어", "보조 배터리", "주차 브레이크", "공조", "시트 · 열선"};
        this.I3 = new TextView[6];
        int i2 = 0;
        while (true) {
            float f2 = 12.0f;
            if (i2 >= 3) {
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(n0(330.0f), -1);
                layoutParams3.leftMargin = n0(14.0f);
                linearLayout.addView(linearLayout7, layoutParams3);
                LinearLayout linearLayout8 = new LinearLayout(this);
                linearLayout8.setGravity(21);
                LinearLayout linearLayout9 = new LinearLayout(this);
                linearLayout9.setOrientation(1);
                linearLayout9.setGravity(5);
                TextView m22 = m2(14.0f, g7, false);
                this.s3 = m22;
                m22.setGravity(5);
                TextView m23 = m2(30.0f, f7, false);
                this.q3 = m23;
                m23.setGravity(5);
                TextView textView = this.q3;
                TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
                textView.setEllipsize(truncateAt);
                TextView m24 = m2(19.0f, g7, false);
                this.r3 = m24;
                m24.setGravity(5);
                this.r3.setSingleLine(true);
                this.r3.setEllipsize(truncateAt);
                linearLayout9.addView(this.s3);
                linearLayout9.addView(this.q3);
                linearLayout9.addView(this.r3);
                LinearLayout linearLayout10 = new LinearLayout(this);
                linearLayout10.setGravity(16);
                TextView m25 = m2(12.0f, h7, false);
                this.p3 = m25;
                m25.setPadding(0, 0, n0(10.0f), 0);
                linearLayout10.addView(this.p3);
                C0063p2 c0063p22 = new C0063p2(this, -1);
                this.D3 = c0063p22;
                linearLayout10.addView(c0063p22, new LinearLayout.LayoutParams(0, n0(3.0f), 1.0f));
                linearLayout9.addView(linearLayout10, new LinearLayout.LayoutParams(-1, n0(24.0f)));
                LinearLayout linearLayout11 = new LinearLayout(this);
                linearLayout11.setGravity(21);
                n2(linearLayout11, 0, 40, 3, 0);
                n2(linearLayout11, 1, 48, 3, 16);
                n2(linearLayout11, 2, 40, 3, 16);
                linearLayout9.addView(linearLayout11, new LinearLayout.LayoutParams(-1, -2));
                linearLayout8.addView(linearLayout9, new LinearLayout.LayoutParams(0, -2, 1.0f));
                ImageView b = b(2);
                this.l3 = b;
                b.setPadding(n0(1.0f), n0(1.0f), n0(1.0f), n0(1.0f));
                LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(n0(200.0f), n0(200.0f));
                layoutParams4.leftMargin = n0(20.0f);
                linearLayout8.addView(this.l3, layoutParams4);
                LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                layoutParams5.leftMargin = n0(20.0f);
                linearLayout.addView(linearLayout8, layoutParams5);
                return linearLayout;
            }
            LinearLayout linearLayout12 = new LinearLayout(this);
            int i3 = 0;
            while (i3 < 2) {
                int i4 = (i2 * 2) + i3;
                LinearLayout linearLayout13 = new LinearLayout(this);
                linearLayout13.setOrientation(1);
                linearLayout13.setGravity(i);
                if (i3 == 1) {
                    linearLayout13.setPadding(n0(f), 0, 0, 0);
                }
                TextView m26 = m2(f2, g7, false);
                m26.setText(charSequenceArr[i4]);
                TextView m27 = m2(17.0f, f7, false);
                m27.setSingleLine(true);
                m27.setEllipsize(TextUtils.TruncateAt.END);
                linearLayout13.addView(m26);
                linearLayout13.addView(m27);
                this.I3[i4] = m27;
                linearLayout12.addView(linearLayout13, new LinearLayout.LayoutParams(0, -1, 1.0f));
                i3++;
                i = 16;
                f2 = 12.0f;
                f = 14.0f;
            }
            linearLayout7.addView(linearLayout12, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            if (i2 < 2) {
                View view = new View(this);
                view.setBackgroundColor(536870911);
                linearLayout7.addView(view, new LinearLayout.LayoutParams(-1, 1));
            }
            i2++;
            i = 16;
            f = 14.0f;
        }
    }

    void Q1(boolean z) {
        B2 b2 = this.N0;
        if (b2 != null) {
            b2.a(z);
        }
        Iterator it = this.H3.iterator();
        while (it.hasNext()) {
            ((B2) it.next()).a(z);
        }
    }

    LinearLayout R(boolean z) {
        if (!casper.ev.open.app.M0.c.equals("rivian")) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(17);
            TextView m2 = m2(casper.ev.open.app.M0.c.equals("ccnc") ? 20.0f : 26.0f, f7, false);
            m2.setGravity(17);
            if (z) {
                this.e3 = m2;
            } else {
                this.f3 = m2;
            }
            linearLayout.addView(m2);
            if (casper.ev.open.app.M0.c.equals("idrive")) {
                View view = new View(this);
                GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{-13665281, -4956929, -46531});
                gradientDrawable.setCornerRadius(n0(2.0f));
                view.setBackgroundDrawable(gradientDrawable);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(n0(170.0f), n0(3.0f));
                layoutParams.topMargin = n0(4.0f);
                linearLayout.addView(view, layoutParams);
            }
            TextView m22 = m2(11.0f, h7, false);
            m22.setText(z ? "설정 온도" : "실외");
            m22.setGravity(17);
            if (!casper.ev.open.app.M0.c.equals("idrive")) {
                linearLayout.addView(m22);
            }
            linearLayout.setClickable(true);
            linearLayout.setOnClickListener(new ViewOnClickListenerC0014d1(this));
            return linearLayout;
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(17);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(17);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(-266592735);
        gradientDrawable2.setCornerRadius(n0(26.0f));
        linearLayout3.setBackgroundDrawable(gradientDrawable2);
        linearLayout3.setPadding(n0(18.0f), 0, n0(18.0f), 0);
        TextView m23 = m2(11.0f, -10837761, false);
        m23.setText("▼");
        TextView m24 = m2(11.0f, -38308, false);
        m24.setText("▲");
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setGravity(17);
        TextView m25 = m2(21.0f, -1, false);
        m25.setGravity(17);
        TextView m26 = m2(10.0f, -1275068417, false);
        m26.setText(z ? "설정 온도" : "실외");
        m26.setGravity(17);
        linearLayout4.addView(m25);
        linearLayout4.addView(m26);
        linearLayout3.addView(m23);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = n0(14.0f);
        layoutParams2.rightMargin = n0(14.0f);
        linearLayout3.addView(linearLayout4, layoutParams2);
        linearLayout3.addView(m24);
        if (z) {
            this.e3 = m25;
        } else {
            this.f3 = m25;
        }
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-2, n0(52.0f)));
        linearLayout2.setClickable(true);
        linearLayout2.setOnClickListener(new ViewOnClickListenerC0010c1(this));
        return linearLayout2;
    }

    View R0() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(0, n0(6.0f), 0, 0);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-15328994, -15987183});
        gradientDrawable.setCornerRadius(n0(2.0f));
        linearLayout2.setBackgroundDrawable(gradientDrawable);
        float f = 14.0f;
        linearLayout2.setPadding(n0(20.0f), n0(14.0f), n0(20.0f), n0(14.0f));
        TextView m2 = m2(17.0f, f7, true);
        m2.setText("차량 · 고전압 배터리");
        m2.setCompoundDrawables(H(2, 18), null, null, null);
        m2.setCompoundDrawablePadding(n0(10.0f));
        m2.setGravity(16);
        linearLayout2.addView(m2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        w2 w2Var = new w2(this);
        this.F3 = w2Var;
        linearLayout3.addView(w2Var, new LinearLayout.LayoutParams(n0(110.0f), -1));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(n0(26.0f), 0, 0, 0);
        TextView m22 = m2(64.0f, f7, false);
        this.t3 = m22;
        linearLayout4.addView(m22);
        this.E3 = new C0063p2(this, -14915116);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(4.0f));
        layoutParams.topMargin = n0(4.0f);
        linearLayout4.addView(this.E3, layoutParams);
        this.u3 = e1(linearLayout4, 18.0f, f7, false, 10);
        this.v3 = e1(linearLayout4, 13.0f, g7, false, 3);
        linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams2.topMargin = n0(8.0f);
        layoutParams2.bottomMargin = n0(8.0f);
        linearLayout2.addView(linearLayout3, layoutParams2);
        LinearLayout linearLayout5 = new LinearLayout(this);
        CharSequence[] charSequenceArr = {"도어", "타이어", "보조 배터리", "주차 브레이크"};
        int i = 4;
        this.N3 = new TextView[4];
        int i2 = 0;
        while (i2 < i) {
            LinearLayout linearLayout6 = new LinearLayout(this);
            linearLayout6.setOrientation(1);
            if (i2 > 0) {
                linearLayout6.setPadding(n0(f), 0, 0, 0);
            }
            TextView m23 = m2(12.0f, g7, false);
            m23.setText(charSequenceArr[i2]);
            TextView m24 = m2(15.0f, f7, true);
            m24.setSingleLine(true);
            m24.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout6.addView(m23);
            linearLayout6.addView(m24);
            this.N3[i2] = m24;
            linearLayout5.addView(linearLayout6, new LinearLayout.LayoutParams(0, -2, 1.0f));
            i2++;
            i = 4;
            f = 14.0f;
        }
        linearLayout2.addView(linearLayout5, t2(2));
        ((LinearLayout.LayoutParams) linearLayout5.getLayoutParams()).bottomMargin = n0(10.0f);
        View view = new View(this);
        view.setBackgroundColor(654311423);
        linearLayout2.addView(view, new LinearLayout.LayoutParams(-1, 1));
        this.x3 = e1(linearLayout2, 16.0f, f7, false, 10);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -1, 1.05f));
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        LinearLayout Y0 = Y0("미디어", 21);
        LinearLayout linearLayout8 = new LinearLayout(this);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        this.o3 = e1(linearLayout9, 13.0f, -9459984, false, 0);
        this.m3 = e1(linearLayout9, 17.0f, f7, false, 4);
        this.n3 = e1(linearLayout9, 14.0f, g7, false, 2);
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setGravity(16);
        n2(linearLayout10, 0, 32, 3, 0);
        n2(linearLayout10, 1, 32, 3, 10);
        n2(linearLayout10, 2, 32, 3, 10);
        TextView m25 = m2(12.0f, h7, false);
        this.p3 = m25;
        m25.setPadding(n0(14.0f), 0, 0, 0);
        linearLayout10.addView(this.p3);
        linearLayout9.addView(linearLayout10, t2(8));
        this.D3 = new C0063p2(this, -14915116);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, n0(3.0f));
        layoutParams3.topMargin = n0(8.0f);
        linearLayout9.addView(this.D3, layoutParams3);
        linearLayout8.addView(linearLayout9, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.k3 = b(0);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(n0(104.0f), n0(104.0f));
        layoutParams4.leftMargin = n0(16.0f);
        linearLayout8.addView(this.k3, layoutParams4);
        Y0.addView(linearLayout8);
        linearLayout7.addView(Y0, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout Y02 = Y0("주행 · 상태", 12);
        LinearLayout linearLayout11 = new LinearLayout(this);
        LinearLayout linearLayout12 = new LinearLayout(this);
        linearLayout12.setOrientation(1);
        this.z3 = e1(linearLayout12, 15.0f, f7, false, 0);
        this.A3 = e1(linearLayout12, 14.0f, g7, false, 4);
        this.B3 = e1(linearLayout12, 14.0f, g7, false, 4);
        linearLayout11.addView(linearLayout12, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayout13 = new LinearLayout(this);
        linearLayout13.setOrientation(1);
        linearLayout13.setGravity(85);
        TextView m26 = m2(40.0f, f7, false);
        this.J3 = m26;
        m26.setGravity(5);
        TextView m27 = m2(13.0f, g7, false);
        this.K3 = m27;
        m27.setGravity(5);
        linearLayout13.addView(this.J3);
        linearLayout13.addView(this.K3);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-2, -1);
        layoutParams5.leftMargin = n0(12.0f);
        linearLayout11.addView(linearLayout13, layoutParams5);
        Y02.addView(linearLayout11, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams6.topMargin = n0(14.0f);
        linearLayout7.addView(Y02, layoutParams6);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams7.leftMargin = n0(24.0f);
        linearLayout.addView(linearLayout7, layoutParams7);
        return linearLayout;
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0059  */
    /* JADX WARN: Removed duplicated region for block: B:28:0x00fc  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x0111  */
    /* JADX WARN: Removed duplicated region for block: B:38:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:39:0x00ff  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00f1  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void R1() {
        StringBuilder sb;
        String str;
        char c;
        float f;
        float f2 = this.Y0;
        boolean z = f2 > 0.0f && f2 < 12.2f && this.Z0 != 1;
        String format = f2 > 0.0f ? String.format(Locale.US, "%.1f V", Float.valueOf(f2)) : "—";
        if (!z) {
            if (this.Z0 == 1) {
                sb = new StringBuilder();
                sb.append(format);
                str = "\n충전 중";
            }
            if (this.Y0 <= 0.0f) {
                SharedPreferences sharedPreferences = getSharedPreferences("v12", 0);
                Locale locale = Locale.KOREA;
                String format2 = new SimpleDateFormat("yyyyMMdd", locale).format(new Date());
                float f3 = format2.equals(sharedPreferences.getString("day", "")) ? sharedPreferences.getFloat("min", 99.0f) : 99.0f;
                float f4 = this.Y0;
                c = 0;
                if (f4 < f3) {
                    sharedPreferences.edit().putString("day", format2).putFloat("min", f4).putString("at", new SimpleDateFormat("a h:mm", locale).format(new Date())).apply();
                    f3 = f4;
                }
                this.m1.setText(String.format(Locale.US, "%.1f V", Float.valueOf(f3)));
                this.m1.setTextColor(f3 < 12.2f ? n7 : f7);
                this.n1.setText(sharedPreferences.getString("at", "") + " 기록");
            } else {
                c = 0;
            }
            this.s1.setText(format);
            this.s1.setTextColor(!z ? n7 : this.Z0 == 1 ? m7 : f7);
            f = this.Y0;
            if (f <= 0.0f) {
                C0067q2 c0067q2 = this.l2;
                Locale locale2 = Locale.US;
                Object[] objArr = new Object[1];
                objArr[c] = Float.valueOf(f);
                c0067q2.a(String.format(locale2, "%.1fV", objArr), this.Y0 < 12.2f ? n7 : -1);
                return;
            }
            return;
        }
        sb = new StringBuilder();
        sb.append(format);
        str = "\n충전 필요";
        sb.append(str);
        format = sb.toString();
        if (this.Y0 <= 0.0f) {
        }
        this.s1.setText(format);
        this.s1.setTextColor(!z ? n7 : this.Z0 == 1 ? m7 : f7);
        f = this.Y0;
        if (f <= 0.0f) {
        }
    }

    TextView S(LinearLayout linearLayout, int i, String str, int i2) {
        TextView m2 = m2(12.0f, g7, false);
        m2.setText(str);
        m2.setGravity(17);
        m2.setSingleLine(true);
        m2.setTag(new int[]{i, -1});
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams.leftMargin = n0(i2);
        linearLayout.addView(m2, layoutParams);
        b1(m2, i, false, m7);
        m2.addOnLayoutChangeListener(new ViewOnLayoutChangeListenerC0046l1(this));
        return m2;
    }

    View S0() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(0, n0(2.0f), 0, n0(8.0f));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setBackgroundDrawable(L1(-169087247, 18));
        linearLayout2.setPadding(n0(16.0f), n0(14.0f), n0(16.0f), n0(16.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        TextView m2 = m2(18.0f, f7, true);
        m2.setText("차량 상태");
        linearLayout3.addView(m2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m22 = m2(15.0f, f7, true);
        this.w3 = m22;
        m22.setGravity(17);
        this.w3.setBackgroundDrawable(L1(-2564637, 8));
        this.w3.setPadding(n0(8.0f), 0, n0(8.0f), 0);
        linearLayout3.addView(this.w3, new LinearLayout.LayoutParams(-2, n0(28.0f)));
        linearLayout2.addView(linearLayout3);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setBackgroundDrawable(L1(-14934495, 12));
        linearLayout4.setPadding(n0(16.0f), n0(12.0f), n0(16.0f), n0(14.0f));
        TextView m23 = m2(12.0f, -1275068417, false);
        m23.setText("고전압 배터리");
        m23.setCompoundDrawables(W0(10, -1, 15), null, null, null);
        m23.setCompoundDrawablePadding(n0(6.0f));
        m23.setGravity(16);
        linearLayout4.addView(m23);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setGravity(80);
        TextView m24 = m2(40.0f, -1, false);
        this.t3 = m24;
        m24.setIncludeFontPadding(false);
        linearLayout5.addView(this.t3);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setPadding(n0(16.0f), 0, 0, n0(4.0f));
        TextView m25 = m2(16.0f, -1, true);
        this.u3 = m25;
        m25.setSingleLine(true);
        TextView textView = this.u3;
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        textView.setEllipsize(truncateAt);
        TextView m26 = m2(12.0f, -1711276033, false);
        this.v3 = m26;
        m26.setSingleLine(true);
        this.v3.setEllipsize(truncateAt);
        linearLayout6.addView(this.u3);
        linearLayout6.addView(this.v3);
        linearLayout5.addView(linearLayout6, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = n0(6.0f);
        linearLayout4.addView(linearLayout5, layoutParams);
        C0063p2 c0063p2 = new C0063p2(this, -872418);
        this.E3 = c0063p2;
        c0063p2.c = 872415231;
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, n0(4.0f));
        layoutParams2.topMargin = n0(12.0f);
        linearLayout4.addView(this.E3, layoutParams2);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = n0(12.0f);
        linearLayout2.addView(linearLayout4, layoutParams3);
        this.x3 = N1(linearLayout2, 12, "주행");
        this.z3 = N1(linearLayout2, 25, "이번 / 누적");
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(n0(400.0f), -1));
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setGravity(16);
        linearLayout8.setBackgroundDrawable(L1(-169087247, 18));
        linearLayout8.setPadding(n0(12.0f), n0(12.0f), n0(18.0f), n0(12.0f));
        ImageView b = b(12);
        this.k3 = b;
        linearLayout8.addView(b, new LinearLayout.LayoutParams(n0(76.0f), n0(76.0f)));
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        linearLayout9.setPadding(n0(16.0f), 0, n0(16.0f), 0);
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setGravity(16);
        TextView m27 = m2(12.0f, g7, false);
        this.o3 = m27;
        m27.setSingleLine(true);
        this.o3.setEllipsize(truncateAt);
        linearLayout10.addView(this.o3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m28 = m2(12.0f, h7, false);
        this.p3 = m28;
        m28.setPadding(n0(10.0f), 0, 0, 0);
        linearLayout10.addView(this.p3);
        linearLayout9.addView(linearLayout10);
        this.m3 = e1(linearLayout9, 17.0f, f7, true, 2);
        this.n3 = e1(linearLayout9, 13.0f, g7, false, 0);
        this.D3 = new C0063p2(this, -14934495);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, n0(3.0f));
        layoutParams4.topMargin = n0(8.0f);
        linearLayout9.addView(this.D3, layoutParams4);
        linearLayout8.addView(linearLayout9, new LinearLayout.LayoutParams(0, -2, 1.0f));
        n2(linearLayout8, 0, 40, 0, 0);
        n2(linearLayout8, 1, 48, 0, 10);
        n2(linearLayout8, 2, 40, 0, 10);
        linearLayout7.addView(linearLayout8, new LinearLayout.LayoutParams(-1, n0(100.0f)));
        LinearLayout linearLayout11 = new LinearLayout(this);
        M1(linearLayout11, 2, "도어", 0, 0);
        M1(linearLayout11, 7, "타이어", 1, 14);
        M1(linearLayout11, 19, "보조 배터리", 2, 14);
        M1(linearLayout11, 28, "주차 브레이크", 3, 14);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams5.topMargin = n0(14.0f);
        linearLayout7.addView(linearLayout11, layoutParams5);
        LinearLayout linearLayout12 = new LinearLayout(this);
        M1(linearLayout12, 11, "공조", 4, 0);
        M1(linearLayout12, 20, "시트 · 열선", 5, 14);
        M1(linearLayout12, 27, "안전벨트", 6, 14);
        M1(linearLayout12, 28, "경고등", 7, 14);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams6.topMargin = n0(14.0f);
        linearLayout7.addView(linearLayout12, layoutParams6);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams7.leftMargin = n0(14.0f);
        linearLayout.addView(linearLayout7, layoutParams7);
        return linearLayout;
    }

    /* JADX WARN: Removed duplicated region for block: B:167:0x05a0 A[LOOP:4: B:166:0x059e->B:167:0x05a0, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:170:0x05b3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void S1(String str) {
        float f;
        float f2;
        String str2;
        float f3;
        float f4;
        boolean z;
        byte[] f0;
        int i = 0;
        int i2;
        byte b;
        byte b2;
        int i3 = 3;
        Map c1 = c1(str);
        if (c1.containsKey("busy")) {
            f = 1000.0f;
            f2 = 500.0f;
            this.T1.setText("순정 진단 중이라 잠시 쉽니다.");
        } else {
            f = 1000.0f;
            f2 = 500.0f;
        }
        ArrayList arrayList = new ArrayList();
        String[] strArr = {"0102", "0103", "0104"};
        int i4 = 0;
        while (true) {
            if (i4 >= i3) {
                break;
            }
            byte[] f02 = f0(c1, strArr[i4]);
            if (f02 != null && f02.length >= 4) {
                int i5 = ((f02[1] & 255) << 16) | ((f02[0] & 255) << 24) | ((f02[2] & 255) << 8) | (f02[3] & 255);
                int i6 = 0;
                for (int i8 = 32; i6 < i8; i8 = 32) {
                    if (i6 + 4 < f02.length) {
                        if (((1 << (31 - i6)) & i5) != 0) {
                            arrayList.add(Float.valueOf((f02[i6 + 4] & 255) * 0.02f));
                        }
                        i6++;
                    }
                }
            }
            i4++;
            i3 = 3;
        }
        str2 = "";
        if (arrayList.isEmpty()) {
            f3 = 0.0f;
            if (!c1.containsKey("busy")) {
                this.T1.setText("BMS 응답이 없습니다.");
            }
        } else {
            int size = arrayList.size();
            float f5 = 99.0f;
            float f6 = 0.0f;
            int i9 = 0;
            while (i9 < size) {
                Object obj = arrayList.get(i9);
                i9++;
                float floatValue = ((Float) obj).floatValue();
                f6 = Math.max(f6, floatValue);
                f5 = Math.min(f5, floatValue);
            }
            f3 = 0.0f;
            TextView textView = this.M1;
            Locale locale = Locale.US;
            textView.setText(String.format(locale, "%.2f V", Float.valueOf(f6)));
            this.N1.setText(String.format(locale, "%.2f V", Float.valueOf(f5)));
            float f8 = f6 - f5;
            this.O1.setText(String.format(locale, "%.2f V", Float.valueOf(f8)));
            this.O1.setTextColor(f8 < 0.05f ? l7 : f8 < 0.15f ? n7 : o7);
            this.P1.setText("");
            int i10 = -1;
            int i11 = -1;
            for (int i12 = 0; i12 < arrayList.size(); i12++) {
                if (i10 < 0 && ((Float) arrayList.get(i12)).floatValue() == f6) {
                    i10 = i12 + 1;
                }
                if (i11 < 0 && ((Float) arrayList.get(i12)).floatValue() == f5) {
                    i11 = i12 + 1;
                }
            }
            this.c7 = (arrayList.size() != 84 || f8 < 0.01f) ? "" : "최고 " + i10 + "번 · 최저 " + i11 + "번 셀";
            this.X1.c(arrayList);
            if (!c1.containsKey("busy")) {
                this.T1.setText(this.c7.length() > 0 ? this.c7 : "업데이트 " + new SimpleDateFormat("a h:mm:ss", Locale.KOREA).format(new Date()));
            }
        }
        String c = c(f0(c1, "F187"));
        String c2 = c(f0(c1, "F189"));
        String c3 = c(f0(c1, "F18C"));
        StringBuilder sb = new StringBuilder();
        if (this.b7.length() > 0) {
            sb.append("BMS ");
            sb.append(this.b7);
        }
        if (c.length() > 0 || c3.length() > 0) {
            sb.append(sb.length() > 0 ? "\n" : "");
            sb.append(c.length() > 0 ? c : "");
            sb.append((c.length() <= 0 || c3.length() <= 0) ? "" : " · ");
            sb.append(c3.length() > 0 ? "S/N " + c3 : "");
        }
        if (c2.length() > 0) {
            sb.append(sb.length() > 0 ? "\n" : "");
            sb.append("SW ");
            sb.append(c2);
        }
        String i13 = i(f0(c1, "F18B"));
        if (i13.length() > 0) {
            sb.append(sb.length() <= 0 ? "" : "\n");
            sb.append("제조 ");
            sb.append(i13);
        }
        if (sb.length() > 0) {
            this.g2.setText(sb);
        }
        byte[] f03 = f0(c1, "0101");
        if (f03 != null && f03.length > 49) {
            float f9 = (f03[29] & 255) / 10.0f;
            float f10 = (((f03[5] & 255) << 8) | (f03[6] & 255)) / 10.0f;
            this.X0 = f10;
            float f11 = (((f03[7] & 255) << 8) | (f03[8] & 255)) / 10.0f;
            this.W0 = f11;
            if (f10 < 100.0f || f10 > f2 || f11 <= f3 || f11 > 400.0f) {
                this.X0 = -1.0f;
                this.W0 = -1.0f;
            }
            int i14 = f03.length > 54 ? ((f03[53] & 255) << 8) | (f03[54] & 255) : -1;
            this.V0 = i14;
            if (i14 > 20000) {
                this.V0 = -1;
            }
            long j = ((f03[30] & 255) << 24) | ((f03[31] & 255) << 16) | ((f03[32] & 255) << 8) | (f03[33] & 255);
            long j2 = ((f03[34] & 255) << 24) | ((f03[35] & 255) << 16) | ((f03[36] & 255) << 8) | (f03[37] & 255);
            long j3 = ((f03[47] & 255) << 16) | ((f03[46] & 255) << 24) | ((f03[48] & 255) << 8) | (f03[49] & 255);
            if (j3 > 0 && j3 < 2147483647L) {
                this.b7 = String.format(Locale.US, "가동 %,d시간", Long.valueOf(j3 / 3600));
            }
            this.A0.setText((j <= 0 || j2 <= 0) ? "—" : String.format(Locale.US, "%,.0f / %,.0f", Float.valueOf(j / 10.0f), Float.valueOf(j2 / 10.0f)));
            if (f9 > 8.0f && f9 < 16.0f) {
                this.Y0 = f9;
                R1();
            }
            float f12 = (((f03[12] & 255) << 8) | (f03[13] & 255)) / 10.0f;
            float f13 = ((short) (((f03[10] & 255) << 8) | (f03[11] & 255))) / 10.0f;
            long j4 = ((f03[38] & 255) << 24) | ((f03[39] & 255) << 16) | ((f03[40] & 255) << 8) | (f03[41] & 255);
            long j5 = ((f03[42] & 255) << 24) | ((f03[43] & 255) << 16) | ((f03[44] & 255) << 8) | (f03[45] & 255);
            if (f12 > 100.0f && f12 < f2) {
                float abs = (Math.abs(f13) * f12) / f;
                String str3 = Math.abs(f13) < 1.0f ? "대기" : f13 < f3 ? this.j2 ? "충전" : "회생" : "출력";
                f4 = 10.0f;
                TextView textView2 = this.j1;
                Locale locale2 = Locale.US;
                textView2.setText(String.format(locale2, "%s %.1f kW · %.1f V · %.1f A", str3, Float.valueOf(abs), Float.valueOf(f12), Float.valueOf(Math.abs(f13))));
                this.k2 = (f13 >= f3 || !this.j2) ? -1.0f : abs;
                this.Y5 = Math.abs(f13) < 1.0f ? 0.0f : f13 > f3 ? abs : -1.0f;
                this.Z5 = System.currentTimeMillis();
                if (j5 > 0) {
                    this.a6 = j5;
                }
                TextView textView3 = this.y1;
                if (Math.abs(f13) >= 1.0f) {
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append(String.format(locale2, "%s %.1f kW", str3, Float.valueOf(abs)));
                    int i15 = this.V0;
                    sb2.append(i15 > 0 ? String.format(locale2, " · %,d rpm", Integer.valueOf(i15)) : "");
                    str2 = sb2.toString();
                }
                textView3.setText(str2);
                this.y1.setTextColor(f13 < f3 ? l7 : g7);
                this.k1.setText(String.format(locale2, "%,.0f / %,.0f kWh", Float.valueOf(j4 / 10.0f), Float.valueOf(j5 / 10.0f)));
            }
        }
        f4 = 10.0f;
        if (f03 == null || f03.length <= 15 || (b = f03[14]) <= -40 || b >= 80 || (b2 = f03[15]) <= -40 || b2 > b) {
            z = false;
        } else {
            this.Q1.setText(((int) f03[14]) + "°");
            this.R1.setText(((int) f03[15]) + "°");
            AbstractC0044l.d = f03[15];
            z = true;
        }
        f0 = f0(c1, "0105");
        if (f0 != null && f0.length > 26) {
            int i16 = -99;
            int i17 = 99;
            for (i = 9; i <= 15; i++) {
                i16 = Math.max(i16, (int) f0[i]);
                i17 = Math.min(i17, (int) f0[i]);
            }
            if (!z) {
                this.Q1.setText(i16 + "°");
                this.R1.setText(i17 + "°");
                AbstractC0044l.d = i17;
            }
            i2 = (f0[26] & 255) | ((f0[25] & 255) << 8);
            if (i2 >= 500 && i2 <= 1000) {
                float f14 = i2;
                this.L1.setText(String.format(Locale.US, "%.1f%%", Float.valueOf(f14 / f4)));
                this.W1.a(f14 / f);
            }
        }
        V();
    }

    void T0(LinearLayout linearLayout, LinearLayout linearLayout2, LinearLayout linearLayout3) {
        Iterator it = this.c4.iterator();
        while (it.hasNext()) {
            ((View) it.next()).setVisibility(8);
        }
        this.V.setVisibility(8);
        linearLayout2.addView(this.Z2, B2(1.15f, 0));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.addView(this.a3, B2(1.0f, 0));
        linearLayout5.addView(this.b3, B2(1.0f, 12));
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout6 = new LinearLayout(this);
        LinearLayout linearLayout7 = new LinearLayout(this);
        this.J = q2(linearLayout6, 26, "주행 거리 · 이번 / 누적", K0(2.1f, 0, 0), false);
        this.z0 = q2(linearLayout6, 11, "공조", K0(1.2f, 10, 0), false);
        this.N = q2(linearLayout6, 20, "시트 · 열선", K0(1.2f, 10, 0), false);
        this.Z3 = q2(linearLayout7, 2, "도어", K0(1.0f, 0, 0), false);
        this.a4 = q2(linearLayout7, 7, "타이어", K0(0.8f, 10, 0), false);
        this.b4 = q2(linearLayout7, 19, "보조 배터리", K0(1.35f, 10, 0), false);
        this.L = q2(linearLayout7, 27, "안전벨트", K0(1.1f, 10, 0), false);
        this.M = q2(linearLayout7, 28, "경고등", K0(0.8f, 10, 0), false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(66.0f));
        layoutParams.topMargin = n0(10.0f);
        linearLayout4.addView(linearLayout6, layoutParams);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, n0(66.0f));
        layoutParams2.topMargin = n0(10.0f);
        linearLayout4.addView(linearLayout7, layoutParams2);
        linearLayout2.addView(linearLayout4, B2(2.0f, 14));
    }

    void T1(Map map) {
        String str;
        int i;
        int i2;
        String str2;
        TextView textView = this.B4;
        if (textView == null) {
            return;
        }
        Y(textView, this.g0);
        String charSequence = this.g0.getText().toString();
        this.B4.setText(charSequence.contains("\n") ? charSequence.substring(charSequence.indexOf(10) + 1) : charSequence);
        this.B4.setTextColor((charSequence.contains("잠금 해제") || charSequence.equals("—")) ? f7 : l7);
        String str3 = this.J1;
        this.C4.setText(str3.length() > 0 ? str3 : "없음");
        this.C4.setTextColor(str3.length() > 0 ? n7 : f7);
        int V0 = map.containsKey("winDrv") ? V0(map, "winDrv", -1) : -1;
        int V02 = map.containsKey("winPas") ? V0(map, "winPas", -1) : -1;
        this.D4.setText(E2(V0));
        this.D4.setTextColor(V0 > 0 ? n7 : f7);
        this.E4.setText(E2(V02));
        this.E4.setTextColor(V02 > 0 ? n7 : f7);
        String str4 = "닫힘";
        y1(this.F4, map.containsKey("sunroof") ? V0(map, "sunroof", -1) : -1, "열림", "닫힘");
        int V03 = V0(map, "seatDrv", -1);
        int V04 = V0(map, "seatPas", -1);
        this.G4.setText(P1(V03));
        this.G4.setTextColor(V03 >= 3 ? n7 : f7);
        this.H4.setText(P1(V04));
        this.H4.setTextColor(V04 >= 3 ? n7 : f7);
        y1(this.I4, map.containsKey("wheelHeat") ? V0(map, "wheelHeat", -1) : -1, "켜짐", "꺼짐");
        y1(this.J4, map.containsKey("rearDefog") ? V0(map, "rearDefog", -1) : -1, "켜짐", "꺼짐");
        this.K4.setText(this.h0.getText());
        int V05 = V0(map, "mAcOnOff", -1);
        this.L4.setText(V05 == 1 ? "켜짐" : V05 == 0 ? "꺼짐" : "—");
        this.L4.setTextColor(V05 == 1 ? m7 : f7);
        String replace = this.j0.getText().toString().replace("풍량 ", "");
        TextView textView2 = this.M4;
        if (replace.length() <= 0) {
            replace = "—";
        }
        textView2.setText(replace);
        String replace2 = this.T.getText().toString().replace("바람 ", "");
        TextView textView3 = this.N4;
        if (replace2.length() <= 0) {
            replace2 = "—";
        }
        textView3.setText(replace2);
        this.O4.setText(this.A1.getText().length() > 0 ? this.A1.getText() : "—");
        int V06 = V0(map, "mAuto", -1);
        int V07 = V0(map, "mMltAutoBlrTxt", -1);
        String[] strArr = {"", "", "약하게", "보통", "강하게"};
        TextView textView4 = this.P4;
        if (V06 == 1) {
            StringBuilder sb = new StringBuilder();
            sb.append("켜짐");
            if (V07 < 2 || V07 > 4) {
                str2 = "";
            } else {
                str2 = " · " + strArr[V07];
            }
            sb.append(str2);
            str = sb.toString();
        } else {
            str = V06 == 0 ? "꺼짐" : "—";
        }
        textView4.setText(str);
        this.P4.setTextColor(V06 == 1 ? l7 : f7);
        TextView textView5 = this.Q4;
        if (map.containsKey("mDriverOnly")) {
            i = -1;
            i2 = V0(map, "mDriverOnly", -1);
        } else {
            i = -1;
            i2 = -1;
        }
        y1(textView5, i2, "켜짐", "꺼짐");
        int V08 = map.containsKey("mArClnIND") ? V0(map, "mArClnIND", i) : -1;
        this.R4.setText(V08 != 2 ? V08 == 1 ? "꺼짐" : "—" : "켜짐");
        this.R4.setTextColor(V08 == 2 ? l7 : f7);
        String trim = this.k0.getText().toString().replace("실외", "").trim();
        TextView textView6 = this.S4;
        if (trim.length() <= 0) {
            trim = "—";
        }
        textView6.setText(trim);
        this.S4.setTextColor(f7);
        this.T4.setText(this.s1.getText().toString().replace(" · ", "\n"));
        this.T4.setTextColor(this.s1.getCurrentTextColor());
        this.C5.setText(this.r1.getText());
        this.C5.setTextColor(this.r1.getCurrentTextColor());
        Y(this.B5, this.u1);
        String o0 = o0(getSharedPreferences("nowplaying", 0).getString("driveMode", ""));
        this.y4.setText(o0.length() > 0 ? o0 : "—");
        this.y4.setTextColor(f7);
        if (str3.length() > 0) {
            str4 = str3 + " 문 열림";
        } else if (this.I1.length() > 0) {
            str4 = this.I1;
        }
        this.z4.setText(str4);
        this.z4.setTextColor((str3.length() > 0 || this.I1.length() > 0) ? n7 : l7);
        Y(this.A4, this.x0);
        x0(map);
        C0(map);
        z0();
        A0(map);
    }

    void U0(LinearLayout linearLayout, LinearLayout linearLayout2) {
        ((ViewGroup) this.c3.getParent()).removeView(this.c3);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = n0(24.0f);
        this.d3.addView(this.c3, layoutParams);
        Iterator it = this.c4.iterator();
        while (it.hasNext()) {
            ((View) it.next()).setVisibility(8);
        }
        linearLayout2.addView(this.Z2, B2(1.9f, 0));
        linearLayout2.addView(this.b3, B2(1.0f, 16));
        this.a3.setVisibility(8);
        linearLayout.addView(this.a3, new LinearLayout.LayoutParams(0, 0));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.P = q2(linearLayout3, 10, "배터리", K0(1.0f, 0, 0), true);
        this.J = q2(linearLayout3, 26, "이번 / 누적", K0(1.5f, 14, 0), true);
        this.z0 = q2(linearLayout3, 11, "공조", K0(1.15f, 14, 0), true);
        this.Z3 = q2(linearLayout3, 2, "도어", K0(0.95f, 14, 0), true);
        this.L = q2(linearLayout3, 27, "안전벨트", K0(1.0f, 14, 0), true);
        this.M = q2(linearLayout3, 28, "경고등", K0(0.8f, 14, 0), true);
        this.N = q2(linearLayout3, 20, "시트 · 열선", K0(1.1f, 14, 0), true);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, n0(118.0f));
        layoutParams2.topMargin = n0(16.0f);
        linearLayout.addView(linearLayout3, layoutParams2);
    }

    void U1() {
        if (this.X6) {
            return;
        }
        this.X6 = true;
        try {
            String x = x("media");
            if (x != null && this.R == null) {
                this.R = x;
            }
            String x2 = x("bms");
            if (x2 != null) {
                S1(x2);
            }
            String x3 = x("snap");
            if (x3 == null) {
                return;
            }
            int indexOf = x3.indexOf(10);
            String[] split = x3.substring(0, indexOf).split(",");
            String substring = x3.substring(indexOf + 1);
            int parseInt = Integer.parseInt(split[0].trim());
            V1(parseInt, Integer.parseInt(split[1].trim()), substring);
            T1(c1(substring));
            X1(parseInt, c1(substring));
            if (this.k == 0) {
                P0();
            }
            W1();
            g();
        } catch (Throwable unused) {
        }
    }

    void V() {
        String str;
        if (this.v6 == null) {
            return;
        }
        boolean z = AbstractC0044l.f140a;
        this.v6.a(z, true);
        if (AbstractC0044l.d > -40) {
            str = "배터리 " + AbstractC0044l.d + " ℃";
        } else {
            str = "배터리 —";
        }
        String d = AbstractC0044l.d(Math.max(0, this.H6));
        if (!z) {
            this.A6.setText(str + " · " + d);
            this.A6.setTextColor(h7);
            this.B6.setText("18 ℃ 이하에서 작동");
            return;
        }
        boolean z2 = this.H6 > 0;
        this.A6.setText("작동 중 · " + str + " · " + (z2 ? d : "대기"));
        this.A6.setTextColor(m7);
        long e = (AbstractC0044l.e() + 59999) / 60000;
        this.B6.setText((z2 ? "19 ℃까지" : "18 ℃ 이하에서 작동") + " · " + e + "분 남음");
    }

    /* JADX WARN: Removed duplicated region for block: B:22:0x007a  */
    /* JADX WARN: Removed duplicated region for block: B:26:0x0094  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x00a0  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x00ca  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00d6  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00e0  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x00ef  */
    /* JADX WARN: Removed duplicated region for block: B:589:0x102f  */
    /* JADX WARN: Removed duplicated region for block: B:592:0x10a5  */
    /* JADX WARN: Removed duplicated region for block: B:599:0x10d9  */
    /* JADX WARN: Removed duplicated region for block: B:602:0x10fd  */
    /* JADX WARN: Removed duplicated region for block: B:605:0x110d  */
    /* JADX WARN: Removed duplicated region for block: B:608:0x1122  */
    /* JADX WARN: Removed duplicated region for block: B:612:0x116c  */
    /* JADX WARN: Removed duplicated region for block: B:617:0x1190  */
    /* JADX WARN: Removed duplicated region for block: B:620:0x11b6  */
    /* JADX WARN: Removed duplicated region for block: B:624:0x11dc  */
    /* JADX WARN: Removed duplicated region for block: B:654:0x1253  */
    /* JADX WARN: Removed duplicated region for block: B:661:0x126e  */
    /* JADX WARN: Removed duplicated region for block: B:667:0x128f  */
    /* JADX WARN: Removed duplicated region for block: B:670:0x12a0  */
    /* JADX WARN: Removed duplicated region for block: B:673:0x12b7  */
    /* JADX WARN: Removed duplicated region for block: B:676:0x12c3  */
    /* JADX WARN: Removed duplicated region for block: B:679:0x12d6  */
    /* JADX WARN: Removed duplicated region for block: B:682:0x12e2  */
    /* JADX WARN: Removed duplicated region for block: B:684:0x12e9  */
    /* JADX WARN: Removed duplicated region for block: B:687:0x12fc  */
    /* JADX WARN: Removed duplicated region for block: B:690:0x12ff  */
    /* JADX WARN: Removed duplicated region for block: B:691:0x12eb  */
    /* JADX WARN: Removed duplicated region for block: B:692:0x12e5  */
    /* JADX WARN: Removed duplicated region for block: B:693:0x12d8  */
    /* JADX WARN: Removed duplicated region for block: B:694:0x12ba  */
    /* JADX WARN: Removed duplicated region for block: B:695:0x12a3  */
    /* JADX WARN: Removed duplicated region for block: B:700:0x1297  */
    /* JADX WARN: Removed duplicated region for block: B:701:0x11b9  */
    /* JADX WARN: Removed duplicated region for block: B:705:0x11a4  */
    /* JADX WARN: Removed duplicated region for block: B:707:0x1126  */
    /* JADX WARN: Removed duplicated region for block: B:711:0x1110  */
    /* JADX WARN: Removed duplicated region for block: B:712:0x1100  */
    /* JADX WARN: Removed duplicated region for block: B:715:0x10ed  */
    /* JADX WARN: Removed duplicated region for block: B:716:0x103e  */
    /* JADX WARN: Removed duplicated region for block: B:925:0x00d9  */
    /* JADX WARN: Removed duplicated region for block: B:926:0x00cd  */
    /* JADX WARN: Removed duplicated region for block: B:927:0x00a5  */
    /* JADX WARN: Removed duplicated region for block: B:928:0x0097  */
    /* JADX WARN: Removed duplicated region for block: B:929:0x0085  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void V1(int i, int i2, String str) {
        CharSequence charSequence;
        String str2;
        String str3;
        String str4;
        String str5;
        float f;
        String str6;
        String str7;
        float f2;
        String str8;
        String str9;
        int i3;
        float f3;
        String str10;
        boolean z;
        String str11;
        int i4;
        String str12;
        StringBuilder sb;
        String str13;
        String sb2;
        int i5;
        int V0;
        String str14;
        StringBuilder sb3;
        String str15;
        TextView textView;
        float v0;
        float v02;
        int i6 = 0;
        String str16 = "";
        int V02;
        String str17;
        String sb4 = "";
        int i8 = 0;
        String str18 = "";
        int i9 = 0;
        int V03 = 0;
        String str19;
        int i10;
        String str20;
        String str21;
        float f4;
        int i11;
        String str22;
        int i12;
        CharSequence charSequence2;
        String str23;
        String G0;
        String str24 = "정상";
        this.Y6 = i;
        if (i == 1) {
            this.Z6 = "P";
        }
        this.y2 = i == 1 && i2 == 0;
        if (this.k == 4) {
            o1(i2);
        }
        if (this.k == 6) {
            charSequence = "✗";
            if (System.currentTimeMillis() - this.D6 > 5000) {
                this.f84a.post(this.G6);
            }
        } else {
            charSequence = "✗";
        }
        TextView textView2 = this.X;
        String str25 = "—";
        if (i == 1) {
            str3 = H0("P");
        } else {
            if (i != 0) {
                str2 = "—";
                textView2.setText(str2);
                CharSequence charSequence3 = charSequence;
                if (this.lastParkBg != i) {
                    this.lastParkBg = i;
                    this.X.setBackgroundDrawable(J1(i != 1 ? f7 : k7, 0, 6));
                    this.X.setTextColor(i != 1 ? d7 : f7);
                }
                if ((this.k != 0 && this.k != 1) || this.lastFastSpd < 0) {
                    this.W.setText(i2 >= 0 ? String.valueOf(i2) : "—");
                    this.v2.a(i2);
                }
                this.n2.setText(FMT_AMPM_HM.format(new Date()));
                this.q2.setText(i != 1 ? "✓" : charSequence3);
                this.q2.setTextColor(i != 1 ? l7 : n7);
                if (str == null) {
                    this.S.setText("차량 데이터 연결 안 됨 · 재부팅 후 다시 열어 주세요");
                    this.S.setTextColor(n7);
                    return;
                }
                this.S.setText("");
                Map c1 = c1(str);
                DrivingLogService.onVehicleSnapshot(c1);
                float v03 = v0(c1, "pedal", -1.0f);
                float v04 = v0(c1, "brake", -1.0f);
                float v05 = v0(c1, "longg", 99.0f);
                float v06 = v0(c1, "sas", 9999.0f);
                TextView textView3 = this.Y;
                if (v03 >= 0.0f) {
                    f = 0.0f;
                    str4 = "단";
                    str5 = "m";
                    str6 = String.format(Locale.US, "%.0f %%", Float.valueOf(v03));
                } else {
                    str4 = "단";
                    str5 = "m";
                    f = 0.0f;
                    str6 = "—";
                }
                textView3.setText(str6);
                this.l0.a(v03 / 100.0f);
                this.Z.setText(v04 >= f ? String.format(Locale.US, "%.1f bar", Float.valueOf(v04)) : "—");
                this.m0.a(v04 / 40.0f);
                this.a0.setText(v05 < 90.0f ? String.format(Locale.US, "%.2f G", Float.valueOf(Math.abs(v05) < 0.005f ? 0.0f : v05)) : "—");
                if (i != 1 && (G0 = G0(V0(c1, "gear", -1))) != null) {
                    this.Z6 = G0;
                    this.X.setText(H0(G0));
                }
                if ("D".equals(this.a7) && "P".equals(this.Z6) && this.b && this.S6 && this.k != 3) {
                    Z1(3);
                }
                this.a7 = this.Z6;
                if (v06 < 9000.0f) {
                    this.o0.a(-v06);
                    float abs = Math.abs(v06);
                    this.b0.setText(abs < 0.5f ? "0°" : String.format(Locale.US, "%s %.0f°", v06 > f ? "Left" : "Right", Float.valueOf(abs)));
                }
                int V04 = V0(c1, "mDisplaySoc", -1);
                if (V04 >= 0 && V04 <= 200) {
                    float f5 = V04;
                    this.c0.setText(String.format(Locale.US, "%.0f%%", Float.valueOf(f5 / 2.0f)));
                    this.n0.a(f5 / 200.0f);
                }
                int V05 = V0(c1, "range", -1);
                this.d0.setText((V05 <= 0 || V05 >= 2000) ? "" : V05 + " km");
                if (V04 < 0 || V04 > 200) {
                    str7 = "%.0f%%";
                    f2 = v05;
                } else {
                    TextView textView4 = this.U1;
                    StringBuilder sb5 = new StringBuilder();
                    str7 = "%.0f%%";
                    f2 = v05;
                    sb5.append(String.format(Locale.US, "%.0f", Float.valueOf(V04 / 2.0f)));
                    sb5.append("%");
                    textView4.setText(sb5.toString());
                    this.U1.setTextColor(V04 < 40 ? n7 : -1);
                }
                this.V1.setText((V05 <= 0 || V05 >= 2000) ? "—" : V05 + " km");
                this.p1.setText(this.V1.getText());
                this.Z0 = V0(c1, "CF_LDC_12VCHARGE", -1);
                boolean z2 = V0(c1, "fastCharging", 0) == 1;
                boolean z3 = V0(c1, "mStdCha", 0) == 1;
                int V06 = V0(c1, "mChgSts", 0);
                boolean z4 = z2 || z3 || !(V06 == 0 || V06 == 255);
                this.j2 = z4;
                if (z4) {
                    K1(this.b1, "충전 남은 시간");
                    this.b1.setText(j1(V0(c1, "mChargingIntegratedRemTime", -1)));
                    K1(this.c1, "충전 방식");
                    this.c1.setText(z2 ? "급속 (DC)" : z3 ? "완속 (AC)" : "충전 중");
                    K1(this.d1, "충전 전력");
                    int V07 = V0(c1, "VCMS_PWRDIS", -1);
                    TextView textView5 = this.d1;
                    float f6 = this.k2;
                    textView5.setText(f6 > f ? String.format(Locale.US, "%.1f kW", Float.valueOf(f6)) : (V07 <= 0 || V07 >= 3000) ? "—" : String.format(Locale.US, "%.1f kW", Float.valueOf(V07 / 10.0f)));
                    TextView textView6 = this.L0;
                    StringBuilder sb6 = new StringBuilder();
                    sb6.append("충전 중");
                    float f8 = this.k2;
                    sb6.append(f8 > f ? String.format(Locale.US, " · %.1f kW", Float.valueOf(f8)) : "");
                    textView6.setText(sb6.toString());
                    this.L0.setTextColor(-12592952);
                } else {
                    this.L0.setText("충전 · 에너지");
                    this.L0.setTextColor(g7);
                    K1(this.b1, "급속 충전 예상");
                    this.b1.setText(j1(V0(c1, "mNotCharQuickRemTimeEV", -1)));
                    K1(this.c1, "완속 충전 예상");
                    this.c1.setText(j1(V0(c1, "mNotCharEVSERemTimeEV", -1)));
                    K1(this.d1, "휴대용 충전 예상");
                    this.d1.setText(j1(V0(c1, "mNotCharICCBRemTimeDOM", -1)));
                }
                float v07 = v0(c1, "rangeAcOff", -1.0f);
                this.i2.setText((v07 < 1.0f || v07 >= 200.0f || V0(c1, "mAcOnOff", 1) != 1) ? "" : String.format(Locale.US, "에어컨 끄면 +%.0f km", Float.valueOf(v07)));
                TextView textView7 = this.i2;
                textView7.setVisibility(textView7.getText().length() > 0 ? 0 : 8);
                int V08 = V0(c1, "targetSoc_quick", -1);
                int V09 = V0(c1, "targetSoc_slow", -1);
                TextView textView8 = this.e1;
                if (V09 <= 0 || V09 > 200) {
                    str8 = "—";
                } else if (V08 == V09 || V08 <= 0 || V08 > 200) {
                    str8 = (V09 / 2) + "%";
                } else {
                    str8 = "완속 " + (V09 / 2) + "% · 급속 " + (V08 / 2) + "%";
                }
                textView8.setText(str8);
                int V010 = V0(c1, "dte_slow", -1);
                int V011 = V0(c1, "dte_quick", -1);
                this.F6 = (V010 <= 0 || V010 >= 1000) ? -1 : V010;
                if (V09 <= 0 || V09 > 200 || V010 <= 0 || V010 >= 1000) {
                    str9 = "충전 중";
                } else {
                    TextView textView9 = this.e1;
                    StringBuilder sb7 = new StringBuilder();
                    str9 = "충전 중";
                    sb7.append((Object) this.e1.getText());
                    sb7.append(" · ");
                    sb7.append((V011 == V010 || V011 <= 0 || V011 >= 1000) ? V010 + " km" : V010 + " / " + V011 + " km");
                    textView9.setText(sb7.toString());
                }
                int V012 = V0(c1, "CHRG_V2XDISCHRGLIMSOCVAL_SYNC", -1);
                this.f1.setText((V012 <= 0 || V012 > 100) ? "—" : V012 + "%");
                int V013 = V0(c1, "BmsEvEnergyCapa", -1);
                this.g1.setText((V013 <= 0 || V013 >= 200000) ? "—" : String.format(Locale.US, "%.0f kWh", Float.valueOf(V013 / 1000.0f)));
                float v08 = v0(c1, "tripMotWh", -1.0f);
                float v09 = v0(c1, "tripGenWh", -1.0f);
                float v010 = v0(c1, "tripClimWh", -1.0f);
                float v011 = v0(c1, "tripLdcWh", -1.0f);
                TextView textView10 = this.h1;
                if (v08 < f || v09 < f) {
                    i3 = V04;
                    f3 = 1000.0f;
                    str10 = "—";
                } else {
                    f3 = 1000.0f;
                    i3 = V04;
                    str10 = String.format(Locale.US, "%.2f / %.2f kWh", Float.valueOf(v08 / 1000.0f), Float.valueOf(v09 / 1000.0f));
                }
                textView10.setText(str10);
                this.v0.setText((v010 < f || v011 < f) ? "—" : String.format(Locale.US, "%.2f / %.2f kWh", Float.valueOf(v010 / f3), Float.valueOf(v011 / f3)));
                float max = Math.max(0.0f, v08) + Math.max(0.0f, v010) + Math.max(0.0f, v011);
                if (v08 < 0.0f || max <= 0.0f) {
                    this.J0.a(0.0f, 0.0f, 0.0f);
                    this.K0.setText("주행하면 에너지 사용 비율이 나옵니다");
                } else {
                    this.J0.a(v08, Math.max(0.0f, v010), Math.max(0.0f, v011));
                    SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
                    String[] strArr = {"구동", "공조", "전장"};
                    float[] fArr = {v08, Math.max(0.0f, v010), Math.max(0.0f, v011)};
                    int i13 = 0;
                    while (i13 < 3) {
                        int length = spannableStringBuilder.length();
                        spannableStringBuilder.append((CharSequence) "●");
                        float[] fArr2 = fArr;
                        spannableStringBuilder.setSpan(new ForegroundColorSpan(casper.ev.open.app.J2.c[i13]), length, length + 1, 0);
                        spannableStringBuilder.append((CharSequence) " ").append((CharSequence) strArr[i13]).append((CharSequence) " ").append((CharSequence) String.valueOf(Math.round((fArr2[i13] * 100.0f) / max))).append((CharSequence) "%").append((CharSequence) (i13 < 2 ? "    " : ""));
                        i13++;
                        fArr = fArr2;
                    }
                    this.K0.setText(spannableStringBuilder);
                }
                if (this.j2) {
                    K1(this.f1, "BMS 요청");
                    TextView textView11 = this.f1;
                    float f9 = this.W0;
                    textView11.setText(f9 > 0.0f ? String.format(Locale.US, "%.1f A · %.1f V", Float.valueOf(f9), Float.valueOf(this.X0)) : "—");
                } else {
                    K1(this.f1, "V2L 방전 제한");
                }
                int a2 = AbstractC0044l.a();
                if (a2 < 0) {
                    a2 = V0(c1, "XEV_BATHEATPWRMONCON_W", -1);
                }
                int i14 = (a2 < 0 || a2 >= 20000) ? -1 : a2;
                this.H6 = i14;
                AbstractC0044l.e = i14;
                this.w0.setText((a2 <= 0 || a2 >= 20000) ? "" : AbstractC0044l.d(a2));
                int V014 = V0(c1, "spdLimit", 0);
                String G2 = i2 >= 5 ? G2((String) c1.get("warnZone")) : "";
                String U = (i2 > 0 || v0(c1, "compass", 0.0f) > 0.0f) ? U(v0(c1, "compass", -1.0f)) : "";
                boolean z5 = V014 > 0 && i2 > V014;
                String o0 = o0(getSharedPreferences("nowplaying", 0).getString("driveMode", ""));
                StringBuilder sb8 = new StringBuilder(o0);
                if (V014 > 0 && V014 < 200) {
                    sb8.append(sb8.length() > 0 ? " · " : "");
                    sb8.append("제한 ");
                    sb8.append(V014);
                }
                if (U.length() > 0) {
                    sb8.append(sb8.length() > 0 ? " · " : "");
                    sb8.append(U);
                }
                if (G2.length() > 0) {
                    sb8.append(sb8.length() > 0 ? " · " : "");
                    sb8.append(G2);
                }
                TextView textView12 = this.t0;
                if (textView12 != null) {
                    if (G2.length() > 0) {
                        StringBuilder sb9 = new StringBuilder();
                        sb9.append(G2);
                        if (z5) {
                            StringBuilder sb10 = new StringBuilder();
                            z = z5;
                            sb10.append(" · 제한 ");
                            sb10.append(V014);
                            str23 = sb10.toString();
                        } else {
                            z = z5;
                            str23 = "";
                        }
                        sb9.append(str23);
                        charSequence2 = sb9.toString();
                    } else {
                        z = z5;
                        charSequence2 = sb8;
                    }
                    textView12.setText(charSequence2);
                    this.t0.setTextColor(z ? o7 : G2.length() > 0 ? n7 : g7);
                } else {
                    z = z5;
                }
                StringBuilder sb11 = new StringBuilder();
                sb11.append(o0);
                if (V014 <= 0 || V014 >= 200) {
                    str11 = "";
                } else {
                    StringBuilder sb12 = new StringBuilder();
                    sb12.append(o0.length() > 0 ? " · " : "");
                    sb12.append("제한 ");
                    sb12.append(V014);
                    str11 = sb12.toString();
                }
                sb11.append(str11);
                String sb13 = sb11.toString();
                if (U.length() > 0) {
                    StringBuilder sb14 = new StringBuilder();
                    sb14.append(sb13);
                    sb14.append(sb13.length() > 0 ? " · " : "");
                    sb14.append(U);
                    sb13 = sb14.toString();
                }
                this.u0.setText(sb13.length() > 0 ? "속도 · " + sb13 : "속도");
                this.u0.setTextColor(z ? o7 : g7);
                int V015 = V0(c1, "mAvgFCI", -1);
                this.i1.setText((V015 <= 0 || V015 >= 1000) ? "—" : String.format(Locale.US, "%.1f km/kWh", Float.valueOf(V015 / 10.0f)));
                int V016 = V0(c1, "mAvgFCI", -1);
                this.o1.setText((V016 <= 0 || V016 >= 1000) ? "—" : String.format(Locale.US, "%.1f km/kWh", Float.valueOf(V016 / 10.0f)));
                this.z1.setText(this.i2.getText());
                this.z1.setVisibility(this.i2.getVisibility());
                R1();
                int V017 = V0(c1, "washer", -1);
                this.t1.setText(V017 == 1 ? "부족\n보충 필요" : V017 == 0 ? "정상" : "—");
                this.t1.setTextColor(V017 == 1 ? n7 : f7);
                float v012 = v0(c1, "odoNow", -1.0f);
                if (v012 <= 0.0f) {
                    v012 = V0(c1, "odo", -1);
                }
                this.q1.setText((v012 <= 0.0f || v012 >= 2000000.0f) ? "—" : String.format(Locale.US, "%,d km", Integer.valueOf((int) v012)));
                int V018 = V0(c1, "beltDrv", -1);
                if (V018 != 1 && V0(c1, "beltDrvAlt", -1) == 1) {
                    V018 = 1;
                }
                int V019 = V0(c1, "beltPas", -1);
                if (V019 != 1 && V0(c1, "beltPasAlt", -1) == 1) {
                    V019 = 1;
                }
                int V020 = V0(c1, "occPas", -1);
                if (V018 == 0 || V018 == 1) {
                    boolean z6 = V020 == 1 && V019 == 0;
                    boolean z8 = V018 == 0 || z6;
                    StringBuilder sb15 = new StringBuilder();
                    sb15.append("운전석 ");
                    sb15.append(V018 == 1 ? "착용" : "미착용");
                    sb15.append(" · 조수석 ");
                    sb15.append(V019 == 1 ? "착용" : z6 ? "미착용" : V019 == 0 ? "해제" : "—");
                    int[] iArr = new int[5];
                    iArr[0] = V018 == 1 ? 1 : 3;
                    iArr[1] = V019 == 1 ? 1 : z6 ? 3 : V019 == 0 ? 2 : 0;
                    String[] strArr2 = {"beltRL", "beltRC", "beltRR"};
                    String[] strArr3 = {"matRL", null, "matRR"};
                    String[] strArr4 = {"뒤 왼쪽", "뒤 가운데", "뒤 오른쪽"};
                    int i15 = 0;
                    while (i15 < 3) {
                        String[] strArr5 = strArr2;
                        int V021 = V0(c1, strArr2[i15], -1);
                        String[] strArr6 = strArr3;
                        String str26 = strArr6[i15];
                        boolean z9 = str26 != null && V0(c1, str26, -1) == 1 && V021 == 0;
                        z8 |= z9;
                        sb15.append(" · ");
                        sb15.append(strArr4[i15]);
                        sb15.append(' ');
                        sb15.append(V021 == 1 ? "착용" : z9 ? "미착용" : V021 == 0 ? "해제" : "—");
                        iArr[i15 + 2] = V021 == 1 ? 1 : z9 ? 3 : V021 == 0 ? 2 : 0;
                        i15++;
                        strArr2 = strArr5;
                        strArr3 = strArr6;
                    }
                    this.G1 = sb15.toString();
                    this.E1 = iArr;
                    this.F1 = z8;
                    this.D1 = k(iArr);
                    j(this.r1);
                    this.r1.setTextColor(z8 ? n7 : f7);
                } else {
                    this.G1 = "—";
                    this.D1 = "—";
                    this.E1 = null;
                    this.F1 = false;
                    j(this.r1);
                    this.r1.setTextColor(f7);
                }
                int V022 = V0(c1, "mil", -1);
                int V023 = V0(c1, "bmsMil", -1);
                if (V022 < 0 && V023 < 0) {
                    this.u1.setText("—");
                    this.u1.setTextColor(f7);
                } else if (V022 > 0 || V023 > 0) {
                    TextView textView13 = this.u1;
                    StringBuilder sb16 = new StringBuilder();
                    sb16.append(V022 > 0 ? "고장 경고등" : "");
                    sb16.append((V022 <= 0 || V023 <= 0) ? "" : "\n");
                    sb16.append(V023 > 0 ? "배터리 경고등" : "");
                    textView13.setText(sb16.toString());
                    this.u1.setTextColor(n7);
                } else {
                    this.u1.setText("없음");
                    this.u1.setTextColor(l7);
                }
                u2(c1, V0(c1, "evRdy", 0) == 1, f2);
                TextView textView14 = this.s2;
                if (i3 < 0 || (i12 = i3) > 200) {
                    i4 = 0;
                    str12 = "—";
                } else {
                    i4 = 0;
                    str12 = String.format(Locale.US, str7, Float.valueOf(i12 / 2.0f));
                }
                textView14.setText(str12);
                boolean z10 = V0(c1, "evRdy", i4) == 1;
                this.x2 = z10;
                this.f0.setText(z10 ? "READY" : "");
                this.r2.setText(this.x2 ? "✓" : charSequence3);
                this.r2.setTextColor(this.x2 ? l7 : n7);
                boolean z11 = V0(c1, "fastCharging", 0) == 1;
                boolean z12 = V0(c1, "mStdCha", 0) == 1;
                int V024 = V0(c1, "mChgSts", 0);
                this.e0.setText(z11 ? "급속 충전 중" : z12 ? "완속 충전 중" : (V024 == 0 || V024 == 255) ? "충전 안 함" : str9);
                this.e0.setTextColor((z11 || z12) ? m7 : g7);
                boolean z13 = z11 || z12 || !(V024 == 0 || V024 == 255);
                this.h2.setText(z11 ? "⚡ 급속" : z12 ? "⚡ 완속" : "⚡ 충전");
                this.h2.setVisibility(z13 ? 0 : 8);
                this.o2.setText("고전압 " + ((Object) this.e0.getText()));
                int V025 = V0(c1, "bat12soc", -1);
                int V026 = V0(c1, "bat12inv", -1);
                int V027 = V0(c1, "bat12err", -1);
                int V028 = V0(c1, "CF_LDC_12VCHARGE", -1);
                boolean z14 = V025 > 0 && V025 <= 100 && V026 == 0;
                if (this.Y0 <= 0.0f) {
                    this.l2.a(z14 ? V025 + "%" : "12V", (!z14 || V025 >= 60) ? -1 : n7);
                }
                this.e2.setText(V028 == 1 ? str9 : V028 == 0 ? "대기" : "—");
                this.e2.setTextColor(V028 == 1 ? m7 : f7);
                this.f2.setText((V026 >= 0 || V027 >= 0) ? (V026 > 0 || V027 > 0) ? "점검" : "정상" : "—");
                this.f2.setTextColor((V026 > 0 || V027 > 0) ? n7 : f7);
                String[] strArr7 = {"Drv", "Pas", "RL", "RR"};
                String[] strArr8 = {"운전석", "조수석", "뒤 왼쪽", "뒤 오른쪽"};
                int i16 = 4;
                boolean[] zArr = new boolean[4];
                StringBuilder sb17 = new StringBuilder();
                StringBuilder sb18 = new StringBuilder();
                int i17 = 0;
                int i18 = 0;
                while (true) {
                    if (i17 >= i16) {
                        break;
                    }
                    StringBuilder sb19 = new StringBuilder();
                    String[] strArr9 = strArr7;
                    String str27 = str5;
                    sb19.append(str27);
                    String[] strArr10 = strArr8;
                    sb19.append(strArr9[i17]);
                    sb19.append("OpenedState");
                    boolean z15 = V0(c1, sb19.toString(), 0) == 1;
                    zArr[i17] = z15;
                    if (z15) {
                        sb17.append(sb17.length() > 0 ? "·" : "");
                        sb17.append(strArr10[i17]);
                    }
                    if (V0(c1, str27 + strArr9[i17] + "UnlockState", 0) == 1) {
                        i18++;
                        sb18.append(sb18.length() <= 0 ? "" : "·");
                        sb18.append(strArr10[i17]);
                    }
                    i17++;
                    str5 = str27;
                    strArr8 = strArr10;
                    i16 = 4;
                    strArr7 = strArr9;
                }
                String[] strArr11 = strArr7;
                String[] strArr12 = strArr8;
                String str28 = str5;
                boolean z16 = V0(c1, "mTrunkOpenedState", 0) == 1;
                if (z16) {
                    sb17.append(sb17.length() > 0 ? "·" : "");
                    sb17.append("트렁크");
                }
                int i19 = 0;
                String str29 = "";
                while (i19 < 4) {
                    StringBuilder sb20 = new StringBuilder();
                    sb20.append(str28);
                    String str30 = str28;
                    sb20.append(strArr11[i19]);
                    sb20.append("UnlockState");
                    if (V0(c1, sb20.toString(), 0) != 1) {
                        str29 = strArr12[i19];
                    }
                    i19++;
                    str28 = str30;
                }
                if (i18 == 0) {
                    sb2 = "잠김";
                } else if (i18 == 4) {
                    sb2 = "잠금 해제";
                } else {
                    if (i18 == 3) {
                        sb = new StringBuilder();
                        sb.append(str29);
                        str13 = "만 잠김";
                    } else {
                        sb = new StringBuilder();
                        sb.append((Object) sb18);
                        str13 = " 잠금 해제";
                    }
                    sb.append(str13);
                    sb2 = sb.toString();
                }
                int i20 = 0;
                for (int i21 = 0; i21 < 4; i21++) {
                    if (zArr[i21]) {
                        i20++;
                    }
                }
                if (z16) {
                    i20++;
                }
                if (i20 >= 2) {
                    sb17.setLength(0);
                    sb17.append(i20 + "곳");
                }
                this.U.e(zArr, z16, i18 == 0);
                w2 w2Var = this.x4;
                if (w2Var != null) {
                    w2Var.e(zArr, z16, i18 == 0);
                }
                this.J1 = sb17.toString();
                w2 w2Var2 = this.V;
                if (w2Var2 != null) {
                    w2Var2.e(zArr, z16, i18 == 0);
                }
                int[] iArr2 = {V0(c1, "tpmsFL", -1), V0(c1, "tpmsFR", -1), V0(c1, "tpmsRL", -1), V0(c1, "tpmsRR", -1)};
                String[] strArr13 = {"앞 왼쪽", "앞 오른쪽", "뒤 왼쪽", "뒤 오른쪽"};
                StringBuilder sb21 = new StringBuilder();
                boolean z17 = false;
                for (int i22 = 0; i22 < 4; i22++) {
                    int i23 = iArr2[i22];
                    if (i23 >= 0) {
                        z17 = true;
                    }
                    if (i23 > 0) {
                        sb21.append(sb21.length() > 0 ? "·" : "");
                        sb21.append(strArr13[i22]);
                    }
                }
                w2 w2Var3 = this.V;
                if (w2Var3 != null) {
                    w2Var3.g(iArr2);
                }
                w2 w2Var4 = this.x4;
                if (w2Var4 != null) {
                    w2Var4.g(iArr2);
                }
                if (this.r0 != null) {
                    int V029 = V0(c1, "epb", -1);
                    TextView textView15 = this.r0;
                    if (V029 == 2) {
                        str22 = "주차 브레이크 잠김";
                        i11 = 1;
                    } else {
                        i11 = 1;
                        str22 = V029 == 1 ? "주차 브레이크 해제" : "";
                    }
                    textView15.setText(str22);
                    this.r0.setTextColor((V029 != 2 || this.Y6 == i11) ? g7 : n7);
                }
                if (this.s0 != null) {
                    float v013 = v0(c1, "tripUsedKwh", -1.0f);
                    float v014 = v0(c1, "tripRegenKwh", -1.0f);
                    float v015 = v0(c1, "tripMotWh", -1.0f);
                    float v016 = v0(c1, "tripGenWh", -1.0f);
                    float v017 = v0(c1, "tripClimWh", -1.0f);
                    float v018 = v0(c1, "tripLdcWh", -1.0f);
                    if (v015 < 0.0f || v016 < 0.0f || v017 < 0.0f || v018 < 0.0f) {
                        f4 = v013;
                    } else {
                        f4 = ((v015 + v017) + v018) / f3;
                        v014 = v016 / f3;
                    }
                    this.s0.setText(f4 >= 0.0f ? String.format(Locale.US, "이번 주행 사용 %.2f · 회생 %.2f kWh", Float.valueOf(f4), Float.valueOf(Math.max(0.0f, v014))) : "");
                }
                TextView textView16 = this.q0;
                if (textView16 != null) {
                    if (!z17) {
                        str21 = "";
                    } else if (sb21.length() > 0) {
                        str21 = ((Object) sb21) + " 타이어 확인";
                    } else {
                        str21 = "타이어 정상";
                    }
                    textView16.setText(str21);
                    this.q0.setTextColor(sb21.length() > 0 ? n7 : g7);
                }
                TextView textView17 = this.x0;
                if (textView17 != null) {
                    if (!z17) {
                        str24 = "정보 없음";
                    } else if (sb21.length() > 0) {
                        str24 = ((Object) sb21) + "\n공기압 확인";
                    }
                    textView17.setText(str24);
                    this.x0.setTextColor(sb21.length() > 0 ? n7 : z17 ? l7 : g7);
                    int V030 = V0(c1, "epb", -1);
                    TextView textView18 = this.y0;
                    if (V030 == 2) {
                        str20 = "잠김";
                        i10 = 1;
                    } else {
                        i10 = 1;
                        str20 = V030 == 1 ? "해제" : "정보 없음";
                    }
                    textView18.setText(str20);
                    this.y0.setTextColor((V030 != 2 || this.Y6 == i10) ? V030 < 0 ? g7 : f7 : n7);
                }
                if (c1.containsKey("winDrv")) {
                    i5 = 0;
                    V0 = V0(c1, "winDrv", 0);
                } else {
                    i5 = 0;
                    V0 = V0(c1, "wdwDrv", 0) % 3;
                }
                int V031 = c1.containsKey("winPas") ? V0(c1, "winPas", i5) : V0(c1, "wdwPas", i5) % 3;
                this.I1 = (V0 <= 0 || V031 <= 0) ? V0 > 0 ? "운전석 창문 열림" : V031 > 0 ? "조수석 창문 열림" : "" : "앞 창문 열림";
                if (V0(c1, "sunroof", 0) == 1) {
                    this.I1 = this.I1.length() == 0 ? "썬루프 열림" : this.I1.replace(" 열림", "") + " · 썬루프 열림";
                }
                if (sb17.length() > 0) {
                    sb3 = new StringBuilder();
                    str15 = "문 열림\n";
                } else {
                    if (this.I1.length() <= 0) {
                        str14 = sb2;
                        this.p0 = str14;
                        if (c1.containsKey("mDrvUnlockState")) {
                            this.g0.setText("—");
                            this.g0.setTextColor(f7);
                            this.p0 = "—";
                        } else if (sb17.length() > 0) {
                            this.g0.setText(((Object) sb17) + " 문 열림\n" + sb2);
                            this.g0.setTextColor(n7);
                        } else if (this.I1.length() > 0) {
                            this.g0.setText(this.I1 + "\n" + sb2);
                            this.g0.setTextColor(n7);
                        } else {
                            this.g0.setText(sb2);
                            this.g0.setTextColor(i18 == 0 ? l7 : f7);
                        }
                        textView = this.F0;
                        if (textView != null) {
                            Y(textView, this.g0);
                            if (this.I1.length() > 0 && sb17.length() == 0) {
                                this.F0.setText(this.I1);
                            }
                        }
                        v0 = v0(c1, "mDrTempC", -1.0f);
                        v02 = v0(c1, "mAmbientTempC", -99.0f);
                        this.d6 = v0;
                        TextView textView19 = this.h0;
                        if (v0 <= 0.0f) {
                            i6 = 1;
                            str16 = String.format(Locale.US, "%.1f ℃", Float.valueOf(v0));
                        } else {
                            i6 = 1;
                            str16 = "—";
                        }
                        textView19.setText(str16);
                        int V032 = V0(c1, "mAcOnOff", -1);
                        this.i0.setText(V032 != i6 ? "A/C 켜짐" : V032 == 0 ? "A/C 꺼짐" : "");
                        this.i0.setTextColor(V032 != i6 ? m7 : g7);
                        V02 = V0(c1, "mMainBlowerLevel", -1);
                        this.b6 = V02;
                        TextView textView20 = this.j0;
                        if (V02 >= 0) {
                            sb4 = "";
                        } else {
                            if (V02 > 1) {
                                StringBuilder sb22 = new StringBuilder();
                                sb22.append("풍량 ");
                                sb22.append(V02 - 1);
                                str17 = str4;
                                sb22.append(str17);
                                sb4 = sb22.toString();
                                textView20.setText(sb4);
                                String[] strArr14 = {"", "얼굴", "얼굴 · 발", "발", "발 · 앞유리", "앞유리", "자동 김서림 방지", "앞유리 · 얼굴", "앞유리 · 발", "앞유리 · 얼굴 · 발", "앞유리"};
                                int V033 = V0(c1, "mDrMode", -1);
                                this.T.setText((V033 <= 0 || V033 >= 11) ? "" : "바람 " + strArr14[V033]);
                                TextView textView21 = this.k0;
                                if (v02 > -90.0f) {
                                    i8 = 1;
                                    str18 = String.format(Locale.US, "실외 %.0f ℃", Float.valueOf(v02));
                                } else {
                                    i8 = 1;
                                    str18 = "";
                                }
                                textView21.setText(str18);
                                int V034 = V0(c1, "mIntake", -1);
                                this.c6 = V034;
                                this.A1.setText(V034 == i8 ? "내기" : V034 == 2 ? "외기" : "");
                                StringBuilder sb23 = new StringBuilder();
                                String[] strArr15 = {"seatDrv", "seatPas"};
                                String[] strArr16 = {"운전석", "조수석"};
                                for (i9 = 0; i9 < 2; i9++) {
                                    int V035 = V0(c1, strArr15[i9], -1);
                                    if (V035 >= 6 && V035 <= 8) {
                                        StringBuilder sb24 = new StringBuilder();
                                        sb24.append("열선 ");
                                        sb24.append(V035 == 6 ? 1 : 2);
                                        sb24.append(str17);
                                        str19 = sb24.toString();
                                    } else if (V035 < 3 || V035 > 5) {
                                        str19 = "";
                                    } else {
                                        StringBuilder sb25 = new StringBuilder();
                                        sb25.append("통풍 ");
                                        sb25.append(V035 == 3 ? 1 : 2);
                                        sb25.append(str17);
                                        str19 = sb25.toString();
                                    }
                                    if (str19.length() > 0) {
                                        sb23.append(sb23.length() > 0 ? " · " : "");
                                        sb23.append(strArr16[i9]);
                                        sb23.append(' ');
                                        sb23.append(str19);
                                    }
                                }
                                if (V0(c1, "wheelHeat", 0) == 1) {
                                    sb23.append(sb23.length() > 0 ? " · " : "");
                                    sb23.append("핸들 열선");
                                }
                                if (V0(c1, "rearDefog", 0) == 1) {
                                    sb23.append(sb23.length() <= 0 ? "" : " · ");
                                    sb23.append("뒷유리 열선");
                                }
                                this.C1.setText(sb23.toString());
                                V03 = c1.containsKey("VCU_UTILMODUSMSTA") ? V0(c1, "VCU_UTILMODUSMSTA", -1) : -1;
                                this.w2 = V03;
                                TextView textView22 = this.p2;
                                if (V03 == 2) {
                                    str25 = "켜짐";
                                } else if (V03 == 1) {
                                    str25 = "꺼짐";
                                } else if (V03 == 0) {
                                    str25 = "사용할 수 없음";
                                }
                                textView22.setText(str25);
                                this.p2.setTextColor(this.w2 == 2 ? AbstractC0020f.e : AbstractC0020f.f116a);
                                if (this.w2 == 2) {
                                    this.S1.setText("");
                                }
                                this.S1.setTextColor(h7);
                                this.Y1.setEnabled(this.w2 == 1);
                                Button button = this.Y1;
                                int i24 = this.w2;
                                button.setBackgroundDrawable(J1(i24 == 1 ? AbstractC0020f.e : AbstractC0020f.h, i24 == 1 ? 0 : AbstractC0020f.o, 14));
                                this.Y1.setTextColor(this.w2 == 1 ? AbstractC0020f.p : AbstractC0020f.c);
                                F1(this.Z1, this.y2);
                                return;
                            }
                            sb4 = "풍량 꺼짐";
                        }
                        str17 = str4;
                        textView20.setText(sb4);
                        String[] strArr142 = {"", "얼굴", "얼굴 · 발", "발", "발 · 앞유리", "앞유리", "자동 김서림 방지", "앞유리 · 얼굴", "앞유리 · 발", "앞유리 · 얼굴 · 발", "앞유리"};
                        int V0332 = V0(c1, "mDrMode", -1);
                        this.T.setText((V0332 <= 0 || V0332 >= 11) ? "" : "바람 " + strArr142[V0332]);
                        TextView textView212 = this.k0;
                        if (v02 > -90.0f) {
                            i8 = 1;
                            str18 = String.format(Locale.US, "실외 %.0f ℃", Float.valueOf(v02));
                        } else {
                            i8 = 1;
                            str18 = "";
                        }
                        textView212.setText(str18);
                        int V0342 = V0(c1, "mIntake", -1);
                        this.c6 = V0342;
                        this.A1.setText(V0342 == i8 ? "내기" : V0342 == 2 ? "외기" : "");
                        StringBuilder sb232 = new StringBuilder();
                        String[] strArr152 = {"seatDrv", "seatPas"};
                        String[] strArr162 = {"운전석", "조수석"};
                        for (i9 = 0; i9 < 2; i9++) {
                            int V035 = V0(c1, strArr152[i9], -1);
                            if (V035 >= 6 && V035 <= 8) {
                                StringBuilder sb24 = new StringBuilder();
                                sb24.append("열선 ");
                                sb24.append(V035 == 6 ? 1 : 2);
                                sb24.append(str17);
                                str19 = sb24.toString();
                            } else if (V035 < 3 || V035 > 5) {
                                str19 = "";
                            } else {
                                StringBuilder sb25 = new StringBuilder();
                                sb25.append("통풍 ");
                                sb25.append(V035 == 3 ? 1 : 2);
                                sb25.append(str17);
                                str19 = sb25.toString();
                            }
                            if (str19.length() > 0) {
                                sb232.append(sb232.length() > 0 ? " · " : "");
                                sb232.append(strArr162[i9]);
                                sb232.append(' ');
                                sb232.append(str19);
                            }
                        }
                        if (V0(c1, "wheelHeat", 0) == 1) {
                            sb232.append(sb232.length() > 0 ? " · " : "");
                            sb232.append("핸들 열선");
                        }
                        if (V0(c1, "rearDefog", 0) == 1) {
                            sb232.append(sb232.length() <= 0 ? "" : " · ");
                            sb232.append("뒷유리 열선");
                        }
                        this.C1.setText(sb232.toString());
                        V03 = c1.containsKey("VCU_UTILMODUSMSTA") ? V0(c1, "VCU_UTILMODUSMSTA", -1) : -1;
                        this.w2 = V03;
                        TextView textView222 = this.p2;
                        if (V03 == 2) {
                            str25 = "켜짐";
                        } else if (V03 == 1) {
                            str25 = "꺼짐";
                        } else if (V03 == 0) {
                            str25 = "사용할 수 없음";
                        }
                        textView222.setText(str25);
                        this.p2.setTextColor(this.w2 == 2 ? AbstractC0020f.e : AbstractC0020f.f116a);
                        if (this.w2 == 2) {
                            this.S1.setText("");
                        }
                        this.S1.setTextColor(h7);
                        this.Y1.setEnabled(this.w2 == 1);
                        Button button2 = this.Y1;
                        int i242 = this.w2;
                        button2.setBackgroundDrawable(J1(i242 == 1 ? AbstractC0020f.e : AbstractC0020f.h, i242 == 1 ? 0 : AbstractC0020f.o, 14));
                        this.Y1.setTextColor(this.w2 == 1 ? AbstractC0020f.p : AbstractC0020f.c);
                        F1(this.Z1, this.y2);
                        return;
                    }
                    sb3 = new StringBuilder();
                    str15 = "창문 열림\n";
                }
                sb3.append(str15);
                sb3.append(sb2);
                str14 = sb3.toString();
                this.p0 = str14;
                if (c1.containsKey("mDrvUnlockState")) {
                }
                textView = this.F0;
                if (textView != null) {
                }
                v0 = v0(c1, "mDrTempC", -1.0f);
                v02 = v0(c1, "mAmbientTempC", -99.0f);
                this.d6 = v0;
                TextView textView192 = this.h0;
                if (v0 <= 0.0f) {
                }
                textView192.setText(str16);
                int V0322 = V0(c1, "mAcOnOff", -1);
                this.i0.setText(V0322 != i6 ? "A/C 켜짐" : V0322 == 0 ? "A/C 꺼짐" : "");
                this.i0.setTextColor(V0322 != i6 ? m7 : g7);
                V02 = V0(c1, "mMainBlowerLevel", -1);
                this.b6 = V02;
                TextView textView202 = this.j0;
                if (V02 >= 0) {
                }
                str17 = str4;
                textView202.setText(sb4);
                String[] strArr1422 = {"", "얼굴", "얼굴 · 발", "발", "발 · 앞유리", "앞유리", "자동 김서림 방지", "앞유리 · 얼굴", "앞유리 · 발", "앞유리 · 얼굴 · 발", "앞유리"};
                int V03322 = V0(c1, "mDrMode", -1);
                if (V03322 > 0) {
                }
                this.T.setText((V03322 <= 0 || V03322 >= 11) ? "" : "바람 " + strArr1422[V03322]);
                TextView textView2122 = this.k0;
                if (v02 > -90.0f) {
                }
                textView2122.setText(str18);
                int V03422 = V0(c1, "mIntake", -1);
                this.c6 = V03422;
                this.A1.setText(V03422 == i8 ? "내기" : V03422 == 2 ? "외기" : "");
                StringBuilder sb2322 = new StringBuilder();
                String[] strArr1522 = {"seatDrv", "seatPas"};
                String[] strArr1622 = {"운전석", "조수석"};
                while (i9 < 2) {
                    break;
                }
                if (V0(c1, "wheelHeat", 0) == 1) {
                }
                if (V0(c1, "rearDefog", 0) == 1) {
                }
                this.C1.setText(sb2322.toString());
                if (c1.containsKey("VCU_UTILMODUSMSTA")) {
                }
                this.w2 = V03;
                TextView textView2222 = this.p2;
                if (V03 == 2) {
                }
                textView2222.setText(str25);
                this.p2.setTextColor(this.w2 == 2 ? AbstractC0020f.e : AbstractC0020f.f116a);
                if (this.w2 == 2) {
                }
                this.S1.setTextColor(h7);
                this.Y1.setEnabled(this.w2 == 1);
                Button button22 = this.Y1;
                int i2422 = this.w2;
                button22.setBackgroundDrawable(J1(i2422 == 1 ? AbstractC0020f.e : AbstractC0020f.h, i2422 == 1 ? 0 : AbstractC0020f.o, 14));
                this.Y1.setTextColor(this.w2 == 1 ? AbstractC0020f.p : AbstractC0020f.c);
                F1(this.Z1, this.y2);
                return;
            }
            str3 = "주차 아님";
        }
        str2 = str3;
        textView2.setText(str2);
        CharSequence charSequence32 = charSequence;
        this.X.setBackgroundDrawable(J1(i != 1 ? f7 : k7, 0, 6));
        this.X.setTextColor(i != 1 ? d7 : f7);
        this.W.setText(i2 >= 0 ? String.valueOf(i2) : "—");
        this.v2.a(i2);
        this.n2.setText(new SimpleDateFormat("a h:mm", Locale.KOREA).format(new Date()));
        this.q2.setText(i != 1 ? "✓" : charSequence32);
        this.q2.setTextColor(i != 1 ? l7 : n7);
        if (str != null) {
        }
    }

    z2 W0(int i, int i2, int i3) {
        z2 z2Var = new z2(i, i2, Math.max(n0(2.0f), n0(i3 / 16.0f)));
        int n0 = n0(i3);
        z2Var.f198a = n0;
        z2Var.setBounds(0, 0, n0, n0);
        return z2Var;
    }

    static final SimpleDateFormat FMT_AMPM = new SimpleDateFormat("a ", Locale.KOREA);
    static final SimpleDateFormat FMT_HM = new SimpleDateFormat("h:mm", Locale.KOREA);
    static final SimpleDateFormat FMT_AMPM_HM = new SimpleDateFormat("a h:mm", Locale.KOREA);
    String lastClockMin = "";
    int lastParkBg = -99;
    int lastUtilBg = -99;

    void W1() {
        Date date = new Date();
        String hm = FMT_HM.format(date);
        if (hm.equals(this.lastClockMin)) {
            return;
        }
        this.lastClockMin = hm;
        String format = FMT_AMPM.format(date);
        SpannableString spannableString = new SpannableString(format + hm);
        spannableString.setSpan(new RelativeSizeSpan(0.6f), 0, format.length(), 0);
        this.l.setText(spannableString);
    }

    void X(TextView textView) {
        textView.setText("제어 가능");
        textView.setTextSize(2, w2() * casper.ev.open.app.M0.scaleFont(12.0f));
        textView.setTextColor(m7);
        textView.setTypeface(casper.ev.open.app.M0.getBoldTypeface());
        int i = m7;
        textView.setBackgroundDrawable(J1((i & 16777215) | 520093696, (i & 16777215) | Integer.MIN_VALUE, 10));
        textView.setPadding(n0(10.0f), n0(3.0f), n0(10.0f), n0(3.0f));
    }

    void X0(TextView textView, int i) {
        textView.setCompoundDrawables(H(i, 20), null, null, null);
        textView.setCompoundDrawablePadding(n0(8.0f));
        textView.setGravity(16);
    }

    /* JADX WARN: Removed duplicated region for block: B:170:0x05d3  */
    /* JADX WARN: Removed duplicated region for block: B:173:0x05e2  */
    /* JADX WARN: Removed duplicated region for block: B:176:0x05ed  */
    /* JADX WARN: Removed duplicated region for block: B:179:0x0603  */
    /* JADX WARN: Removed duplicated region for block: B:182:0x0618  */
    /* JADX WARN: Removed duplicated region for block: B:190:0x0651  */
    /* JADX WARN: Removed duplicated region for block: B:193:0x069b  */
    /* JADX WARN: Removed duplicated region for block: B:200:0x06ba  */
    /* JADX WARN: Removed duplicated region for block: B:203:0x06cb  */
    /* JADX WARN: Removed duplicated region for block: B:206:0x0718  */
    /* JADX WARN: Removed duplicated region for block: B:209:0x0728  */
    /* JADX WARN: Removed duplicated region for block: B:212:0x073c  */
    /* JADX WARN: Removed duplicated region for block: B:215:0x077f  */
    /* JADX WARN: Removed duplicated region for block: B:220:0x07c0  */
    /* JADX WARN: Removed duplicated region for block: B:225:0x0817  */
    /* JADX WARN: Removed duplicated region for block: B:234:0x0831  */
    /* JADX WARN: Removed duplicated region for block: B:237:0x0854  */
    /* JADX WARN: Removed duplicated region for block: B:240:0x086d  */
    /* JADX WARN: Removed duplicated region for block: B:243:0x0899  */
    /* JADX WARN: Removed duplicated region for block: B:248:0x08be  */
    /* JADX WARN: Removed duplicated region for block: B:253:0x09b2  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x0180  */
    /* JADX WARN: Removed duplicated region for block: B:261:0x09e7  */
    /* JADX WARN: Removed duplicated region for block: B:264:0x09f0  */
    /* JADX WARN: Removed duplicated region for block: B:267:0x0a00  */
    /* JADX WARN: Removed duplicated region for block: B:273:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:278:0x08e2  */
    /* JADX WARN: Removed duplicated region for block: B:281:0x08f5  */
    /* JADX WARN: Removed duplicated region for block: B:286:0x090c  */
    /* JADX WARN: Removed duplicated region for block: B:289:0x091b  */
    /* JADX WARN: Removed duplicated region for block: B:292:0x093b  */
    /* JADX WARN: Removed duplicated region for block: B:295:0x094a  */
    /* JADX WARN: Removed duplicated region for block: B:298:0x0959  */
    /* JADX WARN: Removed duplicated region for block: B:303:0x096a  */
    /* JADX WARN: Removed duplicated region for block: B:306:0x0979  */
    /* JADX WARN: Removed duplicated region for block: B:308:0x098b  */
    /* JADX WARN: Removed duplicated region for block: B:309:0x096d  */
    /* JADX WARN: Removed duplicated region for block: B:310:0x092f  */
    /* JADX WARN: Removed duplicated region for block: B:311:0x0870  */
    /* JADX WARN: Removed duplicated region for block: B:312:0x0863  */
    /* JADX WARN: Removed duplicated region for block: B:313:0x0845  */
    /* JADX WARN: Removed duplicated region for block: B:314:0x07dc  */
    /* JADX WARN: Removed duplicated region for block: B:316:0x073f  */
    /* JADX WARN: Removed duplicated region for block: B:317:0x072b  */
    /* JADX WARN: Removed duplicated region for block: B:318:0x0721  */
    /* JADX WARN: Removed duplicated region for block: B:320:0x06ae  */
    /* JADX WARN: Removed duplicated region for block: B:321:0x0656  */
    /* JADX WARN: Removed duplicated region for block: B:323:0x0630  */
    /* JADX WARN: Removed duplicated region for block: B:324:0x0606  */
    /* JADX WARN: Removed duplicated region for block: B:327:0x05ef  */
    /* JADX WARN: Removed duplicated region for block: B:328:0x05e4  */
    /* JADX WARN: Removed duplicated region for block: B:329:0x05d6  */
    /* JADX WARN: Removed duplicated region for block: B:372:0x04d8  */
    /* JADX WARN: Removed duplicated region for block: B:379:0x04ee  */
    /* JADX WARN: Removed duplicated region for block: B:383:0x0501  */
    /* JADX WARN: Removed duplicated region for block: B:386:0x0520  */
    /* JADX WARN: Removed duplicated region for block: B:402:0x0529  */
    /* JADX WARN: Removed duplicated region for block: B:405:0x0504  */
    /* JADX WARN: Removed duplicated region for block: B:414:0x04f6  */
    /* JADX WARN: Removed duplicated region for block: B:416:0x04db  */
    /* JADX WARN: Removed duplicated region for block: B:434:0x01f0  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void X1(int i, Map map) {
        long currentTimeMillis;
        CharSequence charSequence = null;
        String str;
        String str2;
        String string;
        boolean equals;
        int V0;
        int V02;
        String str3;
        String str4;
        String charSequence2;
        String str5 = "";
        String str6;
        String charSequence3;
        String str7 = "";
        boolean z;
        String charSequence4;
        float v0;
        float v02;
        float v03;
        float v04;
        float v05;
        float v06;
        String str8;
        int i2;
        char c;
        String str9 = "";
        String str10 = "";
        StringBuilder sb;
        String charSequence5;
        String str11;
        String str12 = "";
        String charSequence6;
        String str13;
        TextView textView;
        TextView textView2;
        String str14;
        long j;
        long j2;
        long j3;
        String str15;
        Bitmap g0;
        String str16;
        float parseFloat = 0.0f;
        int i3;
        String str17;
        String str18;
        String str19 = "";
        Date date = new Date();
        W1();
        this.m.setText(new SimpleDateFormat("M월 d일 E요일", Locale.KOREA).format(date));
        String t1 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSavePresentWeatherInfoList[0].value");
        String t12 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSavePresentWeatherInfoList[0].icon");
        String t13 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSaveForecastWeatherInfoList[0].valueMinTemp");
        String t14 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSaveForecastWeatherInfoList[0].valueMaxTemp");
        String t15 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSaveForecastWeatherInfoList[0].rainfallproability");
        String t16 = t1(this.R, "res_weather_info_from_cds_to_tmu", "currentLocTitle");
        float v07 = v0(map, "mAmbientTempC", -99.0f);
        try {
            parseFloat = Float.parseFloat(t1);
        } catch (Exception unused) {
        }
        try {
        } catch (Exception unused2) {
            if (this.o.getText().length() == 0 || this.o.getText().toString().equals("실외 기온")) {
                this.n.setText(v07 > -90.0f ? String.format(Locale.US, "%.0f°", Float.valueOf(v07)) : "—");
                this.o.setText("실외 기온");
                this.p.setText("날씨 정보를 받는 중");
            }
            currentTimeMillis = System.currentTimeMillis();
            if (currentTimeMillis - this.U0 <= 5000) {
            }
            String t17 = t1(this.R, "com.broadcom.bt.avrcp.profile.action.PLAY_INFO", "PLAYING");
            String t18 = t1(this.R, "com.broadcom.bt.hfdevice.hfbtcm.action.BTCM_A2DP_ICON_INFO", "BTCM_PROFILE_ICON_STATE");
            String t19 = t1(this.R, "com.broadcom.bt.hfdevice.hfbtcm.action.BTCM_HFP_ICON_INFO", "BTCM_PROFILE_ICON_STATE");
            if ("true".equals(t17)) {
            }
            SharedPreferences sharedPreferences = getSharedPreferences("nowplaying", 0);
            boolean z2 = "true".equals(t17);
            if (A7) {
            }
            str = "Android Auto";
            str2 = "Apple CarPlay";
            string = sharedPreferences.getString("title", null);
            String string2 = sharedPreferences.getString("artist", "");
            long currentTimeMillis2 = System.currentTimeMillis() - sharedPreferences.getLong("time", 0L);
            if (string != null) {
            }
            equals = "true".equals(t18);
            s1(22, equals ? "블루투스 오디오" : "음악", equals && z2);
            this.q.setText(equals ? z2 ? "재생 중" : "일시정지" : "재생 중인 음악 없음");
            this.r.setText(this.Q0 ? "CarPlay 연결됨 · 곡 정보를 기다리는 중" : this.R0 ? "Android Auto 연결됨 · 곡 정보를 기다리는 중" : (equals || "true".equals(t19)) ? "재생하면 곡 정보가 여기에 나옵니다" : "폰을 연결하면 음악 정보가 나옵니다");
            if (this.Q0) {
            }
            h1(equals || this.Q0 || this.R0);
            if (!equals) {
                this.H.setVisibility(8);
            }
            this.A.a(0.0f);
            this.G3 = 0.0f;
            this.C.setText("");
            a();
            V0 = V0(map, "mDisplaySoc", -1);
            if (V0 >= 0) {
                float f = V0;
                this.s.setText(String.format(Locale.US, "%.0f%%", Float.valueOf(f / 2.0f)));
                this.z.a(f / 200.0f);
            }
            V02 = V0(map, "range", -1);
            TextView textView3 = this.t;
            if (V02 > 0) {
            }
            str3 = "주행 가능 ";
            str4 = "";
            textView3.setText(str4);
            this.u.setText(V0(map, "evRdy", 0) != 1 ? "●  READY" : "");
            if (V0(map, "fastCharging", 0) != 1) {
            }
            if (V0(map, "mStdCha", 0) != 1) {
            }
            charSequence2 = this.L1.getText().toString();
            TextView textView4 = this.v;
            StringBuilder sb2 = new StringBuilder();
            boolean fastChg = V0(map, "fastCharging", 0) == 1;
            boolean stdChg = V0(map, "mStdCha", 0) == 1;
            sb2.append(fastChg ? "급속 충전 중" : stdChg ? "완속 충전 중" : "충전 안 함");
            if (charSequence2.contains("%")) {
            }
            sb2.append(str5);
            textView4.setText(sb2.toString());
            this.s.setTextColor((V0 >= 0 || V0 >= 40) ? f7 : n7);
            TextView textView5 = this.w;
            String str20 = this.Z6;
            textView5.setText(str20 == null ? H0(str20) : "—");
            this.I.setText(((Object) this.W.getText()) + " km/h");
            str6 = this.v1.getText().toString().split("\n")[0];
            charSequence3 = this.q1.getText().toString();
            if (str6.length() == 0) {
            }
            z = true;
            TextView textView6 = this.J;
            StringBuilder sb3 = new StringBuilder();
            if (z) {
            }
            sb3.append(str6);
            sb3.append("   /   ");
            if (charSequence3.length() <= 0) {
            }
            sb3.append(charSequence3);
            textView6.setText(sb3.toString());
            this.J.setTextColor(f7);
            Y(this.K, this.q1);
            Y(this.M, this.u1);
            Y(this.O, this.t1);
            j(this.L);
            this.L.setTextColor(this.r1.getCurrentTextColor());
            this.f2.getText().toString();
            this.e2.getText().toString();
            TextView textView7 = this.C1;
            if (textView7 != null) {
            }
            String warnTxt = textView7 != null ? textView7.getText().toString() : "";
            this.H1 = warnTxt;
            Y1(this.N, warnTxt, 2);
            this.N.setTextColor(warnTxt.length() > 0 ? n7 : g7);
            this.x.setText(this.h0.getText());
            String charSequence7 = this.j0.getText().toString();
            String charSequence8 = this.T.getText().toString();
            TextView textView8 = this.y;
            StringBuilder sb4 = new StringBuilder();
            sb4.append((Object) this.i0.getText());
            sb4.append("\n");
            sb4.append(charSequence7);
            sb4.append((charSequence7.length() > 0 || charSequence8.length() <= 0) ? "" : " · ");
            sb4.append(charSequence8);
            sb4.append("\n");
            sb4.append((Object) this.k0.getText());
            textView8.setText(sb4.toString());
            charSequence4 = this.Q1.getText().toString();
            String charSequence9 = this.R1.getText().toString();
            TextView textView9 = this.B0;
            if (!charSequence4.contains(charSequence)) {
            }
            textView9.setText(charSequence4);
            this.C0.setText(this.o1.getText());
            v0 = v0(map, "tripMotWh", -1.0f);
            v02 = v0(map, "tripGenWh", -1.0f);
            v03 = v0(map, "tripClimWh", -1.0f);
            v04 = v0(map, "tripLdcWh", -1.0f);
            v05 = v0(map, "tripUsedKwh", -1.0f);
            v06 = v0(map, "tripRegenKwh", -1.0f);
            if (v0 >= 0.0f) {
            }
            TextView textView10 = this.D0;
            if (v05 >= 0.0f) {
            }
            textView10.setText(str9);
            TextView textView11 = this.E0;
            if (v06 >= 0.0f) {
            }
            textView11.setText(str10);
            this.E0.setTextColor(v06 > 0.0f ? l7 : f7);
            Y(this.F0, this.g0);
            Y(this.G0, this.x0);
            Y(this.H0, this.y0);
            Y(this.I0, this.s1);
            if (this.I1.length() > 0) {
            }
            if (this.S.getText().length() == 0) {
            }
            sb = new StringBuilder();
            charSequence5 = this.g0.getText().toString();
            if (charSequence5.contains("열림")) {
            }
            if (this.I1.length() > 0) {
            }
            if (this.x0.getCurrentTextColor() == n7) {
            }
            if (this.u1.getCurrentTextColor() == n7) {
            }
            if (this.s1.getCurrentTextColor() == n7) {
            }
            if (this.t1.getCurrentTextColor() == n7) {
            }
            if (this.r1.getCurrentTextColor() == n7) {
            }
            this.S.setTag(sb.length() > 0 ? "warn" : null);
            TextView textView12 = this.S;
            if (sb.length() > 0) {
            }
            textView12.setText(str12);
            this.S.setTextColor(n7);
            charSequence6 = this.h0.getText().toString();
            String charSequence10 = this.i0.getText().toString();
            TextView textView13 = this.z0;
            if (charSequence6.length() > 0) {
            }
            str13 = str7;
            textView13.setText(str13);
            textView = this.Z3;
            if (textView != null) {
            }
            textView2 = this.a4;
            if (textView2 != null) {
            }
            if (this.P != null) {
            }
        }
        if (parseFloat < -60.0f || parseFloat > 60.0f) {
            return;
        }
        this.n.setText(Math.round(parseFloat) + "°");
        try {
            i3 = (int) Float.parseFloat(t12);
        } catch (Exception unused3) {
            i3 = 0;
        }
        this.o.setText(C2(i3));
        try {
            str17 = String.format(Locale.US, "최저 %.0f° 최고 %.0f° · 비 %.0f%%", Float.valueOf(Float.parseFloat(t13)), Float.valueOf(Float.parseFloat(t14)), Float.valueOf(Float.parseFloat(t15)));
        } catch (Exception unused4) {
            str17 = "";
        }
        TextView textView14 = this.p;
        StringBuilder sb5 = new StringBuilder();
        if (t16 == null || t16.length() <= 0) {
            str18 = "";
        } else {
            str18 = t16 + " · ";
        }
        sb5.append(str18);
        sb5.append(str17);
        textView14.setText(sb5.toString());
        currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - this.U0 <= 5000) {
            this.U0 = currentTimeMillis;
            if (A7) {
                charSequence = "°";
            } else {
                try {
                    charSequence = "°";
                    try {
                        FileOutputStream fileOutputStream = new FileOutputStream(new File(getFilesDir(), "app.open"));
                        fileOutputStream.write(String.valueOf(currentTimeMillis).getBytes());
                        fileOutputStream.close();
                    } catch (Throwable unused5) {
                    }
                } catch (Throwable unused6) {
                    charSequence = "°";
                }
                e0(true);
            }
            String I1 = I1(new File("/data/local/tmp/casper-ev-open-status.txt"));
            this.Q0 = (I1.contains("cp_conn=") && !I1.contains("cp_conn=0")) || I1.contains("usb_link=carplay");
            this.R0 = I1.contains("aa_conn=yes") || I1.contains("usb_link=aa");
        } else {
            charSequence = "°";
        }
        String t172 = t1(this.R, "com.broadcom.bt.avrcp.profile.action.PLAY_INFO", "PLAYING");
        String t182 = t1(this.R, "com.broadcom.bt.hfdevice.hfbtcm.action.BTCM_A2DP_ICON_INFO", "BTCM_PROFILE_ICON_STATE");
        String t192 = t1(this.R, "com.broadcom.bt.hfdevice.hfbtcm.action.BTCM_HFP_ICON_INFO", "BTCM_PROFILE_ICON_STATE");
        boolean z3 = "true".equals(t172) || "1".equals(t172);
        SharedPreferences sharedPreferences2 = getSharedPreferences("nowplaying", 0);
        boolean z22 = z3;
        if (!A7 || l0(sharedPreferences2)) {
            str = "Android Auto";
            str2 = "Apple CarPlay";
        } else {
            str = "Android Auto";
            str2 = "Apple CarPlay";
            sharedPreferences2.edit().putString("title", "사랑할꺼야").putString("artist", "이상은 (Lee-tzsche)").putLong("current", 72L).putLong("total", 245L).putInt("app", 1).putLong("time", System.currentTimeMillis()).apply();
        }
        string = sharedPreferences2.getString("title", null);
        String string22 = sharedPreferences2.getString("artist", "");
        long currentTimeMillis22 = System.currentTimeMillis() - sharedPreferences2.getLong("time", 0L);
        if (string == null || string.length() <= 0 || currentTimeMillis22 >= 180000) {
            equals = "true".equals(t182);
            s1(22, equals ? "블루투스 오디오" : "음악", equals && z22);
            this.q.setText(equals ? z22 ? "재생 중" : "일시정지" : "재생 중인 음악 없음");
            this.r.setText(this.Q0 ? "CarPlay 연결됨 · 곡 정보를 기다리는 중" : this.R0 ? "Android Auto 연결됨 · 곡 정보를 기다리는 중" : (equals || "true".equals(t192)) ? "재생하면 곡 정보가 여기에 나옵니다" : "폰을 연결하면 음악 정보가 나옵니다");
            if (this.Q0) {
                s1(23, str2, false);
            } else if (this.R0) {
                s1(24, str, false);
            }
            h1(equals || this.Q0 || this.R0);
            if (!equals && !this.Q0 && !this.R0) {
                this.H.setVisibility(8);
            }
            this.A.a(0.0f);
            this.G3 = 0.0f;
            this.C.setText("");
            a();
        } else {
            int i4 = sharedPreferences2.getInt("app", -1);
            boolean z4 = i4 == 0 || i4 == 115 || (this.Q0 && ((i4 < 1 || i4 >= 10) && i4 != 116));
            boolean z5 = !z4 && ((i4 >= 1 && i4 < 10) || i4 == 116);
            boolean z6 = !z4 && i4 == 10;
            boolean z8 = z4 && sharedPreferences2.getInt("playState", -1) == 10 && (currentTimeMillis22 < 15000 || this.Q0);
            boolean z9 = z4;
            if (!this.Q0 && this.T0 != 0) {
                this.T0 = 0L;
                sharedPreferences2.edit().remove("cpPressAt").apply();
            }
            if (this.T0 == 0 && this.Q0) {
                j = currentTimeMillis22;
                j2 = 0;
                this.T0 = sharedPreferences2.getLong("cpPressAt", 0L);
            } else {
                j = currentTimeMillis22;
                j2 = 0;
            }
            if (z9 && this.Q0) {
                if (this.T0 > j2) {
                    z8 = sharedPreferences2.getBoolean("cpPlay", this.P0);
                } else {
                    try {
                        if (((AudioManager) getSystemService("audio")).isMusicActive()) {
                            z8 = true;
                        }
                    } catch (Throwable unused7) {
                    }
                }
            }
            int i5 = z9 ? 23 : z5 ? 24 : z6 ? 22 : 21;
            String str21 = z9 ? str2 : z5 ? str : z6 ? "블루투스 오디오" : i4 == 11 ? "USB 음악" : i4 == 12 ? "음악 스트리밍" : "폰 음악";
            if (!z9) {
                z8 = (!z5 || System.currentTimeMillis() - this.S0 >= 6000) ? j < 5000 && (!z6 || sharedPreferences2.getInt("playPause", 1) == 1) : this.P0;
            }
            s1(i5, str21, z8);
            this.q.setText(string);
            this.r.setText(string22 == null ? "" : string22);
            h1(true);
            long j4 = sharedPreferences2.getLong("current", -1L);
            long j5 = sharedPreferences2.getLong("total", -1L);
            if (j5 > 36000) {
                j5 /= 1000;
                j3 = 0;
                if (j4 > 0) {
                    j4 /= 1000;
                }
            } else {
                j3 = 0;
            }
            long j6 = (j5 <= j3 || j4 <= j5) ? j5 : -1L;
            float f2 = (j6 <= j3 || j4 < j3) ? 0.0f : j4 / j6;
            this.G3 = f2;
            this.A.a(f2);
            TextView textView15 = this.C;
            if (j4 >= 0) {
                StringBuilder sb6 = new StringBuilder();
                sb6.append(m1(j4));
                if (j6 > 0) {
                    str16 = " / " + m1(j6);
                } else {
                    str16 = "";
                }
                sb6.append(str16);
                str15 = sb6.toString();
            } else {
                str15 = "";
            }
            textView15.setText(str15);
            long j8 = sharedPreferences2.getLong("artTime", 0L);
            boolean equals2 = (string + "|" + string22).equals(sharedPreferences2.getString("artKey", ""));
            File file = new File(getFilesDir(), "bt-art.jpg");
            if (i4 == 10) {
                long lastModified = file.exists() ? file.lastModified() : 0L;
                if (lastModified <= 0) {
                    a();
                } else if (lastModified != this.E && (g0 = g0(file)) != null) {
                    this.E = lastModified;
                    this.D.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    this.D.setImageBitmap(g0);
                }
            } else if (!equals2) {
                a();
            } else if (j8 != this.E) {
                Bitmap g02 = g0(new File(getFilesDir(), "nowplaying-art"));
                if (g02 != null) {
                    this.E = j8;
                    this.D.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    this.D.setImageBitmap(g02);
                } else {
                    a();
                }
            }
        }
        V0 = V0(map, "mDisplaySoc", -1);
        if (V0 >= 0 && V0 <= 200) {
            float f3 = V0;
            this.s.setText(String.format(Locale.US, "%.0f%%", Float.valueOf(f3 / 2.0f)));
            this.z.a(f3 / 200.0f);
        }
        V02 = V0(map, "range", -1);
        TextView textView32 = this.t;
        if (V02 <= 0 || V02 >= 2000) {
            str3 = "주행 가능 ";
            str4 = "";
        } else {
            StringBuilder sb7 = new StringBuilder();
            str3 = "주행 가능 ";
            sb7.append(str3);
            sb7.append(V02);
            sb7.append(" km");
            str4 = sb7.toString();
        }
        textView32.setText(str4);
        this.u.setText(V0(map, "evRdy", 0) == 1 ? "●  READY" : "");
        boolean fastChgHome = V0(map, "fastCharging", 0) == 1;
        boolean stdChgHome = V0(map, "mStdCha", 0) == 1;
        charSequence2 = this.L1.getText().toString();
        TextView textView42 = this.v;
        StringBuilder sb22 = new StringBuilder();
        sb22.append(fastChgHome ? "급속 충전 중" : stdChgHome ? "완속 충전 중" : "충전 안 함");
        if (!charSequence2.contains("%")) {
            str5 = "";
        } else {
            str5 = " · SOH " + charSequence2.replace(" ", "");
        }
        sb22.append(str5);
        textView42.setText(sb22.toString());
        this.s.setTextColor((V0 < 0 || V0 >= 40) ? f7 : n7);
        TextView textView52 = this.w;
        String str202 = this.Z6;
        textView52.setText(str202 != null ? H0(str202) : "—");
        this.I.setText(((Object) this.W.getText()) + " km/h");
        str6 = this.v1.getText().toString().split("\n")[0];
        charSequence3 = this.q1.getText().toString();
        if (str6.length() == 0) {
            str7 = "—";
            if (!str6.equals(str7) && !str6.contains("없음")) {
                z = false;
                TextView textView62 = this.J;
                StringBuilder sb32 = new StringBuilder();
                if (z) {
                    str6 = "0.0 km";
                }
                sb32.append(str6);
                sb32.append("   /   ");
                if (charSequence3.length() <= 0) {
                    charSequence3 = str7;
                }
                sb32.append(charSequence3);
                textView62.setText(sb32.toString());
                this.J.setTextColor(f7);
                Y(this.K, this.q1);
                Y(this.M, this.u1);
                Y(this.O, this.t1);
                j(this.L);
                this.L.setTextColor(this.r1.getCurrentTextColor());
                this.f2.getText().toString();
                this.e2.getText().toString();
                TextView textView72 = this.C1;
                String charSequence11 = textView72 != null ? textView72.getText().toString() : "";
                String str22 = charSequence11.length() == 0 ? "모두 꺼짐" : charSequence11;
                this.H1 = str22;
                Y1(this.N, str22, 2);
                this.N.setTextColor(charSequence11.length() > 0 ? n7 : g7);
                this.x.setText(this.h0.getText());
                String charSequence72 = this.j0.getText().toString();
                String charSequence82 = this.T.getText().toString();
                TextView textView82 = this.y;
                StringBuilder sb42 = new StringBuilder();
                sb42.append((Object) this.i0.getText());
                sb42.append("\n");
                sb42.append(charSequence72);
                sb42.append((charSequence72.length() > 0 || charSequence82.length() <= 0) ? "" : " · ");
                sb42.append(charSequence82);
                sb42.append("\n");
                sb42.append((Object) this.k0.getText());
                textView82.setText(sb42.toString());
                charSequence4 = this.Q1.getText().toString();
                String charSequence92 = this.R1.getText().toString();
                TextView textView92 = this.B0;
                if (!charSequence4.contains(charSequence)) {
                    charSequence4 = str7;
                } else if (!charSequence92.equals(charSequence4)) {
                    charSequence4 = charSequence92 + " ~ " + charSequence4;
                }
                textView92.setText(charSequence4);
                this.C0.setText(this.o1.getText());
                v0 = v0(map, "tripMotWh", -1.0f);
                v02 = v0(map, "tripGenWh", -1.0f);
                v03 = v0(map, "tripClimWh", -1.0f);
                v04 = v0(map, "tripLdcWh", -1.0f);
                v05 = v0(map, "tripUsedKwh", -1.0f);
                v06 = v0(map, "tripRegenKwh", -1.0f);
                if (v0 >= 0.0f && v02 >= 0.0f && v03 >= 0.0f && v04 >= 0.0f) {
                    v05 = ((v0 + v03) + v04) / 1000.0f;
                    v06 = v02 / 1000.0f;
                }
                TextView textView102 = this.D0;
                if (v05 >= 0.0f) {
                    i2 = 1;
                    c = 0;
                    str8 = "%.2f kWh";
                    str9 = String.format(Locale.US, str8, Float.valueOf(v05));
                } else {
                    str8 = "%.2f kWh";
                    i2 = 1;
                    c = 0;
                    str9 = str7;
                }
                textView102.setText(str9);
                TextView textView112 = this.E0;
                if (v06 >= 0.0f) {
                    Locale locale = Locale.US;
                    Object[] objArr = new Object[i2];
                    objArr[c] = Float.valueOf(v06);
                    str10 = String.format(locale, str8, objArr);
                } else {
                    str10 = str7;
                }
                textView112.setText(str10);
                this.E0.setTextColor(v06 > 0.0f ? l7 : f7);
                Y(this.F0, this.g0);
                Y(this.G0, this.x0);
                Y(this.H0, this.y0);
                Y(this.I0, this.s1);
                if (this.I1.length() > 0 && this.g0.getText().toString().startsWith(this.I1)) {
                    this.F0.setText(this.I1);
                }
                if (this.S.getText().length() == 0 && this.S.getTag() == null) {
                    str11 = " · ";
                } else {
                    sb = new StringBuilder();
                    charSequence5 = this.g0.getText().toString();
                    if (charSequence5.contains("열림")) {
                        A2(sb, charSequence5.split("\n")[0]);
                    }
                    if (this.I1.length() > 0 && !charSequence5.startsWith(this.I1)) {
                        A2(sb, this.I1);
                    }
                    if (this.x0.getCurrentTextColor() == n7) {
                        A2(sb, "타이어 공기압 확인");
                    }
                    if (this.u1.getCurrentTextColor() == n7) {
                        str11 = " · ";
                        A2(sb, this.u1.getText().toString().replace("\n", str11));
                    } else {
                        str11 = " · ";
                    }
                    if (this.s1.getCurrentTextColor() == n7) {
                        A2(sb, "12V 배터리 충전 필요");
                    }
                    if (this.t1.getCurrentTextColor() == n7) {
                        A2(sb, "워셔액 부족");
                    }
                    if (this.r1.getCurrentTextColor() == n7 && !this.y2) {
                        A2(sb, "안전벨트 미착용");
                    }
                    this.S.setTag(sb.length() > 0 ? "warn" : null);
                    TextView textView122 = this.S;
                    if (sb.length() > 0) {
                        str12 = "⚠  " + ((Object) sb);
                    } else {
                        str12 = "";
                    }
                    textView122.setText(str12);
                    this.S.setTextColor(n7);
                }
                charSequence6 = this.h0.getText().toString();
                String charSequence102 = this.i0.getText().toString();
                TextView textView132 = this.z0;
                if (charSequence6.length() > 0 || charSequence6.equals(str7)) {
                    str13 = str7;
                } else {
                    StringBuilder sb8 = new StringBuilder();
                    sb8.append(charSequence6);
                    if (charSequence102.length() > 0) {
                        str14 = str11 + charSequence102;
                    } else {
                        str14 = "";
                    }
                    sb8.append(str14);
                    str13 = sb8.toString();
                }
                textView132.setText(str13);
                textView = this.Z3;
                if (textView != null) {
                    Y(textView, this.F0);
                }
                textView2 = this.a4;
                if (textView2 != null) {
                    Y(textView2, this.G0);
                    Y(this.b4, this.I0);
                }
                if (this.P != null) {
                    String replace = this.t.getText().toString().replace(str3, "");
                    TextView textView16 = this.P;
                    StringBuilder sb9 = new StringBuilder();
                    sb9.append((Object) this.s.getText());
                    if (replace.length() > 0) {
                        str19 = "  ·  " + replace;
                    }
                    sb9.append(str19);
                    textView16.setText(sb9.toString());
                    this.P.setTextColor(this.s.getCurrentTextColor());
                    return;
                }
                return;
            }
        } else {
            str7 = "—";
        }
        z = true;
        TextView textView622 = this.J;
        StringBuilder sb322 = new StringBuilder();
        if (z) {
        }
        sb322.append(str6);
        sb322.append("   /   ");
        if (charSequence3.length() <= 0) {
        }
        sb322.append(charSequence3);
        textView622.setText(sb322.toString());
        this.J.setTextColor(f7);
        Y(this.K, this.q1);
        Y(this.M, this.u1);
        Y(this.O, this.t1);
        j(this.L);
        this.L.setTextColor(this.r1.getCurrentTextColor());
        this.f2.getText().toString();
        this.e2.getText().toString();
        TextView textView722 = this.C1;
        if (textView722 != null) {
        }
        String charSequence11 = textView722 != null ? textView722.getText().toString() : "";
        this.H1 = charSequence11;
        Y1(this.N, charSequence11, 2);
        this.N.setTextColor(charSequence11.length() > 0 ? n7 : g7);
        this.x.setText(this.h0.getText());
        String charSequence722 = this.j0.getText().toString();
        String charSequence822 = this.T.getText().toString();
        TextView textView822 = this.y;
        StringBuilder sb422 = new StringBuilder();
        sb422.append((Object) this.i0.getText());
        sb422.append("\n");
        sb422.append(charSequence722);
        sb422.append((charSequence722.length() > 0 || charSequence822.length() <= 0) ? "" : " · ");
        sb422.append(charSequence822);
        sb422.append("\n");
        sb422.append((Object) this.k0.getText());
        textView822.setText(sb422.toString());
        charSequence4 = this.Q1.getText().toString();
        String charSequence922 = this.R1.getText().toString();
        TextView textView922 = this.B0;
        if (!charSequence4.contains(charSequence)) {
        }
        textView922.setText(charSequence4);
        this.C0.setText(this.o1.getText());
        v0 = v0(map, "tripMotWh", -1.0f);
        v02 = v0(map, "tripGenWh", -1.0f);
        v03 = v0(map, "tripClimWh", -1.0f);
        v04 = v0(map, "tripLdcWh", -1.0f);
        v05 = v0(map, "tripUsedKwh", -1.0f);
        v06 = v0(map, "tripRegenKwh", -1.0f);
        if (v0 >= 0.0f) {
            v05 = ((v0 + v03) + v04) / 1000.0f;
            v06 = v02 / 1000.0f;
        }
        TextView textView1022 = this.D0;
        if (v05 >= 0.0f) {
        }
        textView1022.setText(str9);
        TextView textView1122 = this.E0;
        if (v06 >= 0.0f) {
        }
        textView1122.setText(str10);
        this.E0.setTextColor(v06 > 0.0f ? l7 : f7);
        Y(this.F0, this.g0);
        Y(this.G0, this.x0);
        Y(this.H0, this.y0);
        Y(this.I0, this.s1);
        if (this.I1.length() > 0) {
            this.F0.setText(this.I1);
        }
        if (this.S.getText().length() == 0) {
        }
        sb = new StringBuilder();
        charSequence5 = this.g0.getText().toString();
        if (charSequence5.contains("열림")) {
        }
        if (this.I1.length() > 0) {
            A2(sb, this.I1);
        }
        if (this.x0.getCurrentTextColor() == n7) {
        }
        if (this.u1.getCurrentTextColor() == n7) {
        }
        if (this.s1.getCurrentTextColor() == n7) {
        }
        if (this.t1.getCurrentTextColor() == n7) {
        }
        if (this.r1.getCurrentTextColor() == n7) {
            A2(sb, "안전벨트 미착용");
        }
        this.S.setTag(sb.length() > 0 ? "warn" : null);
        TextView textView1222 = this.S;
        if (sb.length() > 0) {
        }
        textView1222.setText(str12);
        this.S.setTextColor(n7);
        charSequence6 = this.h0.getText().toString();
        String charSequence1022 = this.i0.getText().toString();
        TextView textView1322 = this.z0;
        if (charSequence6.length() > 0) {
        }
        str13 = str7;
        textView1322.setText(str13);
        textView = this.Z3;
        if (textView != null) {
        }
        textView2 = this.a4;
        if (textView2 != null) {
        }
        if (this.P != null) {
        }
    }

    void Y(TextView textView, TextView textView2) {
        textView.setText(textView2.getText().toString().replace("\n", " · "));
        textView.setTextColor(textView2.getCurrentTextColor());
    }

    LinearLayout Y0(String str, int i) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        View view = new View(this);
        view.setBackgroundColor(1509949439);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Math.max(1, n0(1.0f))));
        TextView m2 = m2(17.0f, f7, true);
        m2.setText(str);
        m2.setPadding(0, n0(8.0f), 0, n0(6.0f));
        if (i != 0) {
            m2.setCompoundDrawables(H(i, 18), null, null, null);
            m2.setCompoundDrawablePadding(n0(10.0f));
            m2.setGravity(16);
        }
        linearLayout.addView(m2);
        return linearLayout;
    }

    void Z1(int i) {
        if (this.S6) {
            int i2 = this.k;
            if (i != i2) {
                this.i3 = i2;
            }
            this.k = i;
            this.c = i == 9;
            View view = this.j3;
            if (view != null) {
                view.setVisibility(8);
            }
            View[] viewArr = {this.g, this.e, this.v4, this.d4, this.J2, this.eqPage, this.o6, this.d2, this.c2, this.f, this.logPage};
            Button[] buttonArr = {this.j, this.h, this.w4, this.e4, this.K2, this.eqTabBtn, this.p6, this.b2, this.a2, this.i, this.A2[10]};
            int i3 = 0;
            while (i3 < 11) {
                viewArr[i3].setVisibility(i3 == i ? 0 : 8);
                k2(buttonArr[i3], i3 == i);
                i3++;
            }
            Button[] buttonArr2 = this.A2;
            if (buttonArr2 != null) {
                k2(buttonArr2[11], false);
                k2(this.A2[12], false);
            }
            if (i == 10) {
                refreshDrivingLogUi();
            }
            if (i == 5) {
                refreshEqUi();
            }
            boolean z = i == 0;
            int i4 = z ? 0 : 8;
            int i5 = z ? 8 : 0;
            this.p.setVisibility(i4);
            TextView textView = this.g3;
            if (textView != null) {
                textView.setVisibility(i4);
            }
            if (casper.ev.open.app.M0.isCardsLayout()) {
                int i6 = z ? 8 : 0;
                this.l.setVisibility(i6);
                this.n.setVisibility(i6);
                this.o.setVisibility(i6);
            }
            this.m2.setVisibility(i5);
            this.m2.setText(t7[i]);
            if (i == 7) {
                H1();
            }
            if (i == 4) {
                p1();
            }
            if (i == 6) {
                this.D6 = 0L;
                this.f84a.removeCallbacks(this.G6);
                this.f84a.post(this.G6);
            }
            this.d = 0L;
            this.Q = 0L;
            this.lastFastSpd = -999;
            this.lastFastData = null;
            if (this.bgDrawable != null) {
                this.bgDrawable.setPage(i);
            }
            // 새로 보이는 페이지 즉시 0ms 렌더링 (캐시 스냅샷 활용)
            if (i == 2 && this.lastSnapMap != null) {
                T1(this.lastSnapMap);
            }
            if (i == 0 || i == 8) {
                X1(this.lastSnapC, this.lastSnapMap);
            }
            if (i == 0) {
                P0();
            }
            if (i == 1 || i == 8) {
                syncSpeedGraphs();
            }
            // 보이는 페이지가 홈(0)/주행(1)일 때 20Hz(50ms) 독립 속도계 루프 가동
            this.f84a.removeCallbacks(this.speedTick);
            if (this.b && (i == 0 || i == 1)) {
                this.f84a.post(this.speedTick);
            }
            // 보이는 페이지가 주행(1)/차량(2)/무드(4)일 때 고속 채널(100~150ms) 가동, 그 외 즉시 중단
            this.f84a.removeCallbacks(this.fastTick);
            if (this.b && (i == 1 || i == 2 || i == 4)) {
                this.f84a.post(this.fastTick);
            }
            if (this.b) {
                this.f84a.removeCallbacks(this.V6);
                this.f84a.post(this.V6);
            }
        }
    }

    void a() {
        if (this.E == -2) {
            return;
        }
        this.E = -2L;
        this.D.setScaleType(ImageView.ScaleType.CENTER);
        this.D.setImageDrawable(W0(21, h7, 56));
    }

    void a0(int i) {
        SeekBar seekBar = this.V2;
        if (seekBar == null) {
            return;
        }
        int max = Math.max(0, Math.min(112, seekBar.getProgress() + i));
        int Z = Z(max);
        SharedPreferences.Editor edit = AmbientService.h(this).edit();
        if (Z == 0) {
            edit.putBoolean("cycle", false);
        } else {
            edit.putBoolean("cycle", true).putBoolean("on", false).putInt("cycle_ms", Z);
        }
        edit.apply();
        this.V2.setProgress(max);
        this.W2.setText(Z == 0 ? "꺼짐" : F0(Z));
        if (!A7) {
            AmbientService.b(this);
        }
        p1();
    }

    TextView a1(LinearLayout linearLayout, String str) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(0, n0(3.0f), 0, n0(3.0f));
        TextView m2 = m2(15.0f, g7, false);
        m2.setText(str);
        TextView m22 = m2(19.0f, f7, true);
        m22.setText("—");
        m22.setGravity(5);
        linearLayout2.addView(m2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(m22);
        linearLayout.addView(linearLayout2);
        m22.setTag(m2);
        return m22;
    }

    void a2() {
        if (A7 || System.currentTimeMillis() - this.P6 < 8000 || this.b6 < 0) {
            return;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("util", 0);
        String[] strArr = x7;
        if (!sharedPreferences.getBoolean(strArr[0], false) || this.b6 > 1) {
            return;
        }
        sharedPreferences.edit().putBoolean(strArr[0], false).apply();
        v1();
    }

    ImageView b(int i) {
        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setBackgroundDrawable(J1(872415231, 0, i));
        return imageView;
    }

    void b1(TextView textView, int i, boolean z, int i2) {
        int[] iArr = (int[]) textView.getTag();
        int i3 = (i * 31) + ((z ? i2 : 0) * 7) + (z ? 1 : 0);
        if (iArr[0] == i && iArr[1] == i3) {
            return;
        }
        iArr[0] = i;
        iArr[1] = i3;
        textView.setBackgroundDrawable(new A2(z, i2, f7 & 16777215, Math.max(n0(3.0f), Math.min(n0(12.0f), n0(casper.ev.open.app.M0.j) / 2.0f)), n0(1.0f), n0(3.0f), n0(26.0f)));
        textView.setCompoundDrawables(null, new u2(i, z ? i2 : g7, n0(40.0f), n0(25.0f)), null, null);
        textView.setCompoundDrawablePadding(n0(4.0f));
        textView.setTextColor(z ? f7 : g7);
        textView.setTypeface(z ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x008d  */
    /* JADX WARN: Removed duplicated region for block: B:19:0x00a5  */
    /* JADX WARN: Removed duplicated region for block: B:22:0x00e2  */
    /* JADX WARN: Removed duplicated region for block: B:35:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00a8  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x008f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void b2(int i, boolean z) {
        boolean z2;
        Bitmap bitmap = null;
        View[] viewArr = {this.g, this.e, this.v4, this.d4, this.J2, this.eqPage, this.o6, this.d2, this.c2, this.f, this.logPage};
        View view = viewArr[this.k];
        int width = view.getWidth();
        int height = view.getHeight();
        int[] iArr = new int[2];
        if (width > 0 && height > 0) {
            try {
                bitmap = this.H2;
            } catch (Throwable unused) {
            }
            if (bitmap != null) {
                if (bitmap.getWidth() == width) {
                    if (this.H2.getHeight() != height) {
                    }
                    this.H2.eraseColor(0);
                    view.draw(new Canvas(this.H2));
                    view.getLocationInWindow(iArr);
                    z2 = true;
                    Z1(i);
                    View view2 = viewArr[i];
                    DecelerateInterpolator decelerateInterpolator = new DecelerateInterpolator(2.0f);
                    float width2 = width > 0 ? width : getWindow().getDecorView().getWidth();
                    view2.setLayerType(2, null);
                    view2.setTranslationX(z ? width2 * 0.6f : (-width2) * 0.6f);
                    view2.setAlpha(0.3f);
                    view2.animate().translationX(0.0f).alpha(1.0f).setDuration(200L).setInterpolator(decelerateInterpolator).withEndAction(new T0(this, view2)).start();
                    if (z2) {
                        FrameLayout frameLayout = (FrameLayout) getWindow().getDecorView();
                        if (this.I2 == null) {
                            ImageView imageView = new ImageView(this);
                            this.I2 = imageView;
                            imageView.setLayerType(2, null);
                        }
                        ImageView imageView2 = this.I2;
                        imageView2.animate().cancel();
                        if (imageView2.getParent() != null) {
                            ((ViewGroup) imageView2.getParent()).removeView(imageView2);
                        }
                        imageView2.setImageBitmap(null);
                        imageView2.setImageBitmap(this.H2);
                        imageView2.setTranslationX(0.0f);
                        imageView2.setAlpha(1.0f);
                        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(width, height);
                        layoutParams.leftMargin = iArr[0];
                        layoutParams.topMargin = iArr[1];
                        frameLayout.addView(imageView2, layoutParams);
                        imageView2.animate().translationX(z ? (-width2) * 0.6f : width2 * 0.6f).alpha(0.0f).setDuration(200L).setInterpolator(decelerateInterpolator).withEndAction(new U0(this, frameLayout, imageView2)).start();
                        return;
                    }
                    return;
                }
            }
            Bitmap bitmap2 = this.H2;
            if (bitmap2 != null) {
                bitmap2.recycle();
            }
            this.H2 = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            this.H2.eraseColor(0);
            view.draw(new Canvas(this.H2));
            view.getLocationInWindow(iArr);
            z2 = true;
            Z1(i);
            View view22 = viewArr[i];
            DecelerateInterpolator decelerateInterpolator2 = new DecelerateInterpolator(2.0f);
            float width2 = width > 0 ? width : 1920.0f;
            view22.setLayerType(2, null);
            view22.setTranslationX(z ? width2 * 0.6f : (-width2) * 0.6f);
            view22.setAlpha(0.3f);
            view22.animate().translationX(0.0f).alpha(1.0f).setDuration(200L).setInterpolator(decelerateInterpolator2).withEndAction(new T0(this, view22)).start();
            if (z2) {
            }
        }
        z2 = false;
        Z1(i);
        View view222 = viewArr[i];
        DecelerateInterpolator decelerateInterpolator22 = new DecelerateInterpolator(2.0f);
        float width2 = width > 0 ? width : 1920.0f;
        view222.setLayerType(2, null);
        view222.setTranslationX(z ? width2 * 0.6f : (-width2) * 0.6f);
        view222.setAlpha(0.3f);
        view222.animate().translationX(0.0f).alpha(1.0f).setDuration(200L).setInterpolator(decelerateInterpolator22).withEndAction(new T0(this, view222)).start();
        if (z2) {
        }
    }

    void c0() {
        boolean z = false;
        if (!this.R5 && getSharedPreferences("util", 0).getBoolean("n_dark", false)) {
            z = true;
        }
        if (A7) {
            return;
        }
        if (this.R5 || z) {
            if (!this.R5 || System.currentTimeMillis() - this.S5 >= 4000) {
                new Thread(new RunnableC0085w1(this), "evl-darkchk").start();
            }
        }
    }

    void c2() {
        int i = 0;
        int c = A7 ? j0() ? 0 : 1 : AbstractC0024g.c("com.hkmc.micom.system", "com.hkmc.micom.ISystemService", 36, null, true, -1);
        String v2 = v2(1);
        if (!A7) {
            SpeedCalibrator cal = SpeedCalibrator.get(this);
            int cached = cal.getLatestCalibratedKmh();
            if (cached >= 0 && cal.getLatestSpeedAgeMs() <= 100L) {
                i = cached;
            } else {
                i = cal.sampleAndGetCalibratedSpeed();
            }
        } else if (j0()) {
            i = SpeedCalibrator.get(this).applyCalibration((int) x1(k0("drive-speed.txt"), 0.0d));
        }
        long currentTimeMillis = System.currentTimeMillis();
        if (v2 != null && currentTimeMillis - this.U6 > 10000) {
            this.U6 = currentTimeMillis;
            y("snap", c + "," + i + "\n" + v2);
        }
        this.f84a.post(new RunnableC0027g2(this, c, i, v2));
    }

    void d() {
        if (this.y2 && this.x2 && this.w2 == 1) {
            new AlertDialog.Builder(this, 2).setTitle("유틸리티 모드를 켤까요?").setMessage("순정 EV 메뉴와 같은 명령을 차에 보냅니다. 끄려면 시동 버튼을 누르세요.").setNegativeButton("취소", (DialogInterface.OnClickListener) null).setPositiveButton("켜기", new DialogInterfaceOnClickListenerC0039j2(this)).show();
        } else {
            this.S1.setText("P, 정차, READY에서만 켤 수 있습니다.");
            this.S1.setTextColor(n7);
        }
    }

    void d0() {
        if (A7) {
            Toast.makeText(this, "화면 끄기", 0).show();
            return;
        }
        if (ChargeService.c(this)) {
            Toast.makeText(this, "충전 모드가 화면을 쓰고 있습니다", 0).show();
            return;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("util", 0);
        SharedPreferences.Editor edit = sharedPreferences.edit();
        ChargeService.g(this, edit);
        edit.putBoolean("n_dark", true).apply();
        if (!sharedPreferences.getBoolean(x7[2], false)) {
            w1(2);
        }
        this.R5 = true;
        this.S5 = System.currentTimeMillis();
        v1();
        this.f84a.postDelayed(new RunnableC0079u1(this), 1500L);
    }

    TextView d1(LinearLayout linearLayout, String str) {
        TextView m2 = m2(17.0f, g7, false);
        m2.setText(str);
        linearLayout.addView(m2);
        return m2;
    }

    void d2() {
        if (AbstractC0024g.i()) {
            startService(new Intent(this, (Class<?>) ChargeService.class).setAction("casper.ev.open.app.CHARGE_START"));
        } else {
            this.t2.setText("충전 모드는 기어가 P이고 멈춰 있을 때만 켤 수 있습니다.");
            this.t2.setTextColor(n7);
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        View view;
        if (this.e != null && ((view = this.j3) == null || view.getVisibility() != 0)) {
            if (motionEvent.getActionMasked() == 0) {
                this.D2 = motionEvent.getX();
                this.E2 = motionEvent.getY();
                this.G2 = motionEvent.getEventTime();
                this.F2 = false;
            } else if (motionEvent.getActionMasked() == 1 && this.D2 >= 0.0f && !this.F2) {
                float x = motionEvent.getX() - this.D2;
                float y = motionEvent.getY() - this.E2;
                long eventTime = motionEvent.getEventTime() - this.G2;
                this.D2 = -1.0f;
                boolean z = Math.abs(x) > ((float) n0(60.0f)) && eventTime < 260;
                if ((Math.abs(x) > n0(120.0f) || z) && Math.abs(y) < Math.abs(x) * 0.6f) {
                    int max = Math.max(0, Math.min(9, this.k + (x < 0.0f ? 1 : -1)));
                    if (max != this.k) {
                        motionEvent.setAction(3);
                        super.dispatchTouchEvent(motionEvent);
                        b2(max, x < 0.0f);
                        return true;
                    }
                }
            }
        }
        return super.dispatchTouchEvent(motionEvent);
    }

    void e() {
        if (A7 && getIntent() != null && getIntent().getBooleanExtra("audit", false)) {
            this.f84a.postDelayed(new RunnableC0023f2(this), 4000L);
        }
    }

    void e0(boolean z) {
        if (A7) {
            return;
        }
        try {
            File filesDir = getFilesDir();
            File file = new File(filesDir, "dash.on");
            if (!z) {
                file.delete();
                return;
            }
            File file2 = new File(filesDir, "dash.on.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(String.valueOf(System.currentTimeMillis()).getBytes());
            fileOutputStream.close();
            file2.setReadable(true, false);
            filesDir.setExecutable(true, false);
            file2.renameTo(file);
        } catch (Throwable unused) {
        }
    }

    TextView e1(LinearLayout linearLayout, float f, int i, boolean z, int i2) {
        TextView m2 = m2(f, i, z);
        m2.setSingleLine(true);
        m2.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = n0(i2);
        linearLayout.addView(m2, layoutParams);
        return m2;
    }

    TextView e2(LinearLayout linearLayout, String str, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        TextView m2 = m2(12.0f, g7, false);
        m2.setText(str);
        m2.setSingleLine(true);
        TextView m22 = m2(20.0f, f7, true);
        m22.setText("—");
        m22.setSingleLine(true);
        m22.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = n0(i);
        linearLayout.addView(linearLayout2, layoutParams);
        return m22;
    }

    C0063p2 f(LinearLayout linearLayout, int i, int i2) {
        C0063p2 c0063p2 = new C0063p2(this, i);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(8.0f));
        layoutParams.topMargin = n0(6.0f);
        layoutParams.bottomMargin = n0(i2);
        linearLayout.addView(c0063p2, layoutParams);
        return c0063p2;
    }

    Bitmap f1(String str) {
        try {
            InputStream open = getAssets().open(str);
            Bitmap decodeStream = BitmapFactory.decodeStream(open);
            open.close();
            return decodeStream;
        } catch (Throwable unused) {
            return null;
        }
    }

    TextView f2(LinearLayout linearLayout, String str, float f, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(n0(i), 0, 0, 0);
        TextView m2 = m2(14.0f, g7, false);
        m2.setText(str);
        TextView m22 = m2(20.0f, f7, true);
        m22.setText("—");
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, f));
        return m22;
    }

    void g() {
        String replace = this.h0.getText().toString().replace(" ℃", "°").replace("℃", "°");
        String trim = this.k0.getText().toString().replace("실외", "").replace(" ℃", "°").trim();
        boolean equals = casper.ev.open.app.M0.c.equals("idrive");
        TextView textView = this.e3;
        if (textView != null) {
            if (replace.length() <= 0 || replace.equals("—")) {
                replace = "—";
            } else if (equals) {
                replace = "−   " + replace + "   +";
            }
            textView.setText(replace);
        }
        TextView textView2 = this.f3;
        if (textView2 != null) {
            if (trim.length() <= 0) {
                trim = "—";
            } else if (equals) {
                trim = trim + "  실외";
            }
            textView2.setText(trim);
        }
    }

    B2 g1(LinearLayout linearLayout, int i, int i2) {
        B2 b2 = new B2(this, i);
        float f = i2;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(n0(f), n0(f));
        layoutParams.rightMargin = n0(16.0f);
        linearLayout.addView(b2, layoutParams);
        b2.setOnClickListener(new ViewOnClickListenerC0031h2(this, i));
        return b2;
    }

    TextView g2(String str) {
        TextView m2 = m2(20.0f, f7, true);
        m2.setText(str);
        m2.setGravity(17);
        m2.setBackgroundDrawable(z1());
        return m2;
    }

    LinearLayout.LayoutParams h(int i) {
        return new LinearLayout.LayoutParams(n0(i), -1);
    }

    void h1(boolean z) {
        B2[] b2Arr = {this.M0, this.N0, this.O0};
        for (int i = 0; i < 3; i++) {
            B2 b2 = b2Arr[i];
            if (b2 != null) {
                b2.setEnabled(z);
                b2.setAlpha(z ? 1.0f : 0.35f);
            }
        }
    }

    TextView h2(LinearLayout linearLayout, int i, String str, boolean z) {
        return i2(linearLayout, i, str, z, 1.0f);
    }

    void i1(int i) {
        int i2 = i == 0 ? 166 : i == 2 ? 167 : 85;
        if (i == 1) {
            boolean z = !this.P0;
            this.P0 = z;
            Q1(z);
        }
        if (A7) {
            return;
        }
        if (getSharedPreferences("nowplaying", 0).getInt("app", -1) == 0 || this.Q0) {
            if (i == 1) {
                this.T0 = System.currentTimeMillis();
                getSharedPreferences("nowplaying", 0).edit().putLong("cpPressAt", this.T0).putBoolean("cpPlay", this.P0).apply();
            }
            sendBroadcast(new Intent("casper.ev.open.vehicle.CARPLAY_KEY").putExtra("key", i == 0 ? "ScanPreviousTrack" : i == 2 ? "ScanNextTrack" : this.P0 ? "Play" : "Pause"));
            return;
        }
        if (i != 1 || !this.R0) {
            new Thread(new RunnableC0035i2(this, i2)).start();
        } else {
            this.S0 = System.currentTimeMillis();
            sendBroadcast(new Intent("casper.ev.open.vehicle.AA_KEY").putExtra("code", this.P0 ? 126 : 127));
        }
    }

    TextView i2(LinearLayout linearLayout, int i, String str, boolean z, float f) {
        if (z) {
            View view = new View(this);
            view.setBackgroundColor(i7);
            linearLayout.addView(view, new LinearLayout.LayoutParams(n0(1.0f), n0(36.0f)));
        }
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(n0(16.0f), 0, n0(10.0f), 0);
        TextView m2 = m2(14.0f, g7, false);
        m2.setText(str);
        m2.setCompoundDrawables(W0(i, m7, 16), null, null, null);
        m2.setCompoundDrawablePadding(n0(6.0f));
        m2.setGravity(16);
        TextView m22 = m2(16.0f, f7, true);
        m22.setText("—");
        m22.setSingleLine(true);
        m22.setEllipsize(TextUtils.TruncateAt.END);
        m22.setPadding(0, n0(3.0f), 0, 0);
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, f));
        return m22;
    }

    void j(TextView textView) {
        if (textView == null) {
            return;
        }
        textView.setSingleLine(true);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        if (this.E1 == null) {
            textView.setText(this.D1);
            return;
        }
        C0070r2 c0070r2 = new C0070r2(this.E1, l7, h7, n7);
        int round = Math.round(textView.getTextSize() * 1.3f);
        c0070r2.setBounds(0, 0, c0070r2.a(round), round);
        SpannableString spannableString = new SpannableString("￼  " + this.D1);
        spannableString.setSpan(new C2(c0070r2), 0, 1, 33);
        textView.setText(spannableString);
    }

    TextView[] k1(LinearLayout linearLayout, String[] strArr) {
        int i;
        View view = new View(this);
        view.setBackgroundColor(i7);
        this.c4.add(view);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(1.0f));
        float f = 10.0f;
        layoutParams.topMargin = n0(10.0f);
        layoutParams.bottomMargin = n0(8.0f);
        linearLayout.addView(view, layoutParams);
        TextView[] textViewArr = new TextView[strArr.length];
        int i2 = 0;
        while (i2 < strArr.length) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            int i3 = i2;
            while (true) {
                i = i2 + 2;
                if (i3 >= i || i3 >= strArr.length) {
                    break;
                }
                LinearLayout linearLayout3 = new LinearLayout(this);
                linearLayout3.setOrientation(1);
                linearLayout3.setPadding(i3 % 2 == 0 ? 0 : n0(f), 0, 0, 0);
                TextView m2 = m2(12.0f, h7, false);
                m2.setText(strArr[i3]);
                m2.setSingleLine(true);
                TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
                m2.setEllipsize(truncateAt);
                TextView m22 = m2(16.0f, f7, true);
                m22.setText("—");
                m22.setSingleLine(true);
                m22.setEllipsize(truncateAt);
                linearLayout3.addView(m2);
                linearLayout3.addView(m22);
                linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
                textViewArr[i3] = m22;
                i3++;
                f = 10.0f;
            }
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = i2 == 0 ? 0 : n0(8.0f);
            linearLayout.addView(linearLayout2, layoutParams2);
            this.c4.add(linearLayout2);
            i2 = i;
            f = 10.0f;
        }
        return textViewArr;
    }

    void k2(Button button, boolean z) {
        Drawable colorDrawable;
        if (button.getTag() instanceof Integer) {
            int id = (button.getId() < 7000 || button.getId() >= 7013) ? 0 : button.getId() - 7000;
            int intValue = ((Integer) button.getTag()).intValue();
            button.setCompoundDrawablePadding(0);
            if (casper.ev.open.app.M0.isCardsLayout()) {
                button.setText("");
                button.setTextSize(0, 1.0f);
                button.setPadding(0, 0, 0, 0);
                if (id <= 10) {
                    button.setCompoundDrawables(null, null, null, null);
                    button.setBackgroundDrawable(new Y0(this, z ? -1 : 1728053247, n0(4.0f), n0(z ? 34.0f : 24.0f), true));
                    return;
                } else {
                    button.setBackgroundDrawable(new ColorDrawable(0));
                    button.setGravity(17);
                    button.setCompoundDrawables(W0(intValue, -1275068417, 24), null, null, null);
                    button.setPadding(Math.max(0, (n0(56.0f) - n0(24.0f)) / 2), 0, 0, 0);
                    return;
                }
            }
            if (casper.ev.open.app.M0.isSplitLayout() && id >= 1 && id <= 10) {
                button.setText(q7[id]);
                button.setTextSize(2, casper.ev.open.app.M0.scaleFont(15.0f));
                button.setTypeface(z ? casper.ev.open.app.M0.getBoldTypeface() : casper.ev.open.app.M0.getRegularTypeface());
                button.setTextColor(z ? f7 : g7);
                button.setPadding(0, 0, 0, 0);
                button.setCompoundDrawables(null, null, null, null);
                button.setBackgroundDrawable(z ? new P2(m7, n0(3.0f), n0(28.0f)) : new ColorDrawable(0));
                return;
            }
            button.setText("");
            button.setTextSize(0, 1.0f);
            if (casper.ev.open.app.M0.isTilesLayout()) {
                int i = z ? -1 : -7696231;
                button.setText(r7[id]);
                button.setTextSize(2, casper.ev.open.app.M0.scaleFont(12.0f));
                button.setTypeface(casper.ev.open.app.M0.getBoldTypeface());
                button.setTextColor(i);
                button.setIncludeFontPadding(false);
                button.setGravity(49);
                button.setCompoundDrawablePadding(n0(5.0f));
                button.setCompoundDrawables(null, W0(intValue, i, 24), null, null);
                button.setPadding(0, n0(15.0f), 0, 0);
                button.setMinHeight(0);
                button.setMinimumHeight(0);
                button.setBackgroundDrawable(z ? new K2(-14915116, 639396308, n0(3.0f), true) : new ColorDrawable(0));
                return;
            }
            int i2 = 26;
            float f = 26.0f;
            if (casper.ev.open.app.M0.c.equals("rivian")) {
                button.setBackgroundDrawable(z ? new P2(-15395046, n0(3.0f), n0(26.0f), true) : new ColorDrawable(0));
                button.setGravity(17);
                button.setCompoundDrawables(W0(intValue, z ? -15395046 : -11644329, 26), null, null, null);
                button.setPadding(Math.max(0, (n0(64.0f) - n0(26.0f)) / 2), 0, 0, 0);
                return;
            }
            boolean equals = casper.ev.open.app.M0.c.equals("idrive");
            if (z) {
                colorDrawable = new P2(equals ? -1 : m7, n0(2.0f), n0(22.0f), true);
            } else {
                colorDrawable = new ColorDrawable(0);
            }
            button.setBackgroundDrawable(colorDrawable);
            button.setPadding(0, 0, 0, 0);
            button.setGravity(17);
            int i3 = z ? -1 : equals ? -7563867 : g7;
            if (id == 0 && equals) {
                i2 = 30;
            }
            button.setCompoundDrawables(W0(intValue, i3, i2), null, null, null);
            if (id == 0 && equals) {
                f = 30.0f;
            }
            button.setPadding(Math.max(0, (n0(64.0f) - n0(f)) / 2), 0, 0, 0);
        }
    }

    void l() {
        SharedPreferences sharedPreferences = getSharedPreferences("util", 0);
        if (sharedPreferences.getBoolean("n_dark", false)) {
            SharedPreferences.Editor edit = sharedPreferences.edit();
            ChargeService.f(this, sharedPreferences, edit);
            edit.remove("n_dark").apply();
            if (sharedPreferences.getBoolean(x7[2], false)) {
                w1(2);
            }
        }
        this.R5 = false;
        v1();
    }

    boolean l0(SharedPreferences sharedPreferences) {
        String k0 = k0("np.txt");
        if (k0 == null) {
            return false;
        }
        HashMap hashMap = new HashMap();
        for (String str : k0.split("\n")) {
            int indexOf = str.indexOf(61);
            if (indexOf > 0) {
                hashMap.put(str.substring(0, indexOf).trim(), str.substring(indexOf + 1).trim());
            }
        }
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString("title", (String) hashMap.get("title")).putString("artist", (String) hashMap.get("artist")).putLong("current", (long) x1((String) hashMap.get("current"), -1.0d)).putLong("total", (long) x1((String) hashMap.get("total"), -1.0d)).putInt("app", (int) x1((String) hashMap.get("app"), -1.0d)).putInt("playState", (int) x1((String) hashMap.get("playState"), -1.0d)).putInt("playPause", (int) x1((String) hashMap.get("playPause"), -1.0d)).putLong("time", System.currentTimeMillis());
        if (hashMap.containsKey("driveMode")) {
            edit.putString("driveMode", (String) hashMap.get("driveMode"));
        }
        File file = new File("/data/local/tmp/evl-demo/art.jpg");
        File file2 = new File(getFilesDir(), "nowplaying-art");
        if (file.canRead() && (!file2.exists() || file2.length() != file.length())) {
            try {
                FileInputStream fileInputStream = new FileInputStream(file);
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                byte[] bArr = new byte[8192];
                while (true) {
                    int read = fileInputStream.read(bArr);
                    if (read <= 0) {
                        break;
                    }
                    fileOutputStream.write(bArr, 0, read);
                }
                fileInputStream.close();
                fileOutputStream.close();
                edit.putString("artKey", ((String) hashMap.get("title")) + "|" + ((String) hashMap.get("artist"))).putLong("artTime", System.currentTimeMillis());
            } catch (Throwable unused) {
            }
        }
        edit.apply();
        return true;
    }

    TextView l1(LinearLayout linearLayout, String str, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(n0(14.0f), n0(7.0f), n0(12.0f), n0(7.0f));
        linearLayout2.setBackgroundDrawable(J1(p2(), 0, 12));
        TextView m2 = m2(22.0f, f7, true);
        m2.setIncludeFontPadding(false);
        m2.setText("—");
        m2.setSingleLine(true);
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        m2.setEllipsize(truncateAt);
        TextView m22 = m2(14.0f, h7, false);
        m22.setText(str);
        m22.setSingleLine(true);
        m22.setEllipsize(truncateAt);
        m22.setPadding(0, n0(3.0f), 0, 0);
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = n0(i);
        linearLayout.addView(linearLayout2, layoutParams);
        return m2;
    }

    View m(Button[] buttonArr) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        String str = casper.ev.open.app.M0.c;
        if (casper.ev.open.app.M0.isCardsLayout()) {
            linearLayout.setPadding(n0(30.0f), 0, n0(26.0f), 0);
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(n0(112.0f), 1));
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
            for (int i = 0; i <= 10; i++) {
                linearLayout.addView(buttonArr[i], h(44));
            }
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
            linearLayout.addView(buttonArr[11], h(56));
            linearLayout.addView(buttonArr[12], h(56));
            return linearLayout;
        }
        if (casper.ev.open.app.M0.isSplitLayout()) {
            linearLayout.setBackgroundColor(-234156526);
            linearLayout.setPadding(n0(10.0f), 0, n0(14.0f), 0);
            Button G1 = G1("뒤로");
            G1.setTag(14);
            G1.setText("");
            G1.setBackgroundDrawable(new ColorDrawable(0));
            TextView m2 = m2(28.0f, g7, false);
            m2.setText("‹");
            m2.setGravity(17);
            m2.setClickable(true);
            m2.setOnClickListener(new ViewOnClickListenerC0018e1(this));
            linearLayout.addView(m2, h(56));
            linearLayout.addView(buttonArr[0], h(64));
            ImageView imageView = new ImageView(this);
            imageView.setImageDrawable(W0(17, g7, 24));
            imageView.setScaleType(ImageView.ScaleType.CENTER);
            imageView.setContentDescription("전체 메뉴");
            imageView.setClickable(true);
            imageView.setOnClickListener(new ViewOnClickListenerC0022f1(this));
            linearLayout.addView(imageView, h(60));
            View view = new View(this);
            view.setBackgroundColor(i7);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(n0(1.0f), n0(26.0f));
            layoutParams.leftMargin = n0(10.0f);
            layoutParams.rightMargin = n0(16.0f);
            linearLayout.addView(view, layoutParams);
            for (int i2 = 1; i2 <= 10; i2++) {
                linearLayout.addView(buttonArr[i2], new LinearLayout.LayoutParams(0, -1, 1.0f));
            }
            linearLayout.addView(R(true), h(110));
            linearLayout.addView(buttonArr[11], h(60));
            linearLayout.addView(buttonArr[12], h(60));
            return linearLayout;
        }
        if (str.equals("rivian")) {
            linearLayout.setPadding(n0(18.0f), 0, n0(18.0f), n0(6.0f));
            linearLayout.addView(R(true), h(170));
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
            for (int i3 = 0; i3 <= 10; i3++) {
                linearLayout.addView(buttonArr[i3], h(58));
            }
            linearLayout.addView(new View(this), h(20));
            linearLayout.addView(buttonArr[11], h(58));
            linearLayout.addView(buttonArr[12], h(58));
            linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
            linearLayout.addView(R(false), h(170));
            return linearLayout;
        }
        if (casper.ev.open.app.M0.isTilesLayout()) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.setBackgroundColor(-16053233);
            View view2 = new View(this);
            view2.setBackgroundColor(-14407892);
            linearLayout2.addView(view2, new LinearLayout.LayoutParams(-1, n0(1.0f)));
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setPadding(n0(40.0f), 0, n0(40.0f), 0);
            for (Button button : buttonArr) {
                linearLayout3.addView(button, new LinearLayout.LayoutParams(0, -1, 1.0f));
            }
            linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -1, 1.0f));
            return linearLayout;
        }
        linearLayout.setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0, -872217590}));
        linearLayout.setPadding(n0(30.0f), 0, n0(30.0f), n0(4.0f));
        linearLayout.addView(R(true), h(190));
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        int[] iArr = {1, 2, 3, 0, 4, 5, 6, 7, 8, 9};
        for (int i4 = 0; i4 < iArr.length; i4++) {
            linearLayout.addView(buttonArr[iArr[i4]], h(58));
        }
        linearLayout.addView(new View(this), h(24));
        linearLayout.addView(buttonArr[10], h(58));
        linearLayout.addView(buttonArr[11], h(58));
        linearLayout.addView(buttonArr[12], h(58));
        linearLayout.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        linearLayout.addView(R(false), h(190));
        return linearLayout;
    }

    View m0(LinearLayout linearLayout, int i) {
        View view = new View(this);
        view.setBackgroundColor(i7);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(1.0f));
        layoutParams.topMargin = n0(i);
        layoutParams.bottomMargin = n0(10.0f);
        linearLayout.addView(view, layoutParams);
        return view;
    }

    TextView m2(float f, int i, boolean z) {
        C0048m c0048m = new C0048m(this);
        c0048m.setTextColor(i);
        c0048m.setSingleLine(true);
        if (f >= 26.0f) {
            c0048m.setTextSize(2, w2() * casper.ev.open.app.M0.scaleKpi(f));
            c0048m.setTypeface(casper.ev.open.app.M0.getDisplayTypeface());
            return c0048m;
        }
        c0048m.setTextSize(2, w2() * casper.ev.open.app.M0.scaleFont(f));
        c0048m.setTypeface(z ? casper.ev.open.app.M0.getBoldTypeface() : casper.ev.open.app.M0.getRegularTypeface());
        return c0048m;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r15v19 */
    /* JADX WARN: Type inference failed for: r15v20, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r15v25 */
    View n() {
        LinearLayout linearLayout = new LinearLayout(this);
        LinearLayout F = F();
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView m2 = m2(17.0f, g7, false);
        m2.setText("충전량");
        X0(m2, 10);
        m2.setSingleLine(true);
        linearLayout2.addView(m2);
        linearLayout2.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(n0(14.0f), 0, n0(14.0f), n0(1.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-535685088);
        gradientDrawable.setCornerRadius(n0(40.0f));
        gradientDrawable.setStroke(n0(1.0f), 1430315216);
        linearLayout3.setBackgroundDrawable(gradientDrawable);
        TextView m22 = m2(20.0f, -1, true);
        this.U1 = m22;
        m22.setText("—");
        linearLayout3.addView(this.U1);
        TextView m23 = m2(14.0f, -12592952, true);
        this.h2 = m23;
        m23.setPadding(n0(10.0f), n0(2.0f), 0, 0);
        this.h2.setVisibility(8);
        linearLayout3.addView(this.h2);
        linearLayout2.addView(linearLayout3);
        F.addView(linearLayout2);
        FrameLayout frameLayout = new FrameLayout(this);
        ImageView imageView = new ImageView(this);
        Bitmap f1 = f1("casper_battery.png");
        if (f1 != null) {
            imageView.setImageBitmap(f1);
        }
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setPadding(n0(6.0f), n0(14.0f), n0(6.0f), n0(18.0f));
        frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        if (casper.ev.open.app.M0.c.equals("rivian")) {
            GradientDrawable gradientDrawable2 = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-13881290, -15066080, -15592682});
            gradientDrawable2.setCornerRadius(n0(14.0f));
            frameLayout.setBackgroundDrawable(gradientDrawable2);
            layoutParams.topMargin = n0(10.0f);
        }
        F.addView(frameLayout, layoutParams);
        View view = new View(this);
        view.setBackgroundColor(i7);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, n0(1.0f));
        layoutParams2.topMargin = n0(6.0f);
        layoutParams2.bottomMargin = n0(8.0f);
        F.addView(view, layoutParams2);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setGravity(16);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        TextView m24 = m2(14.0f, g7, false);
        m24.setText("주행 가능 거리");
        TextView m25 = m2(26.0f, f7, true);
        this.V1 = m25;
        m25.setText("—");
        TextView m26 = m2(12.0f, h7, false);
        this.i2 = m26;
        m26.setText("");
        this.i2.setVisibility(8);
        linearLayout5.addView(m24);
        linearLayout5.addView(this.V1);
        linearLayout5.addView(this.i2);
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(0, -2, 1.2f));
        View view2 = new View(this);
        view2.setBackgroundColor(i7);
        linearLayout4.addView(view2, new LinearLayout.LayoutParams(n0(1.0f), n0(38.0f)));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setPadding(n0(16.0f), 0, 0, 0);
        TextView m27 = m2(14.0f, g7, false);
        m27.setText("SOH");
        TextView m28 = m2(26.0f, f7, true);
        this.L1 = m28;
        m28.setText("—");
        linearLayout6.addView(m27);
        linearLayout6.addView(this.L1);
        linearLayout4.addView(linearLayout6, new LinearLayout.LayoutParams(0, -2, 0.9f));
        F.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
        this.W1 = new C0063p2(this, l7);
        linearLayout.addView(F, D2(0.9f, 0));
        LinearLayout F2 = F();
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setGravity(16);
        TextView m29 = m2(17.0f, g7, false);
        m29.setText("배터리 온도");
        X0(m29, 20);
        linearLayout7.addView(m29);
        TextView m210 = m2(14.0f, n7, true);
        this.w0 = m210;
        m210.setText("");
        boolean z = false;
        this.w0.setPadding(n0(12.0f), 0, 0, 0);
        linearLayout7.addView(this.w0, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.Q1 = m2(20.0f, f7, true);
        TextView m211 = m2(20.0f, f7, true);
        this.R1 = m211;
        String[] strArr = {"최고", "최저"};
        TextView[] textViewArr = {this.Q1, m211};
        int i = 0;
        for (int i2 = 2; i < i2; i2 = 2) {
            TextView m212 = m2(14.0f, h7, z);
            m212.setText(strArr[i] + " ");
            m212.setPadding(n0(14.0f), 0, 0, 0);
            textViewArr[i].setText("—");
            linearLayout7.addView(m212);
            linearLayout7.addView(textViewArr[i]);
            i++;
            z = false;
        }
        F2.addView(linearLayout7);
        m0(F2, 14);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setGravity(16);
        TextView m213 = m2(14.0f, g7, false);
        this.P1 = m213;
        m213.setText("셀");
        linearLayout8.addView(this.P1, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.M1 = m2(20.0f, f7, true);
        this.N1 = m2(20.0f, f7, true);
        TextView m214 = m2(20.0f, l7, true);
        this.O1 = m214;
        String[] strArr2 = {"최고", "최저", "편차"};
        TextView[] textViewArr2 = {this.M1, this.N1, m214};
        for (int i3 = 0; i3 < 3; i3++) {
            TextView m215 = m2(14.0f, h7, false);
            m215.setText(strArr2[i3] + " ");
            m215.setPadding(n0(12.0f), 0, 0, 0);
            textViewArr2[i3].setText("—");
            linearLayout8.addView(m215);
            linearLayout8.addView(textViewArr2[i3]);
        }
        F2.addView(linearLayout8);
        this.X1 = new t2(this);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams3.topMargin = n0(12.0f);
        F2.addView(this.X1, layoutParams3);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setGravity(16);
        linearLayout9.setPadding(0, n0(8.0f), 0, n0(4.0f));
        TextView m216 = m2(14.0f, f7, false);
        this.j1 = m216;
        m216.setText("—");
        linearLayout9.addView(this.j1, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m217 = m2(12.0f, h7, false);
        this.T1 = m217;
        linearLayout9.addView(m217);
        F2.addView(linearLayout9);
        linearLayout.addView(F2, D2(1.22f, 12));
        LinearLayout F3 = F();
        TextView d1 = d1(F3, "충전 · 에너지");
        this.L0 = d1;
        d1.setSingleLine(true);
        this.L0.setEllipsize(TextUtils.TruncateAt.END);
        X0(this.L0, 15);
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout10.setOrientation(1);
        this.b1 = a1(linearLayout10, "급속 충전 예상");
        this.c1 = a1(linearLayout10, "완속 충전 예상");
        this.d1 = a1(linearLayout10, "휴대용 충전 예상");
        int i4 = 0;
        m0(linearLayout10, 0);
        this.e1 = a1(linearLayout10, "목표 충전량");
        this.f1 = a1(linearLayout10, "V2L 방전 제한");
        this.g1 = a1(linearLayout10, "배터리 용량");
        m0(linearLayout10, 0);
        this.k1 = a1(linearLayout10, "누적 충전 / 방전");
        int i5 = 0;
        while (i5 < linearLayout10.getChildCount()) {
            View childAt = linearLayout10.getChildAt(i5);
            if (childAt instanceof LinearLayout) {
                childAt.setLayoutParams(new LinearLayout.LayoutParams(-1, i4, 1.0f));
            } else {
                LinearLayout.LayoutParams layoutParams4 = (LinearLayout.LayoutParams) childAt.getLayoutParams();
                layoutParams4.topMargin = n0(2.0f);
                layoutParams4.bottomMargin = n0(2.0f);
            }
            i5++;
            i4 = 0;
        }
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams5.topMargin = n0(8.0f);
        F3.addView(linearLayout10, layoutParams5);
        this.A0 = m2(16.0f, f7, true);
        this.i1 = m2(16.0f, f7, true);
        TextView m218 = m2(12.0f, h7, false);
        this.g2 = m218;
        m218.setSingleLine(false);
        this.g2.setMaxLines(2);
        linearLayout.addView(F3, D2(0.92f, 12));
        LinearLayout F4 = F();
        X0(d1(F4, "보조 배터리"), 19);
        C0067q2 c0067q2 = new C0067q2(this);
        this.l2 = c0067q2;
        F4.addView(c0067q2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        View view3 = new View(this);
        view3.setBackgroundColor(i7);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, n0(1.0f));
        layoutParams6.topMargin = n0(6.0f);
        layoutParams6.bottomMargin = n0(8.0f);
        F4.addView(view3, layoutParams6);
        LinearLayout linearLayout11 = new LinearLayout(this);
        linearLayout11.setGravity(48);
        LinearLayout linearLayout12 = new LinearLayout(this);
        linearLayout12.setOrientation(1);
        TextView m219 = m2(14.0f, g7, false);
        m219.setText("LDC 충전");
        TextView m220 = m2(20.0f, f7, true);
        this.e2 = m220;
        m220.setText("—");
        TextView m221 = m2(12.0f, g7, false);
        this.l1 = m221;
        m221.setText("");
        linearLayout12.addView(m219);
        linearLayout12.addView(this.e2);
        linearLayout11.addView(linearLayout12, new LinearLayout.LayoutParams(0, -2, 1.1f));
        View view4 = new View(this);
        view4.setBackgroundColor(i7);
        linearLayout11.addView(view4, new LinearLayout.LayoutParams(n0(1.0f), n0(38.0f)));
        LinearLayout linearLayout13 = new LinearLayout(this);
        linearLayout13.setOrientation(1);
        linearLayout13.setPadding(n0(10.0f), 0, 0, 0);
        TextView m222 = m2(14.0f, g7, false);
        m222.setText("오늘 최저");
        TextView m223 = m2(27.0f, f7, true);
        this.f2 = m223;
        m223.setText("—");
        TextView m224 = m2(20.0f, f7, true);
        this.m1 = m224;
        m224.setText("—");
        TextView m225 = m2(12.0f, g7, false);
        this.n1 = m225;
        m225.setText("");
        linearLayout13.addView(m222);
        linearLayout13.addView(this.m1);
        linearLayout13.addView(this.n1);
        linearLayout11.addView(linearLayout13, new LinearLayout.LayoutParams(0, -2, 0.9f));
        F4.addView(linearLayout11, new LinearLayout.LayoutParams(-1, -2));
        this.o2 = m2(16.0f, g7, false);
        linearLayout.addView(F4, D2(0.74f, 12));
        return linearLayout;
    }

    int n0(float f) {
        return (int) TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    boolean n1(String str) {
        SharedPreferences h = AmbientService.h(this);
        boolean z = "color".equals(str) || "smooth".equals(str);
        return h.getBoolean(str, z);
    }

    B2 n2(LinearLayout linearLayout, int i, int i2, int i3, int i4) {
        B2 b2 = new B2(this, i);
        b2.e = i3;
        float f = i2;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(n0(f), n0(f));
        layoutParams.leftMargin = n0(i4);
        linearLayout.addView(b2, layoutParams);
        b2.setOnClickListener(new ViewOnClickListenerC0034i1(this, i));
        if (i == 1) {
            this.H3.add(b2);
        }
        return b2;
    }

    View o() {
        LinearLayout linearLayout = new LinearLayout(this);
        this.B4 = m2(16.0f, f7, true);
        this.C4 = m2(16.0f, f7, true);
        this.D4 = m2(16.0f, f7, true);
        this.E4 = m2(16.0f, f7, true);
        this.F4 = m2(16.0f, f7, true);
        this.G4 = m2(16.0f, f7, true);
        this.H4 = m2(16.0f, f7, true);
        this.I4 = m2(16.0f, f7, true);
        this.J4 = m2(16.0f, f7, true);
        this.K4 = m2(16.0f, f7, true);
        this.L4 = m2(16.0f, f7, true);
        this.M4 = m2(16.0f, f7, true);
        this.N4 = m2(16.0f, f7, true);
        this.O4 = m2(16.0f, f7, true);
        this.P4 = m2(16.0f, f7, true);
        this.Q4 = m2(16.0f, f7, true);
        this.R4 = m2(16.0f, f7, true);
        this.x0 = m2(16.0f, f7, true);
        this.t1 = m2(16.0f, f7, true);
        this.C5 = m2(16.0f, f7, true);
        this.T4 = m2(16.0f, f7, true);
        this.g0 = m2(16.0f, f7, true);
        this.S4 = m2(16.0f, f7, true);
        this.B5 = m2(16.0f, f7, true);
        LinearLayout F = F();
        this.U4 = G(F, "도어 · 창문", 2);
        LinearLayout linearLayout2 = new LinearLayout(this);
        FrameLayout frameLayout = new FrameLayout(this);
        FrameLayout frameLayout2 = new FrameLayout(this);
        frameLayout.setClipChildren(false);
        frameLayout2.setClipChildren(false);
        linearLayout2.setClipChildren(false);
        this.d5 = A(frameLayout, "운전석 창문", false);
        this.f5 = A(frameLayout, "열린 문", false);
        this.e5 = A(frameLayout2, "조수석 창문", true);
        ((View) this.e5[0].getParent()).setVisibility(8);
        this.g5 = A(frameLayout2, "썬루프", true);
        this.x4 = new w2(this);
        View[] viewArr = {(View) this.d5[0].getParent(), (View) this.f5[0].getParent()};
        View[] viewArr2 = {(View) this.e5[0].getParent(), (View) this.g5[0].getParent()};
        this.x4.addOnLayoutChangeListener(new ViewOnLayoutChangeListenerC0050m1(this, viewArr, viewArr2));
        viewArr[0].addOnLayoutChangeListener(new ViewOnLayoutChangeListenerC0054n1(this, viewArr, viewArr2));
        linearLayout2.addView(frameLayout, new LinearLayout.LayoutParams(0, -1, 1.0f));
        linearLayout2.addView(this.x4, new LinearLayout.LayoutParams(0, -1, 2.6f));
        linearLayout2.addView(frameLayout2, new LinearLayout.LayoutParams(0, -1, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams.topMargin = n0(6.0f);
        F.addView(linearLayout2, layoutParams);
        LinearLayout lampRow = new LinearLayout(this);
        lampRow.setGravity(17);
        String[] lampLabels = {"제동등", "후열선", "충전구"};
        this.lampPills = new TextView[3];
        for (int li = 0; li < 3; li++) {
            TextView lp = m2(11.0f, h7, true);
            lp.setText(lampLabels[li]);
            lp.setGravity(17);
            lp.setPadding(n0(4.0f), n0(3.0f), n0(4.0f), n0(3.0f));
            lp.setBackgroundDrawable(J1(j7, i7, 8));
            this.lampPills[li] = lp;
            LinearLayout.LayoutParams lpp = new LinearLayout.LayoutParams(0, -2, 1.0f);
            if (li > 0) lpp.leftMargin = n0(5.0f);
            lampRow.addView(lp, lpp);
        }
        LinearLayout.LayoutParams lrp = new LinearLayout.LayoutParams(-1, -2);
        lrp.topMargin = n0(6.0f);
        F.addView(lampRow, lrp);
        linearLayout.addView(F, D2(1.0f, 0));
        LinearLayout F2 = F();
        X(G(F2, "좌석 · 열선", 20));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        LinearLayout linearLayout4 = new LinearLayout(this);
        LinearLayout linearLayout5 = new LinearLayout(this);
        this.Y4 = new F2(this, this, 1, false, "운전석 열선");
        this.Z4 = new F2(this, this, 1, true, "조수석 열선");
        this.a5 = new F2(this, this, 2, false, "운전석 통풍");
        this.b5 = new F2(this, this, 2, true, "조수석 통풍");
        this.c5 = new F2(this, this, 3, false, "핸들 열선");
        linearLayout4.addView(this.Y4, D2(1.0f, 0));
        linearLayout4.addView(this.Z4, D2(1.0f, 8));
        linearLayout5.addView(this.a5, D2(1.0f, 0));
        linearLayout5.addView(this.b5, D2(1.0f, 8));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams3.topMargin = n0(8.0f);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, 0, 0.62f);
        layoutParams4.topMargin = n0(8.0f);
        linearLayout3.addView(linearLayout4, layoutParams2);
        linearLayout3.addView(linearLayout5, layoutParams3);
        linearLayout3.addView(this.c5, layoutParams4);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams5.topMargin = n0(10.0f);
        F2.addView(linearLayout3, layoutParams5);
        linearLayout.addView(F2, D2(1.0f, 12));
        this.f84a.post(new RunnableC0058o1(this));
        LinearLayout F3 = F();
        X(G(F3, "공조", 11));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setGravity(80);
        TextView m2 = m2(44.0f, f7, false);
        this.V4 = m2;
        m2.setIncludeFontPadding(false);
        linearLayout6.addView(this.V4);
        linearLayout6.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        TextView m22 = m2(14.0f, g7, false);
        this.W4 = m22;
        m22.setPadding(0, 0, 0, n0(6.0f));
        linearLayout6.addView(this.W4);
        ViewGroup.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        linearLayout6.setGravity(16);
        F3.addView(linearLayout6, layoutParams6);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setGravity(16);
        TextView m23 = m2(13.0f, g7, false);
        m23.setText("풍량");
        linearLayout7.addView(m23, new LinearLayout.LayoutParams(n0(44.0f), -2));
        x2 x2Var = new x2(this);
        this.w5 = x2Var;
        x2Var.c = m7;
        x2Var.d = (f7 & 16777215) | 520093696;
        x2Var.setPadding(0, n0(8.0f), 0, n0(4.0f));
        linearLayout7.addView(this.w5, new LinearLayout.LayoutParams(0, n0(34.0f), 1.0f));
        F3.addView(linearLayout7, t2(4));
        TextView m24 = m2(13.0f, g7, false);
        this.X4 = m24;
        m24.setSingleLine(true);
        this.X4.setEllipsize(TextUtils.TruncateAt.END);
        F3.addView(this.X4, t2(10));
        LinearLayout linearLayout8 = new LinearLayout(this);
        this.p5 = S(linearLayout8, 2, "자동", 0);
        this.r5 = S(linearLayout8, 6, "운전석만", 8);
        this.t5 = S(linearLayout8, 5, "앞유리", 8);
        this.u5 = S(linearLayout8, 8, "뒷유리", 8);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams7.topMargin = n0(12.0f);
        F3.addView(linearLayout8, layoutParams7);
        LinearLayout linearLayout9 = new LinearLayout(this);
        this.v5 = S(linearLayout9, 9, "끄기", 0);
        this.o5 = S(linearLayout9, 1, "냉방", 8);
        this.q5 = S(linearLayout9, 4, "내기 · 외기", 8);
        this.s5 = S(linearLayout9, 7, "공기청정", 8);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams8.topMargin = n0(8.0f);
        F3.addView(linearLayout9, layoutParams8);
        linearLayout.addView(F3, D2(1.0f, 12));
        return linearLayout;
    }

    View oInspect() {
        LinearLayout linearLayout = new LinearLayout(this);
        LinearLayout F1 = F();
        G(F1, "주행 안전 점검", 28);
        LinearLayout l1 = new LinearLayout(this);
        l1.setOrientation(1);
        this.h5 = O(l1, "타이어 공기압", false);
        this.m5 = O(l1, "주차 브레이크", false);
        this.n5 = O(l1, "안전벨트", false);
        this.l5 = O(l1, "경고등", true);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        lp1.topMargin = n0(10.0f);
        F1.addView(l1, lp1);
        linearLayout.addView(F1, D2(1.0f, 0));

        LinearLayout F2 = F();
        G(F2, "소모품 · 전원 점검", 28);
        LinearLayout l2 = new LinearLayout(this);
        l2.setOrientation(1);
        this.i5 = O(l2, "램프", false);
        this.j5 = O(l2, "워셔액", false);
        this.k5 = O(l2, "보조 배터리", true);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        lp2.topMargin = n0(10.0f);
        F2.addView(l2, lp2);
        linearLayout.addView(F2, D2(1.0f, 14));
        return linearLayout;
    }

    View oEqTab() {
        final EqAudioManager eq = EqAudioManager.get(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);

        LinearLayout topCard = F();
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(0);
        topRow.setGravity(16);

        this.eqEnableBtn = new Button(this);
        this.eqEnableBtn.setTextSize(1, 13.0f);
        this.eqEnableBtn.setAllCaps(false);
        this.eqEnableBtn.setPadding(n0(14.0f), n0(7.0f), n0(14.0f), n0(7.0f));
        this.eqEnableBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eq.setEnabled(!eq.isEnabled());
                refreshEqUi();
            }
        });
        topRow.addView(this.eqEnableBtn, new LinearLayout.LayoutParams(-2, -2));

        this.eqAbBtn = new Button(this);
        this.eqAbBtn.setTextSize(1, 13.0f);
        this.eqAbBtn.setAllCaps(false);
        this.eqAbBtn.setPadding(n0(14.0f), n0(7.0f), n0(14.0f), n0(7.0f));
        this.eqAbBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eq.toggleAbBypass();
                refreshEqUi();
            }
        });
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(-2, -2);
        abLp.leftMargin = n0(8.0f);
        topRow.addView(this.eqAbBtn, abLp);

        this.eqAutoHeadBtn = new Button(this);
        this.eqAutoHeadBtn.setTextSize(1, 12.5f);
        this.eqAutoHeadBtn.setAllCaps(false);
        this.eqAutoHeadBtn.setPadding(n0(12.0f), n0(7.0f), n0(12.0f), n0(7.0f));
        this.eqAutoHeadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eq.setAutoHeadroom(!eq.isAutoHeadroom());
                refreshEqUi();
            }
        });
        LinearLayout.LayoutParams ahLp = new LinearLayout.LayoutParams(-2, -2);
        ahLp.leftMargin = n0(8.0f);
        topRow.addView(this.eqAutoHeadBtn, ahLp);

        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(1);
        infoCol.setPadding(n0(14.0f), 0, 0, 0);
        this.eqSummaryTv = m2(13.5f, f7, true);
        this.eqSummaryTv.setSingleLine(true);
        this.eqSummaryTv.setEllipsize(TextUtils.TruncateAt.END);
        this.eqBackendTv = m2(11.0f, h7, false);
        this.eqBackendTv.setSingleLine(true);
        this.eqBackendTv.setEllipsize(TextUtils.TruncateAt.END);
        infoCol.addView(this.eqSummaryTv);
        infoCol.addView(this.eqBackendTv);
        topRow.addView(infoCol, new LinearLayout.LayoutParams(0, -2, 1.0f));
        topCard.addView(topRow);

        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(0);
        for (int p = 0; p < EqAudioManager.PRESET_NAMES.length; p++) {
            final int pIdx = p;
            Button pb = new Button(this);
            pb.setText(EqAudioManager.PRESET_NAMES[p]);
            pb.setTextSize(1, 12.0f);
            pb.setAllCaps(false);
            pb.setPadding(n0(6.0f), n0(6.0f), n0(6.0f), n0(6.0f));
            pb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    eq.selectPreset(pIdx);
                    refreshEqUi();
                }
            });
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, n0(34.0f), 1.0f);
            if (p > 0) plp.leftMargin = n0(6.0f);
            presetRow.addView(pb, plp);
            this.eqPresetBtns[p] = pb;
        }
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(-1, -2);
        prLp.topMargin = n0(8.0f);
        topCard.addView(presetRow, prLp);
        root.addView(topCard, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout midRow = new LinearLayout(this);
        midRow.setOrientation(0);
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        midLp.topMargin = n0(8.0f);

        LinearLayout leftCard = F();
        this.eqCurveView = new EqCurveView(this);
        leftCard.addView(this.eqCurveView, new LinearLayout.LayoutParams(-1, n0(118.0f)));

        LinearLayout bandGrid = new LinearLayout(this);
        bandGrid.setOrientation(0);
        for (int b = 0; b < EqAudioManager.BAND_COUNT; b++) {
            final int bandIdx = b;
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(1);
            col.setGravity(1);
            col.setPadding(n0(2.0f), n0(4.0f), n0(2.0f), n0(2.0f));
            TextView tvLbl = m2(11.0f, g7, true);
            tvLbl.setText(EqAudioManager.BAND_LABELS[b]);
            tvLbl.setGravity(17);
            col.addView(tvLbl);

            TextView tvVal = m2(11.0f, m7, true);
            tvVal.setGravity(17);
            this.eqBandVals[b] = tvVal;
            col.addView(tvVal);

            SeekBar sb = new SeekBar(this);
            sb.setMax(48);
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float db = (progress - 24) * 0.5f;
                        eq.setBandDb(bandIdx, db);
                        refreshEqUi();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
            this.eqBandBars[b] = sb;
            col.addView(sb, new LinearLayout.LayoutParams(-1, -2));

            Button plusBtn = new Button(this);
            plusBtn.setText("+");
            plusBtn.setTextSize(1, 13.0f);
            plusBtn.setTextColor(f7);
            plusBtn.setBackgroundDrawable(J1(j7, i7, 6));
            plusBtn.setPadding(0, 0, 0, 0);
            plusBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    float[] cur = eq.getBandsCopy();
                    eq.setBandDb(bandIdx, cur[bandIdx] + 0.5f);
                    refreshEqUi();
                }
            });
            col.addView(plusBtn, new LinearLayout.LayoutParams(-1, n0(28.0f)));

            Button minusBtn = new Button(this);
            minusBtn.setText("−");
            minusBtn.setTextSize(1, 13.0f);
            minusBtn.setTextColor(f7);
            minusBtn.setBackgroundDrawable(J1(j7, i7, 6));
            minusBtn.setPadding(0, 0, 0, 0);
            minusBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    float[] cur = eq.getBandsCopy();
                    eq.setBandDb(bandIdx, cur[bandIdx] - 0.5f);
                    refreshEqUi();
                }
            });
            LinearLayout.LayoutParams mblp = new LinearLayout.LayoutParams(-1, n0(28.0f));
            mblp.topMargin = n0(3.0f);
            col.addView(minusBtn, mblp);

            bandGrid.addView(col, new LinearLayout.LayoutParams(0, -1, 1.0f));
        }
        LinearLayout.LayoutParams bgLp = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        bgLp.topMargin = n0(6.0f);
        leftCard.addView(bandGrid, bgLp);
        midRow.addView(leftCard, new LinearLayout.LayoutParams(0, -1, 2.5f));

        LinearLayout rightCard = F();
        d1(rightCard, "프리앰프 · 음장 보정");

        this.eqPreampValTv = a1(rightCard, "프리앰프 (Preamp)");
        this.eqPreampBar = new SeekBar(this);
        this.eqPreampBar.setMax(36);
        this.eqPreampBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    eq.setUserPreampDb((progress - 24) * 0.5f);
                    refreshEqUi();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        rightCard.addView(this.eqPreampBar, t2(2));

        this.eqBassValTv = a1(rightCard, "저음 보강 (Bass Boost)");
        this.eqBassBar = new SeekBar(this);
        this.eqBassBar.setMax(100);
        this.eqBassBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    eq.setBassBoostPct(progress);
                    refreshEqUi();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        rightCard.addView(this.eqBassBar, t2(2));

        this.eqSpatialValTv = a1(rightCard, "입체 음장 (Spatializer)");
        this.eqSpatialBar = new SeekBar(this);
        this.eqSpatialBar.setMax(100);
        this.eqSpatialBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    eq.setSpatialPct(progress);
                    refreshEqUi();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        rightCard.addView(this.eqSpatialBar, t2(2));

        this.eqLoudValTv = a1(rightCard, "저음량 라우드니스");
        this.eqLoudBar = new SeekBar(this);
        this.eqLoudBar.setMax(100);
        this.eqLoudBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    eq.setLoudnessPct(progress);
                    refreshEqUi();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        rightCard.addView(this.eqLoudBar, t2(2));

        rightCard.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        t0(rightCard, "Gen5W-EQ-Engine / Seltos Suite 설계 반영\n· 순정 mediaserver 재시작 없이 안전 적용\n· 후방카메라 전환과 충돌 없음\n· '캐스퍼 6스피커'는 250Hz 도어 공진 억제 + 중고역 보정", 11.5f, h7, false, 6);

        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, -1, 1.0f);
        rLp.leftMargin = n0(10.0f);
        midRow.addView(rightCard, rLp);
        root.addView(midRow, midLp);

        refreshEqUi();
        return root;
    }

    void refreshEqUi() {
        if (this.eqPage == null) {
            return;
        }
        EqAudioManager eq = EqAudioManager.get(this);
        boolean on = eq.isEnabled();
        boolean bypass = eq.isAbBypassFlat();
        boolean active = on && !bypass;
        if (this.eqEnableBtn != null) {
            this.eqEnableBtn.setText(on ? "EQ: ON" : "EQ: OFF");
            this.eqEnableBtn.setTextColor(on ? d7 : g7);
            this.eqEnableBtn.setBackgroundDrawable(J1(on ? l7 : j7, on ? l7 : i7, 8));
        }
        if (this.eqAbBtn != null) {
            this.eqAbBtn.setText(bypass ? "A/B: 순정 비교 중" : "A/B: 보정 듣기");
            this.eqAbBtn.setTextColor(bypass ? d7 : f7);
            this.eqAbBtn.setBackgroundDrawable(J1(bypass ? n7 : j7, bypass ? n7 : i7, 8));
        }
        if (this.eqAutoHeadBtn != null) {
            boolean ah = eq.isAutoHeadroom();
            this.eqAutoHeadBtn.setText(ah ? "클리핑 방지: ON" : "클리핑 방지: OFF");
            this.eqAutoHeadBtn.setTextColor(ah ? m7 : g7);
            this.eqAutoHeadBtn.setBackgroundDrawable(J1(j7, ah ? m7 : i7, 8));
        }
        if (this.eqSummaryTv != null) {
            this.eqSummaryTv.setText(eq.getSummaryText());
        }
        if (this.eqBackendTv != null) {
            this.eqBackendTv.setText(eq.getBackendStatus());
        }
        int pIdx = eq.getPresetIndex();
        for (int i = 0; i < this.eqPresetBtns.length; i++) {
            Button b = this.eqPresetBtns[i];
            if (b != null) {
                boolean sel = (i == pIdx) && !bypass;
                b.setTextColor(sel ? d7 : f7);
                b.setBackgroundDrawable(J1(sel ? m7 : j7, sel ? m7 : i7, 8));
            }
        }
        float[] bands = eq.getBandsCopy();
        for (int b = 0; b < EqAudioManager.BAND_COUNT; b++) {
            if (this.eqBandVals[b] != null) {
                this.eqBandVals[b].setText(String.format(Locale.US, "%+.1f", Float.valueOf(bands[b])));
                this.eqBandVals[b].setTextColor(active ? (bands[b] > 0.05f ? m7 : bands[b] < -0.05f ? n7 : f7) : h7);
            }
            if (this.eqBandBars[b] != null) {
                this.eqBandBars[b].setProgress(Math.round(bands[b] * 2f) + 24);
            }
        }
        float userPre = eq.getUserPreampDb();
        float effPre = eq.getEffectivePreampDb();
        if (this.eqPreampValTv != null) {
            this.eqPreampValTv.setText(String.format(Locale.US, "%+.1f dB (실제 %+.1f)", Float.valueOf(userPre), Float.valueOf(effPre)));
        }
        if (this.eqPreampBar != null) {
            this.eqPreampBar.setProgress(Math.round(userPre * 2f) + 24);
        }
        if (this.eqBassValTv != null) {
            this.eqBassValTv.setText(eq.getBassBoostPct() + "%");
        }
        if (this.eqBassBar != null) {
            this.eqBassBar.setProgress(eq.getBassBoostPct());
        }
        if (this.eqSpatialValTv != null) {
            this.eqSpatialValTv.setText(eq.getSpatialPct() + "%");
        }
        if (this.eqSpatialBar != null) {
            this.eqSpatialBar.setProgress(eq.getSpatialPct());
        }
        if (this.eqLoudValTv != null) {
            this.eqLoudValTv.setText(eq.getLoudnessPct() + "%");
        }
        if (this.eqLoudBar != null) {
            this.eqLoudBar.setProgress(eq.getLoudnessPct());
        }
        if (this.eqCurveView != null) {
            this.eqCurveView.setCurve(bands, active, effPre);
        }
    }

    View oDrivingLog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);

        LinearLayout ctrlCard = F();
        LinearLayout ctrlRow = new LinearLayout(this);
        ctrlRow.setOrientation(0);
        ctrlRow.setGravity(16);

        this.logToggleBtn = new Button(this);
        this.logToggleBtn.setTextSize(1, 13.0f);
        this.logToggleBtn.setAllCaps(false);
        this.logToggleBtn.setPadding(n0(14.0f), n0(8.0f), n0(14.0f), n0(8.0f));
        this.logToggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = !DrivingLogService.isEnabled(VehicleActivity.this);
                DrivingLogService.setEnabled(VehicleActivity.this, next);
                VehicleActivity.this.refreshDrivingLogUi();
            }
        });
        ctrlRow.addView(this.logToggleBtn, new LinearLayout.LayoutParams(-2, -2));

        this.logAlarmBtn = new Button(this);
        this.logAlarmBtn.setTextSize(1, 13.0f);
        this.logAlarmBtn.setAllCaps(false);
        this.logAlarmBtn.setPadding(n0(14.0f), n0(8.0f), n0(14.0f), n0(8.0f));
        this.logAlarmBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = !DrivingLogService.isGAlarmEnabled(VehicleActivity.this);
                DrivingLogService.setGAlarmEnabled(VehicleActivity.this, next);
                VehicleActivity.this.refreshDrivingLogUi();
            }
        });
        LinearLayout.LayoutParams lpAlarm = new LinearLayout.LayoutParams(-2, -2);
        lpAlarm.leftMargin = n0(8.0f);
        ctrlRow.addView(this.logAlarmBtn, lpAlarm);

        this.logThreshBtn = new Button(this);
        this.logThreshBtn.setTextSize(1, 13.0f);
        this.logThreshBtn.setAllCaps(false);
        this.logThreshBtn.setPadding(n0(12.0f), n0(8.0f), n0(12.0f), n0(8.0f));
        this.logThreshBtn.setTextColor(f7);
        this.logThreshBtn.setBackgroundDrawable(J1(j7, i7, 8));
        this.logThreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float cur = DrivingLogService.getGAlarmThreshold(VehicleActivity.this);
                float next = cur < 0.35f ? 0.40f : (cur < 0.45f ? 0.50f : (cur < 0.60f ? 0.65f : 0.30f));
                DrivingLogService.setGAlarmThreshold(VehicleActivity.this, next);
                VehicleActivity.this.refreshDrivingLogUi();
            }
        });
        LinearLayout.LayoutParams lpThresh = new LinearLayout.LayoutParams(-2, -2);
        lpThresh.leftMargin = n0(8.0f);
        ctrlRow.addView(this.logThreshBtn, lpThresh);

        ctrlRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));

        Button clearAllBtn = new Button(this);
        clearAllBtn.setText("전체 삭제");
        clearAllBtn.setTextSize(1, 13.0f);
        clearAllBtn.setAllCaps(false);
        clearAllBtn.setTextColor(n7);
        clearAllBtn.setBackgroundDrawable(J1(j7, n7, 8));
        clearAllBtn.setPadding(n0(14.0f), n0(8.0f), n0(14.0f), n0(8.0f));
        clearAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(VehicleActivity.this)
                        .setTitle("드라이빙 로그 전체 삭제")
                        .setMessage("저장된 모든 주행·충전 기록과 텔레메트리 파일을 삭제할까요?")
                        .setPositiveButton("삭제", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int w) {
                                DrivingLogStore.clearAll(VehicleActivity.this);
                                VehicleActivity.this.refreshDrivingLogUi();
                            }
                        })
                        .setNegativeButton("취소", null)
                        .show();
            }
        });
        ctrlRow.addView(clearAllBtn, new LinearLayout.LayoutParams(-2, -2));
        ctrlCard.addView(ctrlRow);
        root.addView(ctrlCard, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout sumCard = F();
        LinearLayout sumTop = new LinearLayout(this);
        sumTop.setOrientation(0);
        sumTop.setGravity(16);

        final int[] daysArr = {0, 7, 30, -1};
        final String[] periodLabels = {"오늘", "7일", "30일", "전체"};
        for (int i = 0; i < 4; i++) {
            final int dVal = daysArr[i];
            Button pb = new Button(this);
            pb.setText(periodLabels[i]);
            pb.setTextSize(1, 12.0f);
            pb.setAllCaps(false);
            pb.setPadding(n0(12.0f), n0(6.0f), n0(12.0f), n0(6.0f));
            pb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    VehicleActivity.this.logPeriodDays = dVal;
                    VehicleActivity.this.refreshDrivingLogUi();
                }
            });
            LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lpP.leftMargin = n0(6.0f);
            sumTop.addView(pb, lpP);
            this.logPeriodBtns[i] = pb;
        }
        sumTop.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        this.logSummaryEff = m2(18.0f, m7, true);
        this.logSummaryEff.setText("누적 전비 —");
        sumTop.addView(this.logSummaryEff);
        sumCard.addView(sumTop);

        this.logSummaryDetail = m2(12.0f, g7, false);
        this.logSummaryDetail.setText("기록을 불러오는 중...");
        LinearLayout.LayoutParams lpDet = new LinearLayout.LayoutParams(-1, -2);
        lpDet.topMargin = n0(6.0f);
        sumCard.addView(this.logSummaryDetail, lpDet);

        LinearLayout.LayoutParams lpSumCard = new LinearLayout.LayoutParams(-1, -2);
        lpSumCard.topMargin = n0(10.0f);
        root.addView(sumCard, lpSumCard);

        LinearLayout listCard = F();
        ScrollView sv = new ScrollView(this);
        this.logListContainer = new LinearLayout(this);
        this.logListContainer.setOrientation(1);
        sv.addView(this.logListContainer, new ViewGroup.LayoutParams(-1, -2));
        listCard.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1.0f));

        LinearLayout.LayoutParams lpListCard = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        lpListCard.topMargin = n0(10.0f);
        root.addView(listCard, lpListCard);

        return root;
    }

    void refreshDrivingLogUi() {
        if (this.logListContainer == null) {
            return;
        }
        boolean enabled = DrivingLogService.isEnabled(this);
        this.logToggleBtn.setText(enabled ? "기록: ON (7일 보관)" : "기록: OFF");
        this.logToggleBtn.setTextColor(enabled ? l7 : g7);
        this.logToggleBtn.setBackgroundDrawable(J1(j7, enabled ? l7 : i7, 8));

        boolean alarmOn = DrivingLogService.isGAlarmEnabled(this);
        this.logAlarmBtn.setText(alarmOn ? "급가감속 경고: ON" : "급가감속 경고: OFF");
        this.logAlarmBtn.setTextColor(alarmOn ? n7 : g7);
        this.logAlarmBtn.setBackgroundDrawable(J1(j7, alarmOn ? n7 : i7, 8));

        float thresh = DrivingLogService.getGAlarmThreshold(this);
        this.logThreshBtn.setText(String.format(Locale.US, "기준 %.2fG", Float.valueOf(thresh)));

        int[] daysArr = {0, 7, 30, -1};
        for (int i = 0; i < 4; i++) {
            boolean sel = (this.logPeriodDays == daysArr[i]);
            this.logPeriodBtns[i].setTextColor(sel ? d7 : f7);
            this.logPeriodBtns[i].setBackgroundDrawable(J1(sel ? m7 : j7, sel ? m7 : i7, 8));
        }

        List<DrivingLogStore.SessionRecord> all = DrivingLogStore.loadSessions(this);
        DrivingLogStore.PeriodStats st = DrivingLogStore.computePeriodStats(all, this.logPeriodDays);
        double cumEff = st.cumulativeEfficiency();
        this.logSummaryEff.setText(cumEff > 0.01 ? String.format(Locale.US, "누적 전비 %.1f km/kWh", Double.valueOf(cumEff)) : "누적 전비 —");
        this.logSummaryDetail.setText(String.format(Locale.US,
                "주행 %d회 · %.1f km · 소비 %.1f kWh · 회생 %.1f kWh   |   충전 %d회 (+%.1f kWh)",
                Integer.valueOf(st.tripCount), Double.valueOf(st.totalKm), Double.valueOf(st.totalUsedKwh),
                Double.valueOf(st.totalRegenKwh), Integer.valueOf(st.chargeCount), Double.valueOf(st.totalChargedKwh)));

        this.logListContainer.removeAllViews();
        long minMs = 0L;
        if (this.logPeriodDays == 0) {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            minMs = cal.getTimeInMillis();
        } else if (this.logPeriodDays > 0) {
            minMs = System.currentTimeMillis() - (this.logPeriodDays * 86400000L);
        }

        int shown = 0;
        for (final DrivingLogStore.SessionRecord rec : all) {
            if (minMs > 0 && rec.startMs < minMs) {
                continue;
            }
            shown++;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(0);
            row.setGravity(16);
            row.setPadding(n0(12.0f), n0(10.0f), n0(12.0f), n0(10.0f));
            row.setBackgroundDrawable(J1(j7, i7, 10));

            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(1);
            TextView tvTitle = m2(15.0f, "charge".equals(rec.type) ? l7 : f7, true);
            tvTitle.setText(rec.titleText());
            infoCol.addView(tvTitle);
            if (DrivingLogStore.isCoordString(rec.startLoc) || DrivingLogStore.isCoordString(rec.endLoc)) {
                final TextView titleRef = tvTitle;
                DrivingLogStore.resolveSessionCoordsAsync(this, rec, new Runnable() {
                    @Override
                    public void run() {
                        VehicleActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                titleRef.setText(rec.titleText());
                            }
                        });
                    }
                });
            }

            TextView tvSub = m2(12.0f, g7, false);
            long mins = Math.max(1L, rec.durationSec / 60L);
            int sSoc = rec.startSoc > 100 ? Math.round(rec.startSoc / 2.0f) : rec.startSoc;
            int eSoc = rec.endSoc > 100 ? Math.round(rec.endSoc / 2.0f) : rec.endSoc;
            if ("charge".equals(rec.type)) {
                tvSub.setText(String.format(Locale.US, "SOC %d%% → %d%% · +%.1f kWh · 최대 %.1f kW · %d분",
                        Integer.valueOf(sSoc), Integer.valueOf(eSoc),
                        Double.valueOf(rec.addedKwh), Double.valueOf(rec.maxPowerKw), Long.valueOf(mins)));
            } else {
                double eff = rec.efficiencyKmKwh();
                String effStr = eff > 0.01 ? String.format(Locale.US, "%.1f km/kWh", Double.valueOf(eff)) : "—";
                tvSub.setText(String.format(Locale.US, "%.1f km · %d분 · %s · 최고 %d km/h · 가감속 +%.2fG / -%.2fG",
                        Double.valueOf(rec.distanceKm), Long.valueOf(mins), effStr,
                        Integer.valueOf(rec.maxSpeedKmh), Double.valueOf(rec.maxAccelG), Double.valueOf(rec.maxDecelG)));
            }
            LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(-1, -2);
            lpSub.topMargin = n0(3.0f);
            infoCol.addView(tvSub, lpSub);

            infoCol.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    VehicleActivity.this.showDrivingLogDetail(rec);
                }
            });
            row.addView(infoCol, new LinearLayout.LayoutParams(0, -2, 1.0f));

            Button delBtn = new Button(this);
            delBtn.setText("삭제");
            delBtn.setTextSize(1, 12.0f);
            delBtn.setAllCaps(false);
            delBtn.setTextColor(n7);
            delBtn.setBackgroundDrawable(J1(j7, i7, 8));
            delBtn.setPadding(n0(12.0f), n0(6.0f), n0(12.0f), n0(6.0f));
            delBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(VehicleActivity.this)
                            .setTitle("기록 삭제")
                            .setMessage(rec.titleText() + "\n이 기록을 삭제할까요?")
                            .setPositiveButton("삭제", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d, int w) {
                                    DrivingLogStore.deleteSession(VehicleActivity.this, rec.id);
                                    VehicleActivity.this.refreshDrivingLogUi();
                                }
                            })
                            .setNegativeButton("취소", null)
                            .show();
                }
            });
            LinearLayout.LayoutParams lpDel = new LinearLayout.LayoutParams(-2, -2);
            lpDel.leftMargin = n0(10.0f);
            row.addView(delBtn, lpDel);

            LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(-1, -2);
            if (shown > 1) lpRow.topMargin = n0(8.0f);
            this.logListContainer.addView(row, lpRow);
        }

        if (shown == 0) {
            TextView empty = m2(14.0f, h7, false);
            empty.setText("선택한 기간에 저장된 주행·충전 기록이 없습니다.\n주행(또는 충전)이 종료되면 자동으로 기록됩니다.");
            empty.setPadding(n0(12.0f), n0(24.0f), n0(12.0f), n0(24.0f));
            this.logListContainer.addView(empty);
        }
    }

    void showDrivingLogDetail(final DrivingLogStore.SessionRecord rec) {
        final android.app.Dialog dlg = new android.app.Dialog(this);
        dlg.requestWindowFeature(1);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        }

        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int dlgW = (int) (dm.widthPixels * 0.94f);
        int dlgH = (int) (dm.heightPixels * 0.88f);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(0);
        root.setPadding(n0(14.0f), n0(12.0f), n0(14.0f), n0(12.0f));
        root.setBackgroundDrawable(J1(e7, i7, 16));

        // --- Left Pane: Text Summary + Peak Event Jump List + Actions ---
        LinearLayout leftPane = new LinearLayout(this);
        leftPane.setOrientation(1);
        leftPane.setPadding(n0(12.0f), n0(10.0f), n0(12.0f), n0(10.0f));
        leftPane.setBackgroundDrawable(J1(j7, i7, 12));

        final TextView tvTitle = m2(15.5f, f7, true);
        tvTitle.setSingleLine(false);
        tvTitle.setMaxLines(2);
        tvTitle.setText(rec.titleText());
        leftPane.addView(tvTitle);

        ScrollView textScroll = new ScrollView(this);
        LinearLayout leftContent = new LinearLayout(this);
        leftContent.setOrientation(1);

        final TextView tvBody = m2(12.5f, g7, false);
        tvBody.setSingleLine(false);
        tvBody.setMaxLines(30);
        tvBody.setLineSpacing(0.0f, 1.25f);
        leftContent.addView(tvBody, new LinearLayout.LayoutParams(-1, -2));

        final LinearLayout peaksBox = new LinearLayout(this);
        peaksBox.setOrientation(1);
        LinearLayout.LayoutParams lpPeaksBox = new LinearLayout.LayoutParams(-1, -2);
        lpPeaksBox.topMargin = n0(10.0f);
        leftContent.addView(peaksBox, lpPeaksBox);

        textScroll.addView(leftContent);
        LinearLayout.LayoutParams lpScroll = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        lpScroll.topMargin = n0(8.0f);
        leftPane.addView(textScroll, lpScroll);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(0);
        LinearLayout.LayoutParams lpBtnRow = new LinearLayout.LayoutParams(-1, -2);
        lpBtnRow.topMargin = n0(8.0f);

        Button btnDel = new Button(this);
        btnDel.setText("이 기록 삭제");
        btnDel.setTextSize(1, 12.0f);
        btnDel.setAllCaps(false);
        btnDel.setTextColor(n7);
        btnDel.setBackgroundDrawable(J1(d7, i7, 8));
        btnDel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DrivingLogStore.deleteSession(VehicleActivity.this, rec.id);
                VehicleActivity.this.refreshDrivingLogUi();
                dlg.dismiss();
            }
        });
        btnRow.addView(btnDel, new LinearLayout.LayoutParams(0, n0(36.0f), 1.0f));

        Button btnClose = new Button(this);
        btnClose.setText("닫기");
        btnClose.setTextSize(1, 12.5f);
        btnClose.setAllCaps(false);
        btnClose.setTextColor(f7);
        btnClose.setBackgroundDrawable(J1(m7, m7, 8));
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dlg.dismiss();
            }
        });
        LinearLayout.LayoutParams lpClose = new LinearLayout.LayoutParams(0, n0(36.0f), 1.0f);
        lpClose.leftMargin = n0(8.0f);
        btnRow.addView(btnClose, lpClose);
        leftPane.addView(btnRow, lpBtnRow);

        root.addView(leftPane, new LinearLayout.LayoutParams(0, -1, 0.34f));

        // --- Right Pane: Synchronized 3-Pane Telemetry Graph ---
        LinearLayout rightPane = new LinearLayout(this);
        rightPane.setOrientation(1);
        rightPane.setPadding(n0(12.0f), n0(10.0f), n0(12.0f), n0(10.0f));
        rightPane.setBackgroundDrawable(J1(j7, i7, 12));
        LinearLayout.LayoutParams lpRight = new LinearLayout.LayoutParams(0, -1, 0.66f);
        lpRight.leftMargin = n0(10.0f);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(0);
        toolbar.setGravity(16);

        final TextView tvRange = m2(12.5f, f7, true);
        tvRange.setText("블랙박스 텔레메트리");
        toolbar.addView(tvRange, new LinearLayout.LayoutParams(0, -2, 1.0f));

        final TelemetryTimelineView graphView = new TelemetryTimelineView(this);

        Button btnReset = new Button(this);
        btnReset.setText("전체");
        btnReset.setTextSize(1, 11.5f);
        btnReset.setAllCaps(false);
        btnReset.setTextColor(f7);
        btnReset.setBackgroundDrawable(J1(d7, i7, 7));
        btnReset.setPadding(n0(10.0f), 0, n0(10.0f), 0);
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                graphView.resetZoom();
            }
        });
        toolbar.addView(btnReset, new LinearLayout.LayoutParams(-2, n0(30.0f)));

        Button btnOut = new Button(this);
        btnOut.setText("－");
        btnOut.setTextSize(1, 13.0f);
        btnOut.setTextColor(f7);
        btnOut.setBackgroundDrawable(J1(d7, i7, 7));
        btnOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                graphView.zoomBy(0.65f);
            }
        });
        LinearLayout.LayoutParams lpZoomBtn = new LinearLayout.LayoutParams(n0(36.0f), n0(30.0f));
        lpZoomBtn.leftMargin = n0(6.0f);
        toolbar.addView(btnOut, lpZoomBtn);

        Button btnIn = new Button(this);
        btnIn.setText("＋");
        btnIn.setTextSize(1, 13.0f);
        btnIn.setTextColor(f7);
        btnIn.setBackgroundDrawable(J1(d7, i7, 7));
        btnIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                graphView.zoomBy(1.55f);
            }
        });
        toolbar.addView(btnIn, lpZoomBtn);
        rightPane.addView(toolbar, new LinearLayout.LayoutParams(-1, -2));

        final TextView tvCursor = m2(11.5f, h7, false);
        tvCursor.setText("그래프 터치: 시점 수치 확인  ·  드래그: 이동  ·  두 손가락 / [＋][－]: 확대·축소");
        LinearLayout.LayoutParams lpCursor = new LinearLayout.LayoutParams(-1, -2);
        lpCursor.topMargin = n0(4.0f);
        lpCursor.bottomMargin = n0(6.0f);
        rightPane.addView(tvCursor, lpCursor);

        rightPane.addView(graphView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        root.addView(rightPane, lpRight);

        // Build text summary helper
        final double thr = DrivingLogService.getGAlarmThreshold(this);
        final Runnable updateSummary = new Runnable() {
            @Override
            public void run() {
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA);
                StringBuilder sb = new StringBuilder();
                sb.append("시작: ").append(fmt.format(new Date(rec.startMs))).append('\n');
                sb.append("종료: ").append(fmt.format(new Date(rec.endMs > 0 ? rec.endMs : rec.startMs))).append('\n');
                if (rec.startLoc != null && rec.startLoc.length() > 0) {
                    sb.append("출발: ").append(rec.startLoc).append('\n');
                }
                if (rec.endLoc != null && rec.endLoc.length() > 0) {
                    sb.append("도착: ").append(rec.endLoc).append('\n');
                }
                sb.append("소요: ").append(Math.max(0L, rec.durationSec / 60L)).append("분 ")
                  .append(rec.durationSec % 60L).append("초\n");
                int sSoc = rec.startSoc > 100 ? Math.round(rec.startSoc / 2.0f) : rec.startSoc;
                int eSoc = rec.endSoc > 100 ? Math.round(rec.endSoc / 2.0f) : rec.endSoc;
                if ("charge".equals(rec.type)) {
                    sb.append("방식: ").append(rec.chargeMode).append('\n');
                    sb.append("SOC: ").append(sSoc).append("% → ").append(eSoc).append("%\n");
                    sb.append(String.format(Locale.US, "충전량: +%.2f kWh\n", Double.valueOf(rec.addedKwh)));
                    sb.append(String.format(Locale.US, "최고 출력: %.1f kW", Double.valueOf(rec.maxPowerKw)));
                } else {
                    double eff = rec.efficiencyKmKwh();
                    sb.append(String.format(Locale.US, "거리: %.2f km\n", Double.valueOf(rec.distanceKm)));
                    sb.append(String.format(Locale.US, "전비: %s\n", eff > 0.01 ? String.format(Locale.US, "%.2f km/kWh", Double.valueOf(eff)) : "—"));
                    sb.append(String.format(Locale.US, "소비 / 회생: %.2f / %.2f kWh\n",
                            Double.valueOf(rec.usedKwh), Double.valueOf(rec.regenKwh)));
                    sb.append("SOC: ").append(sSoc).append("% → ").append(eSoc).append("%\n");
                    sb.append("최고 속도: ").append(rec.maxSpeedKmh).append(" km/h\n");
                    sb.append(String.format(Locale.US, "최대 가감속: +%.2fG / -%.2fG",
                            Double.valueOf(rec.maxAccelG), Double.valueOf(rec.maxDecelG)));
                }
                tvTitle.setText(rec.titleText());
                tvBody.setText(sb.toString());
            }
        };
        updateSummary.run();

        // Resolve coordinates if any legacy record still has raw lat,lon
        if (DrivingLogStore.isCoordString(rec.startLoc) || DrivingLogStore.isCoordString(rec.endLoc)) {
            DrivingLogStore.resolveSessionCoordsAsync(this, rec, new Runnable() {
                @Override
                public void run() {
                    VehicleActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            updateSummary.run();
                            VehicleActivity.this.refreshDrivingLogUi();
                        }
                    });
                }
            });
        }

        // Load telemetry series on background thread
        if (!"charge".equals(rec.type) && rec.telemetryFile != null && rec.telemetryFile.length() > 0) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    final DrivingLogStore.TelemetrySeries series =
                            DrivingLogStore.readTelemetrySeries(VehicleActivity.this, rec.telemetryFile, thr);
                    VehicleActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            graphView.setData(series, (float) thr, new TelemetryTimelineView.OnViewStateListener() {
                                @Override
                                public void onViewChanged(float startSec, float endSec, float zoom) {
                                    tvRange.setText(String.format(Locale.US, "%s ~ %s (%.1fx · %d샘플)",
                                            TelemetryTimelineView.formatTimeLabel(series, startSec, true),
                                            TelemetryTimelineView.formatTimeLabel(series, endSec, false),
                                            Float.valueOf(zoom),
                                            Integer.valueOf(series.totalRows)));
                                }

                                @Override
                                public void onCursorChanged(int sampleIdx, float timeSec, float spd, float pedal, float brake, float longg) {
                                    tvCursor.setText(String.format(Locale.US,
                                            "[%s]  속도 %.0f km/h  ·  가속페달 %.0f%%  ·  브레이크 %.1f bar  ·  전후G %+.2fG",
                                            TelemetryTimelineView.formatTimeLabel(series, timeSec, true),
                                            Float.valueOf(spd), Float.valueOf(pedal),
                                            Float.valueOf(brake), Float.valueOf(longg)));
                                }
                            });

                            peaksBox.removeAllViews();
                            if (!series.peaks.isEmpty()) {
                                TextView pkHdr = m2(12.0f, h7, true);
                                pkHdr.setText("급가감속 피크 (누르면 이동)");
                                peaksBox.addView(pkHdr);
                                int limit = Math.min(8, series.peaks.size());
                                for (int i = 0; i < limit; i++) {
                                    final DrivingLogStore.PeakEvent pe = series.peaks.get(i);
                                    Button pkBtn = new Button(VehicleActivity.this);
                                    pkBtn.setText(String.format(Locale.US, "%s  ·  %s %+.2fG (%d km/h)",
                                            TelemetryTimelineView.formatTimeLabel(series, pe.timeSec, false),
                                            pe.isAccel ? "▲급가속" : "▼급감속",
                                            Float.valueOf(pe.longg),
                                            Integer.valueOf(pe.speedKmh)));
                                    pkBtn.setTextSize(1, 11.5f);
                                    pkBtn.setAllCaps(false);
                                    pkBtn.setGravity(19);
                                    pkBtn.setTextColor(pe.isAccel ? 0xFFFBBF24 : 0xFFFB7185);
                                    pkBtn.setBackgroundDrawable(J1(d7, i7, 7));
                                    pkBtn.setPadding(n0(8.0f), n0(4.0f), n0(8.0f), n0(4.0f));
                                    pkBtn.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            graphView.focusTime(pe.timeSec, 30.0f);
                                        }
                                    });
                                    LinearLayout.LayoutParams lpPk = new LinearLayout.LayoutParams(-1, n0(32.0f));
                                    lpPk.topMargin = n0(4.0f);
                                    peaksBox.addView(pkBtn, lpPk);
                                }
                            }
                        }
                    });
                }
            }, "evl-telemetry-load").start();
        } else {
            graphView.setData(null, (float) thr, null);
            tvRange.setText("충전 / 요약 기록 (텔레메트리 없음)");
            tvCursor.setText("주행 기록을 선택하면 속도·가속페달·브레이크·전후G 그래프가 표시됩니다.");
        }

        dlg.setContentView(root, new ViewGroup.LayoutParams(dlgW, dlgH));
        dlg.show();
    }

    void o1(int i) {
        String str;
        String sb;
        if (i < 0) {
            i = 0;
        }
        this.Y2 = i;
        boolean z = true;
        int max = Math.max(0, Math.min(AmbientService.f.length - 1, AmbientService.h(this).getInt("preset", 0)));
        if (AmbientService.sReverseOffActive) {
            this.L2.l(0xFF1E293B, 0.04f);
            this.M2.setText("후진 중  ·  엠비언트 소등");
            this.N2.setText("기어 R 해제 시 원래 밝기로 자동 복원됩니다");
            return;
        }
        if (n1("music")) {
            this.L2.l(AmbientService.sMusicPreviewColor, AmbientService.sMusicPreviewBright);
            boolean hyb = n1("music_hybrid");
            this.M2.setText("음악 연동  ·  " + AmbientService.sMusicSourceLabel + " · " + AmbientService.sMusicMoodLabel);
            this.N2.setText(hyb
                ? "하이브리드: 내부 오디오 우선 · 라디오 등 무신호 재생 시 마이크 보조"
                : "내부 오디오 전용: 외부 소음 영향 없이 재생 음악에만 반응");
            return;
        }
        if (n1("custom_play")) {
            SharedPreferences sp = AmbientService.h(this);
            int cMs = Math.max(500, Math.min(60000, sp.getInt("custom_ms", 3000)));
            String raw = sp.getString("custom_colors", "FF4D94,38BDF8,34D399");
            String[] parts = raw.split(",");
            int[] cols = new int[parts.length];
            int cnt = 0;
            for (int pi = 0; pi < parts.length; pi++) {
                String hex = parts[pi].trim().replace("#", "");
                if (hex.length() == 6) {
                    try {
                        cols[cnt++] = Integer.parseInt(hex, 16) | 0xFF000000;
                    } catch (Exception ignored) {
                    }
                }
            }
            if (cnt > 0) {
                int cIdx = (int) ((System.currentTimeMillis() / cMs) % cnt);
                this.L2.l(cols[cIdx], 0.92f);
            }
            this.M2.setText("커스텀 순환  ·  " + F0(cMs));
            this.N2.setText("선택한 " + cnt + "색을 " + F0(cMs) + "마다 교차 재생");
            return;
        }
        boolean n1 = n1("on");
        int c = AmbientService.c(i, this.X2);
        this.X2 = c;
        float f = AmbientService.h[max][c];
        int d = AmbientService.d(max, this.X2);
        if (d != -1) {
            d = AbstractC0024g.t(d) & 16777215;
        }
        this.L2.l(d == -1 ? -1583179 : (-16777216) | d, n1 ? f : 0.14f);
        TextView textView = this.M2;
        if (n1) {
            StringBuilder sb2 = new StringBuilder();
            str = i < 5 ? "정차" : (i + " km/h");
            sb2.append(str);
            sb2.append("  ·  밝기 ");
            sb2.append(Math.round(f * 100.0f));
            sb2.append("%");
            sb = sb2.toString();
        } else {
            sb = n1("rev_off") ? "수동 유지  ·  후진 소등 대기" : "꺼짐";
        }
        textView.setText(sb);
        this.N2.setText(!n1
            ? (n1("rev_off") ? "후진등(기어 R) 켜지면 자동으로 엠비언트를 끕니다" : "원하는 모드를 켜면 시동 시 자동으로 동작합니다")
            : (AmbientService.i[max] == null || A7 || AbstractC0024g.g())
                ? (AmbientService.f[max] + " · " + AmbientService.g[max] + (max == 2 ? " (고속 시 밝게)" : " (고속 시 감광)"))
                : "이 헤드유닛은 색 명령을 지원하지 않아 밝기만 바뀝니다");
    }

    TextView o2(LinearLayout linearLayout, String str, boolean z) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(z ? 0 : n0(14.0f), 0, n0(4.0f), 0);
        TextView m2 = m2(15.0f, g7, false);
        m2.setText(str);
        TextView m22 = m2(19.0f, f7, true);
        m22.setText("—");
        m22.setSingleLine(false);
        m22.setMaxLines(2);
        m22.setEllipsize(TextUtils.TruncateAt.END);
        m22.setLineSpacing(n0(2.0f), 1.0f);
        m22.setPadding(0, n0(2.0f), 0, 0);
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -1, 1.0f));
        if (z) {
            View view = new View(this);
            view.setBackgroundColor(i7);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(n0(1.0f), -1);
            layoutParams.topMargin = n0(10.0f);
            layoutParams.bottomMargin = n0(10.0f);
            linearLayout.addView(view, layoutParams);
        }
        return m22;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        char c;
        char c2;
        boolean z;
        float f;
        int i;
        int i2;
        int min;
        this.B2 = SystemClock.uptimeMillis();
        if (bundle == null && getIntent().getStringExtra("demo") != null && getIntent().getStringExtra("theme") != null) {
            casper.ev.open.app.M0.f(this, getIntent().getStringExtra("theme"));
        }
        casper.ev.open.app.M0.a(this);
        s7 = casper.ev.open.app.M0.o;
        E7 = n0(6.0f);
        F7 = (f7 & 16777215) | 603979776;
        this.C2 = casper.ev.open.app.M0.c;
        super.onCreate(bundle);
        boolean z2 = (getIntent() == null || getIntent().getStringExtra("demo") == null) ? false : true;
        A7 = z2;
        B7 = z2 ? getIntent().getStringExtra("demo") : "";
        boolean z3 = A7 && getIntent().getBooleanExtra("utilon", false);
        C7 = z3;
        if (z3) {
            c = 3;
            c2 = 2;
            getSharedPreferences("util", 0).edit().putLong("start", System.currentTimeMillis() - 7800000).putInt("soc0", 200).putLong("dis0", -1L).apply();
        } else {
            c = 3;
            c2 = 2;
        }
        if (!A7 && AmbientService.a(this)) {
            AmbientService.b(this);
        }
        if (!A7 && DrivingLogService.isEnabled(this)) {
            DrivingLogService.start(this);
        }
        if (!A7) {
            try {
                EqAudioManager.get(this);
            } catch (Throwable ignored) {
            }
        }
        FrameLayout frameLayout = new FrameLayout(this);
        C0059o2.sAssets = getAssets();
        this.bgDrawable = new C0059o2(casper.ev.open.app.M0.c, getResources().getDisplayMetrics().density);
        frameLayout.setBackgroundDrawable(this.bgDrawable);
        this.sparkleView = new AmbientSparkleView(this, casper.ev.open.app.M0.c);
        frameLayout.addView(this.sparkleView, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        this.j = G1("홈");
        this.h = G1("주행 정보");
        this.w4 = G1("차량 · 편의");
        this.i = G1("배터리 상세");
        this.a2 = G1("차박");
        this.b2 = G1("충전 모드");
        this.K2 = G1("앰비언트");
        this.eqTabBtn = G1("EQ");
        this.e4 = G1("주행 요약");
        this.p6 = G1("EV 설정");
        Button logBtn = G1("드라이빙 로그");
        Button G1 = G1("설정");
        Button G12 = G1("닫기");
        Button button = this.j;
        Button button2 = this.h;
        Button button3 = this.w4;
        Button button4 = this.i;
        Button button5 = this.a2;
        Button button6 = this.b2;
        Button button7 = this.K2;
        Button buttonEq = this.eqTabBtn;
        Button button8 = this.e4;
        Button button9 = this.p6;
        Button[] buttonArr = new Button[13];
        buttonArr[0] = button;
        buttonArr[1] = button2;
        buttonArr[c2] = button3;
        buttonArr[c] = button8;
        buttonArr[4] = button7;
        buttonArr[5] = buttonEq;
        buttonArr[6] = button9;
        buttonArr[7] = button6;
        buttonArr[8] = button5;
        buttonArr[9] = button4;
        buttonArr[10] = logBtn;
        buttonArr[11] = G1;
        buttonArr[12] = G12;
        int[] iArr = {1, 25, 2, 38, 30, 21, 15, 16, 6, 3, 38, 9, 14};
        for (int i3 = 0; i3 < 13; i3++) {
            buttonArr[i3].setTag(Integer.valueOf(iArr[i3]));
            buttonArr[i3].setId(i3 + 7000);
            Button button10 = buttonArr[i3];
            button10.setContentDescription(button10.getText());
            k2(buttonArr[i3], false);
        }
        this.A2 = buttonArr;
        G1.setOnClickListener(new ViewOnClickListenerC0038j1(this));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(n0(26.0f), n0(10.0f), n0(26.0f), n0(4.0f));
        boolean equals = casper.ev.open.app.M0.isTilesLayout();
        if (equals) {
            linearLayout2.setPadding(n0(26.0f), n0(4.0f), n0(26.0f), n0(6.0f));
        }
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        linearLayout.addView(m(buttonArr), new LinearLayout.LayoutParams(-1, n0(casper.ev.open.app.M0.isSplitLayout() ? 62.0f : casper.ev.open.app.M0.isCardsLayout() ? 54.0f : 72.0f)));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        boolean equals2 = casper.ev.open.app.M0.isSplitLayout();
        this.l = m2(equals2 ? 30.0f : equals ? 18.0f : 22.0f, f7, (equals2 || equals) ? false : true);
        TextView m2 = m2(16.0f, g7, false);
        this.m = m2;
        m2.setVisibility(8);
        TextView m22 = m2(15.0f, n7, false);
        this.S = m22;
        m22.setPadding(n0(18.0f), 0, n0(12.0f), 0);
        TextView textView = this.S;
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        textView.setEllipsize(truncateAt);
        this.n = m2(17.0f, f7, true);
        TextView m23 = m2(15.0f, g7, false);
        this.o = m23;
        m23.setPadding(n0(6.0f), 0, 0, 0);
        TextView m24 = m2(14.0f, h7, false);
        this.p = m24;
        m24.setPadding(n0(10.0f), 0, 0, 0);
        this.p.setMaxWidth(n0(360.0f));
        this.p.setEllipsize(truncateAt);
        TextView m25 = m2(15.0f, l7, true);
        this.u = m25;
        m25.setPadding(n0(18.0f), 0, n0(18.0f), 0);
        TextView m26 = m2(equals ? 19.0f : 24.0f, equals ? -9459984 : f7, true);
        this.m2 = m26;
        if (equals) {
            m26.setCompoundDrawables(W0(1, f7, 18), null, null, null);
            this.m2.setCompoundDrawablePadding(n0(12.0f));
            this.m2.setGravity(16);
            this.n.setTextSize(2, 15.0f);
            this.o.setTextSize(2, 14.0f);
            this.u.setTextSize(2, 14.0f);
            z = false;
            TextView m27 = m2(11.0f, g7, false);
            this.g3 = m27;
            m27.setText("▬▬   ▬   ▬");
        } else {
            z = false;
        }
        TextView m28 = m2(18.0f, g7, z);
        this.n2 = m28;
        m28.setVisibility(8);
        if (equals2) {
            TextView m29 = m2(18.0f, f7, true);
            this.g3 = m29;
            m29.setText("CASPER Electric");
            this.g3.setCompoundDrawables(W0(17, f7, 22), null, null, null);
            this.g3.setCompoundDrawablePadding(n0(14.0f));
            this.g3.setGravity(16);
            linearLayout3.addView(this.g3);
        }
        if (casper.ev.open.app.M0.c.equals("rivian")) {
            TextView m210 = m2(16.0f, f7, true);
            this.g3 = m210;
            m210.setText("CASPER Electric");
            this.g3.setCompoundDrawables(W0(2, f7, 20), null, null, null);
            this.g3.setCompoundDrawablePadding(n0(10.0f));
            this.g3.setGravity(16);
            this.g3.setPadding(n0(14.0f), n0(6.0f), n0(16.0f), n0(6.0f));
            this.g3.setBackgroundDrawable(J1(-420745487, 0, 18));
            linearLayout3.addView(this.g3);
        }
        if (equals) {
            linearLayout3.addView(this.g3);
        }
        linearLayout3.addView(this.m2);
        linearLayout3.addView(this.S, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(this.n);
        linearLayout3.addView(this.o);
        if (equals2) {
            linearLayout3.addView(this.p);
        }
        linearLayout3.addView(new View(this), new LinearLayout.LayoutParams(n0(18.0f), 1));
        linearLayout3.addView(this.l);
        linearLayout3.addView(this.m);
        linearLayout3.addView(this.n2);
        TextView themeBtn = m2(13.0f, m7, true);
        themeBtn.setText("테마");
        themeBtn.setGravity(17);
        themeBtn.setPadding(n0(12.0f), n0(4.0f), n0(12.0f), n0(4.0f));
        themeBtn.setBackgroundDrawable(J1((m7 & 0x00FFFFFF) | 0x22000000, (m7 & 0x00FFFFFF) | 0x66000000, 12));
        themeBtn.setClickable(true);
        themeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showThemePicker();
            }
        });
        LinearLayout.LayoutParams tbp = new LinearLayout.LayoutParams(-2, -2);
        tbp.leftMargin = n0(12.0f);
        linearLayout3.addView(themeBtn, tbp);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, n0(equals ? 40.0f : 46.0f)));
        this.Q3 = linearLayout3;
        if (equals) {
            View view = new View(this);
            view.setBackgroundColor(1090519039);
            f = 1.0f;
            i = -1;
            linearLayout2.addView(view, new LinearLayout.LayoutParams(-1, Math.max(1, (n0(1.0f) / 2) + 1)));
        } else {
            f = 1.0f;
            i = -1;
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, 0, f);
        layoutParams.topMargin = n0(12.0f);
        this.h3 = s();
        View N0 = casper.ev.open.app.M0.isCardsLayout() ? N0() : casper.ev.open.app.M0.isSplitLayout() ? O0() : equals ? R0() : casper.ev.open.app.M0.c.equals("rivian") ? S0() : Q0();
        this.g = N0;
        linearLayout2.addView(N0, layoutParams);
        if (OverlayDockService.isEnabled(this)) {
            frameLayout.setPadding(n0(70.0f), 0, 0, 0);
        }
        setContentView(frameLayout);
        if (getIntent() != null) {
            i2 = 0;
            if (getIntent().getBooleanExtra("battery", false)) {
                min = 9;
                frameLayout.getViewTreeObserver().addOnPreDrawListener(new I1(this, frameLayout, new RunnableC0088x1(this, linearLayout2, layoutParams, min)));
                this.j.setOnClickListener(new ViewOnClickListenerC0015d2(this));
                this.h.setOnClickListener(new ViewOnClickListenerC0043k2(this));
                this.w4.setOnClickListener(new ViewOnClickListenerC0047l2(this));
                this.i.setOnClickListener(new ViewOnClickListenerC0051m2(this));
                this.a2.setOnClickListener(new ViewOnClickListenerC0055n2(this));
                this.b2.setOnClickListener(new O0(this));
                this.K2.setOnClickListener(new P0(this));
                this.eqTabBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        VehicleActivity.this.Z1(5);
                    }
                });
                this.e4.setOnClickListener(new Q0(this));
                this.p6.setOnClickListener(new R0(this));
                logBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        VehicleActivity.this.Z1(10);
                    }
                });
                G12.setOnClickListener(new S0(this));
            }
        } else {
            i2 = 0;
        }
        min = (getIntent() == null || getIntent().getIntExtra("tab", i2) <= 0) ? 0 : Math.min(10, getIntent().getIntExtra("tab", i2));
        frameLayout.getViewTreeObserver().addOnPreDrawListener(new I1(this, frameLayout, new RunnableC0088x1(this, linearLayout2, layoutParams, min)));
        this.j.setOnClickListener(new ViewOnClickListenerC0015d2(this));
        this.h.setOnClickListener(new ViewOnClickListenerC0043k2(this));
        this.w4.setOnClickListener(new ViewOnClickListenerC0047l2(this));
        this.i.setOnClickListener(new ViewOnClickListenerC0051m2(this));
        this.a2.setOnClickListener(new ViewOnClickListenerC0055n2(this));
        this.b2.setOnClickListener(new O0(this));
        this.K2.setOnClickListener(new P0(this));
        this.eqTabBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                VehicleActivity.this.Z1(5);
            }
        });
        this.e4.setOnClickListener(new Q0(this));
        this.p6.setOnClickListener(new R0(this));
        logBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                VehicleActivity.this.Z1(10);
            }
        });
        G12.setOnClickListener(new S0(this));
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null) {
            int tab = intent.getBooleanExtra("battery", false) ? 9 : intent.getIntExtra("tab", -1);
            if (tab >= 0 && tab <= 10) {
                if (this.S6) {
                    Z1(tab);
                } else {
                    this.pendingNewTab = tab;
                }
            }
        }
    }

    @Override // android.app.Activity
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= 20 && this.bgDrawable != null) {
            this.bgDrawable.releaseCache();
        }
    }

    @Override // android.app.Activity
    public void onLowMemory() {
        super.onLowMemory();
        if (this.bgDrawable != null) {
            this.bgDrawable.releaseCache();
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        if (this.sparkleView != null) {
            this.sparkleView.setActive(false);
        }
        OverlayDockService.setLauncherForeground(false);
        e0(false);
        this.b = false;
        activeInstance = null;
        this.f84a.removeCallbacks(this.V6);
        this.f84a.removeCallbacks(this.speedTick);
        this.f84a.removeCallbacks(this.fastTick);
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.sparkleView != null) {
            this.sparkleView.setActive(true);
        }
        OverlayDockService.setLauncherForeground(true);
        OverlayDockService.start(this);
        e0(true);
        if (!A7) {
            try {
                sendBroadcast(new Intent("casper.ev.open.vehicle.CARPLAY_KEY").putExtra("key", "ask"));
            } catch (Throwable unused) {
            }
        }
        if (!casper.ev.open.app.M0.d(this).equals(this.C2)) {
            recreate();
            return;
        }
        this.b = true;
        activeInstance = this;
        if (!A7) {
            AbstractC0044l.b(this);
        }
        this.d = 0L;
        if (this.S6) {
            U1();
            this.f84a.removeCallbacks(this.V6);
            this.f84a.post(this.V6);
            this.f84a.removeCallbacks(this.speedTick);
            if (this.k == 0 || this.k == 1) {
                this.f84a.post(this.speedTick);
            }
            this.f84a.removeCallbacks(this.fastTick);
            if (this.k == 1 || this.k == 2 || this.k == 4) {
                this.f84a.post(this.fastTick);
            }
        }
    }

    View p() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout F = F();
        FrameLayout frameLayout = new FrameLayout(this);
        y2 y2Var = new y2(this);
        this.v2 = y2Var;
        frameLayout.addView(y2Var, new FrameLayout.LayoutParams(-1, -1));
        TextView m2 = m2(17.0f, g7, false);
        m2.setText("속도");
        m2.setSingleLine(true);
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        m2.setEllipsize(truncateAt);
        this.u0 = m2;
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2, 51);
        layoutParams.rightMargin = n0(64.0f);
        frameLayout.addView(m2, layoutParams);
        TextView m22 = m2(20.0f, d7, true);
        this.X = m22;
        m22.setPadding(n0(14.0f), n0(2.0f), n0(14.0f), n0(2.0f));
        frameLayout.addView(this.X, new FrameLayout.LayoutParams(-2, -2, 53));
        this.W = m2(16.0f, f7, false);
        TextView m23 = m2(16.0f, g7, true);
        this.y1 = m23;
        m23.setText("");
        this.y1.setGravity(17);
        this.y1.setSingleLine(true);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, -2, 81);
        layoutParams2.bottomMargin = n0(4.0f);
        frameLayout.addView(this.y1, layoutParams2);
        F.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        m0(F, 6);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        linearLayout3.setPadding(0, n0(8.0f), 0, 0);
        this.p1 = f2(linearLayout3, "주행 가능 거리", 1.0f, 0);
        TextView m24 = m2(12.0f, h7, false);
        this.z1 = m24;
        m24.setVisibility(8);
        ((LinearLayout) this.p1.getParent()).addView(this.z1);
        View view = new View(this);
        view.setBackgroundColor(i7);
        linearLayout3.addView(view, new LinearLayout.LayoutParams(n0(1.0f), n0(34.0f)));
        this.q1 = f2(linearLayout3, "누적 주행 거리", 1.0f, 14);
        F.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
        linearLayout2.addView(F, D2(1.0f, 0));
        LinearLayout F2 = F();
        X0(d1(F2, "이번 주행"), 25);
        this.v1 = m2(16.0f, f7, true);
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.x5 = e2(linearLayout4, "거리", 0);
        this.y5 = e2(linearLayout4, "주행 시간", 12);
        this.A5 = e2(linearLayout4, "전비 · km/kWh", 12);
        this.o1 = m2(16.0f, f7, true);
        F2.addView(linearLayout4, t2(12));
        TextView m25 = m2(12.0f, h7, false);
        this.z5 = m25;
        m25.setSingleLine(true);
        F2.addView(this.z5, t2(4));
        F2.addView(new View(this), E0());
        m0(F2, 0);
        TextView m26 = m2(14.0f, g7, false);
        m26.setText("에너지 사용");
        F2.addView(m26);
        this.J0 = new J2(this);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, n0(8.0f));
        layoutParams3.topMargin = n0(8.0f);
        F2.addView(this.J0, layoutParams3);
        TextView m27 = m2(12.0f, g7, false);
        this.K0 = m27;
        m27.setText("");
        this.K0.setSingleLine(true);
        this.K0.setEllipsize(truncateAt);
        this.K0.setPadding(0, n0(6.0f), 0, n0(4.0f));
        F2.addView(this.K0);
        this.h1 = a1(F2, "구동 / 회생");
        this.v0 = a1(F2, "공조 / 전장");
        this.tripSpeedGraphCompact = new SpeedGraphView(this);
        LinearLayout.LayoutParams sgLp = new LinearLayout.LayoutParams(-1, n0(58.0f));
        sgLp.topMargin = n0(6.0f);
        F2.addView(this.tripSpeedGraphCompact, sgLp);
        F2.addView(new View(this), E0());
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setGravity(16);
        TextView m28 = m2(14.0f, g7, false);
        m28.setText("속도 구간별 시간");
        linearLayout5.addView(m28, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m29 = m2(12.0f, h7, false);
        this.B1 = m29;
        m29.setText("저속 → 고속");
        linearLayout5.addView(this.B1);
        F2.addView(linearLayout5);
        this.K1 = new v2(this);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, n0(10.0f));
        layoutParams4.topMargin = n0(8.0f);
        F2.addView(this.K1, layoutParams4);
        linearLayout2.addView(F2, D2(1.0f, 12));
        LinearLayout F3 = F();
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setGravity(16);
        TextView m210 = m2(17.0f, g7, false);
        m210.setText("운전 조작");
        X0(m210, 7);
        linearLayout6.addView(m210, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m211 = m2(14.0f, g7, false);
        m211.setText("조향각");
        TextView m212 = m2(19.0f, f7, true);
        this.b0 = m212;
        m212.setText("—");
        linearLayout6.addView(m211);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-2, -2);
        layoutParams5.leftMargin = n0(8.0f);
        linearLayout6.addView(this.b0, layoutParams5);
        F3.addView(linearLayout6);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setGravity(17);
        R2 r2 = new R2(this);
        this.o0 = r2;
        linearLayout7.addView(r2, new LinearLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams6.topMargin = n0(2.0f);
        layoutParams6.bottomMargin = n0(2.0f);
        F3.addView(linearLayout7, layoutParams6);
        LinearLayout linearLayout8 = new LinearLayout(this);
        LinearLayout linearLayout9 = new LinearLayout(this);
        LinearLayout linearLayout10 = new LinearLayout(this);
        linearLayout9.setOrientation(1);
        linearLayout10.setOrientation(1);
        this.Y = a1(linearLayout9, "가속 페달");
        this.l0 = f(linearLayout9, l7, 0);
        this.Z = a1(linearLayout10, "브레이크");
        this.m0 = f(linearLayout10, n7, 0);
        linearLayout8.addView(linearLayout9, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams7.leftMargin = n0(16.0f);
        linearLayout8.addView(linearLayout10, layoutParams7);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams8.topMargin = n0(4.0f);
        F3.addView(linearLayout8, layoutParams8);
        m0(F3, 2);
        LinearLayout linearLayout11 = new LinearLayout(this);
        this.a0 = e2(linearLayout11, "전후 가속도", 0);
        this.w1 = e2(linearLayout11, "최고 가감속", 12);
        F3.addView(linearLayout11);
        this.x1 = m2(22.0f, f7, true);
        linearLayout2.addView(F3, D2(1.0f, 12));
        LinearLayout F4 = F();
        TextView m213 = m2(17.0f, g7, false);
        m213.setText("주행 상태");
        F4.addView(m213);
        LinearLayout linearLayout12 = new LinearLayout(this);
        LinearLayout linearLayout13 = new LinearLayout(this);
        LinearLayout linearLayout14 = new LinearLayout(this);
        this.y4 = o2(linearLayout12, "주행 모드", true);
        this.r1 = o2(linearLayout12, "안전벨트", false);
        this.y0 = o2(linearLayout13, "주차 브레이크", true);
        this.u1 = o2(linearLayout13, "경고등", false);
        this.z4 = o2(linearLayout14, "도어 · 창문", true);
        this.A4 = o2(linearLayout14, "타이어", false);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams9.topMargin = n0(6.0f);
        F4.addView(linearLayout12, layoutParams9);
        m0(F4, 0);
        F4.addView(linearLayout13, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        m0(F4, 0);
        F4.addView(linearLayout14, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.s1 = m2(16.0f, f7, true);
        this.U = new w2(this);
        this.f0 = m2(16.0f, l7, false);
        this.d0 = m2(16.0f, f7, false);
        LinearLayout linearLayout15 = new LinearLayout(this);
        linearLayout15.setGravity(16);
        linearLayout15.setBackgroundDrawable(J1(e7, i7, 16));
        linearLayout15.setPadding(n0(20.0f), n0(10.0f), n0(20.0f), n0(10.0f));
        TextView m214 = m2(16.0f, g7, false);
        m214.setText("공조");
        X0(m214, 11);
        linearLayout15.addView(m214);
        TextView m215 = m2(16.0f, f7, true);
        this.h0 = m215;
        m215.setPadding(n0(24.0f), 0, 0, 0);
        TextView m216 = m2(16.0f, m7, false);
        this.i0 = m216;
        m216.setPadding(n0(28.0f), 0, 0, 0);
        TextView m217 = m2(16.0f, f7, false);
        this.j0 = m217;
        m217.setPadding(n0(28.0f), 0, 0, 0);
        TextView m218 = m2(16.0f, f7, false);
        this.T = m218;
        m218.setPadding(n0(28.0f), 0, 0, 0);
        TextView m219 = m2(16.0f, f7, false);
        this.A1 = m219;
        m219.setPadding(n0(28.0f), 0, 0, 0);
        TextView m220 = m2(16.0f, n7, false);
        this.C1 = m220;
        m220.setPadding(n0(28.0f), 0, 0, 0);
        this.C1.setSingleLine(true);
        this.C1.setEllipsize(truncateAt);
        linearLayout15.addView(this.h0);
        linearLayout15.addView(this.i0);
        linearLayout15.addView(this.j0);
        linearLayout15.addView(this.T);
        linearLayout15.addView(this.A1);
        linearLayout15.addView(this.C1);
        linearLayout15.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        TextView m221 = m2(16.0f, g7, false);
        this.k0 = m221;
        linearLayout15.addView(m221);
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams10.topMargin = n0(12.0f);
        linearLayout.addView(linearLayout15, layoutParams10);
        linearLayout15.setVisibility(8);
        return linearLayout;
    }

    void p0(String str, String str2, int i, int[] iArr) {
        this.E6 = SystemClock.uptimeMillis() + 2500;
        new Thread(new N1(this, str, str2, i, iArr), "evl-ev-set").start();
    }

    void p1() {
        int max = Math.max(0, Math.min(AmbientService.f.length - 1, AmbientService.h(this).getInt("preset", 0)));
        for (int i = 0; i < this.O2.length; i++) {
            if (this.O2[i] == null) continue;
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(e7);
            gradientDrawable.setCornerRadius(n0(14.0f));
            gradientDrawable.setStroke(n0(i == max ? 2.0f : 1.0f), i == max ? m7 : i7);
            this.O2[i].setBackgroundDrawable(gradientDrawable);
        }
        if (this.P2 != null) this.P2.a(n1("on"), true);
        boolean musicOn = n1("music");
        if (this.Q2 != null) this.Q2.a(musicOn, true);
        if (this.S2 != null) this.S2.a(n1("music_hybrid"), musicOn);
        if (this.T2[0] != null) this.T2[0].setAlpha(musicOn ? 1.0f : 0.45f);
        if (this.R2 != null) this.R2.a(n1("rev_off"), true);
        if (this.customPlayBtn != null) {
            boolean cPlay = n1("custom_play");
            this.customPlayBtn.setText(cPlay ? "재생 중" : "꺼짐");
            this.customPlayBtn.setBackgroundDrawable(J1(cPlay ? ((m7 & 0x00FFFFFF) | 0x33000000) : j7, cPlay ? m7 : i7, 10));
        }
        o1(this.Y2);
    }

    int p2() {
        int i = d7;
        return (((((i >> 16) & 255) * 299) + (((i >> 8) & 255) * 587)) + ((i & 255) * 114)) / 1000 > 140 ? 251658240 : 939524096;
    }

    View q() {
        LinearLayout linearLayout = new LinearLayout(this);
        LinearLayout F = F();
        F.setOrientation(0);
        F.setGravity(16);
        F.setPadding(n0(32.0f), n0(20.0f), n0(32.0f), n0(20.0f));
        F.addView(Q(5), new LinearLayout.LayoutParams(n0(132.0f), n0(132.0f)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(n0(32.0f), 0, 0, 0);
        TextView m2 = m2(30.0f, f7, true);
        m2.setText("화면과 조명 끄기");
        linearLayout2.addView(m2);
        TextView m22 = m2(17.0f, g7, false);
        m22.setSingleLine(false);
        m22.setMaxLines(2);
        m22.setText("충전하는 동안 화면과 실내 조명을 끕니다.\n화면을 누르면 다시 켜집니다.");
        m22.setPadding(0, n0(6.0f), 0, 0);
        linearLayout2.addView(m22);
        Button w = w("지금 끄기");
        this.Z1 = w;
        F1(w, true);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(60.0f));
        layoutParams.topMargin = n0(18.0f);
        linearLayout2.addView(this.Z1, layoutParams);
        TextView m23 = m2(16.0f, g7, false);
        this.t2 = m23;
        m23.setSingleLine(false);
        this.t2.setMaxLines(2);
        this.t2.setPadding(0, n0(10.0f), 0, 0);
        this.t2.setText("기어 P에서 멈춰 있을 때 켤 수 있습니다.");
        linearLayout2.addView(this.t2);
        F.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(F, D2(1.5f, 0));
        LinearLayout F2 = F();
        G(F2, "충전", 3);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(80);
        TextView m24 = m2(46.0f, f7, false);
        this.c0 = m24;
        m24.setText("—");
        this.c0.setIncludeFontPadding(false);
        linearLayout3.addView(this.c0);
        TextView m25 = m2(15.0f, g7, false);
        this.e0 = m25;
        m25.setPadding(n0(14.0f), 0, 0, n0(6.0f));
        this.e0.setSingleLine(true);
        this.e0.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout3.addView(this.e0, new LinearLayout.LayoutParams(0, -2, 1.0f));
        F2.addView(linearLayout3, t2(8));
        this.n0 = f(F2, m7, 6);
        this.E5 = new TextView[5][];
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        String[] strArr = {"목표 충전량", "급속 충전 예상", "완속 충전 예상", "배터리 온도", "배터리 출력"};
        for (int i = 0; i < 5; i++) {
            this.E5[i] = O(linearLayout4, strArr[i], false);
        }
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setGravity(16);
        TextView m26 = m2(14.0f, g7, false);
        m26.setText("충전하면 자동으로 켜기");
        linearLayout5.addView(m26, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m27 = m2(15.0f, l7, true);
        this.u2 = m27;
        linearLayout5.addView(m27);
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams2.topMargin = n0(8.0f);
        F2.addView(linearLayout4, layoutParams2);
        linearLayout.addView(F2, D2(1.1f, 12));
        LinearLayout F3 = F();
        G(F3, "배터리", 11);
        this.v6 = new O2(this);
        LinearLayout linearLayoutCond = (LinearLayout) u0(F3, "배터리 프리컨디셔닝", "", this.v6, 16).getChildAt(0);
        this.A6 = (TextView) linearLayoutCond.getChildAt(1);
        this.B6 = t0(linearLayoutCond, "", 12.0f, h7, false, 2);
        F3.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        t0(F3, "18 ℃ 이하면 데우고 19 ℃에서 멈춥니다.\n최대 30분 작동합니다.", 12.0f, h7, false, 0);
        this.v6.d = new K1(this);
        V();
        linearLayout.addView(F3, D2(0.85f, 12));
        this.Z1.setOnClickListener(new R1(this));
        return linearLayout;
    }

    void q0(H2 h2, int i, String str, String str2, int i2, int[] iArr) {
        h2.a(i);
        p0(str, str2, i2, iArr);
    }

    void q1(String str, final int i) {
        SharedPreferences.Editor putInt = AmbientService.h(this).edit().putInt(str, i);
        if ("preset".equals(str) && AmbientService.i[i] != null) {
            putInt.putBoolean("color", true);
        }
        putInt.apply();
        if (!A7) {
            if ("preset".equals(str)) {
                fastWorker().post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            AmbientService.ensureUnlinked(VehicleActivity.this);
                            int c0 = AmbientService.d(i, 0);
                            if (c0 != -1) {
                                int applied = AbstractC0024g.p(c0);
                                if (applied != -1) {
                                    AmbientService.h(VehicleActivity.this).edit().putInt("rgb", applied).apply();
                                }
                            }
                            if (AmbientService.h(VehicleActivity.this).getInt("sent", -1) <= 1) {
                                AbstractC0024g.o(10);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
            AmbientService.b(this);
        }
        p1();
    }

    TextView q2(LinearLayout linearLayout, int i, String str, LinearLayout.LayoutParams layoutParams, boolean z) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setGravity(16);
        linearLayout2.setBackgroundDrawable(z1());
        linearLayout2.setPadding(n0(16.0f), n0(12.0f), n0(14.0f), n0(12.0f));
        if (z) {
            ImageView imageView = new ImageView(this);
            imageView.setImageDrawable(W0(i, m7, 28));
            linearLayout2.addView(imageView, new LinearLayout.LayoutParams(n0(30.0f), n0(30.0f)));
            linearLayout2.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        }
        TextView m2 = m2(14.0f, g7, false);
        m2.setText(str);
        m2.setSingleLine(true);
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        m2.setEllipsize(truncateAt);
        if (!z) {
            m2.setCompoundDrawables(W0(i, m7, 16), null, null, null);
            m2.setCompoundDrawablePadding(n0(6.0f));
            m2.setGravity(16);
        }
        TextView m22 = m2(z ? 20.0f : 16.0f, f7, true);
        m22.setText("—");
        m22.setSingleLine(true);
        m22.setEllipsize(truncateAt);
        m22.setPadding(0, n0(3.0f), 0, 0);
        linearLayout2.addView(m2);
        linearLayout2.addView(m22);
        linearLayout.addView(linearLayout2, layoutParams);
        return m22;
    }

    View r() {
        LinearLayout linearLayout = new LinearLayout(this);
        String[] strArr = {"50", "60", "70", "80", "90", "100"};
        LinearLayout F = F();
        TextView G = G(F, "충전 목표", 3);
        this.x6 = G;
        G.setTextColor(h7);
        this.q6 = new H2(this, strArr, false);
        H2 h2 = new H2(this, strArr, false);
        this.r6 = h2;
        this.q6.a(5);
        h2.a(5);
        int i = 2;
        boolean z = true;
        String[][] strArr2 = {new String[]{"급속 충전", "DC"}, new String[]{"완속 충전", "AC · 예약 충전 포함"}};
        View[] viewArr = {this.q6, h2};
        int i2 = 0;
        while (i2 < i) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setGravity(80);
            TextView m2 = m2(20.0f, f7, z);
            m2.setText(strArr2[i2][0]);
            TextView m22 = m2(12.0f, h7, false);
            m22.setText("  " + strArr2[i2][1]);
            linearLayout2.addView(m2);
            linearLayout2.addView(m22, new LinearLayout.LayoutParams(0, -2, 1.0f));
            F.addView(linearLayout2, t2(i2 == 0 ? 18 : 26));
            F.addView(viewArr[i2], new C0094z1(this, -1, n0(46.0f)));
            i2++;
            i = 2;
            z = true;
        }
        F.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        t0(F, "설정한 양만큼 충전되면 충전이 끝납니다.", 12.0f, h7, false, 0);
        linearLayout.addView(F, D2(1.35f, 0));
        LinearLayout F2 = F();
        G(F2, "완속 충전", 16);
        t0(F2, "충전 전류", 16.0f, g7, false, 16);
        H2 h22 = new H2(this, new String[]{"100%", "90%", "60%"}, false);
        h22.a(0);
        this.s6 = h22;
        F2.addView(h22, new A1(this, -1, n0(46.0f)));
        t0(F2, "충전 커넥터 잠금", 16.0f, g7, false, 22);
        H2 h23 = new H2(this, new String[]{"상시 잠금", "충전 중", "사용 안함"}, false);
        h23.a(1);
        this.t6 = h23;
        F2.addView(h23, new B1(this, -1, n0(46.0f)));
        this.z6 = t0(F2, "", 12.0f, h7, false, 10);
        F2.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
        t0(F2, "충전이 예기치 않게 멈추면 전류를 낮추어 보세요.", 12.0f, h7, false, 0);
        linearLayout.addView(F2, D2(1.35f, 12));
        LinearLayout F4 = F();
        G(F4, "충전 음성 안내", 21);
        H2 h24 = new H2(this, new String[]{"크게", "중간", "작게", "끄기"}, true);
        h24.a(2);
        this.u6 = h24;
        F4.addView(h24, new C1(this, -1, 0, 1.0f));
        this.y6 = t0(F4, "충전 시작 때 상태를 알려 줍니다.", 12.0f, h7, false, 12);
        linearLayout.addView(F4, D2(0.95f, 12));
        this.q6.c = new D1(this);
        this.r6.c = new E1(this);
        this.s6.c = new F1(this);
        this.t6.c = new G1(this);
        this.u6.c = new H1(this);
        return linearLayout;
    }

    void r0(int[] iArr) {
        H2 h2 = this.q6;
        int i = iArr[0];
        h2.a((i < 100 || i > 200 || i % 20 != 0) ? 5 : ((i / 2) - 50) / 10);
        H2 h22 = this.r6;
        int i3 = iArr[1];
        h22.a((i3 < 100 || i3 > 200 || i3 % 20 != 0) ? 5 : ((i3 / 2) - 50) / 10);
        H2 h23 = this.s6;
        int i4 = iArr[2];
        int i2 = (i4 >= 1 && i4 <= 3) ? (i4 - 1) : 0;
        h23.a(i2);
        V();
        if (this.w6 != null) {
            int i5 = iArr[4];
            this.w6.a(i5 == 2, i5 == 1 || i5 == 2);
        }
        int Z0 = Z0(y7, iArr[6]);
        if (Z0 < 0) Z0 = 1;
        this.t6.a(Z0);
        String str = "";
        this.z6.setText(Z0 == 0 ? "완속 충전 커넥터를 꽂으면 잠기고, 도어 잠금을 풀면 풀립니다." : Z0 == 1 ? "완속 충전을 시작하면 잠기고, 충전이 끝나면 풀립니다." : Z0 == 2 ? "완속 충전 중에도 잠그지 않습니다." : "");
        int vIdx = Z0(z7, iArr[7]);
        if (vIdx < 0) vIdx = 2;
        this.u6.a(vIdx);
        TextView textView = this.x6;
        if (this.F6 > 0) {
            str = this.F6 + " km";
        }
        textView.setText(str);
    }

    void r1(String str) {
        boolean next = !n1(str);
        SharedPreferences.Editor ed = AmbientService.h(this).edit().putBoolean(str, next);
        if (next && "on".equals(str)) {
            ed.putBoolean("music", false).putBoolean("custom_play", false).putBoolean("cycle", false);
        } else if (next && "music".equals(str)) {
            ed.putBoolean("on", false).putBoolean("custom_play", false).putBoolean("cycle", false);
        } else if (next && "music_hybrid".equals(str)) {
            ed.putBoolean("music", true).putBoolean("on", false).putBoolean("custom_play", false).putBoolean("cycle", false);
        }
        ed.apply();
        if (!A7) {
            AmbientService.b(this);
        }
        p1();
    }

    View s() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = n0(6.0f);
        LinearLayout F = F();
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        ImageView imageView = new ImageView(this);
        this.G = imageView;
        linearLayout3.addView(imageView, new LinearLayout.LayoutParams(n0(22.0f), n0(22.0f)));
        TextView m2 = m2(17.0f, g7, false);
        this.B = m2;
        m2.setText("음악");
        this.B.setPadding(n0(8.0f), 0, 0, 0);
        linearLayout3.addView(this.B, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView m22 = m2(14.0f, g7, false);
        this.H = m22;
        m22.setPadding(n0(12.0f), n0(3.0f), n0(12.0f), n0(3.0f));
        linearLayout3.addView(this.H);
        F.addView(linearLayout3);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setGravity(16);
        L2 l2 = new L2(this);
        this.D = l2;
        l2.setBackgroundDrawable(J1(-14536641, 0, 14));
        linearLayout4.addView(this.D, new LinearLayout.LayoutParams(-2, -1));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout5.setPadding(n0(20.0f), 0, 0, 0);
        TextView m23 = m2(22.0f, f7, true);
        this.q = m23;
        m23.setText("—");
        this.q.setSingleLine(true);
        TextView textView = this.q;
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        textView.setEllipsize(truncateAt);
        TextView m24 = m2(16.0f, g7, false);
        this.r = m24;
        m24.setSingleLine(true);
        this.r.setEllipsize(truncateAt);
        linearLayout5.addView(this.q);
        linearLayout5.addView(this.r, layoutParams);
        linearLayout5.addView(new View(this), new LinearLayout.LayoutParams(1, n0(14.0f)));
        this.A = f(linearLayout5, f7, 4);
        TextView m25 = m2(14.0f, h7, false);
        this.C = m25;
        linearLayout5.addView(m25);
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setGravity(16);
        this.M0 = g1(linearLayout6, 0, 48);
        this.N0 = g1(linearLayout6, 1, 58);
        this.O0 = g1(linearLayout6, 2, 48);
        linearLayout5.addView(linearLayout6, t2(14));
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.c3 = linearLayout6;
        this.d3 = linearLayout4;
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams2.topMargin = n0(12.0f);
        layoutParams2.bottomMargin = n0(4.0f);
        F.addView(linearLayout4, layoutParams2);
        this.Z2 = F;
        LinearLayout F2 = F();
        X0(d1(F2, "배터리"), 10);
        F2.addView(new View(this), E0());
        TextView m26 = m2(48.0f, f7, true);
        this.s = m26;
        m26.setText("—");
        F2.addView(this.s);
        this.z = f(F2, l7, 8);
        TextView m27 = m2(16.0f, f7, false);
        this.t = m27;
        m27.setSingleLine(true);
        this.t.setEllipsize(truncateAt);
        F2.addView(this.t);
        TextView m28 = m2(14.0f, g7, false);
        this.v = m28;
        m28.setSingleLine(true);
        this.v.setEllipsize(truncateAt);
        F2.addView(this.v);
        this.s0 = m2(14.0f, g7, false);
        F2.addView(new View(this), E0());
        TextView[] k1 = k1(F2, new String[]{"배터리 온도", "충전 후 전비", "이번 주행 사용", "이번 주행 회생"});
        this.B0 = k1[0];
        this.C0 = k1[1];
        this.D0 = k1[2];
        this.E0 = k1[3];
        this.a3 = F2;
        LinearLayout F3 = F();
        X0(d1(F3, "차량"), 12);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setGravity(16);
        w2 w2Var = new w2(this);
        this.V = w2Var;
        linearLayout7.addView(w2Var, new LinearLayout.LayoutParams(0, -1, 0.9f));
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(1);
        TextView m29 = m2(48.0f, f7, true);
        this.w = m29;
        m29.setText("—");
        TextView m210 = m2(22.0f, g7, false);
        this.I = m210;
        m210.setText("");
        TextView m211 = m2(14.0f, g7, false);
        this.q0 = m211;
        m211.setText("");
        this.q0.setPadding(0, n0(6.0f), 0, 0);
        TextView m212 = m2(14.0f, g7, false);
        this.r0 = m212;
        m212.setText("");
        this.r0.setPadding(0, n0(2.0f), 0, 0);
        TextView m213 = m2(14.0f, g7, false);
        this.t0 = m213;
        m213.setText("");
        this.t0.setPadding(0, n0(2.0f), 0, 0);
        this.t0.setSingleLine(true);
        this.t0.setEllipsize(truncateAt);
        linearLayout8.addView(this.w);
        linearLayout8.addView(this.I);
        linearLayout8.addView(this.t0);
        linearLayout7.addView(linearLayout8, new LinearLayout.LayoutParams(0, -2, 1.4f));
        F3.addView(linearLayout7, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        TextView[] k12 = k1(F3, new String[]{"도어", "타이어", "주차 브레이크", "보조 배터리"});
        this.F0 = k12[0];
        this.G0 = k12[1];
        this.H0 = k12[2];
        this.I0 = k12[3];
        this.b3 = F3;
        this.x = m2(48.0f, f7, true);
        this.y = m2(16.0f, g7, false);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setGravity(16);
        linearLayout9.setBackgroundDrawable(z1());
        linearLayout9.setPadding(n0(6.0f), n0(12.0f), n0(6.0f), n0(12.0f));
        this.K = m2(16.0f, f7, true);
        this.O = m2(16.0f, f7, true);
        if (casper.ev.open.app.M0.e.equals("split")) {
            T0(linearLayout, linearLayout2, linearLayout9);
            return linearLayout;
        }
        if (casper.ev.open.app.M0.e.equals("tiles")) {
            U0(linearLayout, linearLayout2);
            return linearLayout;
        }
        linearLayout2.addView(this.Z2, B2(1.5f, 0));
        linearLayout2.addView(this.a3, B2(1.0f, 14));
        linearLayout2.addView(this.b3, B2(1.0f, 14));
        this.J = i2(linearLayout9, 26, "주행 거리 · 이번 / 누적", false, 1.75f);
        this.z0 = h2(linearLayout9, 11, "공조", true);
        this.L = h2(linearLayout9, 27, "안전벨트", true);
        this.M = h2(linearLayout9, 28, "경고등", true);
        this.N = h2(linearLayout9, 20, "시트 · 열선", true);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = n0(12.0f);
        linearLayout.addView(linearLayout9, layoutParams3);
        return linearLayout;
    }

    void s0(O2 o2, int i) {
        o2.a(!o2.f58a, true);
        p0("com.hkmc.micom.hev", "com.hkmc.hev.IHEVService", i, new int[]{o2.f58a ? 2 : 1});
    }

    void s1(int i, String str, boolean z) {
        if (i != this.F) {
            this.F = i;
            this.G.setImageDrawable(W0(i, m7, 22));
        }
        this.B.setText(str);
        this.H.setVisibility(0);
        this.H.setText(z ? "재생 중" : "일시정지");
        this.P0 = z;
        Q1(z);
        this.H.setTextColor(z ? l7 : g7);
        this.H.setBackgroundDrawable(J1(z ? 573884249 : StatusActivity.Q0, 0, 20));
    }

    void s2() {
        int i = 12;
        int i2 = 1;
        View view = this.j3;
        if (view != null && view.getVisibility() == 0) {
            this.j3.setVisibility(8);
            return;
        }
        if (this.j3 == null) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setBackgroundColor(-267908594);
            linearLayout.setPadding(n0(60.0f), n0(40.0f), n0(60.0f), n0(40.0f));
            linearLayout.setClickable(true);
            TextView m2 = m2(22.0f, f7, true);
            m2.setText("전체 메뉴");
            linearLayout.addView(m2);
            int[] iArr = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
            int[] iArr2 = {1, 25, 2, 38, 30, 21, 15, 16, 6, 3, 38, 9};
            LinearLayout linearLayout2 = null;
            int i3 = 0;
            while (i3 < i) {
                int i4 = i3 % 4;
                if (i4 == 0) {
                    linearLayout2 = new LinearLayout(this);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
                    layoutParams.topMargin = n0(18.0f);
                    linearLayout.addView(linearLayout2, layoutParams);
                }
                int i5 = iArr[i3];
                LinearLayout linearLayout3 = new LinearLayout(this);
                linearLayout3.setOrientation(i2);
                linearLayout3.setGravity(17);
                linearLayout3.setBackgroundDrawable(z1());
                ImageView imageView = new ImageView(this);
                imageView.setImageDrawable(H(iArr2[i3], 40));
                linearLayout3.addView(imageView, new LinearLayout.LayoutParams(n0(52.0f), n0(52.0f)));
                TextView m22 = m2(17.0f, f7, false);
                m22.setText(q7[i5]);
                m22.setPadding(0, n0(12.0f), 0, 0);
                m22.setGravity(17);
                linearLayout3.addView(m22, new LinearLayout.LayoutParams(-1, -2));
                linearLayout3.setClickable(true);
                linearLayout3.setOnClickListener(new ViewOnClickListenerC0026g1(this, i5));
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                layoutParams2.leftMargin = i4 == 0 ? 0 : n0(18.0f);
                linearLayout2.addView(linearLayout3, layoutParams2);
                i3++;
                i = 12;
                i2 = 1;
            }
            for (int i6 = 12; i6 % 4 != 0; i6++) {
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                layoutParams3.leftMargin = n0(18.0f);
                linearLayout2.addView(new View(this), layoutParams3);
            }
            this.j3 = linearLayout;
            ((FrameLayout) getWindow().getDecorView().findViewById(android.R.id.content)).addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
            linearLayout.setOnClickListener(new ViewOnClickListenerC0030h1(this));
        }
        this.j3.setVisibility(0);
    }

    View t() {
        LinearLayout linearLayout = new LinearLayout(this);

        // Left: Clean full-size 3-layer Casper Cabin Ambient Preview
        LinearLayout F = F();
        F.setGravity(1);
        F.setPadding(n0(18.0f), n0(14.0f), n0(18.0f), n0(14.0f));

        LinearLayout previewHead = new LinearLayout(this);
        previewHead.setGravity(16);
        TextView m2 = m2(16.0f, g7, false);
        m2.setText("실내 미리보기");
        X0(m2, 30);
        previewHead.addView(m2);
        TextView m22 = m2(13.0f, g7, false);
        this.N2 = m22;
        m22.setGravity(17);
        this.N2.setSingleLine(true);
        this.N2.setEllipsize(TextUtils.TruncateAt.END);
        this.N2.setBackgroundDrawable(z1());
        this.N2.setPadding(n0(12.0f), n0(5.0f), n0(12.0f), n0(5.0f));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        badgeLp.leftMargin = n0(12.0f);
        previewHead.addView(this.N2, badgeLp);
        F.addView(previewHead, new LinearLayout.LayoutParams(-1, -2));

        s2 s2Var = new s2(this);
        this.L2 = s2Var;
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        previewLp.topMargin = n0(8.0f);
        F.addView(s2Var, previewLp);

        this.M2 = m2(15.0f, f7, true);
        this.M2.setGravity(17);
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(-1, -2);
        capLp.topMargin = n0(6.0f);
        F.addView(this.M2, capLp);
        linearLayout.addView(F, D2(1.0f, 0));

        // Right: Simplified Controls (3 core switches + 4 presets + custom multi-color)
        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(1);

        // 1) Core switches card: Speed Ambient / Music Sync (Internal) / Hybrid Mic / Reverse Auto-Off
        LinearLayout switchCard = F();
        switchCard.setOrientation(1);
        switchCard.setPadding(n0(14.0f), n0(8.0f), n0(14.0f), n0(8.0f));

        this.P2 = new E2(this);
        this.Q2 = new E2(this);
        this.S2 = new E2(this);
        this.R2 = new E2(this);
        String[] swTitles = {
            "스피드 앰비언트",
            "음악 연동 (내부 오디오)",
            "↳ 하이브리드 (마이크 보조)",
            "후진 시 엠비언트 끄기"
        };
        String[] swSubs = {
            "5·30·60·90 km/h 구간별 색상·밝기 자동 전환 (스포츠: 고속 밝게 / 그 외: 고속 감광)",
            "기본값: 재생 음악 출력만 분석 · 외부 소음 영향 없음",
            "내부 신호 없는 라디오/BT 재생 중일 때만 마이크 보조",
            "후진등(기어 R) 켜지면 자동 소등, 해제 시 원래 밝기 복원"
        };
        final String[] swKeys = {"on", "music", "music_hybrid", "rev_off"};
        E2[] swViews = {this.P2, this.Q2, this.S2, this.R2};
        for (int si = 0; si < 4; si++) {
            if (si > 0) {
                View div = new View(this);
                div.setBackgroundColor(i7);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Math.max(1, n0(0.8f)));
                dlp.topMargin = n0(si == 2 ? 4.0f : 6.0f);
                dlp.bottomMargin = n0(si == 2 ? 4.0f : 6.0f);
                switchCard.addView(div, dlp);
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(0);
            row.setGravity(16);
            if (si == 2) {
                row.setPadding(n0(12.0f), 0, 0, 0);
                this.T2[0] = row;
            }
            LinearLayout txtCol = new LinearLayout(this);
            txtCol.setOrientation(1);
            TextView tMain = m2(si == 2 ? 13.5f : 15.0f, f7, true);
            tMain.setText(swTitles[si]);
            TextView tSub = m2(11.5f, g7, false);
            tSub.setText(swSubs[si]);
            txtCol.addView(tMain);
            txtCol.addView(tSub);
            row.addView(txtCol, new LinearLayout.LayoutParams(0, -2, 1.0f));
            row.addView(swViews[si], new LinearLayout.LayoutParams(n0(si == 2 ? 50.0f : 56.0f), n0(si == 2 ? 26.0f : 30.0f)));
            final String key = swKeys[si];
            View.OnClickListener toggleClick = new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    r1(key);
                }
            };
            swViews[si].setOnClickListener(toggleClick);
            row.setOnClickListener(toggleClick);
            switchCard.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        rightCol.addView(switchCard, new LinearLayout.LayoutParams(-1, -2));

        // 2) Simplified 4 Presets (1 row x 4 columns)
        TextView m29 = m2(13.0f, g7, false);
        m29.setText("분위기 프리셋 (4종)");
        m29.setPadding(n0(4.0f), n0(10.0f), 0, n0(6.0f));
        rightCol.addView(m29);

        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(0);
        int length = AmbientService.f.length;
        this.O2 = new LinearLayout[length];
        for (int i6 = 0; i6 < length; i6++) {
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, -1, 1.0f);
            if (i6 > 0) plp.leftMargin = n0(8.0f);
            LinearLayout F3 = F();
            F3.setPadding(n0(12.0f), n0(10.0f), n0(12.0f), n0(10.0f));
            LinearLayout head = new LinearLayout(this);
            head.setGravity(16);
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(W0(u7[i6], v7[i6], 20));
            head.addView(iv, new LinearLayout.LayoutParams(n0(20.0f), n0(20.0f)));
            TextView tv = m2(15.0f, f7, true);
            tv.setText(AmbientService.f[i6]);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setPadding(n0(6.0f), 0, 0, 0);
            head.addView(tv, new LinearLayout.LayoutParams(0, -2, 1.0f));
            F3.addView(head);
            F3.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
            F3.addView(new M2(this, AmbientService.i[i6]), new LinearLayout.LayoutParams(n0(72.0f), n0(12.0f)));
            F3.setOnClickListener(new X0(this, i6));
            this.O2[i6] = F3;
            presetRow.addView(F3, plp);
        }
        rightCol.addView(presetRow, new LinearLayout.LayoutParams(-1, 0, 1.0f));

        // 3) Custom Multi-Color Alternating Play + Speed Slider
        LinearLayout customBox = new LinearLayout(this);
        customBox.setOrientation(1);
        customBox.setBackgroundDrawable(z1());
        customBox.setPadding(n0(14.0f), n0(10.0f), n0(14.0f), n0(10.0f));
        LinearLayout cHead = new LinearLayout(this);
        cHead.setGravity(16);
        TextView cTitle = m2(14.0f, f7, true);
        cTitle.setText("커스텀 다색 순환");
        cHead.addView(cTitle, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView cSpeedTxt = m2(12.0f, m7, true);
        this.customSpeedLabel = cSpeedTxt;
        int initMs = AmbientService.h(this).getInt("custom_ms", 3000);
        cSpeedTxt.setText("속도 " + F0(initMs));
        cSpeedTxt.setPadding(0, 0, n0(10.0f), 0);
        cHead.addView(cSpeedTxt);
        final TextView cPlayBtn = m2(12.0f, f7, true);
        this.customPlayBtn = cPlayBtn;
        boolean initPlay = n1("custom_play");
        cPlayBtn.setText(initPlay ? "재생 중" : "꺼짐");
        cPlayBtn.setGravity(17);
        cPlayBtn.setPadding(n0(12.0f), n0(5.0f), n0(12.0f), n0(5.0f));
        cPlayBtn.setBackgroundDrawable(J1(initPlay ? ((m7 & 0x00FFFFFF) | 0x33000000) : j7, initPlay ? m7 : i7, 10));
        cPlayBtn.setClickable(true);
        cPlayBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences sp = AmbientService.h(VehicleActivity.this);
                boolean next = !sp.getBoolean("custom_play", false);
                SharedPreferences.Editor ed = sp.edit().putBoolean("custom_play", next).putBoolean("cycle", false);
                if (next) {
                    ed.putBoolean("on", false).putBoolean("music", false);
                }
                ed.apply();
                if (!A7) {
                    try {
                        AmbientService.b(VehicleActivity.this);
                    } catch (Throwable ignored) {
                    }
                }
                p1();
            }
        });
        cHead.addView(cPlayBtn);
        customBox.addView(cHead, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout swRow = new LinearLayout(this);
        swRow.setGravity(16);
        this.customSwatchViews = new View[CUSTOM_AMBIENT_HEX.length];
        String savedCols = AmbientService.h(this).getString("custom_colors", "FF4D94,38BDF8,34D399");
        for (int si = 0; si < CUSTOM_AMBIENT_HEX.length; si++) {
            final String hex = CUSTOM_AMBIENT_HEX[si];
            final int col = Integer.parseInt(hex, 16) | 0xFF000000;
            final View sv = new View(this);
            boolean picked = savedCols.contains(hex);
            sv.setBackgroundDrawable(J1(col, picked ? 0xFFFFFFFF : 0x33FFFFFF, 12));
            sv.setClickable(true);
            sv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SharedPreferences sp = AmbientService.h(VehicleActivity.this);
                    String cur = sp.getString("custom_colors", "FF4D94,38BDF8,34D399");
                    java.util.ArrayList<String> list = new java.util.ArrayList<>();
                    for (String p : cur.split(",")) {
                        String t = p.trim();
                        if (t.length() == 6 && !list.contains(t)) list.add(t);
                    }
                    boolean nowOn;
                    if (list.contains(hex)) {
                        if (list.size() > 1) list.remove(hex);
                        nowOn = list.contains(hex);
                    } else {
                        list.add(hex);
                        nowOn = true;
                    }
                    StringBuilder sb = new StringBuilder();
                    for (int k = 0; k < list.size(); k++) {
                        if (k > 0) sb.append(',');
                        sb.append(list.get(k));
                    }
                    sp.edit().putString("custom_colors", sb.toString()).apply();
                    sv.setBackgroundDrawable(J1(col, nowOn ? 0xFFFFFFFF : 0x33FFFFFF, 12));
                    if (VehicleActivity.this.L2 != null) {
                        VehicleActivity.this.L2.l(col, 0.92f);
                    }
                    if (!A7) {
                        fastWorker().post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    AmbientService.ensureUnlinked(VehicleActivity.this);
                                    int applied = AbstractC0024g.p(col & 0xFFFFFF);
                                    if (applied != -1) {
                                        AmbientService.h(VehicleActivity.this).edit().putInt("rgb", applied).apply();
                                    }
                                    if (AmbientService.h(VehicleActivity.this).getInt("sent", -1) <= 1) {
                                        AbstractC0024g.o(10);
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                    }
                    p1();
                }
            });
            this.customSwatchViews[si] = sv;
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, n0(24.0f), 1.0f);
            if (si > 0) slp.leftMargin = n0(5.0f);
            swRow.addView(sv, slp);
        }
        LinearLayout.LayoutParams swRowLp = new LinearLayout.LayoutParams(-1, -2);
        swRowLp.topMargin = n0(8.0f);
        customBox.addView(swRow, swRowLp);

        SeekBar customSpeedBar = new SeekBar(this);
        customSpeedBar.setMax(CUSTOM_SPEED_MS.length - 1);
        int initIdx = 3;
        for (int ci = 0; ci < CUSTOM_SPEED_MS.length; ci++) {
            if (CUSTOM_SPEED_MS[ci] >= initMs) {
                initIdx = ci;
                break;
            }
        }
        customSpeedBar.setProgress(initIdx);
        customSpeedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int ms = CUSTOM_SPEED_MS[Math.max(0, Math.min(CUSTOM_SPEED_MS.length - 1, progress))];
                cSpeedTxt.setText("속도 " + F0(ms));
                if (fromUser) {
                    AmbientService.h(VehicleActivity.this).edit().putInt("custom_ms", ms).apply();
                    p1();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        LinearLayout.LayoutParams csbLp = new LinearLayout.LayoutParams(-1, -2);
        csbLp.topMargin = n0(4.0f);
        customBox.addView(customSpeedBar, csbLp);

        LinearLayout.LayoutParams cboxLp = new LinearLayout.LayoutParams(-1, -2);
        cboxLp.topMargin = n0(10.0f);
        rightCol.addView(customBox, cboxLp);

        linearLayout.addView(rightCol, D2(1.0f, 12));
        return linearLayout;
    }

    TextView t0(LinearLayout linearLayout, String str, float f, int i, boolean z, int i2) {
        TextView m2 = m2(f, i, z);
        m2.setText(str);
        m2.setSingleLine(false);
        linearLayout.addView(m2, t2(i2));
        return m2;
    }

    LinearLayout.LayoutParams t2(int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = n0(i);
        return layoutParams;
    }

    View u() {
        LinearLayout linearLayout = new LinearLayout(this);
        LinearLayout F = F();
        X0(d1(F, "이번 주행"), 25);
        TextView m2 = m2(48.0f, f7, true);
        this.f4 = m2;
        m2.setText("—");
        this.f4.setIncludeFontPadding(false);
        F.addView(this.f4, t2(6));
        TextView m22 = m2(16.0f, g7, false);
        this.g4 = m22;
        m22.setText("");
        this.g4.setSingleLine(true);
        TextView textView = this.g4;
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        textView.setEllipsize(truncateAt);
        F.addView(this.g4, t2(4));
        F.addView(new View(this), E0());
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.h4 = l1(linearLayout2, "누적 주행 (km)", 0);
        this.k4 = l1(linearLayout2, "주행가능거리 (출발 → 도착)", 12);
        F.addView(linearLayout2, t2(8));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.j4 = l1(linearLayout3, "현재 상태", 0);
        this.i4 = l1(linearLayout3, "배터리 (출발 → 도착)", 12);
        F.addView(linearLayout3, t2(8));
        linearLayout.addView(F, D2(1.0f, 0));
        LinearLayout F2 = F();
        X0(d1(F2, "전비 · 에너지"), 36);
        TextView m23 = m2(48.0f, l7, true);
        this.l4 = m23;
        m23.setText("—");
        this.l4.setIncludeFontPadding(false);
        F2.addView(this.l4, t2(6));
        TextView m24 = m2(16.0f, g7, false);
        this.m4 = m24;
        m24.setText("");
        this.m4.setSingleLine(true);
        this.m4.setEllipsize(truncateAt);
        F2.addView(this.m4, t2(4));
        F2.addView(new View(this), E0());
        TextView m25 = m2(14.0f, h7, false);
        m25.setText("에너지 사용 분해");
        F2.addView(m25);
        this.t4 = new I2(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, n0(14.0f));
        layoutParams.topMargin = n0(8.0f);
        F2.addView(this.t4, layoutParams);
        LinearLayout linearLayout4 = new LinearLayout(this);
        int i = 0;
        while (i < 4) {
            TextView m26 = m2(14.0f, g7, false);
            m26.setSingleLine(true);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(1);
            gradientDrawable.setColor(D7[i]);
            gradientDrawable.setBounds(0, 0, n0(9.0f), n0(9.0f));
            m26.setCompoundDrawables(gradientDrawable, null, null, null);
            m26.setCompoundDrawablePadding(n0(6.0f));
            m26.setText(w7[i]);
            this.s4[i] = m26;
            linearLayout4.addView(m26, new LinearLayout.LayoutParams(0, -2, i == 3 ? 1.4f : 1.0f));
            i++;
        }
        F2.addView(linearLayout4, t2(10));
        TextView m27 = m2(14.0f, h7, false);
        this.r4 = m27;
        m27.setText("");
        this.r4.setSingleLine(true);
        this.r4.setEllipsize(TextUtils.TruncateAt.END);
        F2.addView(this.r4, t2(4));
        F2.addView(new View(this), E0());
        LinearLayout linearLayout5 = new LinearLayout(this);
        this.n4 = l1(linearLayout5, "회생 제동 (kWh)", 0);
        this.o4 = l1(linearLayout5, "회생 제동률", 12);
        F2.addView(linearLayout5, t2(8));
        linearLayout.addView(F2, D2(1.0f, 12));
        LinearLayout F3 = F();
        X0(d1(F3, "이번 주행 속도 그래프 · 구간별 시간"), 25);
        this.tripSpeedGraphFull = new SpeedGraphView(this);
        LinearLayout.LayoutParams sgFullLp = new LinearLayout.LayoutParams(-1, n0(135.0f));
        sgFullLp.topMargin = n0(8.0f);
        F3.addView(this.tripSpeedGraphFull, sgFullLp);
        this.u4 = new Q2(this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams2.topMargin = n0(8.0f);
        F3.addView(this.u4, layoutParams2);
        LinearLayout linearLayout6 = new LinearLayout(this);
        this.p4 = l1(linearLayout6, "주행 시간", 0);
        this.q4 = l1(linearLayout6, "정차 시간", 12);
        F3.addView(linearLayout6, t2(8));
        linearLayout.addView(F3, D2(1.0f, 12));
        return linearLayout;
    }

    LinearLayout u0(LinearLayout linearLayout, String str, String str2, O2 o2, int i) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        t0(linearLayout3, str, 20.0f, f7, true, 0);
        t0(linearLayout3, str2, 12.0f, h7, false, 4);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(n0(62.0f), n0(34.0f));
        layoutParams.leftMargin = n0(10.0f);
        linearLayout2.addView(o2, layoutParams);
        linearLayout.addView(linearLayout2, t2(i));
        return linearLayout2;
    }

    void u2(Map map, boolean z, float f) {
        SharedPreferences.Editor editor;
        VehicleActivity vehicleActivity;
        int i;
        String format;
        String format2;
        String str;
        StringBuilder sb;
        if (map.containsKey("evRdy")) {
            SharedPreferences sharedPreferences = getSharedPreferences("trip", 0);
            long currentTimeMillis = System.currentTimeMillis();
            long j = sharedPreferences.getLong("start", 0L);
            long j2 = sharedPreferences.getLong("end", 0L);
            float v0 = v0(map, "odoNow", -1.0f);
            v0(map, "odoStart", -1.0f);
            if (v0 <= 0.0f) {
                v0 = V0(map, "odo", -1);
            }
            float f2 = sharedPreferences.getFloat("maxA", 0.0f);
            float f3 = sharedPreferences.getFloat("maxD", 0.0f);
            long j3 = j;
            if (z && (j3 == 0 || j2 != 0)) {
                editor = sharedPreferences.edit().putLong("start", currentTimeMillis).putLong("end", 0L).putFloat("odo", v0).putFloat("maxA", 0.0f).putFloat("maxD", 0.0f).putInt("ldcOn", 0).putInt("ldcAll", 0);
                j3 = currentTimeMillis;
                f2 = 0.0f;
                f3 = 0.0f;
                currentTimeMillis = 0;
            } else if (z || j3 == 0 || j2 != 0) {
                editor = null;
                currentTimeMillis = j2;
            } else {
                editor = sharedPreferences.edit().putLong("end", currentTimeMillis);
            }
            if (z && f < 90.0f) {
                if (f > f2 + 0.005f) {
                    if (editor == null) {
                        editor = sharedPreferences.edit();
                    }
                    editor = editor.putFloat("maxA", f);
                    f2 = f;
                }
                float f4 = -f;
                if (f4 > f3 + 0.005f) {
                    if (editor == null) {
                        editor = sharedPreferences.edit();
                    }
                    editor = editor.putFloat("maxD", f4);
                    f3 = f4;
                }
            }
            int i2 = sharedPreferences.getInt("ldcOn", 0);
            int i3 = sharedPreferences.getInt("ldcAll", 0);
            if (z && currentTimeMillis == 0) {
                vehicleActivity = this;
                int i4 = vehicleActivity.Z0;
                if (i4 >= 0) {
                    i3++;
                    if (i4 == 1) {
                        i2++;
                    }
                    if (i3 % 10 == 0 || editor != null) {
                        if (editor == null) {
                            editor = sharedPreferences.edit();
                        }
                        editor = editor.putInt("ldcOn", i2).putInt("ldcAll", i3);
                    }
                }
            } else {
                vehicleActivity = this;
            }
            vehicleActivity.a1 = i3 >= 10 ? Math.round((i2 * 100.0f) / i3) : -1;
            if (editor != null) {
                editor.apply();
            }
            TextView textView = vehicleActivity.w1;
            String str2 = "—";
            if (j3 == 0) {
                format = "—";
                i = 1;
            } else {
                i = 1;
                format = String.format(Locale.US, "%.2f · %.2f G", Float.valueOf(f2), Float.valueOf(f3));
            }
            textView.setText(format);
            TextView textView2 = vehicleActivity.x1;
            if (j3 == 0) {
                format2 = "—";
            } else {
                Locale locale = Locale.US;
                Object[] objArr = new Object[i];
                objArr[0] = Float.valueOf(f3);
                format2 = String.format(locale, "%.2f G", objArr);
            }
            textView2.setText(format2);
            vehicleActivity.w1.setTextColor((f2 >= 0.3f || f3 >= 0.3f) ? n7 : f7);
            vehicleActivity.x1.setTextColor(f3 >= 0.3f ? n7 : f7);
            if (!map.containsKey("tripLive")) {
                vehicleActivity.v1.setText("주행 기록 없음");
                return;
            }
            boolean z2 = V0(map, "tripLive", 0) == 1;
            float v02 = v0(map, "tripKm", -1.0f);
            long v03 = (long) v0(map, "tripSec", -1.0f);
            long j4 = v03 >= 0 ? v03 / 60 : -1L;
            if (j4 >= 0) {
                if (j4 >= 60) {
                    sb = new StringBuilder();
                    sb.append(j4 / 60);
                    sb.append("시간 ");
                    j4 %= 60;
                } else {
                    sb = new StringBuilder();
                }
                sb.append(j4);
                sb.append("분");
                str2 = sb.toString();
            }
            long v04 = (long) v0(map, "tripDrv", -1.0f);
            long v05 = (long) v0(map, "tripIdle", -1.0f);
            if (v04 < 0 || v05 < 0) {
                str = str2;
            } else {
                str = "주행 " + (v04 / 60) + "분 · 정차 " + (v05 / 60) + "분";
            }
            TextView textView3 = vehicleActivity.v1;
            StringBuilder sb2 = new StringBuilder();
            sb2.append(v02 >= 0.0f ? String.format(Locale.US, "%.1f km", Float.valueOf(v02)) : "— km");
            sb2.append(" · ");
            sb2.append(str2);
            sb2.append(z2 ? "" : " · 종료");
            sb2.append("\n");
            sb2.append(str);
            textView3.setText(sb2.toString());
            vehicleActivity.K1.a((String) map.get("tripSpeedDist"));
            long v06 = (long) v0(map, "tripStart", 0.0f);
            if (v06 <= 0 || sharedPreferences.getLong("tripStart", 0L) == v06) {
                return;
            }
            sharedPreferences.edit().putLong("tripStart", v06).putFloat("maxA", 0.0f).putFloat("maxD", 0.0f).apply();
            vehicleActivity.w1.setText("0.00 · 0.00 G");
            vehicleActivity.x1.setText("0.00 G");
        }
    }

    View v() {
        LinearLayout linearLayout = new LinearLayout(this);
        LinearLayout B = B();
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        int i = 1;
        TextView m2 = m2(14.0f, AbstractC0020f.e, true);
        this.F5 = m2;
        m2.setText("●  켜짐 · 사용 중");
        TextView textView = this.F5;
        int i2 = AbstractC0020f.e;
        textView.setBackgroundDrawable(J1((i2 & 16777215) | 603979776, i2, 14));
        this.F5.setPadding(n0(12.0f), n0(3.0f), n0(14.0f), n0(3.0f));
        linearLayout2.addView(this.F5);
        linearLayout2.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        TextView m22 = m2(12.0f, AbstractC0020f.c, false);
        this.S1 = m22;
        m22.setGravity(5);
        linearLayout2.addView(this.S1);
        B.addView(linearLayout2);
        x2(B, "유틸리티 모드로 차량을 제어합니다.", 14.0f, AbstractC0020f.b, false, 6);
        this.f6 = new C0012d(this, w2() * casper.ev.open.app.M0.fontScale, casper.ev.open.app.M0.getBoldTypeface(), casper.ev.open.app.M0.getDisplayTypeface());
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams.topMargin = n0(8.0f);
        B.addView(this.f6, layoutParams);
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.l6 = linearLayout3;
        linearLayout3.setGravity(16);
        int i3 = 12;
        this.l6.setBackgroundDrawable(J1(AbstractC0020f.h, AbstractC0020f.i, 12));
        this.l6.setPadding(n0(12.0f), n0(6.0f), n0(12.0f), n0(6.0f));
        TextView m23 = m2(14.0f, AbstractC0020f.f, true);
        m23.setText("모드 해제");
        this.l6.addView(m23);
        TextView m24 = m2(14.0f, AbstractC0020f.b, false);
        m24.setText("종료하려면 시동 버튼을 누르세요.");
        m24.setPadding(n0(10.0f), 0, 0, 0);
        this.l6.addView(m24, new LinearLayout.LayoutParams(0, -2, 1.0f));
        B.addView(this.l6, t2(6));
        Button w = w("유틸리티 모드 켜기");
        this.Y1 = w;
        w.setTextColor(AbstractC0020f.p);
        this.Y1.setBackgroundDrawable(J1(AbstractC0020f.e, 0, 14));
        B.addView(this.Y1, new LinearLayout.LayoutParams(-1, n0(46.0f)));
        TextView[][] textViewArr = new TextView[8][];
        this.D5 = textViewArr;
        textViewArr[5] = C(B);
        TextView m25 = m2(17.0f, AbstractC0020f.f116a, true);
        this.p2 = m25;
        m25.setText("—");
        TextView m26 = m2(17.0f, AbstractC0020f.f116a, true);
        this.G5 = m26;
        m26.setText("—");
        this.H5 = m2(14.0f, AbstractC0020f.b, false);
        C0063p2 c0063p2 = new C0063p2(this, m7);
        this.O5 = c0063p2;
        c0063p2.e = 0.2f;
        linearLayout.addView(B, D2(1.07f, 0));
        LinearLayout B2 = B();
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        D(linearLayout4, "이번 사용", null);
        LinearLayout linearLayout5 = new LinearLayout(this);
        CharSequence[] charSequenceArr = {"사용 시간", "사용 전력", "배터리"};
        int[] iArr = {AbstractC0020f.d, AbstractC0020f.g, AbstractC0020f.e};
        int i4 = 3;
        TextView[] textViewArr2 = new TextView[3];
        int i5 = 0;
        while (i5 < i4) {
            LinearLayout linearLayout6 = new LinearLayout(this);
            linearLayout6.setOrientation(i);
            linearLayout6.setBackgroundDrawable(J1(AbstractC0020f.h, (iArr[i5] & 16777215) | 1342177280, i3));
            linearLayout6.setPadding(n0(12.0f), n0(8.0f), n0(8.0f), n0(8.0f));
            View view = new View(this);
            view.setBackgroundColor(iArr[i5]);
            linearLayout6.addView(view, new LinearLayout.LayoutParams(n0(20.0f), Math.max(2, n0(2.0f))));
            TextView m27 = m2(14.0f, AbstractC0020f.b, false);
            m27.setText(charSequenceArr[i5]);
            linearLayout6.addView(m27, t2(6));
            TextView D0 = D0(18.0f, AbstractC0020f.f116a);
            textViewArr2[i5] = D0;
            D0.setText("—");
            linearLayout6.addView(textViewArr2[i5], t2(2));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
            if (i5 > 0) {
                layoutParams2.leftMargin = n0(10.0f);
            }
            linearLayout5.addView(linearLayout6, layoutParams2);
            i5++;
            i4 = 3;
            i3 = 12;
            i = 1;
        }
        this.J5 = textViewArr2[0];
        this.K5 = textViewArr2[1];
        this.L5 = textViewArr2[2];
        this.m6 = textViewArr2;
        linearLayout4.addView(linearLayout5, t2(10));
        TextView m28 = m2(14.0f, AbstractC0020f.c, false);
        this.T5 = m28;
        float f = 16.0f;
        ((LinearLayout.LayoutParams) D(linearLayout4, "전력 사용 내역", m28).getLayoutParams()).topMargin = n0(16.0f);
        CharSequence[] charSequenceArr2 = {"공조", "보조 배터리 충전", "기타"};
        int[] iArr2 = {AbstractC0020f.d, AbstractC0020f.e, AbstractC0020f.g};
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        int i6 = 0;
        while (i6 < 3) {
            LinearLayout linearLayout8 = new LinearLayout(this);
            linearLayout8.setGravity(16);
            TextView m29 = m2(f, AbstractC0020f.f116a, false);
            m29.setText(charSequenceArr2[i6]);
            linearLayout8.addView(m29, new LinearLayout.LayoutParams(0, -2, 1.0f));
            this.g6[i6] = m2(f, iArr2[i6], true);
            this.g6[i6].setText("—");
            linearLayout8.addView(this.g6[i6]);
            LinearLayout linearLayout9 = new LinearLayout(this);
            linearLayout9.setGravity(16);
            this.h6[i6] = m2(12.0f, AbstractC0020f.c, false);
            this.h6[i6].setText("");
            linearLayout9.addView(this.h6[i6], new LinearLayout.LayoutParams(0, -2, 1.0f));
            this.i6[i6] = new C0004b(this, iArr2[i6]);
            linearLayout9.addView(this.i6[i6], new LinearLayout.LayoutParams(0, n0(14.0f), 1.4f));
            LinearLayout linearLayout10 = new LinearLayout(this);
            linearLayout10.setOrientation(1);
            linearLayout10.setGravity(16);
            linearLayout10.addView(linearLayout8);
            linearLayout10.addView(linearLayout9, t2(2));
            linearLayout7.addView(linearLayout10, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            i6++;
            f = 16.0f;
        }
        linearLayout4.addView(linearLayout7, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.U5 = m2(12.0f, AbstractC0020f.c, false);
        this.I5 = m2(12.0f, AbstractC0020f.c, false);
        LinearLayout linearLayout11 = new LinearLayout(this);
        linearLayout11.addView(this.U5, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout11.addView(this.I5);
        linearLayout4.addView(linearLayout11, t2(4));
        this.N5 = linearLayout4;
        B2.addView(linearLayout4, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        TextView m210 = m2(17.0f, AbstractC0020f.c, false);
        this.M5 = m210;
        m210.setGravity(17);
        B2.addView(this.M5, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        linearLayout.addView(B2, D2(1.0f, 12));
        LinearLayout B3 = B();
        D(B3, "지금 차 상태", null);
        CharSequence[] charSequenceArr3 = {"고전압 배터리", "배터리 출력", "공조", "보조 배터리", "V2L", "문 · 트렁크"};
        int[] iArr3 = {0, 1, 2, 3, 6, 7};
        LinearLayout linearLayout12 = new LinearLayout(this);
        int i8 = 1;
        linearLayout12.setOrientation(1);
        int i9 = 0;
        while (i9 < 2) {
            LinearLayout linearLayout13 = new LinearLayout(this);
            int i10 = 0;
            while (i10 < 3) {
                int i11 = (i9 * 3) + i10;
                LinearLayout linearLayout14 = new LinearLayout(this);
                linearLayout14.setOrientation(i8);
                linearLayout14.setBackgroundDrawable(J1(AbstractC0020f.h, AbstractC0020f.i, 11));
                CharSequence[] charSequenceArr4 = charSequenceArr3;
                linearLayout14.setPadding(n0(11.0f), n0(5.0f), n0(8.0f), n0(5.0f));
                LinearLayout linearLayout15 = new LinearLayout(this);
                linearLayout15.setGravity(16);
                TextView m211 = m2(9.0f, AbstractC0020f.c, false);
                m211.setText("●");
                linearLayout15.addView(m211);
                TextView m212 = m2(12.0f, AbstractC0020f.b, false);
                m212.setText(charSequenceArr4[i11]);
                int[] iArr4 = iArr3;
                m212.setPadding(n0(6.0f), 0, 0, 0);
                linearLayout15.addView(m212);
                linearLayout14.addView(linearLayout15);
                TextView D02 = D0(16.0f, AbstractC0020f.f116a);
                D02.setText("—");
                linearLayout14.addView(D02, t2(2));
                this.D5[iArr4[i11]] = new TextView[]{m211, D02, null};
                this.n6[i11] = D02;
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                if (i10 > 0) {
                    layoutParams3.leftMargin = n0(8.0f);
                }
                linearLayout13.addView(linearLayout14, layoutParams3);
                i10++;
                charSequenceArr3 = charSequenceArr4;
                iArr3 = iArr4;
                i8 = 1;
            }
            CharSequence[] charSequenceArr5 = charSequenceArr3;
            int[] iArr5 = iArr3;
            linearLayout12.addView(linearLayout13, t2(i9 == 0 ? 8 : 6));
            i9++;
            charSequenceArr3 = charSequenceArr5;
            iArr3 = iArr5;
            i8 = 1;
        }
        B3.addView(linearLayout12);
        TextView m213 = m2(14.0f, AbstractC0020f.c, false);
        m213.setText("다시 누르면 원래대로");
        ((LinearLayout.LayoutParams) D(B3, "잠들기 준비", m213).getLayoutParams()).topMargin = n0(10.0f);
        LinearLayout linearLayout16 = new LinearLayout(this);
        CharSequence[][] charSequenceArr6 = {new String[]{"수면 공조", "22 ℃ · 1단 · 외기"}, new String[]{"계기판 어둡게", "가장 어둡게"}, null, new String[]{"화면 끄기", "무드등 · 터치로 켜기"}};
        for (int i12 = 0; i12 < 4; i12++) {
            if (i12 != 2) {
                LinearLayout linearLayout17 = new LinearLayout(this);
                linearLayout17.setOrientation(1);
                linearLayout17.setPadding(n0(12.0f), n0(8.0f), n0(8.0f), n0(8.0f));
                LinearLayout linearLayout18 = new LinearLayout(this);
                linearLayout18.setGravity(16);
                this.k6[i12] = new C0008c(this, i12);
                linearLayout18.addView(this.k6[i12], new LinearLayout.LayoutParams(n0(26.0f), n0(26.0f)));
                linearLayout18.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
                this.j6[i12] = new C0016e(this);
                linearLayout18.addView(this.j6[i12], new LinearLayout.LayoutParams(n0(32.0f), n0(18.0f)));
                linearLayout17.addView(linearLayout18);
                linearLayout17.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1.0f));
                TextView m214 = m2(17.0f, AbstractC0020f.f116a, true);
                m214.setText(charSequenceArr6[i12][0]);
                linearLayout17.addView(m214);
                TextView m215 = m2(12.0f, AbstractC0020f.b, false);
                m215.setText(charSequenceArr6[i12][1]);
                linearLayout17.addView(m215, t2(1));
                this.Q5[i12] = m215;
                linearLayout17.setClickable(true);
                linearLayout17.setOnClickListener(new ViewOnClickListenerC0062p1(this, i12));
                this.P5[i12] = linearLayout17;
                LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                if (i12 > 0) {
                    layoutParams4.leftMargin = n0(8.0f);
                }
                linearLayout16.addView(linearLayout17, layoutParams4);
            }
        }
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams5.topMargin = n0(6.0f);
        B3.addView(linearLayout16, layoutParams5);
        this.q2 = m2(16.0f, f7, true);
        this.r2 = m2(16.0f, f7, true);
        this.s2 = m2(16.0f, f7, true);
        linearLayout.addView(B3, D2(1.05f, 12));
        this.Y1.setOnClickListener(new ViewOnClickListenerC0066q1(this));
        v1();
        return linearLayout;
    }

    void v1() {
        SharedPreferences sharedPreferences = getSharedPreferences("util", 0);
        int i = 0;
        while (i < 4) {
            if (this.P5[i] != null) {
                boolean z = i < 3 ? sharedPreferences.getBoolean(x7[i], false) : false;
                this.P5[i].setBackgroundDrawable(J1(z ? 2018279142 : AbstractC0020f.h, z ? -426325761 : AbstractC0020f.o, 15));
                this.Q5[i].setTextColor(z ? -2299649 : AbstractC0020f.b);
                C0016e c0016e = this.j6[i];
                if (c0016e != null) {
                    c0016e.a(z);
                }
                C0008c c0008c = this.k6[i];
                if (c0008c != null) {
                    c0008c.a(z);
                }
            }
            i++;
        }
    }

    Button w(String str) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextSize(2, 20.0f);
        button.setTextColor(f7);
        button.setBackgroundDrawable(J1(j7, k7, 12));
        button.setPadding(n0(16.0f), 0, n0(16.0f), 0);
        return button;
    }

    void w1(int i) {
        if (i == 3) {
            d0();
            return;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("util", 0);
        String[] strArr = x7;
        boolean z = sharedPreferences.getBoolean(strArr[i], false);
        boolean z2 = !z;
        if (i == 1 && ChargeService.c(this)) {
            Toast.makeText(this, "충전 모드가 계기판을 쓰고 있습니다", 0).show();
            return;
        }
        SharedPreferences.Editor putBoolean = sharedPreferences.edit().putBoolean(strArr[i], z2);
        if (i == 0) {
            this.P6 = System.currentTimeMillis();
            if (z) {
                int i2 = sharedPreferences.getInt("n_bl", -1);
                int i3 = sharedPreferences.getInt("n_ik", -1);
                float f = sharedPreferences.getFloat("n_tp", -1.0f);
                E1(1, 65, new int[][]{(f < 15.0f || f > 30.0f) ? null : new int[]{28, l2(f)}, i3 == 1 ? new int[]{11, 1} : null, (i2 < 3 || i2 > 9) ? new int[]{51, 1} : new int[]{5, i2}});
            } else {
                putBoolean.putInt("n_bl", this.b6).putInt("n_ik", this.c6).putFloat("n_tp", this.d6);
                E1(1, 65, new int[][]{new int[]{5, 2}, new int[]{11, 4}, new int[]{28, l2(22.0f)}});
            }
        }
        putBoolean.apply();
        v1();
        if (A7 || i == 0) {
            return;
        }
        new Thread(new RunnableC0069r1(this, i, z2, sharedPreferences), "evl-night").start();
    }

    float w2() {
        if (this.z2 < 0.0f) {
            this.z2 = Math.max(0.75f, Math.min(1.25f, (getResources().getDisplayMetrics().widthPixels / getResources().getDisplayMetrics().density) / 1280.0f));
        }
        return this.z2;
    }

    String x(String str) {
        if (A7) {
            return null;
        }
        String I1 = I1(new File(getFilesDir(), "cache-" + str + ".txt"));
        if (I1 == null || I1.length() == 0) {
            return null;
        }
        return I1;
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x01cf  */
    /* JADX WARN: Removed duplicated region for block: B:103:0x022e  */
    /* JADX WARN: Removed duplicated region for block: B:106:0x025e  */
    /* JADX WARN: Removed duplicated region for block: B:109:0x028f  */
    /* JADX WARN: Removed duplicated region for block: B:112:0x02d8  */
    /* JADX WARN: Removed duplicated region for block: B:115:0x02f3  */
    /* JADX WARN: Removed duplicated region for block: B:118:0x02fd  */
    /* JADX WARN: Removed duplicated region for block: B:121:0x032d  */
    /* JADX WARN: Removed duplicated region for block: B:124:0x0336  */
    /* JADX WARN: Removed duplicated region for block: B:127:0x0369  */
    /* JADX WARN: Removed duplicated region for block: B:146:0x03be  */
    /* JADX WARN: Removed duplicated region for block: B:149:0x03cf  */
    /* JADX WARN: Removed duplicated region for block: B:152:0x03ef  */
    /* JADX WARN: Removed duplicated region for block: B:155:0x03f9  */
    /* JADX WARN: Removed duplicated region for block: B:158:0x0421  */
    /* JADX WARN: Removed duplicated region for block: B:161:0x0433  */
    /* JADX WARN: Removed duplicated region for block: B:168:0x0456  */
    /* JADX WARN: Removed duplicated region for block: B:171:0x047b  */
    /* JADX WARN: Removed duplicated region for block: B:174:0x047d  */
    /* JADX WARN: Removed duplicated region for block: B:178:0x0458  */
    /* JADX WARN: Removed duplicated region for block: B:180:0x0437  */
    /* JADX WARN: Removed duplicated region for block: B:183:0x0423  */
    /* JADX WARN: Removed duplicated region for block: B:184:0x03fb  */
    /* JADX WARN: Removed duplicated region for block: B:188:0x03f2  */
    /* JADX WARN: Removed duplicated region for block: B:189:0x03d1  */
    /* JADX WARN: Removed duplicated region for block: B:192:0x03c0  */
    /* JADX WARN: Removed duplicated region for block: B:196:0x0338  */
    /* JADX WARN: Removed duplicated region for block: B:200:0x032f  */
    /* JADX WARN: Removed duplicated region for block: B:201:0x02ff  */
    /* JADX WARN: Removed duplicated region for block: B:202:0x02db  */
    /* JADX WARN: Removed duplicated region for block: B:206:0x01bd  */
    /* JADX WARN: Removed duplicated region for block: B:207:0x01b3  */
    /* JADX WARN: Removed duplicated region for block: B:208:0x00f7  */
    /* JADX WARN: Removed duplicated region for block: B:209:0x00e9  */
    /* JADX WARN: Removed duplicated region for block: B:210:0x00de  */
    /* JADX WARN: Removed duplicated region for block: B:211:0x00d0  */
    /* JADX WARN: Removed duplicated region for block: B:212:0x00be  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00cb  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x00d9  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00e7  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x00f5  */
    /* JADX WARN: Removed duplicated region for block: B:50:0x0111  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x016c  */
    /* JADX WARN: Removed duplicated region for block: B:90:0x01a4 A[EDGE_INSN: B:90:0x01a4->B:91:0x01a4 BREAK  A[LOOP:1: B:70:0x0169->B:79:0x0197], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:93:0x01ad  */
    /* JADX WARN: Removed duplicated region for block: B:96:0x01b8  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void x0(Map map) {
        String str;
        String str2;
        String str3;
        int i;
        int i2;
        int[] iArr;
        int i3;
        F2[] f2Arr;
        int i4;
        int i5 = 0;
        String charSequence;
        String str4 = "";
        int i6;
        int V0;
        int i8 = 0;
        StringBuilder sb;
        String str5;
        int i9;
        int i10;
        int i11;
        w2[] w2VarArr;
        int i12;
        if (this.Y4 == null) {
            return;
        }
        updateCarTopXray(map);
        String str6 = "해제";
        boolean contains = this.B4.getText().toString().contains("해제");
        this.U4.setText(this.B4.getText());
        this.U4.setTextColor(contains ? f7 : l7);
        String charSequence2 = this.C4.getText().toString();
        boolean z = V0(map, "mTrunkOpenedState", 0) == 1;
        boolean z2 = !charSequence2.equals("없음") && charSequence2.length() > 0;
        TextView[] textViewArr = this.f5;
        if (z2) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(charSequence2);
            sb2.append(z ? " · 트렁크" : "");
            str = sb2.toString();
        } else {
            str = z ? "트렁크" : "없음";
        }
        z(textViewArr, str, z2 || z);
        int V02 = map.containsKey("sunroof") ? V0(map, "sunroof", -1) : -1;
        TextView[] textViewArr2 = this.g5;
        if (V02 == 1) {
            str3 = "열림";
        } else {
            if (V02 != 0) {
                str2 = "—";
                z(textViewArr2, str2, V02 == 1);
                int V03 = map.containsKey("winDrv") ? V0(map, "winDrv", -1) : -1;
                int V04 = map.containsKey("winPas") ? V0(map, "winPas", -1) : -1;
                z(this.d5, E2(V03), V03 <= 0);
                z(this.e5, E2(V04), V04 <= 0);
                int i13 = V03;
                w2[] w2VarArr2 = {this.x4, this.V, this.F3};
                i2 = 0;
                for (i = 3; i2 < i; i = 3) {
                    w2 w2Var = w2VarArr2[i2];
                    if (w2Var != null) {
                        w2VarArr = w2VarArr2;
                        i12 = V04;
                        w2Var.f(i13 > 0, V04 > 0, V02 == 1);
                    } else {
                        w2VarArr = w2VarArr2;
                        i12 = V04;
                    }
                    i2++;
                    V04 = i12;
                    w2VarArr2 = w2VarArr;
                }
                iArr = new int[]{V0(map, "seatDrv", -1), V0(map, "seatPas", -1)};
                i3 = 2;
                F2[] f2Arr2 = {this.Y4, this.Z4};
                f2Arr = new F2[]{this.a5, this.b5};
                i4 = 0;
                while (true) {
                    if (i4 >= i3) {
                        break;
                    }
                    int i14 = iArr[i4];
                    int[] iArr2 = iArr;
                    F2 f2 = f2Arr2[i4];
                    if (i14 == 6) {
                        i9 = i4;
                        i10 = -34243;
                        i11 = 1;
                    } else {
                        i9 = i4;
                        i10 = -34243;
                        i11 = i14 == 8 ? 2 : 0;
                    }
                    f2.d(i11, i10);
                    f2Arr[i9].d(i14 == 3 ? 1 : i14 == 5 ? 2 : 0, -12736257);
                    i4 = i9 + 1;
                    iArr = iArr2;
                    i3 = 2;
                }
                int[] iArr3 = iArr;
                int V05 = map.containsKey("wheelHeat") ? V0(map, "wheelHeat", -1) : -1;
                this.c5.d(V05 == 1 ? 1 : 0, -34243);
                if (SystemClock.uptimeMillis() - this.O6 > 2000) {
                    this.K6 = iArr3[0];
                    this.L6 = iArr3[1];
                    this.M6 = V05;
                }
                this.V4.setText(this.K4.getText().toString().replace(" ℃", "°").replace("℃", "°"));
                String webT1 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSavePresentWeatherInfoList[0].value");
                String extStr = this.S4.getText().toString().replace(" ℃", "°").replace("℃", "°");
                String webStr = "";
                try {
                    if (webT1 != null && webT1.length() > 0) {
                        webStr = String.format(Locale.US, "%.0f°", Float.valueOf(Float.parseFloat(webT1)));
                    }
                } catch (Exception ignored) {
                }
                this.W4.setText(webStr.length() > 0 ? ("현재 " + webStr + " · 차량 외기 " + extStr) : ("차량 외기 " + extStr));
                int V06 = V0(map, "mMainBlowerLevel", -1);
                if (SystemClock.uptimeMillis() - this.O6 > 2000) {
                    this.w5.a(Math.max(0, Math.min(8, V06 - 1)));
                }
                charSequence = this.N4.getText().toString();
                TextView textView = this.X4;
                StringBuilder sb3 = new StringBuilder();
                sb3.append("바람 방향  ");
                if (charSequence.equals("—")) {
                    charSequence = "—";
                }
                sb3.append(charSequence);
                sb3.append("   ·   풍량 ");
                sb3.append((Object) this.M4.getText());
                textView.setText(sb3.toString());
                boolean[] T = T(map);
                int V07 = V0(map, "mIntake", -1);
                if (SystemClock.uptimeMillis() - this.O6 > 2000) {
                    this.I6 = T;
                    this.J6 = V07;
                }
                b1(this.p5, 2, T[0], l7);
                b1(this.r5, 6, T[1], m7);
                b1(this.t5, 5, T[2], m7);
                b1(this.u5, 8, T[3], m7);
                b1(this.v5, 9, T[4], g7);
                b1(this.o5, 1, T[5], m7);
                str4 = V07 != 1 ? "내기" : V07 == 2 ? "외기" : "내기 · 외기";
                if (!this.q5.getText().toString().equals(str4)) {
                    this.q5.setText(str4);
                }
                b1(this.q5, V07 != 1 ? 3 : 4, T[6], m7);
                b1(this.s5, 7, T[7], l7);
                String replace = this.x0.getText().toString().replace("\n", " · ");
                P(this.h5, replace, !(this.x0.getCurrentTextColor() != n7) ? 2 : replace.equals("정상") ? 1 : 0);
                String[] strArr = {"전조등", "전조등", "상향등", "상향등", "제동등", "제동등"};
                String[] strArr2 = {"lowL", "lowR", "highL", "highR", "stopL", "stopR"};
                String str7 = "";
                i6 = 0;
                boolean z3 = false;
                for (i5 = 6; i6 < i5; i5 = 6) {
                    if (map.containsKey(strArr2[i6])) {
                        z3 = true;
                    }
                    String[] strArr3 = strArr;
                    if (V0(map, strArr2[i6], 0) > 0 && !str7.contains(strArr3[i6])) {
                        if (str7.length() == 0) {
                            sb = new StringBuilder();
                            str5 = strArr3[i6];
                        } else {
                            sb = new StringBuilder();
                            sb.append(str7.replace(" 확인", ""));
                            sb.append(" · ");
                            str5 = strArr3[i6];
                        }
                        sb.append(str5);
                        sb.append(" 확인");
                        str7 = sb.toString();
                    }
                    i6++;
                    strArr = strArr3;
                }
                P(this.i5, z3 ? "—" : str7.length() > 0 ? str7 : "정상", z3 ? 1 : str7.length() > 0 ? 2 : 0);
                String replace2 = this.t1.getText().toString().replace("\n", " · ");
                P(this.j5, replace2.startsWith("부족") ? "보충 필요" : replace2, replace2.startsWith("부족") ? 2 : replace2.equals("정상") ? 1 : 0);
                P(this.k5, this.T4.getText().toString().replace("\n", " · "), this.T4.getCurrentTextColor() == n7 ? 2 : 1);
                V0 = V0(map, "epb", -1);
                TextView[] textViewArr3 = this.m5;
                str6 = V0 == 2 ? "잠김" : V0 == 1 ? "해제" : "—";
                i8 = 1;
                P(textViewArr3, str6, (V0 == 2 && this.Y6 != 1) ? 2 : 0);
                P(this.n5, this.D1, this.C5.getCurrentTextColor() == n7 ? 2 : 1);
                j(this.n5[1]);
                String charSequence3 = this.B5.getText().toString();
                P(this.l5, charSequence3, this.B5.getCurrentTextColor() == n7 ? 2 : charSequence3.equals("없음") ? 1 : 0);
            }
            str3 = "닫힘";
        }
        str2 = str3;
        z(textViewArr2, str2, V02 == 1);
        int V03 = map.containsKey("winDrv") ? V0(map, "winDrv", 0) : 0;
        int V04 = map.containsKey("winPas") ? V0(map, "winPas", 0) : 0;
        z(this.d5, E2(V03), V03 <= 0);
        z(this.e5, E2(V04), V04 <= 0);
        w2[] w2Closed = {this.x4, this.V, this.F3};
        for (int wi = 0; wi < w2Closed.length; wi++) {
            if (w2Closed[wi] != null) {
                w2Closed[wi].f(V03 > 0, V04 > 0, false);
            }
        }
        iArr = new int[]{V0(map, "seatDrv", -1), V0(map, "seatPas", -1)};
        F2[] f2Arr22 = {this.Y4, this.Z4};
        f2Arr = new F2[]{this.a5, this.b5};
        for (int seatIdx = 0; seatIdx < 2; seatIdx++) {
            int i14 = iArr[seatIdx];
            f2Arr22[seatIdx].d(i14 == 6 ? 1 : (i14 == 7 || i14 == 8) ? 2 : 0, -34243);
            f2Arr[seatIdx].d(i14 == 3 ? 1 : (i14 == 4 || i14 == 5) ? 2 : 0, -12736257);
        }
        int V05 = map.containsKey("wheelHeat") ? V0(map, "wheelHeat", 0) : 0;
        this.c5.d(V05 == 1 ? 1 : 0, -34243);
        if (SystemClock.uptimeMillis() - this.O6 > 2000) {
        }
        this.V4.setText(this.K4.getText().toString().replace(" ℃", "°").replace("℃", "°"));
        String webT12 = t1(this.R, "res_weather_info_from_cds_to_tmu", "mReadAndSavePresentWeatherInfoList[0].value");
        String extStr2 = this.S4.getText().toString().replace(" ℃", "°").replace("℃", "°");
        String webStr2 = "";
        try {
            if (webT12 != null && webT12.length() > 0) {
                webStr2 = String.format(Locale.US, "%.0f°", Float.valueOf(Float.parseFloat(webT12)));
            }
        } catch (Exception ignored) {
        }
        this.W4.setText(webStr2.length() > 0 ? ("현재 " + webStr2 + " · 차량 외기 " + extStr2) : ("차량 외기 " + extStr2));
        int V062 = V0(map, "mMainBlowerLevel", -1);
        if (SystemClock.uptimeMillis() - this.O6 > 2000) {
        }
        charSequence = this.N4.getText().toString();
        TextView textView2 = this.X4;
        StringBuilder sb32 = new StringBuilder();
        sb32.append("바람 방향  ");
        if (charSequence.equals("—")) {
        }
        sb32.append(charSequence);
        sb32.append("   ·   풍량 ");
        sb32.append((Object) this.M4.getText());
        textView2.setText(sb32.toString());
        boolean[] T2 = T(map);
        int V072 = V0(map, "mIntake", -1);
        if (SystemClock.uptimeMillis() - this.O6 > 2000) {
        }
        b1(this.p5, 2, T2[0], l7);
        b1(this.r5, 6, T2[1], m7);
        b1(this.t5, 5, T2[2], m7);
        b1(this.u5, 8, T2[3], m7);
        b1(this.v5, 9, T2[4], g7);
        b1(this.o5, 1, T2[5], m7);
        if (V072 != 1) {
        }
        if (!this.q5.getText().toString().equals(str4)) {
        }
        b1(this.q5, V072 != 1 ? 3 : 4, T2[6], m7);
        b1(this.s5, 7, T2[7], l7);
        String replace3 = this.x0.getText().toString().replace("\n", " · ");
        P(this.h5, replace3, !(this.x0.getCurrentTextColor() != n7) ? 2 : replace3.equals("정상") ? 1 : 0);
        String[] strArr4 = {"전조등", "전조등", "상향등", "상향등", "제동등", "제동등"};
        String[] strArr22 = {"lowL", "lowR", "highL", "highR", "stopL", "stopR"};
        String str72 = "";
        i6 = 0;
        boolean z32 = false;
        while (i6 < i5) {
            break;
        }
        P(this.i5, z32 ? "—" : str72.length() > 0 ? str72 : "정상", z32 ? 1 : str72.length() > 0 ? 2 : 0);
        String replace22 = this.t1.getText().toString().replace("\n", " · ");
        P(this.j5, replace22.startsWith("부족") ? "보충 필요" : replace22, replace22.startsWith("부족") ? 2 : replace22.equals("정상") ? 1 : 0);
        P(this.k5, this.T4.getText().toString().replace("\n", " · "), this.T4.getCurrentTextColor() == n7 ? 2 : 1);
        V0 = V0(map, "epb", -1);
        TextView[] textViewArr32 = this.m5;
        str6 = V0 == 2 ? "잠김" : V0 == 1 ? "해제" : "—";
        P(textViewArr32, str6, (V0 == 2 && this.Y6 != 1) ? 2 : 0);
        P(this.n5, this.D1, this.C5.getCurrentTextColor() == n7 ? 2 : 1);
        j(this.n5[1]);
        String charSequence32 = this.B5.getText().toString();
        P(this.l5, charSequence32, this.B5.getCurrentTextColor() == n7 ? 2 : charSequence32.equals("없음") ? 1 : 0);
    }

    TextView x2(LinearLayout linearLayout, String str, float f, int i, boolean z, int i2) {
        TextView m2 = m2(f, i, z);
        m2.setText(str);
        linearLayout.addView(m2, t2(i2));
        return m2;
    }

    void y(String str, String str2) {
        if (A7) {
            return;
        }
        try {
            File file = new File(getFilesDir(), "cache-" + str + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(str2.getBytes("UTF-8"));
            fileOutputStream.close();
            file.renameTo(new File(getFilesDir(), "cache-" + str + ".txt"));
        } catch (Throwable unused) {
        }
    }

    void y0(Map map, long j, float f) {
        float v0 = v0(map, "tripClimWh", -1.0f);
        float v02 = v0(map, "tripLdcWh", -1.0f);
        if (v0 >= 0.0f && v02 >= 0.0f) {
            long[] jArr = (long[]) this.V5.peekLast();
            if (jArr != null && (v0 < jArr[1] || v02 < jArr[2])) {
                this.V5.clear();
            }
            if (jArr == null || j - jArr[0] > 20000) {
                this.V5.add(new long[]{j, (long) v0, (long) v02});
            }
            while (this.V5.size() > 2 && j - ((long[]) this.V5.peekFirst())[0] > 600000) {
                this.V5.pollFirst();
            }
        }
        if (A7) {
            A1(new float[]{0.42f, 0.31f, 0.45f}, 1.18f);
            this.U5.setText("");
            return;
        }
        long[] jArr2 = (long[]) this.V5.peekFirst();
        long[] jArr3 = (long[]) this.V5.peekLast();
        float f2 = jArr2 != null ? (jArr3[0] - jArr2[0]) / 3600000.0f : 0.0f;
        if (3600.0f * f2 < 60.0f) {
            A1(null, -1.0f);
            this.U5.setText("1분 뒤 표시");
            return;
        }
        float f3 = ((jArr3[1] - jArr2[1]) / f2) / 1000.0f;
        float f4 = ((jArr3[2] - jArr2[2]) / f2) / 1000.0f;
        float f5 = f3 + f4;
        A1(new float[]{f3, f4, f > f5 ? f - f5 : 0.0f}, Math.max(f, f5));
        this.U5.setText("");
    }

    void y1(TextView textView, int i, String str, String str2) {
        if (i != 1) {
            str = i == 0 ? str2 : "—";
        }
        textView.setText(str);
        textView.setTextColor(i == 1 ? n7 : f7);
    }

    void z(TextView[] textViewArr, String str, boolean z) {
        textViewArr[1].setText(str);
        textViewArr[1].setTextColor(z ? n7 : f7);
        ((View) textViewArr[0].getParent()).setVisibility(z ? 0 : 4);
    }

    void z0() {
        String str;
        String str2;
        if (this.x5 == null) {
            return;
        }
        String[] split = this.v1.getText().toString().split("\n");
        String[] split2 = split[0].split(" · ");
        String str3 = "—";
        this.x5.setText((split2.length <= 0 || split2[0].length() <= 0) ? "—" : split2[0]);
        if (split.length > 1) {
            str = "";
            str2 = str;
            for (String str4 : split[1].split(" · ")) {
                if (str4.startsWith("주행 ")) {
                    str = str4.substring(3);
                } else if (str4.startsWith("정차 ")) {
                    str2 = str4.substring(3);
                }
            }
        } else {
            str = "";
            str2 = str;
        }
        TextView textView = this.y5;
        if (str.length() > 0) {
            str3 = str;
        } else if (split2.length > 1) {
            str3 = split2[1];
        }
        textView.setText(str3);
        this.A5.setText(this.o1.getText().toString().replace(" km/kWh", ""));
        TextView textView2 = this.z5;
        StringBuilder sb = new StringBuilder();
        sb.append(split2.length > 1 ? "전체 " + split2[1] : "");
        sb.append(str2.length() > 0 ? "  ·  정차 " + str2 : "");
        textView2.setText(sb.toString());
    }

    GradientDrawable z1() {
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{casper.ev.open.app.M0.f, casper.ev.open.app.M0.g, casper.ev.open.app.M0.h});
        if (casper.ev.open.app.M0.i != 0) {
            gradientDrawable.setStroke(n0(1.0f), casper.ev.open.app.M0.i);
        }
        gradientDrawable.setCornerRadius(n0(casper.ev.open.app.M0.j));
        return gradientDrawable;
    }

    void z2() {
        long currentTimeMillis = System.currentTimeMillis();
        if (A7 || currentTimeMillis - this.X5 < 10000) {
            return;
        }
        this.X5 = currentTimeMillis;
        new Thread(new RunnableC0091y1(this), "evl-v2l").start();
    }
}
