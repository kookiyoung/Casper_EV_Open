package casper.ev.open.app;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.os.Environment;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * External theme loader for Gen5W CasperEVOpen (Android 4.4.2 / API 19 compatible).
 *
 * Scans:
 *  1) Bundled assets: app/assets/themes/<id>/theme.json
 *  2) External SD card: /sdcard/CasperThemes/<id>/theme.json (overrides bundled same ID)
 *
 * Also supports bare image overrides under /sdcard/CasperThemes/<builtin_id>/0..10.jpg
 * (without theme.json). The seasonal Christmas theme ("fun_xmas") is strictly protected.
 */
final class ExternalThemeManager {

    static final String PROTECTED_ID = "fun_xmas";
    static final String ASSETS_THEME_ROOT = "themes";
    static final String SDCARD_THEME_DIR_NAME = "CasperThemes";

    private static final int MAX_JSON_BYTES = 128 * 1024;
    private static final int MIN_DECODE_TARGET_W = 1280;
    private static final int MIN_DECODE_TARGET_H = 480;

    private static final Object LOCK = new Object();
    private static final Map<String, ThemePack> PACKS = new LinkedHashMap<String, ThemePack>();
    private static final Map<String, Typeface> FONT_CACHE = new HashMap<String, Typeface>();
    private static volatile AssetManager sAssets = null;
    private static volatile boolean sLoaded = false;

    static final class ThemePack {
        final String id;
        final String name;
        final String desc;
        final int swatch;
        final boolean fromSdcard;
        final File sdDir;
        final String assetDir;

        final String layoutMode;
        final int iconStyle;
        final String fontRegular;
        final String fontBold;
        final String fontRegularFile;
        final String fontBoldFile;
        final String fontDisplayFile;
        final float fontScale;
        final float kpiScale;

        final String bgMode;
        final int[] fallbackGradient;
        final float vignetteAlpha;
        final String sparkleMode;
        final int sparkleAccentA;
        final int sparkleAccentB;

        final int fillTop;
        final int fillBottom;
        final int fillActive;
        final int borderHighlight;
        final int cornerRadiusDp;
        final int navBarBg;
        final int navTabActiveBg;
        final int navTabBorder;
        final int divider;
        final int gaugeTrack;

        final int bgFallback;
        final int cardBg;
        final int textPrimary;
        final int textSecondary;
        final int textMuted;
        final int border;
        final int chipBg;
        final int borderHi;
        final int chipBgHi;
        final int okGreen;
        final int accent;
        final int warnAmber;
        final int dangerRed;

        ThemePack(
                String id, String name, String desc, int swatch,
                boolean fromSdcard, File sdDir, String assetDir,
                String layoutMode, int iconStyle, String fontRegular, String fontBold,
                String fontRegularFile, String fontBoldFile, String fontDisplayFile,
                float fontScale, float kpiScale,
                String bgMode, int[] fallbackGradient, float vignetteAlpha,
                String sparkleMode, int sparkleAccentA, int sparkleAccentB,
                int fillTop, int fillBottom, int fillActive, int borderHighlight,
                int cornerRadiusDp, int navBarBg, int navTabActiveBg, int navTabBorder,
                int divider, int gaugeTrack,
                int bgFallback, int cardBg, int textPrimary, int textSecondary, int textMuted,
                int border, int chipBg, int borderHi, int chipBgHi,
                int okGreen, int accent, int warnAmber, int dangerRed) {
            this.id = id;
            this.name = name;
            this.desc = desc;
            this.swatch = swatch;
            this.fromSdcard = fromSdcard;
            this.sdDir = sdDir;
            this.assetDir = assetDir;
            this.layoutMode = layoutMode;
            this.iconStyle = iconStyle;
            this.fontRegular = fontRegular;
            this.fontBold = fontBold;
            this.fontRegularFile = fontRegularFile;
            this.fontBoldFile = fontBoldFile;
            this.fontDisplayFile = fontDisplayFile;
            this.fontScale = fontScale;
            this.kpiScale = kpiScale;
            this.bgMode = bgMode;
            this.fallbackGradient = fallbackGradient;
            this.vignetteAlpha = vignetteAlpha;
            this.sparkleMode = sparkleMode;
            this.sparkleAccentA = sparkleAccentA;
            this.sparkleAccentB = sparkleAccentB;
            this.fillTop = fillTop;
            this.fillBottom = fillBottom;
            this.fillActive = fillActive;
            this.borderHighlight = borderHighlight;
            this.cornerRadiusDp = cornerRadiusDp;
            this.navBarBg = navBarBg;
            this.navTabActiveBg = navTabActiveBg;
            this.navTabBorder = navTabBorder;
            this.divider = divider;
            this.gaugeTrack = gaugeTrack;
            this.bgFallback = bgFallback;
            this.cardBg = cardBg;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.textMuted = textMuted;
            this.border = border;
            this.chipBg = chipBg;
            this.borderHi = borderHi;
            this.chipBgHi = chipBgHi;
            this.okGreen = okGreen;
            this.accent = accent;
            this.warnAmber = warnAmber;
            this.dangerRed = dangerRed;
        }
    }

    private ExternalThemeManager() {
    }

    static boolean isProtectedId(String id) {
        return id == null || id.trim().length() == 0 || PROTECTED_ID.equals(id.trim());
    }

    static void ensureLoaded(Context ctx) {
        if (sLoaded) {
            return;
        }
        reload(ctx);
    }

    static void reload(Context ctx) {
        synchronized (LOCK) {
            Map<String, ThemePack> found = new LinkedHashMap<String, ThemePack>();
            if (ctx != null) {
                AssetManager assets = ctx.getAssets();
                if (assets != null) {
                    sAssets = assets;
                    scanAssets(assets, found);
                }
            }
            scanSdcardRoots(found);

            FONT_CACHE.clear();
            PACKS.clear();
            PACKS.putAll(found);
            sLoaded = true;
            M0.rebuildThemeLists();
        }
    }

    static Typeface loadTypeface(ThemePack pack, String fileName, String fallbackFamily) {
        String safeFallback = nonEmptyOr(fallbackFamily, "sans-serif");
        if (pack == null || fileName == null || fileName.length() == 0) {
            return Typeface.create(safeFallback, Typeface.NORMAL);
        }
        String cacheKey = (pack.fromSdcard ? "sd:" : "as:") + pack.id + "/" + fileName;
        synchronized (LOCK) {
            Typeface cached = FONT_CACHE.get(cacheKey);
            if (cached != null) {
                return cached;
            }
            Typeface loaded = null;
            try {
                if (pack.fromSdcard && pack.sdDir != null) {
                    File f = new File(pack.sdDir, fileName);
                    if (f.isFile() && f.canRead()) {
                        loaded = Typeface.createFromFile(f);
                    }
                } else if (sAssets != null && pack.assetDir != null) {
                    loaded = Typeface.createFromAsset(sAssets, pack.assetDir + "/" + fileName);
                }
            } catch (Throwable ignored) {
                loaded = null;
            }
            if (loaded != null) {
                FONT_CACHE.put(cacheKey, loaded);
                return loaded;
            }
        }
        return Typeface.create(safeFallback, Typeface.NORMAL);
    }

    static ThemePack get(String id) {
        if (isProtectedId(id)) {
            return null;
        }
        synchronized (LOCK) {
            return PACKS.get(id);
        }
    }

    static Collection<ThemePack> getAll() {
        synchronized (LOCK) {
            return new ArrayList<ThemePack>(PACKS.values());
        }
    }

    /**
     * Checks whether a bare SD card image directory exists for a built-in theme ID
     * (so tapping it in the picker can hot-reload updated JPGs without theme.json).
     */
    static boolean hasSdImageOverride(String themeId) {
        if (isProtectedId(themeId)) {
            return false;
        }
        List<File> roots = collectSdRoots();
        for (int i = 0; i < roots.size(); i++) {
            File dir = new File(roots.get(i), themeId);
            if (dir.isDirectory()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (int j = 0; j < files.length; j++) {
                        String n = files[j].getName().toLowerCase(Locale.US);
                        if (files[j].isFile() && (n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png"))) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static void scanAssets(AssetManager assets, Map<String, ThemePack> out) {
        try {
            String[] children = assets.list(ASSETS_THEME_ROOT);
            if (children == null || children.length == 0) {
                return;
            }
            Arrays.sort(children);
            for (int i = 0; i < children.length; i++) {
                String folder = children[i];
                if (isProtectedId(folder)) {
                    continue;
                }
                String assetDir = ASSETS_THEME_ROOT + "/" + folder;
                String jsonText = readAssetText(assets, assetDir + "/theme.json");
                if (jsonText == null) {
                    continue;
                }
                ThemePack pack = parsePack(folder, jsonText, false, null, assetDir);
                if (pack != null && !isProtectedId(pack.id)) {
                    out.put(pack.id, pack);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scanSdcardRoots(Map<String, ThemePack> out) {
        List<File> roots = collectSdRoots();
        for (int r = 0; r < roots.size(); r++) {
            File root = roots.get(r);
            File[] children = root.listFiles();
            if (children == null || children.length == 0) {
                continue;
            }
            Arrays.sort(children, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return a.getName().compareToIgnoreCase(b.getName());
                }
            });
            for (int i = 0; i < children.length; i++) {
                File dir = children[i];
                if (!dir.isDirectory()) {
                    continue;
                }
                String folder = dir.getName();
                if (isProtectedId(folder)) {
                    continue;
                }
                File jsonFile = new File(dir, "theme.json");
                if (!jsonFile.isFile() || !jsonFile.canRead()) {
                    continue;
                }
                String jsonText = readFileText(jsonFile);
                if (jsonText == null) {
                    continue;
                }
                ThemePack pack = parsePack(folder, jsonText, true, dir, null);
                if (pack != null && !isProtectedId(pack.id)) {
                    out.put(pack.id, pack);
                }
            }
        }
    }

    private static List<File> collectSdRoots() {
        List<File> result = new ArrayList<File>();
        Set<String> seen = new LinkedHashSet<String>();
        File[] candidates = new File[]{
            new File(Environment.getExternalStorageDirectory(), SDCARD_THEME_DIR_NAME),
            new File("/sdcard/" + SDCARD_THEME_DIR_NAME),
            new File("/storage/emulated/0/" + SDCARD_THEME_DIR_NAME)
        };
        for (int i = 0; i < candidates.length; i++) {
            File f = candidates[i];
            try {
                if (f != null && f.isDirectory()) {
                    String canon = f.getCanonicalPath();
                    if (seen.add(canon)) {
                        result.add(f);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return result;
    }

    private static ThemePack parsePack(
            String folderId, String jsonText, boolean fromSdcard, File sdDir, String assetDir) {
        try {
            JSONObject root = new JSONObject(jsonText);
            String id = sanitizeId(root.optString("id", folderId), folderId);
            if (isProtectedId(id)) {
                return null;
            }
            String name = root.optString("name", id).trim();
            if (name.length() == 0) {
                name = id;
            }
            String desc = root.optString("desc", fromSdcard ? "외부 테마 패키지" : "내장 디자인 테마").trim();
            int swatch = parseColor(root, "swatch", 0xFF38BDF8);

            String layoutMode = root.optString("layoutMode", "cards").trim().toLowerCase(Locale.US);
            if (!"cards".equals(layoutMode) && !"tiles".equals(layoutMode) && !"split".equals(layoutMode)) {
                layoutMode = "cards";
            }
            int iconStyle = clampInt(root.optInt("iconStyle", 0), 0, 3);
            String fontRegular = nonEmptyOr(root.optString("fontRegular", ""), "sans-serif-light");
            String fontBold = nonEmptyOr(root.optString("fontBold", ""), "sans-serif-medium");

            String fontRegularFile = null;
            String fontBoldFile = null;
            String fontDisplayFile = null;
            float fontScale = 1.0f;
            float kpiScale = 1.0f;
            JSONObject typo = root.optJSONObject("typography");
            if (typo != null) {
                fontRegularFile = sanitizeFontFile(typo.optString("fontRegularFile", ""));
                fontBoldFile = sanitizeFontFile(typo.optString("fontBoldFile", ""));
                fontDisplayFile = sanitizeFontFile(typo.optString("fontDisplayFile", ""));
                fontScale = clampFloat((float) typo.optDouble("fontScale", 1.0), 0.85f, 1.18f);
                kpiScale = clampFloat((float) typo.optDouble("kpiScale", 1.0), 0.85f, 1.24f);
            }

            JSONObject bg = root.optJSONObject("background");
            String bgMode = "per_page";
            int[] fallbackGradient = new int[]{0xFF0A0F18, 0xFF06080E};
            float vignetteAlpha = 0.30f;
            String sparkleMode = "sheen";
            int sparkleAccentA = 0x2A38BDF8;
            int sparkleAccentB = 0x1E818CF8;
            if (bg != null) {
                String bm = bg.optString("mode", "per_page").trim().toLowerCase(Locale.US);
                if ("per_page".equals(bm) || "grouped".equals(bm) || "single".equals(bm)) {
                    bgMode = bm;
                }
                fallbackGradient = parseColorArray(bg.optJSONArray("fallbackGradient"), fallbackGradient);
                vignetteAlpha = clampFloat((float) bg.optDouble("vignetteAlpha", 0.30), 0.0f, 0.65f);
                String sm = bg.optString("sparkleMode", "sheen").trim().toLowerCase(Locale.US);
                if ("sheen".equals(sm) || "particles".equals(sm) || "none".equals(sm)) {
                    sparkleMode = sm;
                }
                sparkleAccentA = normalizeSheenColor(parseColor(bg, "sparkleAccentA", swatch), 0x2A);
                sparkleAccentB = normalizeSheenColor(parseColor(bg, "sparkleAccentB", 0xFF94A3B8), 0x1E);
            } else {
                sparkleAccentA = normalizeSheenColor(swatch, 0x2A);
            }

            JSONObject card = root.optJSONObject("card");
            int fillTop = 0x9C121620;
            int fillBottom = 0x920B0E16;
            int fillActive = 0x86070A10;
            int borderHighlight = 0x4CFFFFFF;
            int cornerRadiusDp = 16;
            int navBarBg = 0;
            int navTabActiveBg = 0x4438BDF8;
            int navTabBorder = swatch;
            int divider = 0xFF8A94A6;
            int gaugeTrack = 0x28FFFFFF;
            if (card != null) {
                fillTop = parseColor(card, "fillTop", fillTop);
                fillBottom = parseColor(card, "fillBottom", fillBottom);
                fillActive = parseColor(card, "fillActive", fillActive);
                borderHighlight = parseColor(card, "borderHighlight", borderHighlight);
                cornerRadiusDp = clampInt(card.optInt("cornerRadiusDp", 16), 0, 28);
                navBarBg = parseColor(card, "navBarBg", navBarBg);
                navTabActiveBg = parseColor(card, "navTabActiveBg", navTabActiveBg);
                navTabBorder = parseColor(card, "navTabBorder", navTabBorder);
                divider = parseColor(card, "divider", divider);
                gaugeTrack = parseColor(card, "gaugeTrack", gaugeTrack);
            }

            JSONObject pal = root.optJSONObject("palette");
            int bgFallback = 0xFF070A10;
            int cardBg = 0xAA101520;
            int textPrimary = 0xFFF8FAFC;
            int textSecondary = 0xFFB4BECA;
            int textMuted = 0xFF707C8C;
            int border = 0x33FFFFFF;
            int chipBg = 0x24FFFFFF;
            int borderHi = 0xAA38BDF8;
            int chipBgHi = 0x3A38BDF8;
            int okGreen = 0xFF34D399;
            int accent = swatch;
            int warnAmber = 0xFFF59E0B;
            int dangerRed = 0xFFFB7185;
            if (pal != null) {
                bgFallback = parseColor(pal, "bgFallback", bgFallback);
                cardBg = parseColor(pal, "cardBg", cardBg);
                textPrimary = parseColor(pal, "textPrimary", textPrimary);
                textSecondary = parseColor(pal, "textSecondary", textSecondary);
                textMuted = parseColor(pal, "textMuted", textMuted);
                border = parseColor(pal, "border", border);
                chipBg = parseColor(pal, "chipBg", chipBg);
                borderHi = parseColor(pal, "borderHi", borderHi);
                chipBgHi = parseColor(pal, "chipBgHi", chipBgHi);
                okGreen = parseColor(pal, "okGreen", okGreen);
                accent = parseColor(pal, "accent", accent);
                warnAmber = parseColor(pal, "warnAmber", warnAmber);
                dangerRed = parseColor(pal, "dangerRed", dangerRed);
            }

            return new ThemePack(
                    id, name, desc, swatch,
                    fromSdcard, sdDir, assetDir,
                    layoutMode, iconStyle, fontRegular, fontBold,
                    fontRegularFile, fontBoldFile, fontDisplayFile,
                    fontScale, kpiScale,
                    bgMode, fallbackGradient, vignetteAlpha,
                    sparkleMode, sparkleAccentA, sparkleAccentB,
                    fillTop, fillBottom, fillActive, borderHighlight,
                    cornerRadiusDp, navBarBg, navTabActiveBg, navTabBorder,
                    divider, gaugeTrack,
                    bgFallback, cardBg, textPrimary, textSecondary, textMuted,
                    border, chipBg, borderHi, chipBgHi,
                    okGreen, accent, warnAmber, dangerRed);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String resolveGroup(int page) {
        if (page <= 0) {
            return "home";
        }
        if (page == 4 || page == 5 || page == 8) {
            return "mood";
        }
        if (page == 6 || page == 7 || page == 9) {
            return "ev";
        }
        return "drive"; // 1, 2, 3, 10
    }

    private static String[] buildCandidates(String id, int page, String bgMode) {
        String group = resolveGroup(page);
        if ("single".equals(bgMode)) {
            return new String[]{
                "0.jpg", id + "_0.jpg", "bg.jpg", "0.png"
            };
        }
        if ("grouped".equals(bgMode)) {
            return new String[]{
                page + ".jpg", id + "_" + page + ".jpg",
                group + ".jpg", id + "_" + group + ".jpg",
                "0.jpg", id + "_0.jpg", "bg.jpg",
                page + ".png", group + ".png", "0.png"
            };
        }
        return new String[]{
            page + ".jpg", id + "_" + page + ".jpg",
            group + ".jpg",
            "0.jpg", id + "_0.jpg", "bg.jpg",
            page + ".png", "0.png"
        };
    }

    /**
     * Decodes a background bitmap for the requested theme and page (0..10), returning null if
     * none exists (or if themeId is protected "fun_xmas").
     */
    static Bitmap decodePageBitmap(AssetManager assets, String themeId, int page, int targetW, int targetH) {
        if (isProtectedId(themeId)) {
            return null;
        }
        int safePage = clampInt(page, 0, 10);
        int reqW = Math.max(targetW, MIN_DECODE_TARGET_W);
        int reqH = Math.max(targetH, MIN_DECODE_TARGET_H);
        ThemePack pack = get(themeId);

        if (pack != null) {
            String[] candidates = buildCandidates(pack.id, safePage, pack.bgMode);
            if (pack.fromSdcard && pack.sdDir != null) {
                Bitmap bm = decodeFromSdDir(pack.sdDir, candidates, reqW, reqH);
                if (bm != null) {
                    return bm;
                }
            } else if (assets != null && pack.assetDir != null) {
                Bitmap bm = decodeFromAssetDir(assets, pack.assetDir, candidates, reqW, reqH);
                if (bm != null) {
                    return bm;
                }
            }
            return null;
        }

        // Built-in theme image-only override check (SD card first, then bundled assets/<id>_<page>.jpg)
        String[] sdCandidates = buildCandidates(themeId, safePage, "per_page");
        List<File> roots = collectSdRoots();
        for (int i = 0; i < roots.size(); i++) {
            File dir = new File(roots.get(i), themeId);
            if (dir.isDirectory()) {
                Bitmap bm = decodeFromSdDir(dir, sdCandidates, reqW, reqH);
                if (bm != null) {
                    return bm;
                }
            }
        }
        if (assets != null) {
            String[] assetCandidates = new String[]{
                themeId + "_" + safePage + ".jpg",
                themeId + "_0.jpg",
                themeId + "_" + safePage + ".png"
            };
            for (int i = 0; i < assetCandidates.length; i++) {
                Bitmap bm = decodeAssetStream(assets, assetCandidates[i], reqW, reqH);
                if (bm != null) {
                    return bm;
                }
            }
        }
        return null;
    }

    private static Bitmap decodeFromSdDir(File dir, String[] candidates, int reqW, int reqH) {
        for (int i = 0; i < candidates.length; i++) {
            File f = new File(dir, candidates[i]);
            if (f.isFile() && f.canRead() && f.length() > 0) {
                Bitmap bm = decodeFileSampled(f, reqW, reqH);
                if (bm != null) {
                    return bm;
                }
            }
        }
        return null;
    }

    private static Bitmap decodeFromAssetDir(AssetManager assets, String assetDir, String[] candidates, int reqW, int reqH) {
        for (int i = 0; i < candidates.length; i++) {
            Bitmap bm = decodeAssetStream(assets, assetDir + "/" + candidates[i], reqW, reqH);
            if (bm != null) {
                return bm;
            }
        }
        return null;
    }

    private static Bitmap decodeFileSampled(File file, int reqW, int reqH) {
        BitmapFactory.Options boundsOpts = new BitmapFactory.Options();
        boundsOpts.inJustDecodeBounds = true;
        FileInputStream is1 = null;
        try {
            is1 = new FileInputStream(file);
            BitmapFactory.decodeStream(is1, null, boundsOpts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(is1);
        }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
            return null;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, reqW, reqH);
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        opts.inDither = true;
        FileInputStream is2 = null;
        try {
            is2 = new FileInputStream(file);
            return BitmapFactory.decodeStream(is2, null, opts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(is2);
        }
    }

    private static Bitmap decodeAssetStream(AssetManager assets, String path, int reqW, int reqH) {
        BitmapFactory.Options boundsOpts = new BitmapFactory.Options();
        boundsOpts.inJustDecodeBounds = true;
        InputStream is1 = null;
        try {
            is1 = assets.open(path);
            BitmapFactory.decodeStream(is1, null, boundsOpts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(is1);
        }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
            return null;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, reqW, reqH);
        opts.inPreferredConfig = Bitmap.Config.RGB_565;
        opts.inDither = true;
        InputStream is2 = null;
        try {
            is2 = assets.open(path);
            return BitmapFactory.decodeStream(is2, null, opts);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(is2);
        }
    }

    private static int computeInSampleSize(int srcW, int srcH, int reqW, int reqH) {
        int inSampleSize = 1;
        if (srcH > reqH || srcW > reqW) {
            int halfH = srcH / 2;
            int halfW = srcW / 2;
            while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    private static String readAssetText(AssetManager assets, String path) {
        InputStream is = null;
        try {
            is = assets.open(path);
            return readStreamUtf8(is);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(is);
        }
    }

    private static String readFileText(File file) {
        if (file.length() > MAX_JSON_BYTES) {
            return null;
        }
        FileInputStream is = null;
        try {
            is = new FileInputStream(file);
            return readStreamUtf8(is);
        } catch (Throwable ignored) {
            return null;
        } finally {
            closeQuietly(is);
        }
    }

    private static String readStreamUtf8(InputStream is) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int total = 0;
        int n;
        while ((n = is.read(buf)) >= 0) {
            total += n;
            if (total > MAX_JSON_BYTES) {
                return null;
            }
            bos.write(buf, 0, n);
        }
        return new String(bos.toByteArray(), "UTF-8");
    }

    private static void closeQuietly(InputStream is) {
        if (is != null) {
            try {
                is.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String sanitizeId(String raw, String fallback) {
        String s = raw == null ? "" : raw.trim().replaceAll("[^a-zA-Z0-9_\\-]", "");
        return s.length() > 0 ? s : fallback;
    }

    private static String sanitizeFontFile(String raw) {
        if (raw == null) {
            return null;
        }
        String t = raw.trim();
        if (t.length() == 0) {
            return null;
        }
        if (t.contains("/") || t.contains("\\") || t.contains("..")) {
            return null;
        }
        return t;
    }

    private static String nonEmptyOr(String val, String fallback) {
        if (val == null) {
            return fallback;
        }
        String t = val.trim();
        return t.length() > 0 ? t : fallback;
    }

    private static int clampInt(int v, int min, int max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static float clampFloat(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static int normalizeSheenColor(int argb, int defaultAlpha) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0xFF || a >= 0x90) {
            return (argb & 0x00FFFFFF) | ((defaultAlpha & 0xFF) << 24);
        }
        return argb;
    }

    private static int[] parseColorArray(JSONArray arr, int[] fallback) {
        if (arr == null || arr.length() == 0) {
            return fallback;
        }
        List<Integer> list = new ArrayList<Integer>();
        for (int i = 0; i < arr.length(); i++) {
            Integer c = tryParseColorObj(arr.opt(i));
            if (c != null) {
                list.add(c);
            }
        }
        if (list.isEmpty()) {
            return fallback;
        }
        if (list.size() == 1) {
            int only = list.get(0).intValue();
            return new int[]{only, only};
        }
        int[] out = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            out[i] = list.get(i).intValue();
        }
        return out;
    }

    private static int parseColor(JSONObject obj, String key, int fallback) {
        if (obj == null || !obj.has(key) || obj.isNull(key)) {
            return fallback;
        }
        Integer parsed = tryParseColorObj(obj.opt(key));
        return parsed != null ? parsed.intValue() : fallback;
    }

    private static Integer tryParseColorObj(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number) {
            return Integer.valueOf(((Number) raw).intValue());
        }
        if (!(raw instanceof String)) {
            return null;
        }
        String s = ((String) raw).trim();
        if (s.length() == 0) {
            return null;
        }
        try {
            if (s.startsWith("#")) {
                String hex = s.substring(1);
                if (hex.length() == 6) {
                    return Integer.valueOf((int) (0xFF000000L | Long.parseLong(hex, 16)));
                }
                if (hex.length() == 8) {
                    return Integer.valueOf((int) Long.parseLong(hex, 16));
                }
                return null;
            }
            if (s.startsWith("0x") || s.startsWith("0X")) {
                String hex = s.substring(2);
                if (hex.length() == 6) {
                    return Integer.valueOf((int) (0xFF000000L | Long.parseLong(hex, 16)));
                }
                if (hex.length() <= 8) {
                    return Integer.valueOf((int) Long.parseLong(hex, 16));
                }
                return null;
            }
            return Integer.valueOf(Integer.parseInt(s));
        } catch (Throwable ignored) {
            return null;
        }
    }
}
