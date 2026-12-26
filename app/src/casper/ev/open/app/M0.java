package casper.ev.open.app;

import android.content.Context;
import android.graphics.Typeface;

/* loaded from: classes.dex */
abstract class M0 {

    /* renamed from: a, reason: collision with root package name */
    static final String[] BUILTIN_IDS = {
        "lux_bmw", "lux_mbux", "lux_porsche", "lux_audi", "lux_lounge",
        "fun_xmas"
    };
    static final String[] BUILTIN_NAMES = {
        "Bavarian Glass (OS 9)",
        "Hyper Aurora (Zero-Layer)",
        "Sport Chrono (Gold)",
        "Virtual Cockpit (Red)",
        "Atelier Lounge (Bronze)",
        "크리스마스 (9페이지 겨울밤)"
    };
    static final String[] BUILTIN_DESCS = {
        "사파이어 블루 광선, 스모크 글래스 카드",
        "옵시디언 블랙 · 바이올렛 오로라, 네온 크롬 카드",
        "카본 블랙 · 샴페인 골드 라이트바, 티타늄 타일",
        "그래파이트 테크 그리드, 크림슨 레드 언더글로우",
        "웜 에스프레소 · 로즈골드 라운지, 캐시미어 카드",
        "우측 대형 트리 · 페이지마다 다른 겨울밤 정취, 반투명 유리 카드"
    };
    static final int[] BUILTIN_SWATCHES = {
        0xFF38BDF8, 0xFFC084FC, 0xFFF59E0B, 0xFFF43F5E, 0xFFE2B98B,
        0xFFDC2626
    };

    static String[] f49a = BUILTIN_IDS.clone();
    static String[] b = BUILTIN_NAMES.clone();
    static String[] desc = BUILTIN_DESCS.clone();
    static int[] swatch = BUILTIN_SWATCHES.clone();

    static String c = "";
    static String d = "left";
    static String e = "row";
    static int f;
    static int g;
    static int h;
    static int i;
    static int j;
    static int k;
    static int l;
    static int m;
    static int n;
    static int o;
    static int[] p;
    static float q;
    static float r;
    static boolean s;
    static String t;
    static String u;
    static Typeface tfRegular;
    static Typeface tfBold;
    static Typeface tfDisplay;
    static float fontScale = 1.0f;
    static float kpiScale = 1.0f;

    static Typeface getRegularTypeface() {
        return tfRegular != null ? tfRegular : Typeface.create(t != null ? t : "sans-serif-light", 0);
    }

    static Typeface getBoldTypeface() {
        return tfBold != null ? tfBold : Typeface.create(u != null ? u : "sans-serif-medium", 0);
    }

    static Typeface getDisplayTypeface() {
        if (tfDisplay != null) {
            return tfDisplay;
        }
        return getRegularTypeface();
    }

    static float scaleFont(float sp) {
        return sp * fontScale;
    }

    static float scaleKpi(float sp) {
        return sp * kpiScale;
    }

    static synchronized void rebuildThemeLists() {
        java.util.List<String> ids = new java.util.ArrayList<String>();
        java.util.List<String> names = new java.util.ArrayList<String>();
        java.util.List<String> descs = new java.util.ArrayList<String>();
        java.util.List<Integer> swatches = new java.util.ArrayList<Integer>();
        java.util.Set<String> seen = new java.util.LinkedHashSet<String>();

        int xmasIdx = -1;
        for (int idx = 0; idx < BUILTIN_IDS.length; idx++) {
            String bid = BUILTIN_IDS[idx];
            if (ExternalThemeManager.PROTECTED_ID.equals(bid)) {
                xmasIdx = idx;
                continue;
            }
            seen.add(bid);
            ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(bid);
            if (pack != null) {
                ids.add(bid);
                names.add(pack.name);
                descs.add((pack.fromSdcard ? "[SD] " : "") + pack.desc);
                swatches.add(Integer.valueOf(pack.swatch));
            } else {
                ids.add(bid);
                names.add(BUILTIN_NAMES[idx]);
                descs.add(BUILTIN_DESCS[idx]);
                swatches.add(Integer.valueOf(BUILTIN_SWATCHES[idx]));
            }
        }

        // Insert brand-new external theme packs right before the protected Christmas theme.
        java.util.Collection<ExternalThemeManager.ThemePack> allPacks = ExternalThemeManager.getAll();
        for (ExternalThemeManager.ThemePack pack : allPacks) {
            if (pack == null || ExternalThemeManager.isProtectedId(pack.id) || seen.contains(pack.id)) {
                continue;
            }
            seen.add(pack.id);
            ids.add(pack.id);
            names.add(pack.name);
            descs.add((pack.fromSdcard ? "[SD] " : "") + pack.desc);
            swatches.add(Integer.valueOf(pack.swatch));
        }

        if (xmasIdx >= 0) {
            ids.add(BUILTIN_IDS[xmasIdx]);
            names.add(BUILTIN_NAMES[xmasIdx]);
            descs.add(BUILTIN_DESCS[xmasIdx]);
            swatches.add(Integer.valueOf(BUILTIN_SWATCHES[xmasIdx]));
        }

        String[] newIds = ids.toArray(new String[ids.size()]);
        String[] newNames = names.toArray(new String[names.size()]);
        String[] newDescs = descs.toArray(new String[descs.size()]);
        int[] newSwatches = new int[swatches.size()];
        for (int idx = 0; idx < swatches.size(); idx++) {
            newSwatches[idx] = swatches.get(idx).intValue();
        }
        f49a = newIds;
        b = newNames;
        desc = newDescs;
        swatch = newSwatches;
    }

    static boolean isCardsLayout() {
        ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(c);
        if (pack != null) {
            return "cards".equals(pack.layoutMode);
        }
        return c.equals("lux_bmw") || c.equals("lux_mbux") || c.equals("lux_lounge")
            || c.equals("fun_xmas");
    }

    static boolean isSplitLayout() {
        ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(c);
        if (pack != null) {
            return "split".equals(pack.layoutMode);
        }
        return c.equals("lux_audi");
    }

    static boolean isTilesLayout() {
        ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(c);
        if (pack != null) {
            return "tiles".equals(pack.layoutMode);
        }
        return c.equals("lux_porsche");
    }

    static void a(Context context) {
        ExternalThemeManager.ensureLoaded(context);
        b(d(context));
    }

    static void b(String str) {
        c = str;
        tfRegular = null;
        tfBold = null;
        tfDisplay = null;
        fontScale = 1.0f;
        kpiScale = 1.0f;
        AbstractC0020f.a(str);
        if (!ExternalThemeManager.isProtectedId(str)) {
            ExternalThemeManager.ThemePack pack = ExternalThemeManager.get(str);
            if (pack != null) {
                z2.n = pack.iconStyle;
                c(pack.bgFallback, pack.cardBg, pack.textPrimary, pack.textSecondary, pack.textMuted,
                  pack.border, pack.chipBg, pack.borderHi, pack.chipBgHi,
                  pack.okGreen, pack.accent, pack.warnAmber, pack.dangerRed);
                f = pack.fillTop;
                g = pack.fillBottom;
                h = pack.fillActive;
                i = pack.borderHighlight;
                j = pack.cornerRadiusDp;
                p = pack.fallbackGradient;
                s = false;
                q = 0.5f;
                r = 0.0f;
                k = pack.navBarBg;
                l = pack.navTabActiveBg;
                m = pack.navTabBorder;
                n = pack.divider;
                o = pack.gaugeTrack;
                t = pack.fontRegular;
                u = pack.fontBold;
                fontScale = pack.fontScale;
                kpiScale = pack.kpiScale;
                tfRegular = ExternalThemeManager.loadTypeface(pack, pack.fontRegularFile, pack.fontRegular);
                tfBold = ExternalThemeManager.loadTypeface(pack, pack.fontBoldFile, pack.fontBold);
                tfDisplay = ExternalThemeManager.loadTypeface(
                        pack,
                        pack.fontDisplayFile != null ? pack.fontDisplayFile : pack.fontRegularFile,
                        pack.fontRegular);
                d = "split".equals(pack.layoutMode) ? "label" : "bottom";
                e = pack.layoutMode;
                return;
            }
        }
        z2.n = (str.equals("ccnc") || str.equals("lux_audi")) ? 1
             : (str.equals("id7") || str.equals("lux_porsche")) ? 2
             : str.equals("rivian") ? 3 : 0;

        if (str.equals("lux_bmw")) {
            // BMW iDrive OS 9 / Neue Klasse inspired: midnight slate + electric sapphire smoked glass
            c(0xFF060B16, 0xAA0D172B, 0xFFF8FAFC, 0xFFA5B8D0, 0xFF647994,
              0x9926426B, 0x88111E36, 0xAA2E4E7E, 0x92162744,
              0xFF34D399, 0xFF38BDF8, 0xFFF97316, 0xFFFB7185);
            f = 0x9C111D33;
            g = 0x900B1324;
            h = 0x84070D1A;
            i = 0x4C38BDF8;
            j = 16;
            p = new int[]{0xFF0B162C, 0xFF060B16};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0;
            l = 0x4438BDF8;
            m = 0xFF38BDF8;
            n = 0xFF7A90AD;
            o = 0xFF15243D;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "cards";
            return;
        }
        if (str.equals("lux_mbux")) {
            // Mercedes MBUX Hyperscreen inspired: obsidian black + violet/cyan translucent aurora glass
            c(0xFF05060D, 0xA80E1022, 0xFFFDFDFF, 0xFFB4B0D4, 0xFF726E96,
              0x99322A5E, 0x8814142B, 0xAA43377A, 0x921B1938,
              0xFF2DD4BF, 0xFFC084FC, 0xFFFBBF24, 0xFFFB7185);
            f = 0x9E121328;
            g = 0x920B0C1C;
            h = 0x86070812;
            i = 0x52C084FC;
            j = 20;
            p = new int[]{0xFF120C28, 0xFF05060D};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0;
            l = 0x48C084FC;
            m = 0xFFE879F9;
            n = 0xFF8C86B3;
            o = 0xFF1A1633;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "cards";
            return;
        }
        if (str.equals("lux_porsche")) {
            // Porsche PCM / Sport Chrono inspired: obsidian carbon + translucent titanium-gold glass
            c(0xFF08090C, 0xB013151C, 0xFFFAF8F5, 0xFFB3AEA4, 0xFF736F68,
              0x99383228, 0x8A171920, 0xAA4A4133, 0x941E2028,
              0xFF34D399, 0xFFF59E0B, 0xFFFBBF24, 0xFFEF4444);
            f = 0xA8161820;
            g = 0x9C111319;
            h = 0x900B0D12;
            i = 0x48F59E0B;
            j = 8;
            p = new int[]{0xFF141312, 0xFF08090C};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0xFF0E1015;
            l = 0x44F59E0B;
            m = 0xFFF59E0B;
            n = 0xFF8A857C;
            o = 0xFF201D18;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "tiles";
            return;
        }
        if (str.equals("lux_audi")) {
            // Audi Virtual Cockpit inspired: deep graphite + translucent crimson sport edge
            c(0xFF090B0F, 0xB0131720, 0xFFF8FAFC, 0xFFA8B1C0, 0xFF6B7484,
              0x99382C36, 0x8A161B24, 0xAA4E303A, 0x941C212C,
              0xFF22C55E, 0xFFF43F5E, 0xFFF59E0B, 0xFFEF4444);
            f = 0xA8151923;
            g = 0x9C10141C;
            h = 0x900B0E14;
            i = 0x4CF43F5E;
            j = 6;
            p = new int[]{0xFF151218, 0xFF090B0F};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0xFF0D1017;
            l = 0x44F43F5E;
            m = 0xFFF43F5E;
            n = 0xFF858F9E;
            o = 0xFF23181D;
            t = "sans-serif-medium";
            u = "sans-serif-medium";
            d = "label";
            e = "split";
            return;
        }
        if (str.equals("lux_lounge")) {
            // Atelier Lounge inspired: warm dark espresso + translucent champagne rose-gold glass
            c(0xFF110D0B, 0xAA1D1714, 0xFFFBF7F2, 0xFFC9BBAE, 0xFF8A7C70,
              0x9944372E, 0x88221B17, 0xAA57463B, 0x922B221D,
              0xFF34D399, 0xFFE2B98B, 0xFFF59E0B, 0xFFFB7185);
            f = 0x9E211A16;
            g = 0x921A1411;
            h = 0x86130F0C;
            i = 0x52E2B98B;
            j = 18;
            p = new int[]{0xFF211813, 0xFF110D0B};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0;
            l = 0x48E2B98B;
            m = 0xFFE2B98B;
            n = 0xFF9C8D80;
            o = 0xFF2A211C;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "cards";
            return;
        }
        if (str.equals("fun_xmas")) {
            // Christmas Winter Holiday: translucent smoked pine glass so per-page winter night artwork shines through
            c(0xFF061611, 0xCC0D261D, 0xFFFFFBF2, 0xFFD7E6DD, 0xFF9AB8A8,
              0x88204A38, 0x720E2A20, 0xAA2B5E48, 0x7A143629,
              0xFF34D399, 0xFFFBBF24, 0xFFEF4444, 0xFFFB7185);
            f = 0x8C0A2219;
            g = 0x7E071A13;
            h = 0x7205120D;
            i = 0x66FBBF24;
            j = 18;
            p = new int[]{0xFF0A241B, 0xFF05120D};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0;
            l = 0x50FBBF24;
            m = 0xFFFBBF24;
            n = 0xFF9EC0AF;
            o = 0x8814382A;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "cards";
            return;
        }
        if (str.equals("cc2")) {
            c(-16381940, -15065564, -1, -4932926, -9011834, -13881032, -14539219, -12959672, -14276047, -12724596, -8408321, -1007045, -1026993);
            f = -1943655886;
            g = -2145377495;
            h = 2048597539;
            i = 788529151;
            j = 16;
            p = new int[]{-16052716, -16381940};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0;
            l = 872415231;
            m = -1;
            n = -8551541;
            o = -14276048;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "cards";
            return;
        }
        if (str.equals("ccnc")) {
            c(-15921390, -14736600, -1, -5656906, -9604229, -13946826, -14473427, -12959930, -14012618, -13253508, -15092263, -1007045, -1026993);
            f = -14539220;
            g = -14736600;
            h = -14933979;
            i = 0;
            j = 14;
            p = new int[]{-15394788, -15921390};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = -16184820;
            l = 857322969;
            m = -15092263;
            n = -8551541;
            o = -14276048;
            t = "sans-serif-medium";
            u = "sans-serif-medium";
            d = "label";
            e = "split";
            return;
        }
        if (str.equals("rivian")) {
            c(-2235673, -1446673, -14802393, -11380384, -8419441, -3288103, -2301466, -3814189, -2301466, -13989296, -13802818, -4883968, -4047307);
            f = -169087247;
            g = -202839058;
            h = -236590868;
            i = 301989888;
            j = 16;
            p = new int[]{-1184286, -2891032};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = 0;
            l = 436207616;
            m = -15395046;
            n = -11183778;
            o = -2564637;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "tiles";
            return;
        }
        if (str.equals("id7")) {
            c(-16777216, -15658217, -1, -4998977, -9670022, -14013133, -15329252, -13420738, -15065822, -12792961, -11563032, -874181, -1555140);
            f = -15395045;
            g = -15658217;
            h = -15855597;
            i = 452984831;
            j = 3;
            p = new int[]{-16118510, -16777216};
            s = false;
            q = 0.5f;
            r = 0.0f;
            k = -16053233;
            l = 639396308;
            m = -1;
            n = -7696231;
            o = -14934236;
            t = "sans-serif-light";
            u = "sans-serif-medium";
            d = "bottom";
            e = "tiles";
            return;
        }
        c(-16447733, -15854821, -788742, -6971218, -10787468, -14933200, -15459804, -14011323, -15195855, -12723049, -12743681, -19129, -42401);
        f = -15196116;
        g = -15854821;
        h = -16052459;
        i = 385875967;
        j = 24;
        p = new int[]{-15985114, -16315888, -16447733};
        s = true;
        q = 0.12f;
        r = 0.0f;
        k = 1073741824;
        l = 775785471;
        m = -1;
        n = -10787468;
        o = -14736341;
        t = "sans-serif-light";
        u = "sans-serif-medium";
        d = "left";
        e = "row";
    }

    static void c(int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14) {
        StatusActivity.I0 = i2;
        StatusActivity.J0 = i3;
        StatusActivity.K0 = i4;
        StatusActivity.L0 = i5;
        StatusActivity.M0 = i6;
        StatusActivity.N0 = i7;
        StatusActivity.O0 = i8;
        StatusActivity.P0 = i9;
        StatusActivity.Q0 = i10;
        StatusActivity.R0 = i11;
        StatusActivity.S0 = i12;
        StatusActivity.T0 = i13;
        StatusActivity.U0 = i14;
        VehicleActivity.d7 = i2;
        VehicleActivity.e7 = i3;
        VehicleActivity.f7 = i4;
        VehicleActivity.g7 = i5;
        VehicleActivity.h7 = i6;
        VehicleActivity.i7 = i7;
        VehicleActivity.j7 = i8;
        VehicleActivity.k7 = i9;
        VehicleActivity.l7 = i11;
        VehicleActivity.m7 = i12;
        VehicleActivity.n7 = i13;
        VehicleActivity.o7 = i14;
    }

    static String d(Context context) {
        ExternalThemeManager.ensureLoaded(context);
        String string = context.getSharedPreferences("theme", 0).getString("id", "lux_bmw");
        if ("mbux".equals(string)) {
            string = "lux_mbux";
        }
        for (String str : f49a) {
            if (str.equals(string)) {
                return string;
            }
        }
        return "lux_bmw";
    }

    static String e(String str) {
        for (int i2 = 0; i2 < f49a.length; i2++) {
            if (f49a[i2].equals(str)) {
                return b[i2];
            }
        }
        return b[0];
    }

    static void f(Context context, String str) {
        context.getSharedPreferences("theme", 0).edit().putString("id", str).commit();
    }
}
