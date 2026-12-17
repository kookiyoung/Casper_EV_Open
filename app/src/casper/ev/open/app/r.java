package casper.ev.open.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.util.Xml;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.xmlpull.v1.XmlPullParser;

/* loaded from: classes.dex */
abstract class r {
    static MediaPlayer b;
    static AudioManager.OnAudioFocusChangeListener c;

    /* renamed from: a, reason: collision with root package name */
    static final File f163a = new File("/data/local/tmp/casper-ev-open-news.txt");
    static final String[] d = {"첫째", "둘째", "셋째", "넷째", "다섯째"};
    static final String[] e = {"李", "이", "尹", "윤", "文", "문", "朴", "박", "金", "김", "韓", "한", "崔", "최", "鄭", "정", "趙", "조", "安", "안", "美", "미국", "中", "중국", "日", "일본", "北", "북한", "英", "영국", "佛", "프랑스", "獨", "독일", "露", "러시아", "印", "인도", "與", "여당", "野", "야당", "靑", "청와대", "檢", "검찰", "軍", "군", "警", "경찰", "前", "전", "現", "현", "故", "고", "反", "반", "親", "친", "非", "비", "對", "대", "比", "비", "外", "외", "內", "내", "株", "주식", "%", "퍼센트"};

    static String A() {
        int i;
        String str;
        String v2 = VehicleActivity.v2(3);
        StringBuilder sb = new StringBuilder(new SimpleDateFormat("a h시 m분", Locale.KOREA).format(new Date()));
        sb.append("입니다. ");
        try {
            float parseFloat = Float.parseFloat(VehicleActivity.t1(v2, "res_weather_info_from_cds_to_tmu", "mReadAndSavePresentWeatherInfoList[0].value"));
            try {
                i = (int) Float.parseFloat(VehicleActivity.t1(v2, "res_weather_info_from_cds_to_tmu", "mReadAndSavePresentWeatherInfoList[0].icon"));
            } catch (Exception unused) {
                i = 0;
            }
            String t1 = VehicleActivity.t1(v2, "res_weather_info_from_cds_to_tmu", "currentLocTitle");
            String C2 = VehicleActivity.C2(i);
            if (t1 == null || t1.length() <= 0) {
                str = "지금 ";
            } else {
                str = t1 + "는 ";
            }
            sb.append(str);
            if (C2.length() > 0) {
                sb.append(C2);
                sb.append(", ");
            }
            sb.append(Math.round(parseFloat));
            sb.append("도예요. ");
            try {
                float parseFloat2 = Float.parseFloat(VehicleActivity.t1(v2, "res_weather_info_from_cds_to_tmu", "mReadAndSaveForecastWeatherInfoList[0].valueMinTemp"));
                float parseFloat3 = Float.parseFloat(VehicleActivity.t1(v2, "res_weather_info_from_cds_to_tmu", "mReadAndSaveForecastWeatherInfoList[0].valueMaxTemp"));
                sb.append("최저 ");
                sb.append(Math.round(parseFloat2));
                sb.append("도 최고 ");
                sb.append(Math.round(parseFloat3));
                sb.append("도");
                float parseFloat4 = Float.parseFloat(VehicleActivity.t1(v2, "res_weather_info_from_cds_to_tmu", "mReadAndSaveForecastWeatherInfoList[0].rainfallproability"));
                sb.append(", 비 올 확률 ");
                sb.append(Math.round(parseFloat4));
                sb.append("퍼센트");
            } catch (Exception unused2) {
            }
            sb.append(". ");
        } catch (Exception unused3) {
        }
        return sb.toString();
    }

    static String a(String str) {
        int indexOf = str.indexOf("story-news article");
        if (indexOf < 0) {
            indexOf = str.indexOf("article-txt");
        }
        if (indexOf < 0) {
            return "";
        }
        Matcher matcher = Pattern.compile("<p[^>]*>(.*?)</p>", 32).matcher(str.substring(indexOf, Math.min(str.length(), 40000 + indexOf)));
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            sb.append(matcher.group(1));
            sb.append(' ');
        }
        String replaceFirst = sb.toString().replaceAll("<[^>]+>", " ").replaceAll("&#?[a-zA-Z0-9]+;", " ").replaceAll("\\s+", " ").trim().replaceAll("\\[[^\\]]{0,60}(제공|재판매|DB\\s*금지|무단\\s*전재|자료사진|사진|영상|그래픽|연합뉴스)[^\\]]*\\]", " ").replaceAll("[\\w.%+-]+@[\\w.-]+\\.(co\\.kr|com|net)", " ").replaceFirst("^\\s*\\([^)]*연합뉴스\\)\\s*[^=]{0,30}(기자|특파원)?\\s*=\\s*", "").replaceFirst("^\\s*[^=]{0,30}(기자|특파원)\\s*=\\s*", "");
        String[] strArr = {"다양한 채널에서", "{{", "저작권자", "무단 전재", "무단전재", "ⓒ", "제보는", "재판매 및 DB 금지"};
        for (int i = 0; i < 8; i++) {
            int indexOf2 = replaceFirst.indexOf(strArr[i], 60);
            if (indexOf2 > 0) {
                replaceFirst = replaceFirst.substring(0, indexOf2).trim();
            }
        }
        return replaceFirst.replaceAll("\\s+", " ").trim();
    }

    static boolean b(Context context) {
        return q(context).getBoolean("brief", false);
    }

    static String c(String str) {
        String trim = str.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim().replaceFirst("^\\([^)]*=?연합뉴스\\)\\s*", "").replaceFirst("^[^=]{0,30}(기자|특파원)\\s*=\\s*", "").trim();
        return trim.replaceAll("[\\s()\\[\\]{}.,·…\"'=\\-]", "").length() < 2 ? "" : trim;
    }

    static HttpURLConnection d(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        if (httpURLConnection instanceof HttpsURLConnection) {
            ((HttpsURLConnection) httpURLConnection).setSSLSocketFactory(C0064q.a());
        }
        httpURLConnection.setConnectTimeout(8000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 4.4)");
        return httpURLConnection;
    }

    static void e(String str, File file) throws Exception {
        HttpURLConnection d2 = d(str);
        if (d2.getResponseCode() != 200) {
            throw new Exception("응답 " + d2.getResponseCode());
        }
        InputStream inputStream = d2.getInputStream();
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            byte[] bArr = new byte[16384];
            long j = 0;
            while (j <= 20971520) {
                int read = inputStream.read(bArr);
                if (read <= 0) break;
                fileOutputStream.write(bArr, 0, read);
                j += read;
            }
        } finally {
            try {
                inputStream.close();
            } catch (Exception unused2) {
            }
            fileOutputStream.close();
            d2.disconnect();
        }
    }

    static List f() throws Exception {
        HttpURLConnection d2 = d("https://www.yna.co.kr/rss/news.xml");
        int responseCode = d2.getResponseCode();
        if (responseCode != 200) {
            throw new Exception("응답 " + responseCode);
        }
        InputStream inputStream = d2.getInputStream();
        try {
            return o(inputStream);
        } finally {
            inputStream.close();
            d2.disconnect();
        }
    }

    static String g(String str) throws Exception {
        if (str == null || str.length() == 0) {
            return "";
        }
        HttpURLConnection d2 = d(str);
        if (d2.getResponseCode() != 200) {
            throw new Exception("응답 " + d2.getResponseCode());
        }
        InputStream inputStream = d2.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[16384];
        int i = 0;
        while (true) {
            try {
                int read = inputStream.read(bArr);
                if (read <= 0 || i >= 600000) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, read);
                i += read;
            } catch (Throwable th) {
                inputStream.close();
                d2.disconnect();
                throw th;
            }
        }
        inputStream.close();
        d2.disconnect();
        return a(new String(byteArrayOutputStream.toByteArray(), "UTF-8"));
    }

    static String h(List list, int i) {
        String str;
        StringBuilder sb = new StringBuilder();
        while (i < list.size()) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(x(((C0060p) list.get(i)).f155a));
            sb2.append(". ");
            if (((C0060p) list.get(i)).b.length() > 0) {
                str = x(((C0060p) list.get(i)).b) + " ";
            } else {
                str = "";
            }
            sb2.append(str);
            String sb3 = sb2.toString();
            if (sb.length() > 0 && sb.length() + sb3.length() > 600) {
                break;
            }
            sb.append(sb3);
            i++;
        }
        return sb.toString().trim();
    }

    static String i(List list, int i) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < Math.min(i, list.size()); i2++) {
            sb.append(d[i2]);
            sb.append(", ");
            sb.append(x(((C0060p) list.get(i2)).f155a));
            sb.append(". ");
        }
        return sb.toString().trim();
    }

    static String j(String str) {
        Matcher matcher = Pattern.compile("(\\d{1,2}):(\\d{2}):\\d{2}").matcher(str);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1) + ":" + matcher.group(2);
    }

    static boolean k(Context context) {
        try {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService("phone");
            if (telephonyManager != null && telephonyManager.getCallState() != 0) {
                Log.i("EVL_NEWS", "in call: telephony " + telephonyManager.getCallState());
                return true;
            }
        } catch (Throwable unused) {
        }
        try {
            int mode = ((AudioManager) context.getSystemService("audio")).getMode();
            if (mode != 2 && mode != 3 && mode != 1) {
                return false;
            }
            Log.i("EVL_NEWS", "in call: audio mode " + mode);
            return true;
        } catch (Throwable unused2) {
            return false;
        }
    }

    static String l(String str, String str2) {
        if (str == null) {
            return "";
        }
        for (String str3 : str.split("\n")) {
            if (str3.startsWith(str2 + "=")) {
                return str3.substring(str2.length() + 1).trim();
            }
        }
        return "";
    }

    static Bitmap m(Context context, String str) {
        if (str != null && str.length() != 0) {
            if (str.startsWith("//")) {
                str = "http:" + str;
            } else if (str.startsWith("https://")) {
                str = "http://" + str.substring(8);
            }
            File file = new File(context.getFilesDir(), "news-img.jpg");
            try {
                e(str, file);
                BitmapFactory.Options options = new BitmapFactory.Options();
                int i = 1;
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(file.getPath(), options);
                while (options.outWidth / i > 1000) {
                    i *= 2;
                }
                options.inJustDecodeBounds = false;
                options.inSampleSize = i;
                return BitmapFactory.decodeFile(file.getPath(), options);
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    static boolean n(String str) {
        if (str == null) {
            return true;
        }
        String trim = str.trim();
        return trim.startsWith("[알림]") || trim.startsWith("[공지]") || trim.contains("저작권 고지") || trim.contains("콘텐츠 저작권");
    }

    static List o(InputStream inputStream) throws Exception {
        String text;
        String attributeValue;
        XmlPullParser newPullParser = Xml.newPullParser();
        newPullParser.setInput(inputStream, "UTF-8");
        ArrayList arrayList = new ArrayList();
        C0060p c0060p = null;
        String str = null;
        for (int eventType = newPullParser.getEventType(); eventType != 1; eventType = newPullParser.next()) {
            if (eventType == 2) {
                str = newPullParser.getName();
                if ("item".equals(str)) {
                    c0060p = new C0060p();
                } else if (c0060p != null && c0060p.e.length() == 0 && ((str.endsWith("content") || str.endsWith("thumbnail") || "enclosure".equals(str)) && (attributeValue = newPullParser.getAttributeValue(null, "url")) != null && attributeValue.length() > 0)) {
                    String attributeValue2 = newPullParser.getAttributeValue(null, "type");
                    String lowerCase = attributeValue.toLowerCase(Locale.US);
                    if ((attributeValue2 != null && attributeValue2.startsWith("image")) || lowerCase.endsWith(".jpg") || lowerCase.endsWith(".jpeg") || lowerCase.endsWith(".png") || lowerCase.contains(".jpg?") || lowerCase.contains(".jpeg?") || lowerCase.contains(".png?")) {
                        c0060p.e = attributeValue.trim();
                    }
                }
            } else if (eventType == 3) {
                if ("item".equals(newPullParser.getName()) && c0060p != null) {
                    if (c0060p.f155a.length() > 0 && !n(c0060p.f155a)) {
                        arrayList.add(c0060p);
                    }
                    c0060p = null;
                }
                str = null;
            } else if ((eventType == 4 || eventType == 5) && c0060p != null && str != null && (text = newPullParser.getText()) != null) {
                if ("title".equals(str)) {
                    c0060p.f155a += text.trim();
                } else if ("description".equals(str)) {
                    c0060p.b += text.trim();
                } else if ("pubDate".equals(str)) {
                    c0060p.c += text.trim();
                } else if ("link".equals(str)) {
                    c0060p.d += text.trim();
                }
            }
        }
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Object obj = arrayList.get(i);
            i++;
            C0060p c0060p2 = (C0060p) obj;
            c0060p2.b = c(c0060p2.b);
            c0060p2.c = j(c0060p2.c);
        }
        return arrayList;
    }

    static synchronized String p(Context context) {
        synchronized (r.class) {
            String t = t();
            if (t.length() == 0) {
                return "저장된 음성이 없습니다. 음성으로 '뉴스 알려줘'를 한 번 해 주세요.";
            }
            if (!t.startsWith("https://cdnvod.yonhapnews.co.kr/")) {
                return "주소가 올바르지 않습니다.";
            }
            File file = new File(context.getFilesDir(), "news.mp3");
            try {
                e(t, file);
                z(context);
                try {
                    AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                    C0052n c0052n = new C0052n();
                    c = c0052n;
                    audioManager.requestAudioFocus(c0052n, 3, 2);
                    MediaPlayer mediaPlayer = new MediaPlayer();
                    b = mediaPlayer;
                    mediaPlayer.setAudioStreamType(3);
                    b.setDataSource(file.getAbsolutePath());
                    b.setOnCompletionListener(new C0056o(audioManager));
                    b.prepare();
                    b.start();
                    return null;
                } catch (Throwable th) {
                    z(context);
                    return "재생 실패 (" + th.getClass().getSimpleName() + ")";
                }
            } catch (Throwable th2) {
                return "받지 못했습니다 (" + th2.getClass().getSimpleName() + ")";
            }
        }
    }

    static SharedPreferences q(Context context) {
        return context.getSharedPreferences("news", 0);
    }

    static long r() {
        try {
            return Long.parseLong(l(VehicleActivity.I1(f163a), "at"));
        } catch (Exception unused) {
            return 0L;
        }
    }

    static String s() {
        return l(VehicleActivity.I1(f163a), "title");
    }

    static String t() {
        return l(VehicleActivity.I1(f163a), "url");
    }

    static void u(Context context, String str) {
        if (str == null || str.length() == 0) {
            return;
        }
        if (str.length() > 600) {
            str = str.substring(0, 600);
        }
        context.sendBroadcast(new Intent("android.intent.action.VIT_REQ_TTS_PLAY").putExtra("Value1", "alert").putExtra("Value2", str));
    }

    static void v(Context context) {
        if (b(context)) {
            ((AlarmManager) context.getSystemService("alarm")).set(3, SystemClock.elapsedRealtime() + 60000, PendingIntent.getService(context, 0, new Intent(context, (Class<?>) News$Briefing.class), 134217728));
        }
    }

    static void w(Context context, boolean z) {
        q(context).edit().putBoolean("brief", z).apply();
    }

    static String x(String str) {
        String replaceAll = Normalizer.normalize(str, Normalizer.Form.NFKC).replaceAll("\\((종합|속보|1보|2보|3보|단독|사진|영상|그래픽|게시판|인사|부고|날씨|[0-9]+보)[^)]*\\)", " ").replaceAll("\\[(종합|속보|단독|사진|영상|그래픽|게시판|인사|부고)[^]]*\\]", " ");
        int i = 0;
        while (true) {
            String[] strArr = e;
            if (i >= strArr.length) {
                return replaceAll.replaceAll("[\\[\\]【】<>《》\"“”‘’'`]", " ").replace("…", " ").replace("·", ", ").replaceAll("\\s+", " ").trim();
            }
            replaceAll = replaceAll.replace(strArr[i], strArr[i + 1]);
            i += 2;
        }
    }

    static void y(Context context) {
        context.sendBroadcast(new Intent("android.intent.action.VIT_REQ_TTS_STOP"));
    }

    static synchronized void z(Context context) {
        synchronized (r.class) {
            try {
                MediaPlayer mediaPlayer = b;
                if (mediaPlayer != null) {
                    mediaPlayer.stop();
                    b.release();
                }
            } catch (Throwable unused) {
            }
            b = null;
            if (context != null) {
                try {
                    if (c != null) {
                        ((AudioManager) context.getSystemService("audio")).abandonAudioFocus(c);
                    }
                } catch (Throwable unused2) {
                }
            }
        }
    }
}
