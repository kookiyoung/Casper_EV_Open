package casper.ev.open.app;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/**
 * Launches SmartTube (preferred) or compatible YouTube app with audio focus cleanup;
 * falls back to built-in WebView player if no external app is installed.
 */
final class YouTubeLauncher {

    private static final String[] CANDIDATE_PKGS = {
        "org.smarttube.stable",
        "org.smarttube.beta",
        "com.teamsmart.videomanager.tv",
        "com.liskovsoft.smarttubetv",
        "com.google.android.youtube"
    };

    private YouTubeLauncher() {
    }

    static String findInstalledPackage(Context ctx) {
        if (ctx == null) return null;
        PackageManager pm = ctx.getPackageManager();
        for (String pkg : CANDIDATE_PKGS) {
            try {
                if (pm.checkPermission("android.permission.GET_TASKS", pkg) != PackageManager.PERMISSION_GRANTED) {
                    continue;
                }
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) {
                    return pkg;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    static void launch(Context ctx) {
        if (ctx == null) return;
        UnifiedMediaController.pauseForVideo(ctx);
        OverlayDockService.markUserAppLaunch();

        String pkg = findInstalledPackage(ctx);
        if (pkg != null) {
            try {
                Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(pkg);
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ctx.startActivity(intent);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }

        Intent fallback = new Intent(ctx, YouTubeFallbackActivity.class);
        fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        ctx.startActivity(fallback);
    }
}
