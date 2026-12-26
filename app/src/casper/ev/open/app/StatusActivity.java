package casper.ev.open.app;

import android.R;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Parcel;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/* loaded from: classes.dex */
public class StatusActivity extends Activity {
    static int I0 = -16447733;
    static int J0 = -15854821;
    static int K0 = -788742;
    static int L0 = -6971218;
    static int M0 = -10787468;
    static int N0 = -14933200;
    static int O0 = -15459804;
    static int P0 = -14011323;
    static int Q0 = -15195855;
    static int R0 = -12723049;
    static int S0 = -12743681;
    static int T0 = -19129;
    static int U0 = -42401;
    Button A;
    Button B;
    Button C;
    Button C0;
    Button D;
    Button D0;
    TextView E0;
    Button hudModeBtn;
    TextView hudModeStatusTv;
    Button hudDesignModeBtn;
    private static final boolean REQUIRE_ADMIN_PASSWORD = false; // TODO(release): set true for release builds
    LinearLayout F;
    List F0;
    TextView G;
    long G0;
    boolean H;
    long H0;
    TextView I;
    Runnable J;
    Button K;
    TextView L;
    Button M;
    TextView N;
    LinearLayout O;
    TextView P;
    TextView R;
    TextView V;
    TextView W;
    TextView X;
    TextView Y;
    TextView Z;
    TextView a0;
    FrameLayout b;
    ProgressBar b0;
    View c;
    LinearLayout c0;
    View d;
    LinearLayout d0;
    View e;
    LinearLayout e0;
    View f;
    Button f0;
    Button g;
    Button g0;
    Button h;
    Button h0;
    Button i;
    Button i0;
    Button j;
    LinearLayout j0;
    Button k;
    LinearLayout k0;
    Button l;
    TextView l0;
    Button m;
    Button n;
    TextView t;
    TextView u;
    Button z;
    boolean z0;

    /* renamed from: a, reason: collision with root package name */
    final Handler f74a = new Handler();
    boolean o = true;
    boolean p = true;
    boolean q = true;
    boolean r = true;
    boolean s = true;
    boolean v = true;
    long w = 0;
    long x = 0;
    String y = "";
    boolean E = false;
    boolean Q = true;
    boolean S = true;
    long T = 0;
    long U = 0;
    boolean m0 = false;
    Map n0 = new HashMap();
    String o0 = "";
    long p0 = 0;
    long q0 = 0;
    long r0 = 0;
    long s0 = 0;
    long t0 = 0;
    boolean u0 = false;
    boolean v0 = false;
    int w0 = 0;
    String x0 = null;
    int y0 = L0;
    final Runnable A0 = new C(this);
    long B0 = 0;

    static String B0(String str) {
        return (str.equals("install") || str.equals("fix") || str.equals("sysw")) ? "설정을 마무리하는 중입니다. 잠시 뒤 다시 눌러 주세요." : str.equals("guard") ? "3분 안에 재부팅을 반복하면 무선 기능이 꺼집니다. 2~5분 뒤에 다시 눌러 주세요." : str.equals("collect") ? "진단 파일을 만드는 중입니다. 다 만든 뒤 눌러 주세요." : (str.equals("old") || str.equals("bad")) ? "재부팅 요청을 받지 못했습니다. 다시 눌러 주세요." : "재부팅하지 못했습니다. RESET 버튼이나 NEMESIS 재부팅을 써 주세요.";
    }

    static boolean J() {
        IBinder n = AbstractC0024g.n("casper.ev.open.vehicle");
        boolean z = false;
        if (n == null) {
            return false;
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            if (n.transact(4, obtain, obtain2, 0)) {
                if ("ok".equals(obtain2.readString())) {
                    z = true;
                }
            }
        } catch (Exception unused) {
        } catch (Throwable th) {
            obtain.recycle();
            obtain2.recycle();
            throw th;
        }
        obtain.recycle();
        obtain2.recycle();
        return z;
    }

    static String M(String str) {
        return str.equals("ok") ? "준비됐습니다. 재부팅하면 무선 기능이 켜집니다." : str.equals("early") ? "Gen5W 헤드유닛이 켜진 지 3분이 지나야 합니다. 잠시 뒤 다시 눌러 주세요." : str.equals("notguard") ? "지금은 부팅 보호 상태가 아닙니다. Launch를 다시 눌러 주세요." : str.equals("off") ? "HMG-API 앱에서 훅을 꺼 두었습니다. HMG-API 앱에서 켜 주세요." : str.equals("nohmg") ? "HMG-API가 없습니다. HMG-API를 설치해 주세요." : str.equals("sysw") ? "시스템을 바꾸는 작업이 끝난 뒤 다시 눌러 주세요." : (str.equals("old") || str.equals("bad")) ? "요청을 받지 못했습니다. 다시 눌러 주세요." : "다시 켜지 못했습니다. 진단 파일을 저장해 주세요.";
    }

    static byte[] N(String str) {
        int length = str.length() / 2;
        byte[] bArr = new byte[length];
        for (int i = 0; i < length; i++) {
            int i2 = i * 2;
            bArr[i] = (byte) Integer.parseInt(str.substring(i2, i2 + 2), 16);
        }
        return bArr;
    }

    static Map T(String str) {
        HashMap hashMap = new HashMap();
        for (String str2 : str.split(";")) {
            int indexOf = str2.indexOf(61);
            if (indexOf > 0) {
                hashMap.put(str2.substring(0, indexOf), str2.substring(indexOf + 1));
            }
        }
        return hashMap;
    }

    static String W0(String str) {
        String[] split = str.split("\\.");
        if (split.length < 3) {
            return str.length() == 0 ? "-" : str;
        }
        return split[0] + "." + split[1] + " … " + split[split.length - 1];
    }

    static int X(String str) {
        if (str.equals("probed") || str.equals("verified") || str.equals("mapped")) {
            return 0;
        }
        return (str.equals("mismatch") || str.equals("none")) ? 3 : 4;
    }

    static String X0(String str) {
        int indexOf = str.indexOf(": ");
        if (indexOf >= 0) {
            str = str.substring(indexOf + 2);
        }
        int indexOf2 = str.indexOf(40);
        return indexOf2 > 0 ? str.substring(0, indexOf2).trim() : str;
    }

    static String Y(String str) {
        return (str.equals("probed") || str.equals("verified") || str.equals("mapped")) ? "HYUNDAI CASPER Electric" : str.equals("mismatch") ? "맞지 않음 · 기능 꺼짐" : str.equals("none") ? "없음 · 기능 꺼짐" : g0(str);
    }

    static boolean a() {
        return n0("init.svc.adbd").trim().equals("running");
    }

    static int c0(String str, int i) {
        try {
            return Integer.parseInt(str.trim());
        } catch (Exception unused) {
            return i;
        }
    }

    static int e1(String str) {
        if (str.contains("연결된 폰 없음")) {
            return 1;
        }
        if (str.contains("끝남") || str.contains("완료") || str.startsWith("켜짐") || str.contains("연결됨")) {
            return 0;
        }
        if (str.contains("재부팅")) {
            return 2;
        }
        if (str.contains("진행") || str.contains("켜는 중") || str.contains("확인 중") || str.contains("대기") || str.contains("기다")) {
            return 1;
        }
        return (str.contains("안 됨") || str.contains("없음") || str.contains("않음") || str.contains("꺼짐")) ? 3 : 4;
    }

    static String f1(String str, int i) {
        if (str.length() == 0) {
            return "-";
        }
        if (!str.contains("연결됨")) {
            return i == 0 ? (str.contains("끝남") || str.contains("완료")) ? "완료" : "켜짐" : i == 2 ? "재부팅" : i == 1 ? "대기" : i == 3 ? str.contains("꺼짐") ? "꺼짐" : "실패" : str.length() > 6 ? str.substring(0, 6) : str;
        }
        String replaceAll = str.replaceAll("[^0-9]", "");
        if (replaceAll.length() <= 0) {
            return "연결됨";
        }
        return replaceAll + "대";
    }

    static String g0(String str) {
        return str.length() == 0 ? "-" : str;
    }

    static boolean l0(String str) {
        return "0000".equals(str);
    }

    static String n0(String str) {
        try {
            return String.valueOf(Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, str));
        } catch (Exception unused) {
            return "";
        }
    }

    static String o1() {
        try {
            return String.valueOf(Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, "persist.sys.usb.config"));
        } catch (Exception unused) {
            return "";
        }
    }

    static String p0(String str) {
        List t0 = t0(str);
        return t0.isEmpty() ? "" : ((String) t0.get(0)).trim();
    }

    static boolean p1() {
        String o1 = o1();
        return o1.contains("adb") && !o1.contains("host");
    }

    static String q1() {
        if (n0("sys.usb.config").contains("carplay")) {
            return "CarPlay";
        }
        File[] listFiles = new File("/sys/bus/usb/devices").listFiles();
        String str = null;
        if (listFiles == null) {
            return null;
        }
        for (File file : listFiles) {
            String x0 = x0(file.getPath() + "/idVendor");
            Locale locale = Locale.US;
            String lowerCase = x0.toLowerCase(locale);
            if (lowerCase.equals("05ac")) {
                return "CarPlay";
            }
            if (lowerCase.equals("18d1")) {
                if (x0(file.getPath() + "/idProduct").toLowerCase(locale).startsWith("2d0")) {
                    str = "Android Auto";
                }
            }
        }
        return str;
    }

    static Map s0(String str) {
        HashMap hashMap = new HashMap();
        for (String str2 : t0(str)) {
            int indexOf = str2.indexOf(61);
            if (indexOf > 0 && !hashMap.containsKey(str2.substring(0, indexOf))) {
                hashMap.put(str2.substring(0, indexOf), str2.substring(indexOf + 1));
            }
        }
        return hashMap;
    }

    static String s1(Map map, String str) {
        String str2 = (String) map.get(str);
        return str2 == null ? "" : str2.trim();
    }

    static List<String> t0(String str) {
        ArrayList<String> arrayList = new ArrayList<String>();
        BufferedReader bufferedReader = null;
        try {
            bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(str), "UTF-8"));
            String readLine;
            while ((readLine = bufferedReader.readLine()) != null) {
                arrayList.add(readLine);
            }
        } catch (Exception unused) {
        } finally {
            if (bufferedReader != null) {
                try { bufferedReader.close(); } catch (Exception unused2) {}
            }
        }
        return arrayList;
    }

    static String t1(String str) {
        Matcher matcher = Pattern.compile("\\d+(\\.\\d+)+").matcher(str);
        return matcher.find() ? matcher.group() : str;
    }

    static boolean u1() {
        return v1() && a();
    }

    static boolean v1() {
        return n0("service.adb.tcp.port").trim().equals(String.valueOf(5555));
    }

    static String x0(String str) {
        try {
            BufferedReader bufferedReader = new BufferedReader(new FileReader(str));
            String readLine = bufferedReader.readLine();
            bufferedReader.close();
            return readLine == null ? "" : readLine.trim();
        } catch (Exception unused) {
            return "";
        }
    }

    Map A(String str) {
        String str2 = str.equals("conn") ? "product=AX1EV.KOR.0000.V039.001.260902;tested=yes;hmgapi=version 1.1.0 build 03e6f25 2026-11-28;hooks=on;hookmap=verified;mod=yes;modver=3.0.59;mod_on=yes;ap_mode=stock;fw=on;cp_conn=0;guard=no;hook_starts=1;aa_conn=no;usb_apple=no;s1=설치: 끝남;s2=무선 Wi-Fi: 켜짐(Gen5W 헤드유닛 순정);s3=폰 연결: 기다리는 중;verdict=ready;verdict_lv=0;verdict=connected;s3=폰 연결: 카플레이 1대 연결됨;cp_conn=1;usb_apple=yes" : "product=AX1EV.KOR.0000.V039.001.260902;tested=yes;hmgapi=version 1.1.0 build 03e6f25 2026-11-28;hooks=on;hookmap=verified;mod=yes;modver=3.0.59;mod_on=yes;ap_mode=stock;fw=on;cp_conn=0;guard=no;hook_starts=1;aa_conn=no;usb_apple=no;s1=설치: 끝남;s2=무선 Wi-Fi: 켜짐(Gen5W 헤드유닛 순정);s3=폰 연결: 기다리는 중;verdict=ready;verdict_lv=0";
        if (str.equals("reboot")) {
            str2 = str2 + ";verdict=reboot;verdict_lv=1;s1=설치: 재부팅 필요;s2=무선 Wi-Fi: 꺼짐;s3=폰 연결: -;ap_mode=none;fw=off";
        }
        if (str.equals("guard")) {
            str2 = str2 + ";verdict=bootguard;verdict_lv=2;guard=yes;hooks=off;s1=설치: HMG-API 훅 꺼짐(부팅 보호);s2=무선 Wi-Fi: 꺼짐;s3=폰 연결: -;ap_mode=none;fw=off";
        }
        if (str.equals("problem")) {
            str2 = str2 + ";verdict=apwait;verdict_lv=1;verdict_msg=순정 카플레이 Wi-Fi가 아직 켜지지 않았습니다. 아이폰을 연결해 보고, 안 되면 Gen5W 헤드유닛을 3분 후 재부팅해 주세요.;fw=off;s3=폰 연결: 연결 안 됨";
        }
        if (str.equals("other")) {
            str2 = str2 + ";tested=no;product=AX1EV.KOR.0000.V038.001.260318;verdict=untested";
        }
        HashMap hashMap = new HashMap();
        for (String str3 : str2.split(";")) {
            int indexOf = str3.indexOf(61);
            if (indexOf > 0) {
                hashMap.put(str3.substring(0, indexOf), str3.substring(indexOf + 1));
            }
        }
        return hashMap;
    }

    void A0() {
        boolean z = true;
        this.S = true;
        Iterator it = t0(new File(getFilesDir(), "wireless.conf").getPath()).iterator();
        boolean z2 = true;
        while (it.hasNext()) {
            String trim = ((String) it.next()).trim();
            if (trim.equals("wl=0")) {
                this.S = false;
            }
            if (trim.equals("cp=0")) {
                z = false;
            }
            if (trim.equals("aa=0")) {
                z2 = false;
            }
        }
        if (z || z2) {
            return;
        }
        this.S = false;
    }

    boolean A1() {
        try {
            return z1().isWifiEnabled();
        } catch (Exception unused) {
            return false;
        }
    }

    int B(float f) {
        return (int) TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    void B1(LinearLayout linearLayout, float f, int i) {
        String str;
        String C1 = C1();
        String y1 = y1();
        if (C1 == null) {
            if (A1()) {
                H0(linearLayout, "Wi-Fi 연결", "켜짐 · 연결 안 됨", 1, f, i, false);
                return;
            } else {
                H0(linearLayout, "무선 Wi-Fi 연결", "꺼짐 · 유선만", 4, f, i, false);
                return;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append(C1);
        if (y1 != null) {
            str = " · " + y1;
        } else {
            str = " · 주소 받는 중";
        }
        sb.append(str);
        H0(linearLayout, "Wi-Fi 연결", sb.toString(), y1 != null ? 0 : 1, f, i, false);
    }

    void C() {
        String sb;
        String str;
        int i;
        String str2;
        String sb2;
        if (this.f.getVisibility() != 0) {
            return;
        }
        boolean p1 = p1();
        h1(this.h, p1);
        String o1 = o1();
        String n0 = n0("sys.usb.config");
        String q1 = q1();
        boolean z = false;
        boolean z2 = (q1 == null || p1) ? false : true;
        this.h.setEnabled(!z2);
        this.O.setAlpha(z2 ? 0.4f : 1.0f);
        TextView textView = this.P;
        if (q1 == null) {
            sb = "켜면 USB 포트가 노트북 ADB용으로 바뀝니다\n그동안 유선 CarPlay · Android Auto는 안 됩니다";
        } else {
            StringBuilder sb3 = new StringBuilder();
            sb3.append("USB로 ");
            sb3.append(q1);
            sb3.append(" 사용 중: USB ADB를 쓸 수 없습니다");
            sb3.append(p1 ? " (끄기를 권장)" : "");
            sb = sb3.toString();
        }
        textView.setText(sb);
        if (q1 != null) {
            this.t.setText("●  지금 USB 모드: " + q1 + " 사용 중  [" + n0 + "]");
            this.t.setTextColor(p1 ? T0 : R0);
        } else {
            TextView textView2 = this.t;
            StringBuilder sb4 = new StringBuilder();
            sb4.append("●  지금 USB 모드: ");
            sb4.append(p1 ? "ADB(노트북 연결)" : o1.contains("host") ? "호스트(폰 연결)" : "알 수 없음");
            sb4.append("  [");
            sb4.append(o1);
            sb4.append("]");
            textView2.setText(sb4.toString());
            this.t.setTextColor(p1 ? T0 : R0);
        }
        boolean w1 = w1();
        boolean v1 = v1();
        if (v1 && a()) {
            z = true;
        }
        h1(this.K, w1);
        String y1 = y1();
        String C1 = C1();
        if (!w1) {
            str = v1 ? "끄는 중…" : "꺼짐";
            i = v1 ? S0 : L0;
        } else if (this.S) {
            i = T0;
            str = "무선 CarPlay · Android Auto가 켜져 있어 쓰지 않습니다(무선을 끄면 열림)";
        } else if (v1 && !z) {
            i = T0;
            str = "ADB 서비스(adbd)가 꺼져 있어 다시 켜는 중… (30초 안에 안 되면 USB ADB를 껐다 켜기)";
        } else if (!z) {
            i = S0;
            str = "켜는 중…";
        } else if (y1 == null) {
            i = T0;
            str = "열림 · Wi-Fi 연결 안 됨 → 아래 [Wi-Fi 연결]에서 핫스팟에 붙이세요 (포트 5555)";
        } else {
            str = "adb connect " + y1 + ":5555   (" + C1 + ")";
            i = R0;
        }
        this.L.setText("●  " + str);
        this.L.setTextColor(i);
        if (this.N != null) {
            boolean A1 = A1();
            TextView textView3 = this.N;
            StringBuilder sb5 = new StringBuilder();
            sb5.append("●  ");
            if (this.S) {
                sb2 = "무선 CarPlay · Android Auto 사용 중 · 무선을 끄면 열림";
            } else if (!A1) {
                sb2 = "꺼짐 · [열기]를 누르면 켜고 순정 화면을 엽니다";
            } else if (C1 == null) {
                sb2 = "켜짐 · 연결 안 됨";
            } else {
                StringBuilder sb6 = new StringBuilder();
                sb6.append("연결됨 · ");
                sb6.append(C1);
                if (y1 != null) {
                    str2 = " · " + y1;
                } else {
                    str2 = " · 주소 받는 중";
                }
                sb6.append(str2);
                sb2 = sb6.toString();
            }
            sb5.append(sb2);
            textView3.setText(sb5.toString());
            this.N.setTextColor(this.S ? L0 : (!A1 || C1 == null) ? T0 : R0);
            this.M.setAlpha(this.S ? 0.4f : 1.0f);
        }
        if (this.w == 0) {
            return;
        }
        Map s0 = s0("/data/local/tmp/casper-ev-open-admin-result.txt");
        if (!String.valueOf(this.w).equals(s0.get("id")) || !this.o0.equals(s0.get("boot"))) {
            if (n1() - this.x > 45000) {
                c("응답이 없습니다. Launch를 다시 누른 뒤 눌러 주세요.", U0);
                this.w = 0L;
                return;
            }
            return;
        }
        String s1 = s1(s0, "code");
        if (s1.equals("ok")) {
            c(this.y.equals("adb-on") ? "USB ADB를 켰습니다. 노트북 케이블을 꽂으세요." : "USB ADB를 껐습니다. 폰 USB 연결이 됩니다.", R0);
        } else if (s1.equals("busy")) {
            c("시스템 파일을 쓰는 중입니다. 잠시 뒤 다시 눌러 주세요.", T0);
        } else if (s1.equals("cmd")) {
            c("재부팅하지 못했습니다. RESET 버튼을 써 주세요.", U0);
        } else {
            c("요청을 받지 못했습니다. 다시 눌러 주세요.", T0);
        }
        this.w = 0L;
    }

    void C0() {
        if (!x1()) {
            J0("NEMESIS Manager에서 Launch를 다시 누른 뒤 눌러 주세요.", T0);
            return;
        }
        long n1 = n1();
        if (!F1("guardreset.req", n1)) {
            J0("요청을 저장하지 못했습니다. Gen5W 헤드유닛을 재부팅한 뒤 다시 눌러 주세요.", U0);
            return;
        }
        this.s0 = n1;
        this.t0 = n1;
        J0("무선 기능을 다시 켜는 중입니다…", S0);
    }

    String C1() {
        WifiInfo connectionInfo = null;
        String ssid;
        try {
            connectionInfo = z1().getConnectionInfo();
        } catch (Exception unused) {
        }
        if (connectionInfo == null || connectionInfo.getNetworkId() == -1 || (ssid = connectionInfo.getSSID()) == null) {
            return null;
        }
        if (ssid.length() >= 2 && ssid.startsWith("\"") && ssid.endsWith("\"")) {
            ssid = ssid.substring(1, ssid.length() - 1);
        }
        if (ssid.length() != 0 && !ssid.equals("<unknown ssid>")) {
            if (!ssid.equals("0x")) {
                return ssid;
            }
        }
        return null;
    }

    void D() {
        if (this.d.getVisibility() != 0) {
            return;
        }
        this.j0.removeAllViews();
        this.k0.removeAllViews();
        String s1 = s1(this.n0, "hooks");
        boolean equals = s1(this.n0, "mod_on").equals("yes");
        H0(this.j0, "펌웨어", g0(s1(this.n0, "product")), s1(this.n0, "tested").equals("no") ? 3 : 0, 19.0f, 50, false);
        LinearLayout linearLayout = this.j0;
        StringBuilder sb = new StringBuilder();
        sb.append(g0(t1(s1(this.n0, "hmgapi"))));
        sb.append(" · ");
        sb.append(s1.equals("on") ? "연결" : s1.length() == 0 ? "-" : "꺼짐");
        H0(linearLayout, "HMG-API", sb.toString(), s1.equals("on") ? 0 : 2, 19.0f, 50, false);
        H0(this.j0, "차량 정보", Y(s1(this.n0, "hookmap")), X(s1(this.n0, "hookmap")), 19.0f, 50, false);
        int c0 = c0(s1(this.n0, "hook_starts"), 0);
        if (Q()) {
            H0(this.j0, "부팅 보호", "걸림 · 무선 기능 꺼짐", 3, 19.0f, 50, true);
        } else if (c0 >= 2) {
            H0(this.j0, "부팅 보호", "주의 · 빠른 재부팅 " + Math.min(c0 - 1, 2) + "/3", 2, 19.0f, 50, true);
        } else {
            H0(this.j0, "부팅 보호", "정상", 0, 19.0f, 50, true);
        }
        if (!this.S) {
            H0(this.k0, "무선 모드", g0(s1(this.n0, "modver")) + " · 꺼짐 (설정)", 4, 19.0f, 50, false);
            B1(this.k0, 19.0f, 50);
            r1(this.k0, 19.0f, 50);
            m0(this.k0, false, 19.0f, 50);
            H0(this.k0, "폰 연결", j0(), i0() ? 0 : 4, 19.0f, 50, true);
            return;
        }
        LinearLayout linearLayout2 = this.k0;
        StringBuilder sb2 = new StringBuilder();
        sb2.append(g0(s1(this.n0, "modver")));
        sb2.append(" · ");
        sb2.append(equals ? "켜짐" : "꺼짐");
        H0(linearLayout2, "무선 모드", sb2.toString(), equals ? 0 : 2, 19.0f, 50, false);
        H0(this.k0, "무선 Wi-Fi 연결", h(), s1(this.n0, "ap_mode").equals("none") ? 4 : 0, 19.0f, 50, false);
        boolean z = !s1(this.n0, "ap_mode").equals("none") && s1(this.n0, "ap_mode").length() > 0;
        r1(this.k0, 19.0f, 50);
        m0(this.k0, z, 19.0f, 50);
        H0(this.k0, "폰 연결", j0(), i0() ? 0 : 4, 19.0f, 50, true);
    }

    void D0() {
        if (!x1()) {
            J0("NEMESIS Manager에서 Launch를 다시 누른 뒤 눌러 주세요.", T0);
            return;
        }
        long n1 = n1();
        if (!F1("reboot.req", n1)) {
            J0("요청을 저장하지 못했습니다. RESET 버튼을 써 주세요.", U0);
            return;
        }
        this.q0 = n1;
        this.r0 = n1;
        J0("재부팅합니다…", S0);
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x0052  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x00da A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:50:0x00dc A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    int D1() {
        boolean z;
        if (z() != null) {
            return z().equals("wlreboot") ? 3 : 0;
        }
        Map s0 = s0("/data/local/tmp/casper-ev-open-wireless.txt");
        String str = (String) s0.get("tbt");
        if (!this.S && str != null) {
            if (!str.trim().equals(this.E ? "1" : "0")) {
                z = false;
                if (this.o0.equals(s0.get("boot"))) {
                    if (s1(s0, "wl").equals(this.S ? "1" : "0") && z) {
                        String s1 = s1(s0, "st");
                        if (s1.equals("ok") || s1.equals("nomod")) {
                            return 0;
                        }
                        if (s1.equals("reboot")) {
                            this.B0 = c0(s1(s0, "at"), 0);
                            return 3;
                        }
                        if (s1.equals("rebooting")) {
                            this.B0 = c0(s1(s0, "at"), 0);
                            return 7;
                        }
                        if (s1.equals("other")) {
                            return 4;
                        }
                        if (s1.equals("fail")) {
                            return 5;
                        }
                        if (s1.equals("user")) {
                            return 6;
                        }
                    }
                }
                return n1() - Math.max(this.T, this.U) <= 75000 ? 2 : 1;
            }
        }
        return n1() - Math.max(this.T, this.U) <= 75000 ? 2 : 1;
    }

    void E(Map map) {
        int i;
        this.e0.removeAllViews();
        String str = "";
        boolean z = true;
        if (this.v0) {
            String[] strArr = {"HMG-API 준비", "호환 정보 확인", "호환 정보 만들기", "Wi-Fi 칩 확인", "무선 모드 적용"};
            int max = Math.max(1, c0(s1(map, "step").replaceAll("/.*", ""), 1));
            int i2 = 0;
            while (i2 < 5) {
                int i3 = i2 + 1;
                int i4 = i3 < max ? 0 : i3 == max ? 1 : 4;
                TextView i1 = i1(20.0f, i4 == 4 ? M0 : K0, false);
                StringBuilder sb = new StringBuilder();
                sb.append(i4 == 0 ? "✓" : i4 == 1 ? "●" : "○");
                sb.append("   ");
                sb.append(strArr[i2]);
                SpannableString spannableString = new SpannableString(sb.toString());
                spannableString.setSpan(new ForegroundColorSpan(t(i4)), 0, 1, 0);
                i1.setText(spannableString);
                i1.setGravity(16);
                this.e0.addView(i1, new LinearLayout.LayoutParams(-1, B(48.0f)));
                i2 = i3;
            }
            return;
        }
        if (s1(this.n0, "tested").equals("no")) {
            H0(this.e0, "이 차", W0(s1(this.n0, "product")), 3, 20.0f, 48, false);
            H0(this.e0, "지원", "AX1EV.KOR … 260902", 4, 20.0f, 48, true);
            return;
        }
        String t1 = t1(s1(this.n0, "hmgapi"));
        String s1 = s1(this.n0, "hooks");
        boolean z2 = s1.equals("on") || s1.equals("yes");
        if (t1.length() == 0 || t1.equals("no") || t1.equals("none")) {
            H0(this.e0, "HMG-API", "없음", 3, 20.0f, 48, false);
        } else if (Q()) {
            H0(this.e0, "HMG-API", "부팅 보호로 꺼짐", 3, 20.0f, 48, false);
        } else {
            LinearLayout linearLayout = this.e0;
            StringBuilder sb2 = new StringBuilder();
            sb2.append(t1);
            sb2.append(" · ");
            sb2.append(z2 ? "연결" : "꺼짐");
            H0(linearLayout, "HMG-API", sb2.toString(), z2 ? 0 : 2, 20.0f, 48, false);
        }
        String s12 = s1(this.n0, "mod");
        String s13 = s1(this.n0, "modver");
        String s14 = s1(this.n0, "mod_on");
        if (!this.S) {
            LinearLayout linearLayout2 = this.e0;
            StringBuilder sb3 = new StringBuilder();
            if (s13.length() > 0) {
                str = s13 + " · ";
            }
            sb3.append(str);
            sb3.append("꺼짐 (설정)");
            H0(linearLayout2, "무선 모드", sb3.toString(), 4, 20.0f, 48, false);
            B1(this.e0, 20.0f, 48);
            r1(this.e0, 20.0f, 48);
            m0(this.e0, false, 20.0f, 48);
            return;
        }
        if (s12.equals("yes")) {
            LinearLayout linearLayout3 = this.e0;
            StringBuilder sb4 = new StringBuilder();
            if (s13.length() > 0) {
                str = s13 + " · ";
            }
            sb4.append(str);
            sb4.append(s14.equals("yes") ? "켜짐" : "꺼짐");
            i = 48;
            H0(linearLayout3, "무선 모드", sb4.toString(), s14.equals("yes") ? 0 : 2, 20.0f, 48, false);
        } else {
            i = 48;
            H0(this.e0, "무선 모드", "없음", 4, 20.0f, 48, false);
        }
        String s15 = s1(this.n0, "ap_mode");
        if (s15.equals("stock")) {
            H0(this.e0, "무선 Wi-Fi 연결", "Wi-Fi 켜짐", 0, 20.0f, 48, false);
        } else if (s15.equals("ours")) {
            H0(this.e0, "무선 Wi-Fi 연결", "Casper EV Open", 0, 20.0f, 48, false);
        } else if (s1(this.n0, "other_ap").equals("yes")) {
            H0(this.e0, "무선 Wi-Fi 연결", "다른 핫스팟", 2, 20.0f, 48, false);
        } else {
            H0(this.e0, "무선 Wi-Fi 연결", "꺼짐", 4, 20.0f, 48, false);
        }
        if (!s15.equals("stock") && !s15.equals("ours")) {
            z = false;
        }
        r1(this.e0, 20.0f, i);
        m0(this.e0, z, 20.0f, i);
    }

    void E0() {
        Map s0 = s0("/data/local/tmp/casper-ev-open-report-progress.txt");
        if (this.o0.equals(s0.get("boot")) && s1(s0, "state").equals("run")) {
            J0("진단 파일을 만드는 중입니다. USB를 빼지 마세요.", S0);
            return;
        }
        long n1 = n1();
        if (!F1("report.req", n1)) {
            J0("요청을 저장하지 못했습니다. Gen5W 헤드유닛을 재부팅한 뒤 다시 눌러 주세요.", U0);
        } else {
            this.p0 = n1;
            J0(x1() ? "요청을 보냈습니다. USB를 꽂아 두세요." : "요청을 보냈습니다(길면 1분쯤). USB를 꽂아 두세요.", L0);
        }
    }

    boolean E1(String str, String str2) {
        try {
            File filesDir = getFilesDir();
            File file = new File(filesDir, str + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(str2.getBytes("UTF-8"));
            fileOutputStream.close();
            file.setReadable(true, false);
            filesDir.setExecutable(true, false);
            return file.renameTo(new File(filesDir, str));
        } catch (Exception unused) {
            return false;
        }
    }

    void F() {
        String str;
        int i;
        String str2;
        if (this.e.getVisibility() != 0) {
            return;
        }
        h1(this.z, this.S);
        boolean z = true;
        if (this.S) {
            h1(this.C, true);
            this.C.setEnabled(false);
            this.F.setAlpha(0.4f);
            this.G.setText("무선 켜짐: 계기판 길안내 항상 표시");
        } else {
            h1(this.C, this.E);
            this.C.setEnabled(true);
            this.F.setAlpha(1.0f);
            this.G.setText("유선 CarPlay · Android Auto에서 TBT 지원");
        }
        h1(this.B, this.Q);
        h1(this.g, this.v);
        h1(this.m, MoodBoot.b(this));
        h1(this.j, this.r);
        u0();
        h1(this.k, this.p);
        v0();
        h1(this.l, this.q);
        h1(this.i, this.s);
        h1(this.n, this.o);
        int D1 = D1();
        String str3 = this.S ? "무선 CarPlay · Android Auto가 활성화되었습니다. 차량 설정에서 블루투스를 연결하세요." : this.E ? "무선 꺼짐 · Turn By Turn 켜짐" : "무선 모드가 비활성화되었습니다. CarPlay · Android Auto는 USB로만 연결됩니다.";
        this.A.setVisibility(8);
        if (c0(s1(this.n0, "cp_conn"), 0) > 0) {
            str = "무선 CarPlay 연결됨";
        } else if (s1(this.n0, "aa_conn").equals("yes")) {
            str = "무선 Android Auto 연결됨";
        } else if (q1() != null) {
            str = "USB " + q1() + " 연결됨";
        } else {
            str = "";
        }
        if (str.length() > 0) {
            if (this.S) {
                str3 = str;
            } else {
                str3 = "무선 꺼짐 · " + str;
            }
        }
        if (D1 == 0) {
            StringBuilder sb = new StringBuilder();
            sb.append((this.S || str.length() > 0 || this.E) ? "적용됨 · " : "");
            sb.append(str3);
            str2 = sb.toString();
            i = R0;
        } else if (D1 == 3 && this.B0 > n1() / 1000) {
            str2 = U(this.B0) + " 뒤 자동 재부팅 · " + str3;
            i = T0;
        } else if (D1 == 3) {
            str2 = "재부팅하면 적용됩니다 · " + str3;
            i = T0;
        } else if (D1 == 7) {
            str2 = U(this.B0) + " 뒤 자동 재부팅 · " + str3;
            i = T0;
        } else if (D1 == 1) {
            long max = Math.max(0L, (n1() - Math.max(this.T, this.U)) / 1000);
            str2 = "적용하는 중… " + max + "초 지남 · 최대 " + Math.max(1L, 75 - max) + "초 남음";
            i = S0;
        } else if (D1 == 4) {
            i = T0;
            str2 = "HMG-API 앱에서 Apply changes 뒤 재부팅하세요.";
        } else if (D1 == 5) {
            i = T0;
            str2 = "적용하지 못했습니다. 잠시 뒤 다시 시도합니다.";
        } else if (D1 == 6) {
            i = T0;
            str2 = "HMG-API 앱에서 무선 모드를 켜 주세요.";
        } else {
            i = T0;
            str2 = "응답 없음 · 재부팅하면 적용됩니다.";
        }
        this.R.setText("●  " + str2);
        this.R.setTextColor(i);
        if (D1 != 3 && D1 != 7 && D1 != 1 && D1 != 2) {
            z = false;
        }
        this.I.setVisibility(z ? 0 : 8);
        this.R.setPadding(z ? B(24.0f) : 0, 0, 0, 0);
    }

    GradientDrawable F0(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(B(i3));
        gradientDrawable.setColor(i);
        if (i2 != 0) {
            gradientDrawable.setStroke(B(1.0f), i2);
        }
        return gradientDrawable;
    }

    boolean F1(String str, long j) {
        try {
            File filesDir = getFilesDir();
            File file = new File(filesDir, str + ".tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write((j + " " + this.o0 + " " + (n1() / 1000) + "\n").getBytes("UTF-8"));
            fileOutputStream.close();
            file.setReadable(true, false);
            filesDir.setExecutable(true, false);
            return file.renameTo(new File(filesDir, str));
        } catch (Exception unused) {
            return false;
        }
    }

    void G() {
        this.d0.removeAllViews();
        if (this.v0) {
            return;
        }
        String[] strArr = {"s1", "s2", "s3"};
        String[] strArr2 = {"설치", "Wi-Fi", "폰 연결"};
        for (int i = 0; i < 3; i++) {
            String X0 = X0(s1(this.n0, strArr[i]));
            int i2 = 4;
            int e1 = X0.length() == 0 ? 4 : e1(X0);
            String f1 = f1(X0, e1);
            if (!this.S && i == 1) {
                if (C1() != null) {
                    f1 = "연결됨";
                    e1 = 0;
                } else if (A1()) {
                    f1 = "켜짐";
                    e1 = 1;
                } else {
                    f1 = "꺼짐";
                    e1 = 4;
                }
            }
            if (i == 2 && e1 == 0) {
                String str = "CarPlay";
                if (X0.contains("CarPlay")) {
                    if (X0.contains("USB")) {
                        f1 = "USB CarPlay";
                    }
                    f1 = str;
                } else {
                    str = "Android Auto";
                    if (X0.contains("Android Auto")) {
                        if (X0.contains("USB")) {
                            f1 = "USB AA";
                        }
                        f1 = str;
                    }
                }
            } else if (!this.S && i == 2) {
                f1 = "USB Mode";
                TextView i1 = i1(20.0f, K0, false);
                i1.setSingleLine(true);
                SpannableString spannableString = new SpannableString("●  " + strArr2[i] + "  " + f1);
                spannableString.setSpan(new ForegroundColorSpan(t(i2)), 0, 1, 0);
                spannableString.setSpan(new ForegroundColorSpan(M0), spannableString.length() - f1.length(), spannableString.length(), 0);
                i1.setText(spannableString);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                layoutParams.rightMargin = B(40.0f);
                this.d0.addView(i1, layoutParams);
            } else if (i == 2 && e1 == 1) {
                f1 = "블루투스 연결 대기";
            }
            i2 = e1;
            TextView i12 = i1(20.0f, K0, false);
            i12.setSingleLine(true);
            SpannableString spannableString2 = new SpannableString("●  " + strArr2[i] + "  " + f1);
            spannableString2.setSpan(new ForegroundColorSpan(t(i2)), 0, 1, 0);
            spannableString2.setSpan(new ForegroundColorSpan(M0), spannableString2.length() - f1.length(), spannableString2.length(), 0);
            i12.setText(spannableString2);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams2.rightMargin = B(40.0f);
            this.d0.addView(i12, layoutParams2);
        }
    }

    Drawable G0(Bitmap bitmap, int i) {
        Shader.TileMode tileMode = Shader.TileMode.CLAMP;
        BitmapShader bitmapShader = new BitmapShader(bitmap, tileMode, tileMode);
        Paint paint = new Paint(1);
        paint.setShader(bitmapShader);
        return new C0013d0(this, new RectF(), bitmap, bitmapShader, i, paint);
    }

    boolean G1(String str, long j, String str2) {
        String str3;
        StringBuilder sb = new StringBuilder();
        sb.append(j);
        sb.append(" ");
        sb.append(this.o0);
        sb.append(" ");
        sb.append(n1() / 1000);
        if (str2 == null) {
            str3 = "";
        } else {
            str3 = " " + str2;
        }
        sb.append(str3);
        sb.append("\n");
        return E1(str, sb.toString());
    }

    View H() {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, 0, 1.0f));
        return view;
    }

    void H0(LinearLayout linearLayout, String str, String str2, int i, float f, int i2, boolean z) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView V = V(f, L0, false, 1);
        V.setText(str);
        linearLayout2.addView(V, new LinearLayout.LayoutParams(-2, -2));
        TextView V2 = V(f, K0, false, 1);
        V2.setGravity(5);
        SpannableString spannableString = new SpannableString("●  " + str2);
        spannableString.setSpan(new ForegroundColorSpan(t(i)), 0, 1, 0);
        V2.setText(spannableString);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = B(16.0f);
        linearLayout2.addView(V2, layoutParams);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, B(i2)));
        if (z) {
            return;
        }
        View view = new View(this);
        view.setBackgroundColor(N0);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, B(1.0f)));
    }

    View I() {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1.0f));
        return view;
    }

    String I0() {
        if (casper.ev.open.app.r.t().length() == 0) {
            return "음성으로 '뉴스 알려줘' 하면 저장됨";
        }
        String s = casper.ev.open.app.r.s();
        if (s == null || s.length() == 0) {
            s = "연합뉴스 이시각";
        }
        long r = casper.ev.open.app.r.r();
        String str = "";
        String format = r > 0 ? new SimpleDateFormat("a h:mm", Locale.KOREA).format(new Date(r * 1000)) : "";
        StringBuilder sb = new StringBuilder();
        sb.append(s);
        if (format.length() > 0) {
            str = " · " + format + " 저장";
        }
        sb.append(str);
        return sb.toString();
    }

    void J0(String str, int i) {
        this.x0 = str;
        this.y0 = i;
        l1();
    }

    View K(int i) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, B(i)));
        return view;
    }

    void K0(boolean z) {
        if (!E1("autocharge.conf", "auto=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.s = z;
        J0(z ? "P에서 충전이 시작되면 자동으로 충전 모드가 켜집니다." : "충전 모드는 버튼으로만 켭니다.", L0);
        k1();
    }

    LinearLayout L(String str, int i) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundDrawable(F0(J0, N0, 14));
        linearLayout.setPadding(B(22.0f), B(12.0f), B(18.0f), B(6.0f));
        TextView V = V(16.0f, L0, false, 1);
        V.setText(str);
        int B = B(20.0f);
        z2 z2Var = new z2(i, S0, Math.max(B(2.0f), B / 14.0f));
        z2Var.f198a = B;
        z2Var.setBounds(0, 0, B, B);
        V.setCompoundDrawables(z2Var, null, null, null);
        V.setCompoundDrawablePadding(B(8.0f));
        V.setGravity(16);
        V.setPadding(0, 0, 0, B(6.0f));
        linearLayout.addView(V);
        return linearLayout;
    }

    void L0(boolean z) {
        String str;
        MoodBoot.d(this, z);
        if (z) {
            StringBuilder sb = new StringBuilder();
            sb.append("다음 시동부터 부팅이 끝나면 런처가 열립니다.");
            sb.append(this.v ? " 폰이 연결되면 자동 화면 전환으로 폰 화면으로 넘어갑니다." : "");
            str = sb.toString();
        } else {
            str = "다음 시동부터 순정 홈 화면으로 시작합니다.";
        }
        J0(str, L0);
        k1();
    }

    void M0(boolean z) {
        if (!E1("focus.conf", "focus=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.v = z;
        J0(z ? "다음 시동부터 연결되면 CarPlay·Android Auto 화면으로 넘어갑니다." : "다음 시동부터 순정처럼 화면을 그대로 둡니다.", L0);
        k1();
    }

    void N0(boolean z) {
        if (!E1("ppfull.conf", "full=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.r = z;
        new Thread(new Q(this, z)).start();
        k1();
    }

    void O(Button button, int i, String str) {
        P(button, i, str, 26);
    }

    void O0(int i, String str, String str2) {
        int t = t(i);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        if (this.m0) {
            gradientDrawable.setColor(t);
            gradientDrawable.setStroke(B(3.0f), I0);
            this.V.setTextColor(I0);
        } else {
            gradientDrawable.setColor((16777215 & t) | 771751936);
            this.V.setTextColor(t);
        }
        this.V.setBackgroundDrawable(gradientDrawable);
        this.V.setText(i == 0 ? "✓" : i == 1 ? "…" : i == 3 ? "✕" : "!");
        this.W.setText(str);
        TextView textView = this.X;
        if (str2 == null) {
            str2 = "";
        }
        textView.setText(str2);
    }

    void P(Button button, int i, String str, int i2) {
        int B = B(i2);
        z2 z2Var = new z2(i, S0, Math.max(B(2.0f), B / 16.0f));
        z2Var.f198a = B;
        z2Var.setBounds(0, 0, B, B);
        SpannableString spannableString = new SpannableString("   " + str);
        spannableString.setSpan(new C2(z2Var), 0, 1, 33);
        button.setText(spannableString);
    }

    void P0(boolean z) {
        if (!E1("osdpopup.conf", "popup=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.p = z;
        J0(z ? "음악을 재생하거나 곡을 넘길 때 순정 재생 정보 팝업이 나옵니다." : "음악 재생 정보 팝업이 나오지 않습니다. 공조·경고 등 차량 팝업은 그대로 나옵니다.", L0);
        k1();
    }

    boolean Q() {
        return s1(this.n0, "guard").equals("yes") || s1(this.n0, "verdict").equals("bootguard");
    }

    void Q0(boolean z) {
        if (!E1("otapopup.conf", "block=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.q = z;
        J0(z ? "30초 안에 현대 소프트웨어 업데이트 안내 팝업이 더 나오지 않게 합니다." : "30초 안에 현대 소프트웨어 업데이트 안내 팝업을 다시 순정대로 둡니다.", L0);
        k1();
    }

    LinearLayout R(LinearLayout linearLayout, String str, String str2, Button button) {
        return S(linearLayout, str, str2, button, 72, 36);
    }

    void R0(boolean z) {
        File filesDir;
        File file;
        try {
            filesDir = getFilesDir();
            file = new File(filesDir, "skip.conf.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(("skip=" + (z ? 1 : 0) + "\n").getBytes("UTF-8"));
            fileOutputStream.close();
            file.setReadable(true, false);
            filesDir.setExecutable(true, false);
            if (!file.renameTo(new File(filesDir, "skip.conf"))) {
                throw new Exception("rename");
            }
        } catch (Exception unused) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.Q = z;
        J0(z ? "다음 시동부터 안전 주의 경고 팝업 없이 바로 시작합니다." : "다음 시동부터 안전 주의 경고 팝업이 원래대로 표시됩니다.", L0);
        k1();
    }

    LinearLayout S(LinearLayout linearLayout, String str, String str2, Button button, int i, int i2) {
        View view = new View(this);
        view.setBackgroundColor(N0);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, Math.max(1, (B(1.0f) / 2) + 1)));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView V = V(19.0f, K0, true, 1);
        V.setText(str);
        TextView V2 = V(14.0f, L0, false, 2);
        V2.setText(str2);
        V2.setPadding(0, B(2.0f), 0, 0);
        linearLayout3.addView(V);
        linearLayout3.addView(V2);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(B(i), B(i2));
        layoutParams.leftMargin = B(12.0f);
        linearLayout2.addView(button, layoutParams);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        return linearLayout2;
    }

    void S0(boolean z) {
        if (!E1("cptbt.conf", "tbt=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.E = z;
        this.T = n1();
        J0(z ? "준비가 끝나면 P에서 재부팅해 적용합니다." : "Turn By Turn을 껐습니다(재부팅 필요 없음).", L0);
        k1();
    }

    void T0(String str) {
        casper.ev.open.app.M0.f(this, str);
        casper.ev.open.app.M0.b(str);
        Toast.makeText(this, "런처 테마: " + casper.ev.open.app.M0.e(str), 0).show();
        Intent intent = new Intent(this, (Class<?>) VehicleActivity.class);
        if (z() != null) {
            intent.putExtra("demo", z());
        }
        intent.addFlags(67108864);
        startActivity(intent);
        finish();
    }

    String U(long j) {
        long max = Math.max(0L, j - (n1() / 1000));
        if (max < 60) {
            return max + "초";
        }
        return (max / 60) + "분 " + (max % 60) + "초";
    }

    void U0(boolean z) {
        if (!E1("vrlaunch.conf", "on=" + (z ? 1 : 0) + "\n")) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.o = z;
        J0(z ? "순정 음성인식에서 '씨에스'라고 하면 런처가 열립니다." : "음성 '씨에스'로 런처 열기를 끕니다.", L0);
        k1();
    }

    TextView V(float f, int i, boolean z, int i2) {
        TextView i1 = i1(f, i, z);
        i1.setMaxLines(i2);
        i1.setEllipsize(TextUtils.TruncateAt.END);
        i1.setLineSpacing(0.0f, 1.2f);
        return i1;
    }

    void V0(boolean z) {
        File filesDir;
        File file;
        boolean z2 = z && w1();
        if (z2 && !E1("wadb.conf", "wadb=0\n")) {
            J0("관리자 Wi-Fi ADB를 끄지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        try {
            filesDir = getFilesDir();
            file = new File(filesDir, "wireless.conf.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(("wl=" + (z ? 1 : 0) + "\n").getBytes("UTF-8"));
            fileOutputStream.close();
            file.setReadable(true, false);
            filesDir.setExecutable(true, false);
            if (!file.renameTo(new File(filesDir, "wireless.conf"))) {
                throw new Exception("rename");
            }
        } catch (Exception unused) {
            J0("설정을 저장하지 못했습니다. 다시 눌러 주세요.", U0);
            return;
        }
        this.S = z;
        this.T = n1();
        if (z2) {
            J0("관리자 Wi-Fi ADB를 끄고 무선 CarPlay · Android Auto를 켰습니다.", L0);
        }
        k1();
    }

    Bitmap W(String str) {
        try {
            InputStream open = getAssets().open(str);
            Bitmap decodeStream = BitmapFactory.decodeStream(open);
            open.close();
            return decodeStream;
        } catch (Exception unused) {
            return null;
        }
    }

    void Y0(boolean z) {
        this.f.setVisibility(z ? 0 : 8);
        this.e.setVisibility(z ? 8 : 0);
        this.c.setVisibility(8);
        if (z) {
            TextView textView = this.E0;
            if (textView != null) {
                textView.setText(I0());
            }
        } else {
            this.w = 0L;
            casper.ev.open.app.r.z(this);
        }
        k1();
    }

    void Z() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(B(28.0f), B(20.0f), B(28.0f), B(20.0f));
        linearLayout.setBackgroundColor(-14473683);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(this);
        textView.setTextSize(2, 22.0f);
        textView.setTextColor(-855310);
        textView.setIncludeFontPadding(false);
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView.setText("연합뉴스 최신");
        TextView textView2 = new TextView(this);
        textView2.setTextSize(2, 13.0f);
        textView2.setTextColor(-6643546);
        textView2.setIncludeFontPadding(false);
        textView2.setSingleLine(true);
        textView2.setText("받는 중");
        textView2.setPadding(B(14.0f), B(6.0f), B(10.0f), 0);
        linearLayout2.addView(textView);
        linearLayout2.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button b1 = b1("처음부터 듣기");
        Button b12 = b1("멈춤");
        Button b13 = b1("닫기");
        linearLayout2.addView(b1, c1(0));
        linearLayout2.addView(b12, c1(10));
        linearLayout2.addView(b13, c1(10));
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout3);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams.topMargin = B(14.0f);
        linearLayout.addView(scrollView, layoutParams);
        dialog.setContentView(linearLayout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(-14473683));
        dialog.getWindow().setLayout(-1, -1);
        b13.setOnClickListener(new V(this, dialog));
        b12.setOnClickListener(new W(this));
        dialog.show();
        a0(new Z(this, textView2, b1, linearLayout3));
    }

    void Z0(boolean z) {
        this.d.setVisibility(z ? 0 : 8);
        this.c.setVisibility(z ? 8 : 0);
        k1();
    }

    void a0(L0 l0) {
        if (this.F0 == null || System.currentTimeMillis() - this.G0 >= 300000) {
            new Thread(new T(this, l0), "evl-news").start();
        } else {
            l0.a(this.F0, null);
        }
    }

    void a1(boolean z) {
        this.e.setVisibility(z ? 0 : 8);
        this.c.setVisibility(z ? 8 : 0);
        if (z) {
            this.d.setVisibility(8);
        }
        k1();
    }

    void b(String str) {
        TextView textView = this.u;
        if (textView != null) {
            textView.setText(str);
        }
    }

    void b0() {
        b("뉴스를 받는 중입니다");
        a0(new U(this));
    }

    Button b1(String str) {
        Button r = r(str);
        r.setTextSize(2, 15.0f);
        r.setPadding(B(20.0f), 0, B(20.0f), 0);
        r.setMinWidth(B(84.0f));
        r.setMinimumWidth(B(84.0f));
        r.setMinHeight(0);
        r.setMinimumHeight(0);
        return r;
    }

    void c(String str, int i) {
        this.u.setText(str);
        this.u.setTextColor(i);
    }

    LinearLayout.LayoutParams c1(int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, B(42.0f));
        layoutParams.leftMargin = B(i);
        return layoutParams;
    }

    void d(boolean z) {
        if (z && q1() != null) {
            c("USB로 " + q1() + " 사용 중에는 USB ADB를 켤 수 없습니다.", T0);
            return;
        }
        long n1 = n1();
        if (!G1("admin-adb.req", n1, z ? "on" : "off")) {
            c("요청을 저장하지 못했습니다.", U0);
            return;
        }
        this.w = n1;
        this.x = n1;
        this.y = z ? "adb-on" : "adb-off";
        c(x1() ? "USB 모드를 바꾸는 중…" : "USB 모드를 바꾸는 중…(길면 30초)", S0);
    }

    void d0() {
        int i = this.w0;
        if (i == 4) {
            d1();
            return;
        }
        if (i == 1) {
            E0();
        } else if (i == 2) {
            w();
        } else if (i == 3) {
            v();
        }
    }

    void d1() {
        if (z() == null && !AbstractC0024g.i()) {
            J0("충전 모드는 기어가 P이고 멈춰 있을 때만 켤 수 있습니다.", T0);
        } else {
            J0("충전 모드: 잠시 뒤 화면이 꺼집니다. 화면을 누르면 다시 켜집니다.", S0);
            startService(new Intent(this, (Class<?>) ChargeService.class).setAction("casper.ev.open.app.CHARGE_START"));
        }
    }

    LinearLayout e(String str, String str2, Button button, int i, int i2, TextView textView) {
        LinearLayout j1 = j1(str, str2, button, i, i2);
        LinearLayout linearLayout = (LinearLayout) j1.getChildAt(0);
        TextView textView2 = (TextView) linearLayout.getChildAt(1);
        textView2.setSingleLine(false);
        textView2.setMaxLines(2);
        textView.setPadding(0, B(8.0f), 0, 0);
        linearLayout.addView(textView);
        return j1;
    }

    void e0() {
        if (getIntent() == null || !getIntent().getBooleanExtra("settings", false)) {
            return;
        }
        getIntent().removeExtra("settings");
        this.f74a.post(new N(this));
    }

    void f() {
        if (!x1()) {
            c("NEMESIS Manager에서 Launch를 다시 누른 뒤 눌러 주세요.", T0);
            return;
        }
        long n1 = n1();
        if (!G1("admin-reboot.req", n1, null)) {
            c("요청을 저장하지 못했습니다.", U0);
            return;
        }
        this.w = n1;
        this.x = n1;
        this.y = "reboot";
        c("재부팅합니다…", S0);
    }

    void f0() {
        if (this.S) {
            return;
        }
        E1("wifista.conf", "sta=1\n");
        try {
            if (!A1()) {
                z1().setWifiEnabled(true);
            }
        } catch (Exception unused) {
        }
        String[] strArr = {"android.net.wifi.PICK_WIFI_NETWORK", "android.settings.WIFI_SETTINGS"};
        for (int i = 0; i < 2; i++) {
            try {
                startActivity(new Intent(strArr[i]).setPackage("com.hkmc.wifisettings"));
                return;
            } catch (Exception unused2) {
            }
        }
        J0("순정 Wi-Fi 화면을 열지 못했습니다.", U0);
    }

    static boolean hasUsbWifiIf() {
        File[] listFiles = new File("/sys/class/net").listFiles();
        if (listFiles == null) {
            return false;
        }
        for (File f : listFiles) {
            if (!new File(f, "wireless").exists() && !new File(f, "phy80211").exists()) {
                continue;
            }
            try {
                if (f.getCanonicalPath().contains("/usb")) {
                    return true;
                }
            } catch (Exception unused) {
            }
        }
        return false;
    }

    void enableWifiDebugNow() {
        if (this.S && !hasUsbWifiIf()) {
            g(true);
            return;
        }
        boolean ok = E1("wadb.conf", "wadb=1\n");
        E1("wifista.conf", "sta=1\n");
        if (!ok) {
            c("설정을 저장하지 못했습니다.", U0);
            return;
        }
        try {
            if (!A1()) {
                z1().setWifiEnabled(true);
            }
        } catch (Exception unused) {
        }
        c("Wi-Fi + 무선 ADB(5555)를 켰습니다.", S0);
        k1();
        if (!this.S) {
            f0();
        }
    }

    void g(boolean z) {
        if (z && this.S && !hasUsbWifiIf()) {
            u("무선 ADB로 전환할까요?", "현재 무선 CarPlay · Android Auto가 켜져 있습니다. 전환하면 무선 CarPlay · Android Auto를 끄고 Wi-Fi ADB를 켭니다. 차가 P에 서 있을 때 자동으로 재부팅한 뒤 Wi-Fi ADB가 열립니다.", "전환", new A0(this));
            return;
        }
        if (!E1("wadb.conf", "wadb=" + (z ? 1 : 0) + "\n")) {
            c("설정을 저장하지 못했습니다.", U0);
        } else {
            c(z ? x1() ? "Wi-Fi ADB를 켜는 중… (USB ADB 연결은 잠깐 끊깁니다)" : "Wi-Fi ADB를 켜는 중…(길면 30초)" : "Wi-Fi ADB를 끄는 중…", S0);
            k1();
        }
    }

    void g1(Button button, int i) {
        if (i == 1) {
            button.setBackgroundDrawable(F0(K0, 0, 14));
            button.setTextColor(I0);
        } else if (i == 2) {
            button.setBackgroundDrawable(F0(O0, P0, 14));
            button.setTextColor(M0);
        } else {
            button.setBackgroundDrawable(F0(O0, P0, 14));
            button.setTextColor(K0);
        }
    }

    String h() {
        String s1 = s1(this.n0, "ap_mode");
        if (s1.equals("stock")) {
            return "Wi-Fi 켜짐";
        }
        if (s1.equals("ours")) {
            return "Casper EV Open";
        }
        return "꺼짐 (판정 " + g0(s1(this.n0, "stock_ssid")) + ")";
    }

    LinearLayout h0(Button button, Button button2) {
        LinearLayout linearLayout = new LinearLayout(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, B(64.0f), 1.0f);
        layoutParams.rightMargin = B(6.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, B(64.0f), 1.0f);
        layoutParams2.leftMargin = B(6.0f);
        linearLayout.addView(button, layoutParams);
        linearLayout.addView(button2, layoutParams2);
        return linearLayout;
    }

    void h1(Button button, boolean z) {
        button.setText("");
        button.setContentDescription(z ? "켜짐" : "꺼짐");
        button.setBackgroundDrawable(new J(this, z));
    }

    String i() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception unused) {
            return "";
        }
    }

    boolean i0() {
        return !j0().equals("연결 없음");
    }

    TextView i1(float f, int i, boolean z) {
        C0048m c0048m = new C0048m(this);
        c0048m.setTextSize(2, casper.ev.open.app.M0.scaleFont(f));
        c0048m.setTextColor(i);
        c0048m.setIncludeFontPadding(false);
        c0048m.setTypeface(z ? casper.ev.open.app.M0.getBoldTypeface() : casper.ev.open.app.M0.getRegularTypeface());
        return c0048m;
    }

    void j(C0060p c0060p) {
        String str;
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(B(28.0f), B(20.0f), B(28.0f), B(20.0f));
        linearLayout.setBackgroundColor(-14473683);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(48);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView textView = new TextView(this);
        textView.setTextSize(2, 13.0f);
        textView.setTextColor(-6643546);
        textView.setIncludeFontPadding(false);
        StringBuilder sb = new StringBuilder();
        sb.append("연합뉴스");
        if (c0060p.c.length() > 0) {
            str = " · " + c0060p.c;
        } else {
            str = "";
        }
        sb.append(str);
        textView.setText(sb.toString());
        linearLayout3.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setTextSize(2, 22.0f);
        textView2.setTextColor(-855310);
        textView2.setIncludeFontPadding(false);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setMaxLines(2);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        textView2.setLineSpacing(0.0f, 1.12f);
        textView2.setPadding(0, B(3.0f), 0, 0);
        textView2.setText(c0060p.f155a);
        linearLayout3.addView(textView2);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView3 = new TextView(this);
        textView3.setText("✕");
        textView3.setTextSize(2, 17.0f);
        textView3.setTextColor(-855310);
        textView3.setGravity(17);
        textView3.setBackgroundDrawable(F0(-13749702, 0, 999));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(B(38.0f), B(38.0f));
        layoutParams.leftMargin = B(12.0f);
        linearLayout2.addView(textView3, layoutParams);
        linearLayout.addView(linearLayout2);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        imageView.setVisibility(8);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 40.0f);
        layoutParams2.rightMargin = B(14.0f);
        linearLayout4.addView(imageView, layoutParams2);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setBackgroundDrawable(F0(-13749702, 0, 16));
        View view = new View(this);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-16087809);
        float B = B(16.0f);
        gradientDrawable.setCornerRadii(new float[]{B, B, 0.0f, 0.0f, 0.0f, 0.0f, B, B});
        view.setBackgroundDrawable(gradientDrawable);
        linearLayout5.addView(view, new LinearLayout.LayoutParams(B(5.0f), -1));
        ScrollView scrollView = new ScrollView(this);
        TextView textView4 = new TextView(this);
        textView4.setTextColor(-855310);
        textView4.setTextSize(2, 17.0f);
        textView4.setLineSpacing(0.0f, 1.5f);
        textView4.setIncludeFontPadding(false);
        textView4.setPadding(B(18.0f), B(14.0f), B(18.0f), B(14.0f));
        textView4.setText(c0060p.b.length() > 0 ? c0060p.b : "본문 받는 중…");
        scrollView.addView(textView4);
        linearLayout5.addView(scrollView, new LinearLayout.LayoutParams(0, -1, 1.0f));
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(0, -1, 60.0f));
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        layoutParams3.topMargin = B(12.0f);
        linearLayout.addView(linearLayout4, layoutParams3);
        dialog.setContentView(linearLayout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(-14473683));
        dialog.getWindow().setLayout(-1, -1);
        textView3.setOnClickListener(new ViewOnClickListenerC0001a0(this, dialog));
        dialog.show();
        new Thread(new RunnableC0009c0(this, c0060p, dialog, textView4, imageView), "evl-article").start();
    }

    String j0() {
        StringBuilder sb = new StringBuilder();
        if (c0(s1(this.n0, "cp_conn"), 0) > 0) {
            sb.append("무선 CarPlay 연결");
        }
        if (s1(this.n0, "aa_conn").equals("yes")) {
            sb.append(sb.length() > 0 ? " · " : "");
            sb.append("무선 Android Auto 연결");
        }
        if (s1(this.n0, "usb_apple").equals("yes")) {
            sb.append(sb.length() > 0 ? " · " : "");
            sb.append("USB에 CarPlay 기기");
        }
        return sb.length() > 0 ? sb.toString() : "연결 없음";
    }

    LinearLayout j1(String str, String str2, Button button, int i, int i2) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        linearLayout.setPadding(B(22.0f), B(3.0f), B(18.0f), B(3.0f));
        linearLayout.setBackgroundDrawable(F0(J0, N0, 12));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        TextView V = V(19.0f, K0, true, 1);
        V.setText(str);
        TextView V2 = V(14.0f, L0, false, 1);
        V2.setText(str2);
        V2.setPadding(0, B(2.0f), 0, 0);
        linearLayout2.addView(V);
        linearLayout2.addView(V2);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(B(i), B(i2));
        layoutParams.leftMargin = B(12.0f);
        linearLayout.addView(button, layoutParams);
        return linearLayout;
    }

    void k() {
        if (!REQUIRE_ADMIN_PASSWORD) {
            this.H = true;
            Runnable runnable = this.J;
            this.J = null;
            if (runnable == null) {
                Y0(true);
            } else {
                runnable.run();
                F();
            }
            return;
        }
        StatusActivity statusActivity = this;
        Dialog dialog = new Dialog(statusActivity);
        int i = 1;
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(statusActivity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(statusActivity.B(24.0f), statusActivity.B(14.0f), statusActivity.B(24.0f), statusActivity.B(18.0f));
        linearLayout.setBackgroundDrawable(statusActivity.F0(J0, N0, 18));
        LinearLayout linearLayout2 = new LinearLayout(statusActivity);
        linearLayout2.setGravity(16);
        TextView V = statusActivity.V(22.0f, K0, true, 1);
        V.setText("관리자 모드");
        linearLayout2.addView(V, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button r = statusActivity.r("닫기");
        int i2 = 2;
        r.setTextSize(2, 18.0f);
        linearLayout2.addView(r, new LinearLayout.LayoutParams(statusActivity.B(96.0f), statusActivity.B(40.0f)));
        linearLayout.addView(linearLayout2);
        StringBuilder sb = new StringBuilder();
        TextView i1 = statusActivity.i1(30.0f, K0, true);
        i1.setGravity(17);
        i1.setText(" ");
        i1.setBackgroundDrawable(statusActivity.F0(I0, P0, 10));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, statusActivity.B(44.0f));
        layoutParams.topMargin = statusActivity.B(10.0f);
        linearLayout.addView(i1, layoutParams);
        TextView V2 = statusActivity.V(17.0f, L0, false, 1);
        V2.setGravity(17);
        V2.setText("비밀번호를 입력하세요.");
        V2.setPadding(0, statusActivity.B(6.0f), 0, statusActivity.B(6.0f));
        linearLayout.addView(V2);
        RunnableC0029h0 runnableC0029h0 = new RunnableC0029h0(statusActivity, sb, i1);
        RunnableC0041k0 runnableC0041k0 = new RunnableC0041k0(statusActivity, sb, V2, dialog, runnableC0029h0);
        String[] strArr = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "지우기", "0", "⌫"};
        int i3 = 0;
        while (i3 < 4) {
            LinearLayout linearLayout3 = new LinearLayout(statusActivity);
            int i4 = 0;
            while (i4 < 3) {
                String str = strArr[(i3 * 3) + i4];
                Button r2 = statusActivity.r(str);
                r2.setTextSize(i2, str.length() == i ? 22.0f : 18.0f);
                RunnableC0041k0 runnableC0041k02 = runnableC0041k0;
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                if (i4 > 0) {
                    layoutParams2.leftMargin = statusActivity.B(8.0f);
                }
                if (str.equals("⌫")) {
                    r2.setText("");
                    r2.setContentDescription("한 글자 지우기");
                    FrameLayout frameLayout = new FrameLayout(statusActivity);
                    frameLayout.addView(r2, new FrameLayout.LayoutParams(-1, -1));
                    frameLayout.addView(new K0(statusActivity, K0), new FrameLayout.LayoutParams(-1, -1));
                    linearLayout3.addView(frameLayout, layoutParams2);
                } else {
                    linearLayout3.addView(r2, layoutParams2);
                }
                statusActivity = this;
                int i5 = i3;
                TextView textView = V2;
                StringBuilder sb2 = sb;
                ViewOnClickListenerC0045l0 viewOnClickListenerC0045l0 = new ViewOnClickListenerC0045l0(statusActivity, str, sb2, textView, runnableC0029h0, runnableC0041k02);
                sb = sb2;
                V2 = textView;
                runnableC0041k0 = runnableC0041k02;
                r2.setOnClickListener(viewOnClickListenerC0045l0);
                i4++;
                i3 = i5;
                i = 1;
                i2 = 2;
            }
            int i6 = i3;
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, 0, 1.0f);
            if (i6 > 0) {
                layoutParams3.topMargin = statusActivity.B(8.0f);
            }
            linearLayout.addView(linearLayout3, layoutParams3);
            i3 = i6 + 1;
            i = 1;
            i2 = 2;
        }
        linearLayout.addView(statusActivity.K(8));
        r.setOnClickListener(new ViewOnClickListenerC0049m0(statusActivity, dialog));
        dialog.setContentView(linearLayout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        dialog.getWindow().setLayout(statusActivity.B(380.0f), -1);
        dialog.getWindow().setGravity(17);
        dialog.show();
    }

    void k0() {
        ExternalThemeManager.reload(this);
        String[] strArr = casper.ev.open.app.M0.desc;
        String[] strArr2 = casper.ev.open.app.M0.f49a;
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(B(20.0f), B(14.0f), B(20.0f), B(16.0f));
        linearLayout.setBackgroundDrawable(F0(J0, N0, 18));
        TextView V = V(19.0f, K0, true, 1);
        V.setText("런처 테마 (" + strArr2.length + "종)");
        linearLayout.addView(V);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout listBox = new LinearLayout(this);
        listBox.setOrientation(1);
        for (int r = 0; r < strArr2.length; r += 2) {
            LinearLayout pairRow = new LinearLayout(this);
            pairRow.setOrientation(0);
            for (int c = 0; c < 2; c++) {
                int i = r + c;
                LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(0, B(56.0f), 1.0f);
                if (c == 1) {
                    cellLp.leftMargin = B(10.0f);
                }
                if (i >= strArr2.length) {
                    pairRow.addView(new View(this), cellLp);
                    continue;
                }
                String str = strArr2[i];
                boolean equals = str.equals(casper.ev.open.app.M0.c);
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.setGravity(16);
                linearLayout2.setPadding(B(14.0f), 0, B(14.0f), 0);
                linearLayout2.setBackgroundDrawable(F0(equals ? O0 : I0, equals ? R0 : N0, 12));
                View dot = new View(this);
                dot.setBackgroundDrawable(F0(casper.ev.open.app.M0.swatch[i], 0x44FFFFFF, 9));
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(B(15.0f), B(15.0f));
                dotLp.rightMargin = B(10.0f);
                linearLayout2.addView(dot, dotLp);
                LinearLayout linearLayout3 = new LinearLayout(this);
                linearLayout3.setOrientation(1);
                TextView V2 = V(15.5f, K0, true, 1);
                V2.setText(casper.ev.open.app.M0.b[i]);
                TextView V3 = V(11.5f, L0, false, 1);
                V3.setText(strArr[i]);
                linearLayout3.addView(V2);
                linearLayout3.addView(V3);
                linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
                TextView V4 = V(16.0f, R0, true, 1);
                V4.setText(equals ? "✓" : "");
                linearLayout2.addView(V4);
                linearLayout2.setClickable(true);
                linearLayout2.setOnClickListener(new ViewOnClickListenerC0017e0(this, dialog, str));
                pairRow.addView(linearLayout2, cellLp);
            }
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = B(8.0f);
            listBox.addView(pairRow, layoutParams);
        }
        scrollView.addView(listBox);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(-1, -2);
        svLp.topMargin = B(6.0f);
        linearLayout.addView(scrollView, svLp);
        dialog.setContentView(linearLayout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int dlgW = Math.min(B(820.0f), (int) (dm.widthPixels * 0.86f));
        dialog.getWindow().setLayout(dlgW, -2);
        dialog.getWindow().setGravity(17);
        dialog.show();
        if (z() == null || !getIntent().getBooleanExtra("audit", false)) {
            return;
        }
        this.f74a.postDelayed(new RunnableC0025g0(this, dialog), 1200L);
    }

    void k1() {
        Map hashMap;
        String str;
        String str2;
        String z = z();
        long currentTimeMillis = System.currentTimeMillis();
        if (z == null && currentTimeMillis - this.H0 > 5000) {
            this.H0 = currentTimeMillis;
            E1("app.open", String.valueOf(currentTimeMillis) + "\n");
        }
        this.n0 = z != null ? A(z) : s0("/data/local/tmp/casper-ev-open-status.txt");
        if (z == null) {
            hashMap = s0("/data/local/tmp/casper-ev-open-progress.txt");
        } else if (z.equals("install")) {
            hashMap = T("pct=45;state=run;stage=차량 호환 정보를 만드는 중입니다;step=3/5;ust=10;ut=140;boot=" + this.o0);
        } else {
            hashMap = new HashMap();
        }
        str = "";
        String s1 = (this.o0.length() <= 0 || !this.o0.equals(hashMap.get("boot"))) ? "" : s1(hashMap, "state");
        String s12 = s1(this.n0, "verdict");
        int c0 = c0(s1(this.n0, "verdict_lv"), 1);
        String s13 = s1(this.n0, "verdict_msg");
        String s14 = s1(this.n0, "first");
        if (s14.length() > 0) {
            s13 = s14 + " " + s13;
        }
        this.w0 = 0;
        boolean equals = s1.equals("run");
        this.v0 = equals;
        this.c0.setVisibility(equals ? 0 : 8);
        if (this.v0) {
            O0(1, "설정하는 중", "끝날 때까지 Gen5W 헤드유닛을 끄지 마세요. 보통 5분 안에 끝납니다.");
            int c02 = c0(s1(hashMap, "pct"), 0);
            this.b0.setProgress(c02);
            this.Z.setText(c02 + "%");
            long c03 = (long) (c0(s1(hashMap, "ut"), -1) - c0(s1(hashMap, "ust"), -1));
            TextView textView = this.Y;
            if (c03 >= 0) {
                str = (c03 / 60) + "분 " + (c03 % 60) + "초";
            }
            textView.setText(str);
        } else if (this.n0.isEmpty()) {
            O0(2, "상태를 읽지 못했습니다", "NEMESIS Manager에서 Launch를 다시 눌러 주세요.");
        } else if (s1(this.n0, "tested").equals("no")) {
            O0(3, "이 펌웨어에서는 쓸 수 없습니다", "CASPER Electric AX1EV.KOR 260902 전용입니다. 차의 파일은 바꾸지 않았습니다.");
        } else if (Q()) {
            if (this.u0) {
                O0(2, "재부팅하면 무선 기능이 켜집니다", "부팅 보호를 풀었습니다.");
                this.w0 = 2;
            } else {
                O0(3, "HMG-API가 무선 기능을 껐습니다", "재부팅이 너무 잦았습니다. 3분 넘게 켜 둔 뒤 다시 켜세요.");
                this.w0 = 3;
            }
        } else if (D1() == 7) {
            O0(2, "무선 설정 적용: " + U(this.B0) + " 뒤 재부팅합니다", "차가 움직이면 취소됩니다.");
        } else {
            if (D1() == 3) {
                str2 = s13;
                if (this.B0 > n1() / 1000) {
                    O0(2, "무선 설정 적용: " + U(this.B0) + " 뒤 재부팅합니다", "부팅 3분이 지나야 재부팅합니다(재부팅 간격 보호). 차가 움직이면 P에 설 때까지 미룹니다.");
                }
            } else {
                str2 = s13;
            }
            if (D1() == 3 || s12.equals("wlreboot")) {
                if (this.S) {
                    O0(2, "재부팅하면 무선 CarPlay · Android Auto가 켜집니다", "차를 P에 세우고 재부팅하세요.");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("차를 P에 세우고 재부팅하세요 · 무선 CarPlay · Android Auto 꺼짐(폰은 USB)");
                    sb.append(this.E ? " · Turn By Turn 켜짐" : "");
                    O0(2, "재부팅하면 설정이 적용됩니다", sb.toString());
                }
                this.w0 = 2;
            } else if (!this.S && q1() != null) {
                O0(0, "USB " + q1() + " 연결됨", "무선은 꺼 두었습니다. USB로 연결되어 있습니다.");
            } else if (!this.S) {
                O0(0, "무선 CarPlay · Android Auto 꺼짐", "폰은 USB(엠스틱 · 카링킷 · 안드로이드 박스 등)로 연결합니다. [설정]에서 다시 켭니다.");
            } else if (s1.equals("reboot") || s12.equals("reboot") || s12.equals("modwait") || s12.equals("wificheck")) {
                O0(2, "재부팅하면 끝납니다", "설정을 마쳤습니다. 3분 뒤 재부팅하세요.");
                this.w0 = 2;
            } else if (s12.equals("connected")) {
                if (c0(s1(this.n0, "cp_conn"), 0) > 0) {
                    O0(0, "무선 CarPlay 연결됨", "무선으로 연결되어 있습니다.");
                } else if (s1(this.n0, "aa_conn").equals("yes")) {
                    O0(0, "무선 Android Auto 연결됨", "무선으로 연결되어 있습니다.");
                } else if (q1() != null) {
                    O0(0, "USB " + q1() + " 연결됨", "USB로 연결되어 있습니다.");
                } else {
                    O0(0, "연결됨", str2);
                }
            } else if (s12.equals("ready")) {
                O0(0, "Wireless CarPlay & Android Auto Ready", "무선 Wi-Fi가 활성화되었습니다. 차량 설정에서 휴대폰과 Bluetooth를 연결하세요.");
            } else if (s1.equals("fail")) {
                O0(3, "설정하지 못했습니다", s1(hashMap, "stage"));
                this.w0 = 1;
            } else if (s12.equals("installing")) {
                O0(1, "설정하는 중", str2);
            } else if (c0 >= 2) {
                O0(3, "문제가 있습니다", str2);
                this.w0 = 1;
            } else if (c0 == 0) {
                O0(0, "정상", str2);
            } else {
                O0(2, "확인이 필요합니다", str2);
                this.w0 = 1;
            }
        }
        m1();
        G();
        E(hashMap);
        D();
        F();
        C();
        l1();
    }

    void l() {
        Intent intent = getIntent();
        if (z() == null || intent == null || !intent.getBooleanExtra("audit", false)) {
            return;
        }
        this.f74a.postDelayed(new RunnableC0021f0(this, intent), 2500L);
    }

    void l1() {
        String str = this.x0;
        int i = this.y0;
        boolean z = true;
        if (this.s0 != 0) {
            Map s0 = s0("/data/local/tmp/casper-ev-open-guard-result.txt");
            if (String.valueOf(this.s0).equals(s0.get("id")) && this.o0.equals(s0.get("boot"))) {
                String s1 = s1(s0, "code");
                String M = M(s1);
                int i2 = s1.equals("ok") ? R0 : T0;
                if (s1.equals("ok")) {
                    this.u0 = true;
                }
                this.s0 = 0L;
                this.x0 = M;
                this.y0 = i2;
                str = M;
                i = i2;
            } else if (n1() - this.t0 > 30000) {
                i = U0;
                this.s0 = 0L;
                str = "응답이 없습니다. Launch를 다시 누른 뒤 눌러 주세요.";
                this.x0 = "응답이 없습니다. Launch를 다시 누른 뒤 눌러 주세요.";
                this.y0 = i;
            }
        }
        if (this.q0 != 0) {
            Map s02 = s0("/data/local/tmp/casper-ev-open-reboot-result.txt");
            if (String.valueOf(this.q0).equals(s02.get("id")) && this.o0.equals(s02.get("boot"))) {
                str = B0(s1(s02, "code"));
                i = T0;
                this.q0 = 0L;
                this.x0 = str;
                this.y0 = i;
            } else if (n1() - this.r0 > 80000) {
                str = B0("cmd");
                i = U0;
                this.q0 = 0L;
                this.x0 = str;
                this.y0 = i;
            }
        }
        Map s03 = s0("/data/local/tmp/casper-ev-open-report-progress.txt");
        if (this.o0.length() > 0 && this.o0.equals(s03.get("boot"))) {
            String s12 = s1(s03, "state");
            long j = this.p0;
            if (j == 0 || (!String.valueOf(j).equals(s03.get("req")) && !s1(s03, "req2").contains(String.valueOf(this.p0)))) {
                z = false;
            }
            if (s12.equals("run")) {
                str = "진단 파일 저장 중 " + s1(s03, "pct") + "% · " + s1(s03, "stage");
                i = S0;
            } else if (z && s12.equals("done")) {
                str = s1(s03, "stage");
                i = R0;
            } else if (z && s12.equals("fail")) {
                str = s1(s03, "stage");
                i = U0;
            }
        }
        if (str == null) {
            str = "";
        }
        this.a0.setText(str);
        this.a0.setTextColor(i);
        this.l0.setText(str);
        this.l0.setTextColor(i);
    }

    LinearLayout m() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setGravity(16);
        TextView i1 = i1(20.0f, K0, true);
        i1.setText("Casper EV Open");
        TextView i12 = i1(20.0f, L0, false);
        i12.setText("  Ver. " + i());
        TextView i13 = i1(16.0f, L0, false);
        i13.setText("CASPER Electric -260902");
        i13.setPadding(B(12.0f), B(5.0f), B(12.0f), B(5.0f));
        i13.setBackgroundDrawable(F0(Q0, 0, 8));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = B(16.0f);
        linearLayout.addView(i1);
        linearLayout.addView(i12);
        linearLayout.addView(i13, layoutParams);
        return linearLayout;
    }

    void m0(LinearLayout linearLayout, boolean z, float f, int i) {
        boolean z2 = linearLayout == this.e0;
        if (this.S) {
            boolean equals = s1(this.n0, "fw").equals("on");
            H0(linearLayout, "Port", equals ? "Open" : z ? "Closed" : "-", equals ? 0 : z ? 3 : 4, f, i, z2);
        } else if (u1()) {
            H0(linearLayout, "Port", "ADB 5555 열림", 0, f, i, z2);
        } else if (w1()) {
            H0(linearLayout, "Port", "ADB 5555 여는 중", 1, f, i, z2);
        } else {
            H0(linearLayout, "Port", "무선 꺼짐", 4, f, i, z2);
        }
    }

    void m1() {
        Button button = this.D;
        if (button != null) {
            int i = this.w0;
            button.setVisibility((i == 2 || i == 3 || i == 1) ? 0 : 8);
        }
        if (this.w0 == 0 && !this.v0 && (z() != null || AbstractC0024g.a())) {
            this.w0 = 4;
        }
        if (this.w0 == 0) {
            this.f0.setVisibility(8);
            return;
        }
        this.f0.setVisibility(0);
        int i2 = this.w0;
        if (i2 == 4) {
            g1(this.f0, 0);
            O(this.f0, 5, "충전 모드 · 화면과 조명 끄기");
            return;
        }
        if (i2 == 1) {
            this.f0.setText("진단 파일 저장");
            g1(this.f0, 1);
            return;
        }
        if (i2 == 2) {
            this.f0.setText("재부팅");
            g1(this.f0, 1);
            return;
        }
        long n1 = (180000 - n1()) / 1000;
        if (this.s0 != 0) {
            this.f0.setText("다시 켜는 중…");
            g1(this.f0, 2);
            return;
        }
        if (n1 <= 0) {
            this.f0.setText("무선 기능 다시 켜기");
            g1(this.f0, 1);
            return;
        }
        this.f0.setText("무선 기능 다시 켜기 · " + (n1 / 60) + "분 " + (n1 % 60) + "초");
        g1(this.f0, 2);
    }

    View n() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(I0);
        linearLayout.setPadding(B(48.0f), B(32.0f), B(48.0f), B(32.0f));
        linearLayout.setClickable(true);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        TextView i1 = i1(20.0f, K0, true);
        i1.setText("관리자 모드");
        TextView i12 = i1(16.0f, T0, false);
        i12.setText("개발자 전용");
        i12.setPadding(B(12.0f), B(5.0f), B(12.0f), B(5.0f));
        i12.setBackgroundDrawable(F0(Q0, 0, 8));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = B(16.0f);
        linearLayout2.addView(i1);
        linearLayout2.addView(i12, layoutParams);
        linearLayout2.addView(I());
        Button b1 = b1("닫기");
        linearLayout2.addView(b1, c1(0));
        linearLayout.addView(linearLayout2);
        linearLayout.addView(K(10));
        LinearLayout linearLayout3 = new LinearLayout(this);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams2.rightMargin = B(10.0f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams3.leftMargin = B(10.0f);
        linearLayout3.addView(linearLayout4, layoutParams2);
        android.widget.ScrollView adminMidScroll = new android.widget.ScrollView(this);
        adminMidScroll.setVerticalScrollBarEnabled(false);
        adminMidScroll.setFillViewport(true);
        adminMidScroll.addView(linearLayout5, new android.widget.FrameLayout.LayoutParams(-1, -2));
        linearLayout3.addView(adminMidScroll, layoutParams3);
        LinearLayout L = L("뉴스 · 실험", 38);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams4.leftMargin = B(20.0f);
        linearLayout3.addView(L, layoutParams4);
        linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        Button r = r("열기");
        Button r2 = r("듣기");
        this.D0 = r("");
        Button[] buttonArr = {r, r2};
        for (int i = 0; i < 2; i++) {
            Button button = buttonArr[i];
            button.setTextSize(2, 17.0f);
            button.setPadding(0, 0, 0, 0);
        }
        Button r3 = r("재생");
        r3.setTextSize(2, 17.0f);
        r3.setPadding(0, 0, 0, 0);
        S(L, "최신 헤드라인", "연합뉴스 최신기사 목록", r, 100, 44);
        this.E0 = (TextView) ((LinearLayout) S(L, "연합뉴스 음성", I0(), r3, 100, 44).getChildAt(0)).getChildAt(1);
        S(L, "지금 3개 듣기", "순정 목소리로 읽기", r2, 100, 44);
        R(L, "시동 브리핑", "시동 뒤 날씨와 헤드라인 3개 · 통화 중엔 기다림", this.D0);
        r.setOnClickListener(new ViewOnClickListenerC0053n0(this));
        r2.setOnClickListener(new ViewOnClickListenerC0057o0(this));
        r3.setOnClickListener(new ViewOnClickListenerC0068r0(this));
        this.D0.setOnClickListener(new ViewOnClickListenerC0072s0(this));
        h1(this.D0, casper.ev.open.app.r.b(this));
        this.h = r("");
        TextView V = V(16.0f, L0, false, 1);
        this.t = V;
        LinearLayout e = e("USB ADB (USB 디버깅)", "켜면 USB 포트가 노트북 ADB용으로 바뀝니다\n그동안 유선 CarPlay · Android Auto는 안 됩니다", this.h, 76, 40, V);
        this.O = e;
        this.P = (TextView) ((LinearLayout) e.getChildAt(0)).getChildAt(1);
        linearLayout4.addView(this.O, s(false));
        this.K = r("");
        TextView V2 = V(16.0f, L0, false, 1);
        this.L = V2;
        linearLayout4.addView(e("Wi-Fi ADB (무선 디버깅)", "Wi-Fi로 ADB 연결 (포트 5555)\n무선 CarPlay · Android Auto가 켜져 있으면 끄고 전환", this.K, 76, 40, V2), s(true));
        Button r4 = r("열기");
        this.M = r4;
        g1(r4, 1);
        this.M.setTextSize(2, 18.0f);
        TextView V3 = V(16.0f, L0, false, 1);
        this.N = V3;
        linearLayout4.addView(e("Wi-Fi 연결", "순정 Wi-Fi 화면에서 핫스팟 · 집 Wi-Fi 접속", this.M, 76, 40, V3), s(true));
        this.M.setOnClickListener(new ViewOnClickListenerC0075t0(this));
        Button quickWadb = r("즉시 켜기");
        g1(quickWadb, 1);
        quickWadb.setTextSize(2, 18.0f);
        linearLayout4.addView(j1("무선 디버깅 즉시 켜기", "Wi-Fi + ADB(5555)를 바로 켭니다", quickWadb, 110, 40), s(true));
        quickWadb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StatusActivity.this.enableWifiDebugNow();
            }
        });
        Button r5 = r("재부팅");
        g1(r5, 1);
        r5.setTextSize(2, 18.0f);
        TextView V4 = V(16.0f, M0, false, 1);
        V4.setText("3분 안에 여러 번 재부팅하면\nHMG-API가 무선 기능을 끕니다(부팅 보호)");
        V4.setMaxLines(2);
        V4.setSingleLine(false);
        linearLayout5.addView(e("NEMESIS 재부팅", "헤드유닛을 바로 다시 시작합니다", r5, 120, 48, V4), wrapRow(false));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setGravity(16);
        linearLayout6.setPadding(B(22.0f), B(12.0f), B(18.0f), B(12.0f));
        linearLayout6.setBackgroundDrawable(F0(I0, N0, 12));
        TextView i13 = i1(21.0f, K0, true);
        i13.setText("최근 동작");
        TextView V5 = V(16.0f, M0, false, 3);
        this.u = V5;
        V5.setText("아직 없음");
        this.u.setPadding(0, B(6.0f), 0, 0);
        linearLayout6.addView(i13);
        linearLayout6.addView(this.u);
        linearLayout5.addView(linearLayout6, wrapRow(true));
        this.hudModeBtn = r("");
        this.hudModeStatusTv = V(16.0f, L0, false, 1);
        linearLayout5.addView(
                e("S9 HUD 모드", "끄면 HUD 송신 · USB 화이트/블랙리스트 · 무선 AA 개입을 모두 비활성화", this.hudModeBtn, 76, 40, this.hudModeStatusTv),
                wrapRow(true));
        this.hudModeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = !HudBridgeService.isEnabled(StatusActivity.this);
                HudBridgeService.setHudModeEnabled(StatusActivity.this, next);
                StatusActivity.this.refreshHudModeToggle();
                if (StatusActivity.this.u != null) {
                    StatusActivity.this.u.setText(next
                            ? "S9 HUD 모드 켜짐 (USB 필터 · 5Hz 송신 활성)"
                            : "S9 HUD 모드 꺼짐 (USB 화이트/블랙리스트 미적용 · 순정 동작)");
                }
            }
        });
        this.hudDesignModeBtn = r("");
        g1(this.hudDesignModeBtn, 1);
        this.hudDesignModeBtn.setTextSize(2, 16.0f);
        linearLayout5.addView(
                j1("HUD 디자인 모드", "모드 A~D · 기본 전환 (S9 실시간 반영)", this.hudDesignModeBtn, 168, 44),
                wrapRow(true));
        this.hudDesignModeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(StatusActivity.this);
                int nextStyle = HudSender.nextDesignStyle(snap.hudDesignStyle);
                HudBridgeService.saveRemoteHudDesignStyle(StatusActivity.this, nextStyle);
                StatusActivity.this.refreshHudModeToggle();
                if (StatusActivity.this.u != null) {
                    StatusActivity.this.u.setText("HUD 디자인 모드 변경: " + HudSender.designStyleLabel(nextStyle));
                }
            }
        });
        refreshHudModeToggle();
        Button hudOpenBtn = r("열기");
        g1(hudOpenBtn, 1);
        hudOpenBtn.setTextSize(2, 18.0f);
        linearLayout5.addView(j1("S9 HUD 테스트 · 설정", "실시간 송신 모니터 · 시뮬레이터 · hud.conf", hudOpenBtn, 100, 44), wrapRow(true));
        hudOpenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    StatusActivity.this.startActivity(new Intent(StatusActivity.this, HudTestActivity.class));
                } catch (Throwable ignored) {
                }
            }
        });
        Button camOpenBtn = r("열기");
        g1(camOpenBtn, 1);
        camOpenBtn.setTextSize(2, 18.0f);
        linearLayout5.addView(j1("카메라 · CAN(hscan) 검증", "Camera(0) 라이브 · S9 USB 전송 벤치마크 · CAN 탐색", camOpenBtn, 100, 44), wrapRow(true));
        camOpenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    StatusActivity.this.startActivity(new Intent(StatusActivity.this, CameraLabActivity.class));
                } catch (Throwable ignored) {
                }
            }
        });
        b1.setOnClickListener(new ViewOnClickListenerC0081v0(this));
        this.h.setOnClickListener(new ViewOnClickListenerC0084w0(this));
        this.K.setOnClickListener(new ViewOnClickListenerC0087x0(this));
        r5.setOnClickListener(new ViewOnClickListenerC0093z0(this));
        return linearLayout;
    }

    long n1() {
        return SystemClock.elapsedRealtime();
    }

    View o() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(I0);
        linearLayout.setPadding(B(48.0f), B(32.0f), B(48.0f), B(32.0f));
        linearLayout.setClickable(true);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.addView(m(), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button b1 = b1("진단 파일 저장");
        Button b12 = b1("재부팅");
        this.D = b12;
        Button b13 = b1("닫기");
        linearLayout2.addView(b1, c1(0));
        linearLayout2.addView(b12, c1(10));
        linearLayout2.addView(b13, c1(10));
        linearLayout.addView(linearLayout2);
        linearLayout.addView(K(16));
        LinearLayout linearLayout3 = new LinearLayout(this);
        LinearLayout linearLayout4 = new LinearLayout(this);
        this.j0 = linearLayout4;
        linearLayout4.setOrientation(1);
        LinearLayout linearLayout5 = new LinearLayout(this);
        this.k0 = linearLayout5;
        linearLayout5.setOrientation(1);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.rightMargin = B(28.0f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = B(28.0f);
        linearLayout3.addView(this.j0, layoutParams);
        linearLayout3.addView(this.k0, layoutParams2);
        linearLayout.addView(linearLayout3);
        TextView V = V(18.0f, L0, false, 1);
        this.l0 = V;
        V.setPadding(0, B(10.0f), 0, 0);
        linearLayout.addView(this.l0);
        linearLayout.addView(H());
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setGravity(80);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        TextView V2 = V(16.0f, M0, false, 2);
        V2.setText("Unofficial build · HMG-API (VysseCodes) · AGPL-3.0");
        TextView V3 = V(16.0f, M0, false, 1);
        V3.setText("삭제: NEMESIS Manager → Casper EV Open → Uninstall → 재부팅");
        V3.setPadding(0, B(6.0f), 0, 0);
        linearLayout7.addView(V2);
        linearLayout7.addView(V3);
        linearLayout6.addView(linearLayout7, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout6);
        b13.setOnClickListener(new J0(this));
        b1.setOnClickListener(new ViewOnClickListenerC0071s(this));
        b12.setOnClickListener(new ViewOnClickListenerC0074t(this));
        return linearLayout;
    }

    void o0() {
        this.s = true;
        for (String str : t0(new File(getFilesDir(), "autocharge.conf").getPath())) {
            if (str.trim().equals("auto=0")) {
                this.s = false;
            }
            if (str.trim().equals("auto=1")) {
                this.s = true;
            }
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.d.getVisibility() == 0) {
            Z0(false);
            return;
        }
        if (this.f.getVisibility() == 0) {
            Y0(false);
        } else if (this.e.getVisibility() == 0) {
            a1(false);
        } else {
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        casper.ev.open.app.M0.a(this);
        super.onCreate(bundle);
        this.o0 = p0("/proc/sys/kernel/random/boot_id");
        if (AmbientService.a(this)) {
            AmbientService.b(this);
        }
        try {
            if (HudBridgeService.isEnabled(this)) {
                HudBridgeService.start(this);
            }
        } catch (Throwable ignored) {
        }
        FrameLayout frameLayout = new FrameLayout(this);
        this.b = frameLayout;
        frameLayout.setBackgroundColor(I0);
        this.c = p();
        this.d = o();
        A0();
        y0();
        w0();
        q0();
        r0();
        o0();
        z0();
        this.U = SystemClock.elapsedRealtime();
        this.e = q();
        this.b.addView(this.c);
        this.b.addView(this.d);
        this.b.addView(this.e);
        View n = n();
        this.f = n;
        this.b.addView(n);
        this.f.setVisibility(8);
        this.d.setVisibility(8);
        this.e.setVisibility(8);
        setContentView(this.b);
        e0();
    }

    @Override // android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        k1();
        e0();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.z0 = false;
        this.f74a.removeCallbacks(this.A0);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (z() == null) {
            ChargeService.e(this);
        }
        E1("app.open", String.valueOf(System.currentTimeMillis()) + "\n");
        this.z0 = true;
        this.f74a.post(this.A0);
        l();
        refreshHudModeToggle();
    }

    void refreshHudModeToggle() {
        HudBridgeService.LiveSnapshot snap = HudBridgeService.getLiveSnapshot(this);
        if (this.hudModeBtn != null) {
            boolean on = snap.enabled;
            h1(this.hudModeBtn, on);
            if (this.hudModeStatusTv != null) {
                this.hudModeStatusTv.setText(on
                        ? "ON · S9 USB 필터(1d74 차단 · 1d6b:0104) 및 5Hz 송신 활성"
                        : "OFF · 순정 USB 동작 (화이트/블랙리스트 미적용 · 송신 중지)");
                this.hudModeStatusTv.setTextColor(on ? 0xFF4ADE80 : M0);
            }
        }
        if (this.hudDesignModeBtn != null) {
            this.hudDesignModeBtn.setText(HudSender.designStyleLabel(snap.hudDesignStyle));
        }
    }

    View p() {
        LinearLayout linearLayout = new LinearLayout(this);
        int i = 0;
        linearLayout.setOrientation(0);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(B(48.0f), B(32.0f), B(40.0f), B(32.0f));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -1, 700.0f));
        linearLayout2.addView(m());
        linearLayout2.addView(H());
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setGravity(16);
        FrameLayout frameLayout = new FrameLayout(this);
        Bitmap W = W("ic_cs_settings.png");
        TextView i1 = i1(W != null ? 16.0f : 36.0f, R0, true);
        this.V = i1;
        i1.setGravity(17);
        if (W != null) {
            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(W);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            frameLayout.addView(imageView, new FrameLayout.LayoutParams(B(80.0f), B(80.0f), 83));
            frameLayout.addView(this.V, new FrameLayout.LayoutParams(B(30.0f), B(30.0f), 53));
            this.m0 = true;
        } else {
            frameLayout.addView(this.V, new FrameLayout.LayoutParams(B(80.0f), B(80.0f)));
        }
        linearLayout3.addView(frameLayout, new LinearLayout.LayoutParams(B((W != null ? 10 : 0) + 80), B((W == null ? 0 : 10) + 80)));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(B(24.0f), 0, 0, 0);
        this.W = V(32.0f, K0, true, 2);
        TextView V = V(20.0f, L0, false, 2);
        this.X = V;
        V.setPadding(0, B(10.0f), 0, 0);
        linearLayout4.addView(this.W);
        linearLayout4.addView(this.X);
        linearLayout3.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(linearLayout3);
        LinearLayout linearLayout5 = new LinearLayout(this);
        this.c0 = linearLayout5;
        linearLayout5.setOrientation(1);
        this.c0.setPadding(B(104.0f), B(28.0f), 0, 0);
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        this.b0 = progressBar;
        progressBar.setMax(100);
        this.c0.addView(this.b0, new LinearLayout.LayoutParams(-1, B(8.0f)));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setPadding(0, B(12.0f), 0, 0);
        this.Z = i1(18.0f, L0, false);
        TextView V2 = V(18.0f, M0, false, 1);
        this.Y = V2;
        V2.setGravity(5);
        linearLayout6.addView(this.Z);
        linearLayout6.addView(this.Y, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.c0.addView(linearLayout6);
        linearLayout2.addView(this.c0);
        linearLayout2.addView(H());
        LinearLayout linearLayout7 = new LinearLayout(this);
        this.d0 = linearLayout7;
        linearLayout2.addView(linearLayout7);
        View view = new View(this);
        view.setBackgroundColor(N0);
        linearLayout.addView(view, new LinearLayout.LayoutParams(B(1.0f), -1));
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(1);
        linearLayout8.setPadding(B(40.0f), B(20.0f), B(40.0f), B(20.0f));
        linearLayout.addView(linearLayout8, new LinearLayout.LayoutParams(0, -1, 579.0f));
        LinearLayout linearLayout9 = new LinearLayout(this);
        this.e0 = linearLayout9;
        linearLayout9.setOrientation(1);
        linearLayout8.addView(this.e0);
        TextView V3 = V(18.0f, L0, false, 1);
        this.a0 = V3;
        V3.setPadding(0, B(10.0f), 0, 0);
        linearLayout8.addView(this.a0);
        linearLayout8.addView(H());
        this.f0 = r("");
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, B(64.0f));
        layoutParams.bottomMargin = B(12.0f);
        linearLayout8.addView(this.f0, layoutParams);
        this.g0 = r("세부 정보");
        this.h0 = r("설정");
        this.i0 = r("닫기");
        Button r = r("런처");
        LinearLayout linearLayout10 = new LinearLayout(this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, B(64.0f), 1.0f);
        layoutParams2.rightMargin = B(6.0f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, B(64.0f), 1.0f);
        layoutParams3.leftMargin = B(6.0f);
        layoutParams3.rightMargin = B(6.0f);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, B(64.0f), 1.0f);
        layoutParams4.leftMargin = B(6.0f);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, B(64.0f), 1.0f);
        layoutParams5.leftMargin = B(6.0f);
        layoutParams5.rightMargin = B(6.0f);
        linearLayout10.addView(this.g0, layoutParams2);
        linearLayout10.addView(r, layoutParams5);
        linearLayout10.addView(this.h0, layoutParams3);
        linearLayout10.addView(this.i0, layoutParams4);
        Button[] buttonArr = {this.g0, r, this.h0, this.i0};
        int[] iArr = {17, 18, 9, 14};
        String[] strArr = {"세부 정보", "런처", "설정", "닫기"};
        int i2 = 0;
        while (i2 < 4) {
            buttonArr[i2].setPadding(B(4.0f), i, B(4.0f), i);
            buttonArr[i2].setTextSize(2, 18.0f);
            buttonArr[i2].setEllipsize(null);
            P(buttonArr[i2], iArr[i2], strArr[i2], 20);
            i2++;
            i = 0;
        }
        r.setOnClickListener(new ViewOnClickListenerC0078u0(this));
        linearLayout8.addView(linearLayout10);
        this.h0.setOnClickListener(new F0(this));
        this.f0.setOnClickListener(new G0(this));
        this.g0.setOnClickListener(new H0(this));
        this.i0.setOnClickListener(new I0(this));
        return linearLayout;
    }

    View q() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(I0);
        linearLayout.setPadding(B(48.0f), B(32.0f), B(48.0f), B(32.0f));
        linearLayout.setClickable(true);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.addView(m(), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button b1 = b1("닫기");
        linearLayout2.addView(b1, c1(0));
        linearLayout.addView(linearLayout2);
        linearLayout.addView(K(10));
        LinearLayout linearLayout3 = new LinearLayout(this);
        LinearLayout L = L("폰 연결", 23);
        LinearLayout L2 = L("팝업", 28);
        LinearLayout L3 = L("런처 · 차량", 18);
        linearLayout3.addView(L, new LinearLayout.LayoutParams(0, -1, 1.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams.leftMargin = B(14.0f);
        linearLayout3.addView(L2, layoutParams);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
        layoutParams2.leftMargin = B(14.0f);
        linearLayout3.addView(L3, layoutParams2);
        linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.z = r("");
        this.B = r("");
        this.g = r("");
        this.j = r("");
        this.i = r("");
        this.C = r("");
        this.l = r("");
        this.k = r("");
        this.m = r("");
        this.n = r("");
        R(L, "무선 CarPlay · Android Auto", "끄면 USB로 연결", this.z);
        LinearLayout R = R(L, "Turn By Turn", "유선 CarPlay · Android Auto에서 TBT 지원", this.C);
        this.F = R;
        this.G = (TextView) ((LinearLayout) R.getChildAt(0)).getChildAt(1);
        R(L, "폰 프로젝션 자동 화면 전환", "시동 후 폰 프로젝션 화면으로 전환", this.g);
        R(L, "폰 프로젝션 전체 화면", "순정 분할 화면 제거", this.j);
        R(L2, "안전 주의 경고 건너뛰기", "시동 시 안내 팝업 제거", this.B);
        R(L2, "음악 재생 정보 팝업", "끄면 곡이 바뀔 때 팝업을 숨김 · 공조·경고 등 차량 팝업은 그대로", this.k);
        R(L2, "업데이트 팝업 끄기", "현대 소프트웨어 업데이트 안내 끔", this.l);
        Button r = r(casper.ev.open.app.M0.e(casper.ev.open.app.M0.c).replace(" 스타일", ""));
        this.C0 = r;
        r.setTextSize(2, 17.0f);
        this.C0.setPadding(0, 0, 0, 0);
        S(L3, "런처 테마", "고르면 바로 그 런처로 전환", this.C0, 120, 44);
        this.C0.setOnClickListener(new ViewOnClickListenerC0077u(this));
        R(L3, "시동 시 런처로 시작", "시동 후 순정 홈 대신 런처 화면", this.m);
        R(L3, "충전 시 자동 충전 모드", "기어 P에서 충전하면 화면과 조명을 끔", this.i);
        R(L3, "음성 '씨에스'로 런처 열기", "순정 음성인식에서 '씨에스'라고 하면 런처 실행", this.n);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setPadding(B(8.0f), 0, B(16.0f), 0);
        TextView V = V(15.0f, M0, false, 1);
        V.setText("무선 설정 변경은 기어 P에서 재부팅하면 적용됩니다.");
        this.I = V;
        TextView V2 = V(15.0f, L0, false, 1);
        this.R = V2;
        V2.setPadding(B(24.0f), 0, 0, 0);
        linearLayout4.addView(V);
        linearLayout4.addView(this.R);
        Button r2 = r("재부팅");
        this.A = r2;
        r2.setVisibility(8);
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setGravity(21);
        linearLayout5.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView i1 = i1(16.0f, M0, false);
        i1.setText("관리자 모드");
        i1.setPadding(B(16.0f), B(6.0f), 0, B(6.0f));
        linearLayout5.addView(i1);
        linearLayout.addView(linearLayout5, new LinearLayout.LayoutParams(-1, B(32.0f) + B(24.0f)));
        linearLayout.setPadding(B(48.0f), B(32.0f), B(48.0f), 0);
        i1.setOnClickListener(new ViewOnClickListenerC0080v(this));
        this.g.setOnClickListener(new ViewOnClickListenerC0083w(this));
        this.m.setOnClickListener(new ViewOnClickListenerC0086x(this));
        this.j.setOnClickListener(new ViewOnClickListenerC0089y(this));
        this.k.setOnClickListener(new ViewOnClickListenerC0092z(this));
        this.l.setOnClickListener(new A(this));
        this.i.setOnClickListener(new B(this));
        this.n.setOnClickListener(new D(this));
        this.A.setOnClickListener(new E(this));
        b1.setOnClickListener(new F(this));
        this.z.setOnClickListener(new G(this));
        this.C.setOnClickListener(new H(this));
        this.B.setOnClickListener(new I(this));
        return linearLayout;
    }

    void q0() {
        this.v = true;
        for (String str : t0(new File(getFilesDir(), "focus.conf").getPath())) {
            if (str.trim().equals("focus=0")) {
                this.v = false;
            }
            if (str.trim().equals("focus=1")) {
                this.v = true;
            }
        }
    }

    Button r(String str) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextSize(2, 22.0f);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setPadding(B(16.0f), 0, B(16.0f), 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        g1(button, 0);
        return button;
    }

    void r0() {
        this.r = true;
        for (String str : t0(new File(getFilesDir(), "ppfull.conf").getPath())) {
            if (str.trim().equals("full=0")) {
                this.r = false;
            }
            if (str.trim().equals("full=1")) {
                this.r = true;
            }
        }
    }

    void r1(LinearLayout linearLayout, float f, int i) {
        String s1 = s1(this.n0, "usb_link");
        if (s1.equals("carplay")) {
            H0(linearLayout, "USB", "CarPlay 연결됨", 0, f, i, false);
            return;
        }
        if (s1.equals("aa")) {
            H0(linearLayout, "USB", "Android Auto 연결됨", 0, f, i, false);
            return;
        }
        if (s1.equals("adb")) {
            H0(linearLayout, "USB", "ADB (PC) 연결됨", 0, f, i, false);
        } else if (s1.equals("apple")) {
            H0(linearLayout, "USB", "iPhone · CarPlay 아님", 1, f, i, false);
        } else {
            H0(linearLayout, "USB", s1.equals("none") ? "연결 없음" : "-", 4, f, i, false);
        }
    }

    LinearLayout.LayoutParams s(boolean z) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, 0, 1.0f);
        if (z) {
            layoutParams.topMargin = B(10.0f);
        }
        return layoutParams;
    }

    LinearLayout.LayoutParams wrapRow(boolean withTopMargin) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        if (withTopMargin) {
            layoutParams.topMargin = B(10.0f);
        }
        return layoutParams;
    }

    int t(int i) {
        return i != 0 ? i != 1 ? i != 2 ? i != 3 ? M0 : U0 : T0 : S0 : R0;
    }

    void u(String str, String str2, String str3, Runnable runnable) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(B(36.0f), B(32.0f), B(36.0f), B(32.0f));
        linearLayout.setBackgroundDrawable(F0(J0, N0, 18));
        TextView V = V(26.0f, K0, true, 2);
        V.setText(str);
        TextView V2 = V(20.0f, L0, false, 4);
        V2.setText(str2);
        V2.setPadding(0, B(14.0f), 0, B(28.0f));
        linearLayout.addView(V);
        linearLayout.addView(V2);
        Button r = r("취소");
        Button r2 = r(str3);
        g1(r2, 1);
        linearLayout.addView(h0(r, r2));
        r.setOnClickListener(new B0(this, dialog));
        r2.setOnClickListener(new C0(this, dialog, runnable));
        dialog.setContentView(linearLayout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        dialog.getWindow().setLayout(B(640.0f), -2);
        dialog.show();
    }

    void u0() {
        this.p = false;
        for (String str : t0(new File(getFilesDir(), "osdpopup.conf").getPath())) {
            if (str.trim().equals("popup=0")) {
                this.p = false;
            }
            if (str.trim().equals("popup=1")) {
                this.p = true;
            }
        }
    }

    void v() {
        if (this.s0 != 0) {
            return;
        }
        long n1 = (180000 - n1()) / 1000;
        if (n1 <= 0) {
            u("무선 기능 다시 켜기", "HMG-API 부팅 보호를 풀고 무선 기능을 다시 켭니다. 끝나면 재부팅해야 합니다.", "다시 켜기", new E0(this));
            return;
        }
        J0("Gen5W 헤드유닛이 켜진 지 3분이 지나야 누를 수 있습니다. " + n1 + "초 남았습니다.", T0);
    }

    void v0() {
        this.q = true;
        for (String str : t0(new File(getFilesDir(), "otapopup.conf").getPath())) {
            if (str.trim().equals("block=1")) {
                this.q = true;
            }
            if (str.trim().equals("block=0")) {
                this.q = false;
            }
        }
    }

    void w() {
        u("지금 재부팅할까요?", "차를 세운 상태에서만 누르세요. 화면이 1~2분 꺼졌다 켜집니다.", "재부팅", new D0(this));
    }

    void w0() {
        String str;
        Iterator it = t0(new File(getFilesDir(), "skip.conf").getPath()).iterator();
        do {
            boolean z = true;
            if (!it.hasNext()) {
                Map s0 = s0("/data/local/tmp/casper-ev-open-skip-status.txt");
                if (s1(s0, "gate").equals("off") && s1(s0, "gate_why").equals("사용자가 끔")) {
                    z = false;
                }
                this.Q = z;
                return;
            }
            str = (String) it.next();
            if (str.trim().equals("skip=0")) {
                this.Q = false;
                return;
            }
        } while (!str.trim().equals("skip=1"));
        this.Q = true;
    }

    boolean w1() {
        while (true) {
            boolean z = false;
            for (String str : t0(new File(getFilesDir(), "wadb.conf").getPath())) {
                if (str.trim().equals("wadb=1")) {
                    z = true;
                }
                if (str.trim().equals("wadb=0")) {
                    break;
                }
            }
            return z;
        }
    }

    void x(boolean z) {
        if (this.S) {
            return;
        }
        if (z) {
            u("Turn By Turn을 켤까요?", "무선은 꺼진 채(차 Wi-Fi 없음) 유선 CarPlay · Android Auto 길안내를 계기판에 표시합니다. 준비가 끝나면 차가 P에 서 있을 때 자동으로 재부팅해 적용합니다.", "켜기", new M(this));
        } else {
            S0(false);
        }
    }

    boolean x1() {
        Map s0 = s0("/data/local/tmp/casper-ev-open-watch.txt");
        return this.o0.equals(s0.get("boot")) && ((long) c0(s1(s0, "until"), 0)) > n1() / 1000;
    }

    void y(boolean z) {
        if (!z) {
            u("무선 연결을 끌까요?", "HMG-API 무선 모드를 끄고, 준비가 끝나면 차가 P에 서 있을 때 자동으로 재부팅합니다. 그 뒤 NEMESIS 설치 전처럼 유선(USB)만 됩니다.", "끄기", new L(this));
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("HMG-API 무선 모드를 다시 켭니다. 준비가 끝나면 차가 P에 서 있을 때 자동으로 재부팅해 적용합니다.");
        sb.append(w1() ? " 관리자 모드의 Wi-Fi ADB는 먼저 꺼집니다." : "");
        u("무선 연결을 켤까요?", sb.toString(), "켜기", new K(this));
    }

    void y0() {
        this.E = false;
        for (String str : t0(new File(getFilesDir(), "cptbt.conf").getPath())) {
            if (str.trim().equals("tbt=1")) {
                this.E = true;
            }
            if (str.trim().equals("tbt=0")) {
                this.E = false;
            }
        }
    }

    String y1() {
        try {
            WifiInfo connectionInfo = z1().getConnectionInfo();
            int ipAddress = connectionInfo == null ? 0 : connectionInfo.getIpAddress();
            if (ipAddress == 0) {
                return null;
            }
            return (ipAddress & 255) + "." + ((ipAddress >> 8) & 255) + "." + ((ipAddress >> 16) & 255) + "." + ((ipAddress >> 24) & 255);
        } catch (Exception unused) {
            return null;
        }
    }

    String z() {
        Intent intent = getIntent();
        if (intent == null) {
            return null;
        }
        return intent.getStringExtra("demo");
    }

    void z0() {
        this.o = true;
        for (String str : t0(new File(getFilesDir(), "vrlaunch.conf").getPath())) {
            if (str.trim().equals("on=0")) {
                this.o = false;
            }
            if (str.trim().equals("on=1")) {
                this.o = true;
            }
        }
    }

    WifiManager z1() {
        return (WifiManager) getApplicationContext().getSystemService("wifi");
    }
}
