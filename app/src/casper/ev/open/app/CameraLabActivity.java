package casper.ev.open.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.graphics.YuvImage;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Camera;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Admin-only Gen5W Camera & H-SCAN CAN Lab (Item 4):
 * - Stage 1: Probes Camera.getNumberOfCameras() & /dev/video* and renders Camera(id) -> SurfaceTexture
 *            via zero-copy GPU TextureView, with strict release() safety guards (onPause/onStop/onDestroy/reverse-gear).
 * - Stage 2: Downsamples live frames to 320x240 or 480x270 and streams over direct USB AOA/Bulk
 *            to Galaxy S9 HUD to benchmark JPEG (q=75) vs Raw NV21 vs Raw RGB565 latency, size, FPS & CPU.
 * - CAN Lab: Calls vehicle-mod op=12 to inspect tm_hscan_service / bcm / hscan_mux signals
 *            (gear, steering angle, turn signal, BCW).
 *
 * Strictly Android 4.4.2 (API 19) / Java 7-8 compatible.
 */
@SuppressWarnings("deprecation")
public class CameraLabActivity extends Activity implements TextureView.SurfaceTextureListener {

    private static final String TAG = "CasperCamLab";
    private static final String BENCH_LOG_NAME = "hud-cam-bench.log";
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private static final class RawJob {
        final byte[] nv21;
        final int srcW;
        final int srcH;
        final Bitmap gpuBitmap;

        RawJob(byte[] nv21, int srcW, int srcH, Bitmap gpuBitmap) {
            this.nv21 = nv21;
            this.srcW = srcW;
            this.srcH = srcH;
            this.gpuBitmap = gpuBitmap;
        }
    }

    private float density = 1.0f;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    private TextureView previewView;
    private SurfaceTexture activeSurfaceTexture;
    private TextView previewHintTv;
    private TextView benchTv;
    private TextView logTv;
    private ScrollView logScroll;
    private Button camStartBtn;
    private Button streamToggleBtn;
    private Button formatBtn;
    private Button resBtn;
    private Button captureModeBtn;
    private Button camIdBtn;

    private static final long STAGE_TIMEOUT_MS = 3000L;
    private HandlerThread camThread;
    private Handler camHandler;
    private final AtomicInteger camSessionGen = new AtomicInteger(0);
    private volatile Camera camera;
    private int selectedCamId = 0;
    private int cameraCount = 0;
    private int previewW = 640;
    private int previewH = 480;
    private volatile boolean previewRunning = false;
    private volatile boolean cameraBusy = false;
    private volatile boolean camHalInFlight = false;
    private volatile String currentCamStage = "";
    private volatile boolean firstFrameLogged = false;
    private volatile boolean streamingToS9 = false;
    private final ArrayList<String> logLines = new ArrayList<String>();
    private Runnable activeTimeoutRunnable;

    // Benchmark config — default to ZERO-COPY SAMPLED RGB565 (no JPEG encode/decode)
    private volatile int txFormat = HudUsbHost.CAM_FMT_RGB565; // 3=RGB565(Zero-Copy), 2=NV21, 1=JPEG75
    private volatile int targetW = 320;
    private volatile int targetH = 240;
    private volatile boolean useGpuBitmapCapture = false; // false=PreviewCallbackWithBuffer, true=TextureView.getBitmap

    // Streaming worker (coalesced single slot so camera callback never stalls)
    private final AtomicReference<RawJob> pendingJob = new AtomicReference<RawJob>(null);
    private final Object workerSignal = new Object();
    private Thread streamWorker;
    private volatile boolean workerAlive = false;

    // Reusable single-buffer zero-copy pre-framed CHUD packet: [9B CHUD][17B CAM][pixel bytes]
    private static final int PREFRAME_OFFSET = HudUsbHost.HEADER_SIZE + HudUsbHost.CAM_HEADER_SIZE;
    private byte[] preFramedCamBuf;
    private byte[] downNv21Buf;
    private byte[] rgb565Buf;
    private final ByteArrayOutputStream jpegBaos = new ByteArrayOutputStream(32768);

    // Rolling benchmark stats
    private volatile int txSeq = 0;
    private volatile int txSuccessFrames = 0;
    private volatile int txDroppedFrames = 0;
    private volatile float avgEncodeMs = 0f;
    private volatile float avgUsbTxMs = 0f;
    private volatile float avgFrameKb = 0f;
    private volatile float currentTxFps = 0f;
    private volatile float currentTxKBps = 0f;
    private volatile float currentCpuPct = 0f;
    private long fpsWinStartMs = 0L;
    private int fpsWinFrames = 0;
    private long fpsWinBytes = 0L;
    private long lastCpuWallMs = 0L;
    private long lastCpuProcMs = 0L;

    private final Runnable monitorTask = new Runnable() {
        @Override
        public void run() {
            // Automatic reverse-gear safety guard: release camera immediately so stock RVC is never blocked
            if (previewRunning && HudBridgeService.isReverseGearActive()) {
                releaseCameraSafely("후진 기어 감지 -> 안전 자동 해제");
            }
            if (streamingToS9 && useGpuBitmapCapture && previewRunning && previewView != null && previewView.isAvailable()) {
                try {
                    Bitmap bmp = previewView.getBitmap(targetW, targetH);
                    if (bmp != null) {
                        enqueueJob(new RawJob(null, targetW, targetH, bmp));
                    }
                } catch (Throwable ignored) {
                }
            }
            updateBenchText();
            uiHandler.postDelayed(this, streamingToS9 && useGpuBitmapCapture ? 80L : 250L);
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        density = getResources().getDisplayMetrics().density;

        try {
            cameraCount = Camera.getNumberOfCameras();
        } catch (Throwable ignored) {
            cameraCount = 0;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0A0F1A);
        root.setPadding(dp(72), dp(12), dp(16), dp(12));

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("카메라 입력 · S9 USB 전송 벤치마크 · CAN(hscan) 검증");
        title.setTextColor(0xFFF8FAFC);
        title.setTextSize(17.0f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        Button emergencyReleaseBtn = makeBtn("즉시 해제 (Release)", 0xFFB91C1C, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                releaseCameraSafely("사용자 즉시 해제");
            }
        });
        header.addView(emergencyReleaseBtn, new LinearLayout.LayoutParams(dp(150), dp(36)));

        Button closeBtn = makeBtn("닫기", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                releaseCameraSafely("화면 종료");
                finish();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(80), dp(36));
        closeLp.leftMargin = dp(8);
        header.addView(closeBtn, closeLp);
        root.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 2-column body
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        bodyLp.topMargin = dp(10);

        // Left: Live TextureView + benchmark metrics
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setPadding(dp(10), dp(10), dp(10), dp(10));
        left.setBackgroundDrawable(boxBg(0xFF111827, 0xFF1E3A5F, 12));

        FrameLayout previewBox = new FrameLayout(this);
        previewBox.setBackgroundColor(Color.BLACK);
        previewView = new TextureView(this);
        previewView.setSurfaceTextureListener(this);
        previewBox.addView(previewView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        previewHintTv = new TextView(this);
        previewHintTv.setText("Camera(0) 대기 중 (Zero-Copy SurfaceTexture)\n시작 버튼을 누르면 라이브 출력을 검증합니다");
        previewHintTv.setTextColor(0xFF94A3B8);
        previewHintTv.setTextSize(13.0f);
        previewHintTv.setGravity(Gravity.CENTER);
        previewBox.addView(previewHintTv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        left.addView(previewBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        benchTv = new TextView(this);
        benchTv.setTextColor(0xFFE2E8F0);
        benchTv.setTextSize(11.5f);
        benchTv.setPadding(dp(8), dp(6), dp(8), dp(6));
        benchTv.setBackgroundDrawable(boxBg(0xFF0B1220, 0xFF334155, 8));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.topMargin = dp(8);
        left.addView(benchTv, bLp);

        body.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.52f));

        // Right: Controls + diagnostic log (cameras, /dev/video*, USB, CAN/hscan)
        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(dp(10), dp(10), dp(10), dp(10));
        right.setBackgroundDrawable(boxBg(0xFF111827, 0xFF1E3A5F, 12));
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.48f);
        rLp.leftMargin = dp(10);

        // Row 1: Camera start + Camera ID
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        camStartBtn = makeBtn("1단계: Camera 시작", 0xFF065F46, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (previewRunning || cameraBusy) {
                    releaseCameraSafely(previewRunning ? "사용자 중지" : "사용자 시작 중단");
                } else {
                    startCameraPreview();
                }
            }
        });
        camIdBtn = makeBtn("", 0xFF1E3A5F, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int max = Math.max(1, cameraCount);
                selectedCamId = (selectedCamId + 1) % max;
                if (previewRunning || cameraBusy) {
                    releaseCameraSafely("카메라 ID 변경 -> " + selectedCamId);
                }
                appendLog("카메라 ID 선택: " + selectedCamId + "/" + max + " ('1단계: Camera 시작'을 눌러 실행)");
                updateButtons();
            }
        });
        row1.addView(camStartBtn, new LinearLayout.LayoutParams(0, dp(36), 1.3f));
        LinearLayout.LayoutParams r1b = new LinearLayout.LayoutParams(0, dp(36), 0.7f);
        r1b.leftMargin = dp(6);
        row1.addView(camIdBtn, r1b);
        right.addView(row1);

        // Row 2: Stage 2 S9 USB Stream Benchmark toggle + Format + Resolution
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        streamToggleBtn = makeBtn("", 0xFF1D4ED8, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                streamingToS9 = !streamingToS9;
                resetBenchStats();
                updateButtons();
                if (streamingToS9 && !previewRunning && !cameraBusy) {
                    startCameraPreview();
                }
                if (!streamingToS9) {
                    appendBenchSummaryToFile();
                }
            }
        });
        formatBtn = makeBtn("", 0xFF0E7490, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (txFormat == HudUsbHost.CAM_FMT_JPEG) {
                    txFormat = HudUsbHost.CAM_FMT_NV21;
                } else if (txFormat == HudUsbHost.CAM_FMT_NV21) {
                    txFormat = HudUsbHost.CAM_FMT_RGB565;
                } else {
                    txFormat = HudUsbHost.CAM_FMT_JPEG;
                }
                resetBenchStats();
                updateButtons();
            }
        });
        row2.addView(streamToggleBtn, new LinearLayout.LayoutParams(0, dp(36), 1.15f));
        LinearLayout.LayoutParams r2b = new LinearLayout.LayoutParams(0, dp(36), 0.85f);
        r2b.leftMargin = dp(6);
        row2.addView(formatBtn, r2b);
        right.addView(row2, marginTop(6));

        // Row 3: Resolution + Capture source
        LinearLayout row3 = new LinearLayout(this);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        resBtn = makeBtn("", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (targetW == 320) {
                    targetW = 480;
                    targetH = 270;
                } else {
                    targetW = 320;
                    targetH = 240;
                }
                resetBenchStats();
                updateButtons();
            }
        });
        captureModeBtn = makeBtn("", 0xFF334155, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                useGpuBitmapCapture = !useGpuBitmapCapture;
                resetBenchStats();
                updateButtons();
            }
        });
        row3.addView(resBtn, new LinearLayout.LayoutParams(0, dp(34), 1.0f));
        LinearLayout.LayoutParams r3b = new LinearLayout.LayoutParams(0, dp(34), 1.0f);
        r3b.leftMargin = dp(6);
        row3.addView(captureModeBtn, r3b);
        right.addView(row3, marginTop(6));

        // Row 4: Probes (Camera+/dev/video*, CAN/hscan_mux, USB 04e8)
        LinearLayout row4 = new LinearLayout(this);
        row4.setOrientation(LinearLayout.HORIZONTAL);
        Button probeCamBtn = makeBtn("카메라·/dev/video*", 0xFF475569, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLogText(probeCamerasAndVideoNodes());
            }
        });
        Button probeCanBtn = makeBtn("CAN·hscan_mux 탐색", 0xFF4338CA, Color.WHITE, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setLogText("CAN / hscan_mux / media.rearcamera 심층 탐색 중...");
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final String res = HudBridgeService.probeCanSignals();
                        final String savedPath = saveCanProbeLog(res);
                        uiHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (savedPath != null) {
                                    setLogText(res + "\n[저장 완료] " + savedPath);
                                } else {
                                    setLogText(res);
                                }
                            }
                        });
                    }
                }, "casper-can-probe").start();
            }
        });
        row4.addView(probeCamBtn, new LinearLayout.LayoutParams(0, dp(34), 1.0f));
        LinearLayout.LayoutParams r4b = new LinearLayout.LayoutParams(0, dp(34), 1.0f);
        r4b.leftMargin = dp(6);
        row4.addView(probeCanBtn, r4b);
        right.addView(row4, marginTop(6));

        logScroll = new ScrollView(this);
        logTv = new TextView(this);
        logTv.setTextColor(0xFF93C5FD);
        logTv.setTextSize(11.0f);
        logTv.setTypeface(Typeface.MONOSPACE);
        logTv.setPadding(dp(8), dp(8), dp(8), dp(8));
        logScroll.setBackgroundDrawable(boxBg(0xFF0B1220, 0xFF334155, 8));
        logScroll.addView(logTv);
        LinearLayout.LayoutParams lsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        lsLp.topMargin = dp(8);
        right.addView(logScroll, lsLp);

        body.addView(right, rLp);
        root.addView(body, bodyLp);
        setContentView(root);

        ensureCamHandler();
        updateButtons();
        setLogText(probeCamerasAndVideoNodes());
        updateBenchText();
    }

    @Override
    protected void onResume() {
        super.onResume();
        HudBridgeService.start(this);
        startStreamWorker();
        uiHandler.removeCallbacks(monitorTask);
        uiHandler.post(monitorTask);
    }

    @Override
    protected void onPause() {
        uiHandler.removeCallbacks(monitorTask);
        releaseCameraSafely("onPause 안전 해제");
        stopStreamWorker();
        super.onPause();
    }

    @Override
    protected void onStop() {
        releaseCameraSafely("onStop 안전 해제");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        clearStageTimeout();
        releaseCameraSafely("onDestroy 안전 해제");
        stopStreamWorker();
        quitCamThread();
        super.onDestroy();
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        activeSurfaceTexture = surface;
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        activeSurfaceTexture = surface;
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        releaseCameraSafely("SurfaceTexture 파괴 안전 해제");
        activeSurfaceTexture = null;
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        // Zero-copy GPU frame rendered directly to TextureView
        if (!firstFrameLogged && previewRunning) {
            firstFrameLogged = true;
            appendLog("[프레임 수신] 첫 영상 프레임 도착 (" + previewW + "x" + previewH + ")");
        }
    }

    private synchronized void ensureCamHandler() {
        if (camThread == null || !camThread.isAlive()) {
            camThread = new HandlerThread("casper-cam-hal");
            camThread.start();
            camHandler = new Handler(camThread.getLooper());
        }
    }

    private synchronized void quitCamThread() {
        final HandlerThread ht = camThread;
        final Handler h = camHandler;
        camThread = null;
        camHandler = null;
        if (ht != null) {
            if (camHalInFlight || h == null) {
                try {
                    ht.quit();
                } catch (Throwable ignored) {
                }
            } else {
                h.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            ht.quitSafely();
                        } catch (Throwable ignored) {
                            try {
                                ht.quit();
                            } catch (Throwable ignored2) {
                            }
                        }
                    }
                });
            }
        }
    }

    private void armStageTimeout(final int gen, final String stageName) {
        currentCamStage = stageName;
        uiHandler.post(new Runnable() {
            @Override
            public void run() {
                if (activeTimeoutRunnable != null) {
                    uiHandler.removeCallbacks(activeTimeoutRunnable);
                }
                Runnable timeout = new Runnable() {
                    @Override
                    public void run() {
                        if (camSessionGen.get() == gen && (cameraBusy || camHalInFlight)) {
                            appendLog("[타임아웃 경고] 3초 이상 응답 없음 (" + stageName + ") — HAL 블로킹 의심. '즉시 해제' 버튼으로 중단 가능");
                            if (previewHintTv != null) {
                                previewHintTv.setText("경고: " + stageName + " 3초 초과 응답 없음\n'즉시 해제' 버튼을 눌러 중단하세요");
                                previewHintTv.setVisibility(View.VISIBLE);
                            }
                            updateButtons();
                        }
                    }
                };
                activeTimeoutRunnable = timeout;
                uiHandler.postDelayed(timeout, STAGE_TIMEOUT_MS);
            }
        });
    }

    private void clearStageTimeout() {
        uiHandler.post(new Runnable() {
            @Override
            public void run() {
                if (activeTimeoutRunnable != null) {
                    uiHandler.removeCallbacks(activeTimeoutRunnable);
                    activeTimeoutRunnable = null;
                }
            }
        });
    }

    private boolean isSessionCancelled(int gen) {
        return camSessionGen.get() != gen || isFinishing();
    }

    private void postHintAndButtons(final String hintText, final boolean showHint) {
        uiHandler.post(new Runnable() {
            @Override
            public void run() {
                if (previewHintTv != null) {
                    if (hintText != null) {
                        previewHintTv.setText(hintText);
                    }
                    previewHintTv.setVisibility(showHint ? View.VISIBLE : View.GONE);
                }
                updateButtons();
            }
        });
    }

    private void startCameraPreview() {
        if (HudBridgeService.isReverseGearActive()) {
            appendLog("[안전 가드] 후진 기어(R) 상태에서는 순정 후방카메라 보호를 위해 Camera를 열지 않습니다.");
            return;
        }
        final SurfaceTexture st = activeSurfaceTexture != null
                ? activeSurfaceTexture
                : (previewView != null ? previewView.getSurfaceTexture() : null);
        if (st == null) {
            appendLog("SurfaceTexture 준비 대기 중입니다. 잠시 후 다시 눌러 주세요.");
            return;
        }
        if (cameraBusy) {
            appendLog("이미 카메라 시작 작업이 진행 중입니다. 중단하려면 '즉시 해제'를 누르세요.");
            return;
        }

        final int gen = camSessionGen.incrementAndGet();
        final int camId = selectedCamId;
        cameraBusy = true;
        previewRunning = false;
        firstFrameLogged = false;
        postHintAndButtons("Camera(" + camId + ") 초기화 중...", true);

        ensureCamHandler();
        Handler h = camHandler;
        if (h == null) {
            cameraBusy = false;
            appendLog("[실패] 카메라 백그라운드 스레드 생성 실패");
            postHintAndButtons("카메라 스레드 오류", true);
            return;
        }

        h.post(new Runnable() {
            @Override
            public void run() {
                runCameraStartSequence(gen, camId, st);
            }
        });
    }

    private void runCameraStartSequence(final int gen, final int camId, SurfaceTexture st) {
        long t0 = SystemClock.elapsedRealtime();
        try {
            if (camera != null) {
                releaseCameraDirectly("재시작 전 정리");
            }
            if (isSessionCancelled(gen)) {
                return;
            }

            // Stage 1: Camera.open()
            armStageTimeout(gen, "1) open 시작");
            appendLog("1) open 시작 (Cam ID: " + camId + ")");
            camHalInFlight = true;
            Camera cam = Camera.open(camId);
            camHalInFlight = false;

            if (cam == null) {
                clearStageTimeout();
                cameraBusy = false;
                appendLog("1) open 실패: Camera.open(" + camId + ") 반환값 null");
                postHintAndButtons("Camera.open(" + camId + ") 반환값 null", true);
                return;
            }
            if (isSessionCancelled(gen)) {
                appendLog("[취소됨] 뒤늦게 열린 Camera(" + camId + ") 즉시 release()");
                safeReleaseObj(cam);
                return;
            }

            camera = cam;
            cam.setErrorCallback(new Camera.ErrorCallback() {
                @Override
                public void onError(int error, Camera c) {
                    appendLog("[HAL 에러] Camera error=" + error + " -> 자동 해제");
                    releaseCameraSafely("Camera HAL 오류(" + error + ")");
                }
            });

            // Stage 2: open completed
            appendLog("2) open 완료 (" + (SystemClock.elapsedRealtime() - t0) + "ms)");
            if (isSessionCancelled(gen)) {
                releaseCameraDirectly("시작 취소");
                return;
            }

            // Stage 3: getParameters / supported sizes / setParameters
            armStageTimeout(gen, "3) params 설정");
            appendLog("3) params 설정");
            camHalInFlight = true;
            Camera.Parameters params = cam.getParameters();
            Camera.Size defSize = params.getPreviewSize();
            int defFmt = params.getPreviewFormat();
            if (defSize != null) {
                appendLog("   기본 프리뷰: " + defSize.width + "x" + defSize.height + " fmt=" + defFmt);
            }
            List<Camera.Size> sizes = params.getSupportedPreviewSizes();
            if (sizes != null && !sizes.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < sizes.size(); i++) {
                    if (i > 0) sb.append(", ");
                    Camera.Size s = sizes.get(i);
                    sb.append(s.width).append('x').append(s.height);
                }
                appendLog("   지원 해상도(" + sizes.size() + "개): " + sb.toString());
            } else {
                appendLog("   지원 해상도 목록 비어 있음");
            }

            Camera.Size chosen = pickSafeStandardPreviewSize(sizes);
            if (chosen != null) {
                previewW = chosen.width;
                previewH = chosen.height;
                params.setPreviewSize(previewW, previewH);
                appendLog("   선택 해상도: " + previewW + "x" + previewH);
            } else if (defSize != null) {
                previewW = defSize.width;
                previewH = defSize.height;
                appendLog("   기본 해상도 유지: " + previewW + "x" + previewH);
            }
            try {
                params.setPreviewFormat(ImageFormat.NV21);
            } catch (Throwable t) {
                appendLog("   경고: NV21 포맷 설정 미지원 (" + t.getClass().getSimpleName() + ")");
            }
            try {
                cam.setParameters(params);
            } catch (Throwable t) {
                appendLog("   경고: setParameters 예외 (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")");
            }
            camHalInFlight = false;

            if (isSessionCancelled(gen)) {
                appendLog("[취소됨] params 설정 후 즉시 release()");
                releaseCameraDirectly("시작 취소");
                return;
            }

            // Stage 4: setPreviewTexture + callback buffers
            armStageTimeout(gen, "4) texture 바인딩");
            appendLog("4) texture 바인딩 (" + previewW + "x" + previewH + ")");
            camHalInFlight = true;
            cam.setPreviewTexture(st);
            int bufBytes = (previewW * previewH * ImageFormat.getBitsPerPixel(ImageFormat.NV21)) / 8;
            if (bufBytes > 0) {
                cam.addCallbackBuffer(new byte[bufBytes]);
                cam.addCallbackBuffer(new byte[bufBytes]);
                cam.setPreviewCallbackWithBuffer(previewCallback);
            }
            camHalInFlight = false;

            if (isSessionCancelled(gen)) {
                appendLog("[취소됨] texture 바인딩 후 즉시 release()");
                releaseCameraDirectly("시작 취소");
                return;
            }

            // Stage 5: startPreview
            armStageTimeout(gen, "5) startPreview 호출");
            appendLog("5) startPreview 호출");
            camHalInFlight = true;
            cam.startPreview();
            camHalInFlight = false;
            clearStageTimeout();

            if (isSessionCancelled(gen)) {
                appendLog("[취소됨] startPreview 완료 후 즉시 release()");
                releaseCameraDirectly("시작 취소");
                return;
            }

            previewRunning = true;
            cameraBusy = false;
            appendLog("5) startPreview 완료 — 프리뷰 대기 중 (" + previewW + "x" + previewH + ", 총 " + (SystemClock.elapsedRealtime() - t0) + "ms)");
            postHintAndButtons(null, false);
        } catch (Throwable t) {
            camHalInFlight = false;
            clearStageTimeout();
            cameraBusy = false;
            previewRunning = false;
            releaseCameraDirectly("오류 정리");
            Log.w(TAG, "Camera open/start failed", t);
            appendLog("[실패] 단계=" + currentCamStage + " / " + t.getClass().getSimpleName() + ": " + t.getMessage());
            postHintAndButtons("Camera(" + camId + ") 열기 실패\n" + t.getClass().getSimpleName(), true);
        }
    }

    private void releaseCameraSafely(final String reason) {
        camSessionGen.incrementAndGet();
        clearStageTimeout();
        if (streamingToS9) {
            streamingToS9 = false;
            appendBenchSummaryToFile();
        }
        boolean hadWork = previewRunning || cameraBusy || camera != null;
        previewRunning = false;
        cameraBusy = false;
        firstFrameLogged = false;

        if (!hadWork) {
            postHintAndButtons(reason != null ? "Camera 해제됨 (" + reason + ")" : null, true);
            return;
        }

        appendLog("[해제 요청] " + reason);
        postHintAndButtons("Camera 해제 중... (" + reason + ")", true);

        if (camHalInFlight) {
            final Camera stuckCam = camera;
            camera = null;
            if (stuckCam != null) {
                Thread forceRel = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final boolean[] done = new boolean[1];
                        uiHandler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (!done[0]) {
                                    appendLog("[타임아웃 경고] release() 3초 이상 응답 없음 (" + reason + ")");
                                }
                            }
                        }, STAGE_TIMEOUT_MS);
                        safeReleaseObj(stuckCam);
                        done[0] = true;
                        appendLog("[강제 해제 완료] " + reason);
                        postHintAndButtons("Camera 해제됨 (" + reason + ")", true);
                    }
                }, "casper-cam-force-release");
                forceRel.setDaemon(true);
                forceRel.start();
            } else {
                appendLog("[해제 예약] Camera.open() 응답 대기 중 — 반환 즉시 자동 release()");
            }
        }

        Handler h = camHandler;
        if (h != null && !camHalInFlight) {
            h.post(new Runnable() {
                @Override
                public void run() {
                    releaseCameraDirectly(reason);
                    appendLog("[해제 완료] " + reason);
                    postHintAndButtons("Camera 해제됨 (" + reason + ")", true);
                }
            });
        } else if (h != null) {
            h.post(new Runnable() {
                @Override
                public void run() {
                    if (camera != null) {
                        releaseCameraDirectly(reason);
                        appendLog("[해제 완료] " + reason);
                        postHintAndButtons("Camera 해제됨 (" + reason + ")", true);
                    }
                }
            });
        }
    }

    private void releaseCameraDirectly(String reason) {
        previewRunning = false;
        Camera cam = camera;
        camera = null;
        if (cam != null) {
            Log.i(TAG, "Camera releasing: " + reason);
            safeReleaseObj(cam);
        }
    }

    private static void safeReleaseObj(Camera cam) {
        if (cam == null) {
            return;
        }
        try {
            cam.setErrorCallback(null);
        } catch (Throwable ignored) {
        }
        try {
            cam.setPreviewCallbackWithBuffer(null);
        } catch (Throwable ignored) {
        }
        try {
            cam.stopPreview();
        } catch (Throwable ignored) {
        }
        try {
            cam.release();
        } catch (Throwable ignored) {
        }
    }

    private final Camera.PreviewCallback previewCallback = new Camera.PreviewCallback() {
        @Override
        public void onPreviewFrame(byte[] data, Camera cam) {
            if (data == null) {
                return;
            }
            if (!firstFrameLogged && previewRunning) {
                firstFrameLogged = true;
                appendLog("[프레임 수신] 첫 영상 프레임 도착 (" + previewW + "x" + previewH + ")");
            }
            try {
                if (streamingToS9 && !useGpuBitmapCapture && previewRunning) {
                    // Copy only if worker slot is empty so we immediately return buffer to Camera HAL
                    if (pendingJob.get() == null) {
                        byte[] copy = new byte[data.length];
                        System.arraycopy(data, 0, copy, 0, data.length);
                        enqueueJob(new RawJob(copy, previewW, previewH, null));
                    } else {
                        txDroppedFrames++;
                    }
                }
            } finally {
                try {
                    if (cam != null) {
                        cam.addCallbackBuffer(data);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    };

    private void enqueueJob(RawJob job) {
        RawJob prev = pendingJob.getAndSet(job);
        if (prev != null) {
            txDroppedFrames++;
            if (prev.gpuBitmap != null && !prev.gpuBitmap.isRecycled()) {
                prev.gpuBitmap.recycle();
            }
        }
        synchronized (workerSignal) {
            workerSignal.notifyAll();
        }
    }

    private void startStreamWorker() {
        if (workerAlive) {
            return;
        }
        workerAlive = true;
        streamWorker = new Thread(new Runnable() {
            @Override
            public void run() {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
                while (workerAlive) {
                    RawJob job = pendingJob.getAndSet(null);
                    if (job == null) {
                        synchronized (workerSignal) {
                            if (!workerAlive) {
                                break;
                            }
                            if (pendingJob.get() == null) {
                                try {
                                    workerSignal.wait(1000L);
                                } catch (InterruptedException ignored) {
                                    break;
                                }
                            }
                        }
                        continue;
                    }
                    try {
                        processAndSendJob(job);
                    } catch (Throwable ignored) {
                    } finally {
                        if (job.gpuBitmap != null && !job.gpuBitmap.isRecycled()) {
                            job.gpuBitmap.recycle();
                        }
                    }
                }
            }
        }, "casper-cam-usb-bench");
        streamWorker.setDaemon(true);
        streamWorker.start();
    }

    private void stopStreamWorker() {
        workerAlive = false;
        synchronized (workerSignal) {
            workerSignal.notifyAll();
        }
        if (streamWorker != null) {
            streamWorker.interrupt();
            streamWorker = null;
        }
        RawJob rem = pendingJob.getAndSet(null);
        if (rem != null && rem.gpuBitmap != null && !rem.gpuBitmap.isRecycled()) {
            rem.gpuBitmap.recycle();
        }
    }

    private void processAndSendJob(RawJob job) {
        if (!streamingToS9) {
            return;
        }
        int dstW = targetW;
        int dstH = targetH;
        int fmt = txFormat;
        long t0 = SystemClock.elapsedRealtimeNanos();
        int seq = ++txSeq;
        long sentMs = SystemClock.elapsedRealtime();

        boolean sentZeroCopy = false;
        byte[] payloadBytes = null;
        int payloadLen = 0;

        if (fmt == HudUsbHost.CAM_FMT_RGB565) {
            int pixelBytes = dstW * dstH * 2;
            int totalLen = PREFRAME_OFFSET + pixelBytes;
            if (preFramedCamBuf == null || preFramedCamBuf.length < totalLen) {
                preFramedCamBuf = new byte[totalLen];
            }
            boolean filled = false;
            if (job.gpuBitmap != null) {
                Bitmap rgb565 = job.gpuBitmap.getConfig() == Bitmap.Config.RGB_565
                        ? job.gpuBitmap
                        : job.gpuBitmap.copy(Bitmap.Config.RGB_565, false);
                if (rgb565 != null) {
                    ByteBuffer bb = ByteBuffer.wrap(preFramedCamBuf, PREFRAME_OFFSET, pixelBytes);
                    rgb565.copyPixelsToBuffer(bb);
                    if (rgb565 != job.gpuBitmap) {
                        rgb565.recycle();
                    }
                    filled = true;
                }
            } else if (job.nv21 != null) {
                // Direct single-pass sampling: NV21 HAL buffer -> RGB565 inside preFramedCamBuf (zero intermediate copy)
                nv21SampleToRgb565(job.nv21, job.srcW, job.srcH, preFramedCamBuf, PREFRAME_OFFSET, dstW, dstH);
                filled = true;
            }
            if (!filled) {
                return;
            }
            HudUsbHost.writeFrameHeader(preFramedCamBuf, HudUsbHost.TYPE_CAMERA, HudUsbHost.CAM_HEADER_SIZE + pixelBytes);
            HudUsbHost.writeCameraHeader(preFramedCamBuf, HudUsbHost.HEADER_SIZE, fmt, dstW, dstH, seq, sentMs);
            payloadLen = pixelBytes;
            long t1 = SystemClock.elapsedRealtimeNanos();
            boolean ok = HudBridgeService.sendPreFramedCamera(preFramedCamBuf, totalLen);
            long t2 = SystemClock.elapsedRealtimeNanos();
            recordBenchSample(ok, (t1 - t0) / 1000000f, (t2 - t1) / 1000000f, payloadLen);
            sentZeroCopy = true;
        }

        if (sentZeroCopy) {
            return;
        }

        if (job.gpuBitmap != null) {
            if (fmt == HudUsbHost.CAM_FMT_JPEG) {
                jpegBaos.reset();
                job.gpuBitmap.compress(Bitmap.CompressFormat.JPEG, 75, jpegBaos);
                payloadBytes = jpegBaos.toByteArray();
                payloadLen = payloadBytes.length;
            } else {
                // NV21 from GPU Bitmap
                int need = dstW * dstH * 3 / 2;
                if (downNv21Buf == null || downNv21Buf.length != need) {
                    downNv21Buf = new byte[need];
                }
                bitmapToNv21(job.gpuBitmap, dstW, dstH, downNv21Buf);
                payloadBytes = downNv21Buf;
                payloadLen = need;
            }
        } else if (job.nv21 != null) {
            int nvNeed = dstW * dstH * 3 / 2;
            if (downNv21Buf == null || downNv21Buf.length != nvNeed) {
                downNv21Buf = new byte[nvNeed];
            }
            downsampleNv21(job.nv21, job.srcW, job.srcH, downNv21Buf, dstW, dstH);
            if (fmt == HudUsbHost.CAM_FMT_NV21) {
                payloadBytes = downNv21Buf;
                payloadLen = nvNeed;
            } else {
                jpegBaos.reset();
                YuvImage yuv = new YuvImage(downNv21Buf, ImageFormat.NV21, dstW, dstH, null);
                yuv.compressToJpeg(new Rect(0, 0, dstW, dstH), 75, jpegBaos);
                payloadBytes = jpegBaos.toByteArray();
                payloadLen = payloadBytes.length;
            }
        }

        if (payloadBytes == null || payloadLen <= 0) {
            return;
        }
        long t1 = SystemClock.elapsedRealtimeNanos();
        boolean ok = HudBridgeService.sendCameraFrame(fmt, dstW, dstH, seq, sentMs, payloadBytes, 0, payloadLen);
        long t2 = SystemClock.elapsedRealtimeNanos();
        recordBenchSample(ok, (t1 - t0) / 1000000f, (t2 - t1) / 1000000f, payloadLen);
    }

    private void recordBenchSample(boolean ok, float encMs, float txMs, int payloadLen) {
        float kb = payloadLen / 1024f;
        if (ok) {
            txSuccessFrames++;
            avgEncodeMs = (avgEncodeMs == 0f) ? encMs : (avgEncodeMs * 0.85f + encMs * 0.15f);
            avgUsbTxMs = (avgUsbTxMs == 0f) ? txMs : (avgUsbTxMs * 0.85f + txMs * 0.15f);
            avgFrameKb = (avgFrameKb == 0f) ? kb : (avgFrameKb * 0.85f + kb * 0.15f);

            long now = SystemClock.elapsedRealtime();
            if (fpsWinStartMs == 0L) {
                fpsWinStartMs = now;
                lastCpuWallMs = now;
                lastCpuProcMs = Process.getElapsedCpuTime();
            }
            fpsWinFrames++;
            fpsWinBytes += payloadLen;
            long dt = now - fpsWinStartMs;
            if (dt >= 500L) {
                currentTxFps = (fpsWinFrames * 1000f) / dt;
                currentTxKBps = (fpsWinBytes / 1024f) * (1000f / dt);
                fpsWinFrames = 0;
                fpsWinBytes = 0L;
                fpsWinStartMs = now;

                long procNow = Process.getElapsedCpuTime();
                long wallDt = Math.max(1L, now - lastCpuWallMs);
                long procDt = Math.max(0L, procNow - lastCpuProcMs);
                currentCpuPct = Math.min(400f, (procDt * 100f) / wallDt);
                lastCpuWallMs = now;
                lastCpuProcMs = procNow;
            }
        } else {
            txDroppedFrames++;
        }
    }

    /**
     * Direct single-pass zero-copy sampler: reads NV21 source buffer and writes RGB565
     * directly into destination CHUD packet buffer at dstOffset (zero intermediate allocation).
     */
    static void nv21SampleToRgb565(byte[] src, int sw, int sh, byte[] dst, int dstOffset, int dw, int dh) {
        int srcUvBase = sw * sh;
        int outIdx = dstOffset;
        for (int dy = 0; dy < dh; dy++) {
            int sy = (dy * sh) / dh;
            int yRow = sy * sw;
            int uvRow = srcUvBase + (sy >> 1) * sw;
            for (int dx = 0; dx < dw; dx++) {
                int sx = (dx * sw) / dw;
                int y = (src[yRow + sx] & 0xFF) - 16;
                if (y < 0) y = 0;
                int uvCol = (sx & ~1);
                int v = (src[uvRow + uvCol] & 0xFF) - 128;
                int u = (src[uvRow + uvCol + 1] & 0xFF) - 128;
                int y1192 = 1192 * y;
                int r = (y1192 + 1634 * v) >> 10;
                int g = (y1192 - 833 * v - 400 * u) >> 10;
                int b = (y1192 + 2066 * u) >> 10;
                if (r < 0) r = 0; else if (r > 255) r = 255;
                if (g < 0) g = 0; else if (g > 255) g = 255;
                if (b < 0) b = 0; else if (b > 255) b = 255;
                int rgb565 = ((r & 0xF8) << 8) | ((g & 0xFC) << 3) | (b >> 3);
                dst[outIdx++] = (byte) (rgb565 & 0xFF);
                dst[outIdx++] = (byte) ((rgb565 >>> 8) & 0xFF);
            }
        }
    }

    static void downsampleNv21(byte[] src, int sw, int sh, byte[] dst, int dw, int dh) {
        // Y plane nearest-neighbor downsample
        int dstOff = 0;
        for (int y = 0; y < dh; y++) {
            int sy = (y * sh) / dh;
            int srcRow = sy * sw;
            for (int x = 0; x < dw; x++) {
                int sx = (x * sw) / dw;
                dst[dstOff++] = src[srcRow + sx];
            }
        }
        // VU interleaved plane (half width, half height)
        int srcUvBase = sw * sh;
        int dstUvBase = dw * dh;
        int dh2 = dh >> 1;
        int dw2 = dw >> 1;
        for (int y = 0; y < dh2; y++) {
            int sy = (y * (sh >> 1)) / dh2;
            int srcRow = srcUvBase + sy * sw;
            int dstRow = dstUvBase + y * dw;
            for (int x = 0; x < dw2; x++) {
                int sx = ((x * (sw >> 1)) / dw2) << 1;
                int dIdx = dstRow + (x << 1);
                dst[dIdx] = src[srcRow + sx];
                dst[dIdx + 1] = src[srcRow + sx + 1];
            }
        }
    }

    static void nv21ToRgb565(byte[] nv21, int w, int h, byte[] out565) {
        int frameSize = w * h;
        int outIdx = 0;
        for (int j = 0; j < h; j++) {
            int uvRow = frameSize + (j >> 1) * w;
            int v = 0;
            int u = 0;
            for (int i = 0; i < w; i++) {
                int y = (nv21[j * w + i] & 0xFF) - 16;
                if (y < 0) y = 0;
                if ((i & 1) == 0) {
                    v = (nv21[uvRow + i] & 0xFF) - 128;
                    u = (nv21[uvRow + i + 1] & 0xFF) - 128;
                }
                int y1192 = 1192 * y;
                int r = (y1192 + 1634 * v) >> 10;
                int g = (y1192 - 833 * v - 400 * u) >> 10;
                int b = (y1192 + 2066 * u) >> 10;
                if (r < 0) r = 0; else if (r > 255) r = 255;
                if (g < 0) g = 0; else if (g > 255) g = 255;
                if (b < 0) b = 0; else if (b > 255) b = 255;
                int rgb565 = ((r & 0xF8) << 8) | ((g & 0xFC) << 3) | (b >> 3);
                out565[outIdx++] = (byte) (rgb565 & 0xFF);
                out565[outIdx++] = (byte) ((rgb565 >>> 8) & 0xFF);
            }
        }
    }

    private static void bitmapToNv21(Bitmap bmp, int w, int h, byte[] nv21) {
        int[] argb = new int[w * h];
        bmp.getPixels(argb, 0, w, 0, 0, w, h);
        int yIdx = 0;
        int uvIdx = w * h;
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                int c = argb[j * w + i];
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = c & 0xFF;
                int y = ((66 * r + 129 * g + 25 * b + 128) >> 8) + 16;
                nv21[yIdx++] = (byte) (y < 0 ? 0 : (y > 255 ? 255 : y));
                if ((j & 1) == 0 && (i & 1) == 0 && uvIdx + 1 < nv21.length) {
                    int v = ((112 * r - 94 * g - 18 * b + 128) >> 8) + 128;
                    int u = ((-38 * r - 74 * g + 112 * b + 128) >> 8) + 128;
                    nv21[uvIdx++] = (byte) (v < 0 ? 0 : (v > 255 ? 255 : v));
                    nv21[uvIdx++] = (byte) (u < 0 ? 0 : (u > 255 ? 255 : u));
                }
            }
        }
    }

    private void resetBenchStats() {
        txSuccessFrames = 0;
        txDroppedFrames = 0;
        avgEncodeMs = 0f;
        avgUsbTxMs = 0f;
        avgFrameKb = 0f;
        currentTxFps = 0f;
        currentTxKBps = 0f;
        currentCpuPct = 0f;
        fpsWinStartMs = 0L;
        fpsWinFrames = 0;
        fpsWinBytes = 0L;
    }

    private String saveCanProbeLog(String text) {
        if (text == null) {
            return null;
        }
        String saved = null;
        File[] targets = {
            new File(getFilesDir(), "can-probe.log"),
            new File("/sdcard/casper-can-probe.log")
        };
        byte[] data = text.getBytes(UTF8);
        for (int i = 0; i < targets.length; i++) {
            File f = targets[i];
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(f, false);
                fos.write(data);
                fos.flush();
                if (saved == null) {
                    saved = f.getAbsolutePath();
                } else {
                    saved = saved + ", " + f.getAbsolutePath();
                }
            } catch (Throwable ignored) {
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (Throwable ignored2) {
                    }
                }
            }
        }
        return saved;
    }

    private void appendBenchSummaryToFile() {
        if (txSuccessFrames <= 0) {
            return;
        }
        try {
            File f = new File(getFilesDir(), BENCH_LOG_NAME);
            String ts = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date());
            HudUsbHost.CameraAckSnapshot ack = HudBridgeService.getLastCameraAck();
            String line = String.format(Locale.US,
                    "%s fmt=%s res=%dx%d cap=%s frames=%d drop=%d kb=%.1f enc=%.2fms usbTx=%.2fms txFps=%.1f cpu=%.1f%% s9Dec=%.2fms rtt=%dms\n",
                    ts, formatName(txFormat), targetW, targetH, useGpuBitmapCapture ? "GPU" : "PreviewBuf",
                    txSuccessFrames, txDroppedFrames, avgFrameKb, avgEncodeMs, avgUsbTxMs, currentTxFps, currentCpuPct,
                    ack != null ? ack.decodeMs : 0f, ack != null ? ack.rttMs : 0L);
            FileOutputStream fos = new FileOutputStream(f, true);
            try {
                fos.write(line.getBytes(UTF8));
            } finally {
                try {
                    fos.close();
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private String probeCamerasAndVideoNodes() {
        StringBuilder sb = new StringBuilder(512);
        sb.append("[Android Camera API]\n");
        try {
            int n = Camera.getNumberOfCameras();
            cameraCount = n;
            sb.append("  Camera.getNumberOfCameras() = ").append(n).append('\n');
            for (int i = 0; i < n; i++) {
                Camera.CameraInfo info = new Camera.CameraInfo();
                Camera.getCameraInfo(i, info);
                sb.append("  id=").append(i)
                        .append(" facing=").append(info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT ? "FRONT" : "BACK")
                        .append(" orient=").append(info.orientation).append('\n');
            }
        } catch (Throwable t) {
            sb.append("  Camera API err: ").append(t.getClass().getSimpleName()).append('\n');
        }

        sb.append("[/dev/video* & video4linux]\n");
        try {
            File dev = new File("/dev");
            String[] list = dev.list();
            int found = 0;
            if (list != null) {
                for (int i = 0; i < list.length; i++) {
                    String name = list[i];
                    if (name.startsWith("video")) {
                        File f = new File(dev, name);
                        String v4lName = readSmallLine(new File("/sys/class/video4linux/" + name + "/name"));
                        sb.append("  /dev/").append(name)
                                .append(" r=").append(f.canRead() ? 1 : 0)
                                .append(" w=").append(f.canWrite() ? 1 : 0);
                        if (v4lName.length() > 0) {
                            sb.append(" (").append(v4lName).append(')');
                        }
                        sb.append('\n');
                        found++;
                    }
                }
            }
            if (found == 0) {
                sb.append("  (none visible)\n");
            }
        } catch (Throwable t) {
            sb.append("  /dev scan err: ").append(t.getClass().getSimpleName()).append('\n');
        }
        return sb.toString();
    }

    private static Camera.Size pickSafeStandardPreviewSize(List<Camera.Size> sizes) {
        if (sizes == null || sizes.isEmpty()) {
            return null;
        }
        int[][] preferred = {
            {640, 480},
            {720, 480},
            {800, 480},
            {1280, 720}
        };
        for (int p = 0; p < preferred.length; p++) {
            int pw = preferred[p][0];
            int ph = preferred[p][1];
            for (int i = 0; i < sizes.size(); i++) {
                Camera.Size s = sizes.get(i);
                if (s.width == pw && s.height == ph) {
                    return s;
                }
            }
        }
        return sizes.get(0);
    }

    private static String formatName(int fmt) {
        if (fmt == HudUsbHost.CAM_FMT_NV21) return "NV21 Raw";
        if (fmt == HudUsbHost.CAM_FMT_RGB565) return "RGB565 (Zero-Copy)";
        return "JPEG Q75";
    }

    private void updateButtons() {
        if (camStartBtn != null) {
            if (previewRunning) {
                camStartBtn.setText("Camera 중지");
                camStartBtn.setBackgroundDrawable(boxBg(0xFFB45309, 0x33FFFFFF, 8));
            } else if (cameraBusy) {
                camStartBtn.setText("시작 중단 / 해제");
                camStartBtn.setBackgroundDrawable(boxBg(0xFFD97706, 0x33FFFFFF, 8));
            } else {
                camStartBtn.setText("1단계: Camera 시작");
                camStartBtn.setBackgroundDrawable(boxBg(0xFF065F46, 0x33FFFFFF, 8));
            }
        }
        if (camIdBtn != null) {
            camIdBtn.setText("Cam ID: " + selectedCamId + "/" + Math.max(1, cameraCount));
        }
        if (streamToggleBtn != null) {
            streamToggleBtn.setText(streamingToS9 ? "2단계: S9 USB 송신 중" : "2단계: S9 USB 송신 시작");
            streamToggleBtn.setBackgroundDrawable(boxBg(streamingToS9 ? 0xFF047857 : 0xFF1D4ED8, 0x33FFFFFF, 8));
        }
        if (formatBtn != null) {
            formatBtn.setText("포맷: " + formatName(txFormat));
        }
        if (resBtn != null) {
            resBtn.setText("해상도: " + targetW + "x" + targetH);
        }
        if (captureModeBtn != null) {
            captureModeBtn.setText("캡처: " + (useGpuBitmapCapture ? "GPU TextureView" : "PreviewBuf (NV21)"));
        }
    }

    private void updateBenchText() {
        if (benchTv == null) {
            return;
        }
        HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(this);
        HudUsbHost.CameraAckSnapshot ack = HudBridgeService.getLastCameraAck();
        String ackStr = (ack != null && ack.receivedAtMs > 0L && (SystemClock.elapsedRealtime() - ack.receivedAtMs) < 3000L)
                ? String.format(Locale.US, "S9 ACK: blit=%.1fms · rtt=%dms · rx=%.1ffps · %.2fMB/s (%dKB)",
                ack.decodeMs, ack.rttMs, ack.fps, ack.kbps / 1024f, ack.rxBytes / 1024)
                : "S9 ACK: 대기 중";
        float txMbSec = currentTxKBps / 1024f;
        float txMbps = (currentTxKBps * 8f) / 1000f;
        benchTv.setText(String.format(Locale.US,
                "프리뷰: %s (%dx%d) · 링크: %s\n포맷: %s (%dx%d) · 크기: %.1fKB · 속도: %.2fMB/s (%.1fMbps)\nTX: %.1ffps (성공 %d / 드롭 %d) · 샘플링: %.2fms · 전송: %.2fms · CPU: %.1f%%\n%s",
                previewRunning ? "LIVE" : "OFF", previewW, previewH,
                snap.usbConnected ? "연결됨" : snap.usbStatus,
                formatName(txFormat), targetW, targetH, avgFrameKb, txMbSec, txMbps,
                currentTxFps, txSuccessFrames, txDroppedFrames,
                avgEncodeMs, avgUsbTxMs, currentCpuPct, ackStr));
    }

    private void setLogText(final String text) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                logLines.clear();
                if (text != null && text.length() > 0) {
                    String[] parts = text.split("\n");
                    for (int i = 0; i < parts.length; i++) {
                        logLines.add(parts[i]);
                    }
                }
                if (logTv != null) {
                    logTv.setText(text != null ? text : "");
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            uiHandler.post(task);
        }
    }

    private void appendLog(final String msg) {
        Log.i(TAG, msg);
        final String ts = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date());
        final String line = "[" + ts + "] " + msg;
        uiHandler.post(new Runnable() {
            @Override
            public void run() {
                logLines.add(line);
                while (logLines.size() > 45) {
                    logLines.remove(0);
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < logLines.size(); i++) {
                    if (i > 0) sb.append('\n');
                    sb.append(logLines.get(i));
                }
                if (logTv != null) {
                    logTv.setText(sb.toString());
                }
                if (logScroll != null) {
                    logScroll.post(new Runnable() {
                        @Override
                        public void run() {
                            logScroll.fullScroll(View.FOCUS_DOWN);
                        }
                    });
                }
            }
        });
    }

    private static String readSmallLine(File f) {
        if (!f.canRead()) {
            return "";
        }
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(f));
            String line = br.readLine();
            return line != null ? line.trim() : "";
        } catch (Throwable ignored) {
            return "";
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private Button makeBtn(String text, int bg, int fg, View.OnClickListener onClick) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(11.5f);
        b.setAllCaps(false);
        b.setBackgroundDrawable(boxBg(bg, 0x33FFFFFF, 8));
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setOnClickListener(onClick);
        return b;
    }

    private LinearLayout.LayoutParams marginTop(int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        return lp;
    }
}
