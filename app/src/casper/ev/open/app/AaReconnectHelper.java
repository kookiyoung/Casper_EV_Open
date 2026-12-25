package casper.ev.open.app;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

/**
 * Shared helper to trigger immediate Wireless Android Auto reconnection
 * when returning to the AA main screen or closing the EV-Link overlay/launcher.
 * Strictly debounced so repeated button taps never flood WirelessExplorer.
 */
final class AaReconnectHelper {

    private static final long DEBOUNCE_MS = 5000L;
    private static volatile long lastTriggerMs = 0L;

    private AaReconnectHelper() {
    }

    static boolean ensureWirelessAaConnected(final Context ctx, final String reason) {
        if (ctx == null) {
            return false;
        }
        try {
            String aaNow = VehicleActivity.j2("sys.evl.aa");
            if ("1".equals(aaNow)) {
                return false;
            }
            String btAddr = VehicleActivity.j2("persist.sys.evl.aaaddr");
            if (btAddr == null || btAddr.trim().length() < 11) {
                return false;
            }
            long now = SystemClock.elapsedRealtime();
            if (lastTriggerMs > 0L && (now - lastTriggerMs) < DEBOUNCE_MS) {
                return false;
            }
            lastTriggerMs = now;
            final String safeAddr = btAddr.trim();
            sendReconnectBroadcast(ctx.getApplicationContext(), safeAddr, reason);

            // Schedule one follow-up check 8s later if still disconnected
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!"1".equals(VehicleActivity.j2("sys.evl.aa"))) {
                            sendReconnectBroadcast(ctx.getApplicationContext(), safeAddr, reason + "_retry");
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, 8000L);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void sendReconnectBroadcast(Context appCtx, String btAddr, String reason) {
        Intent targeted = new Intent(HudBridgeService.ACTION_RECONNECT_WIRELESS_AA);
        targeted.setPackage("com.google.android.projection.sink");
        targeted.putExtra("bt_addr", btAddr);
        targeted.putExtra("reason", reason != null ? reason : "return_aa");
        appCtx.sendBroadcast(targeted);
        Log.i("CasperHUD-AA", "Requested Wireless AA reconnect (" + reason + ")");
    }
}
