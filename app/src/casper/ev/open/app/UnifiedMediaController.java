package casper.ev.open.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.KeyEvent;
import java.io.File;
import java.io.FileOutputStream;

/**
 * Unified Media Controller for Spotify, Melon, YouTube Music, Wireless AA/CP, and BT AVRCP.
 * Integrates API 19 RemoteController, NowPlayingReceiver, and standard media key dispatch
 * without interfering with audio streams.
 */
final class UnifiedMediaController {

    static final String PKG_SPOTIFY = "com.spotify.music";
    static final String PKG_MELON = "com.iloen.melon";
    static final String PKG_YTM = "com.google.android.apps.youtube.music";

    static final class MediaSnapshot {
        String source = "";
        String title = "";
        String artist = "";
        boolean isPlaying;
        long updatedMs;
    }

    private static volatile MediaSnapshot sRemote = new MediaSnapshot();

    private UnifiedMediaController() {
    }

    static boolean isKnownMediaPackage(String pkg) {
        return PKG_SPOTIFY.equals(pkg) || PKG_MELON.equals(pkg) || PKG_YTM.equals(pkg);
    }

    static String resolveSourceLabel(String pkg) {
        if (PKG_SPOTIFY.equals(pkg)) return "Spotify";
        if (PKG_MELON.equals(pkg)) return "멜론";
        if (PKG_YTM.equals(pkg)) return "YouTube Music";
        return (pkg != null && pkg.length() > 0) ? pkg : "Media";
    }

    static void onRemoteMetadata(Context ctx, String source, String title, String artist, boolean playing, byte[] artBytes) {
        MediaSnapshot snap = new MediaSnapshot();
        snap.source = source != null ? source : "";
        snap.title = title != null ? title : "";
        snap.artist = artist != null ? artist : "";
        snap.isPlaying = playing;
        snap.updatedMs = System.currentTimeMillis();
        sRemote = snap;

        if (ctx != null && snap.title.length() > 0) {
            SharedPreferences sp = ctx.getSharedPreferences("nowplaying", 0);
            SharedPreferences.Editor ed = sp.edit()
                    .putString("title", snap.title)
                    .putString("artist", snap.artist)
                    .putString("sourceLabel", snap.source)
                    .putInt("playState", playing ? 1 : 0)
                    .putLong("time", snap.updatedMs);
            if (artBytes != null && artBytes.length > 0) {
                try {
                    File tmp = new File(ctx.getFilesDir(), "nowplaying-art.tmp");
                    FileOutputStream fos = new FileOutputStream(tmp);
                    fos.write(artBytes);
                    fos.close();
                    if (tmp.renameTo(new File(ctx.getFilesDir(), "nowplaying-art"))) {
                        ed.putString("artKey", snap.title + "|" + snap.artist)
                          .putLong("artTime", snap.updatedMs);
                    }
                } catch (Throwable ignored) {
                }
            }
            ed.apply();
            VehicleActivity.onNowPlayingPush();
        }
    }

    static void onRemotePlayState(Context ctx, boolean playing) {
        MediaSnapshot snap = sRemote;
        snap.isPlaying = playing;
        snap.updatedMs = System.currentTimeMillis();
        if (ctx != null) {
            ctx.getSharedPreferences("nowplaying", 0).edit()
                    .putInt("playState", playing ? 1 : 0)
                    .putLong("time", snap.updatedMs)
                    .apply();
            VehicleActivity.onNowPlayingPush();
        }
    }

    static void sendMediaKey(Context ctx, int keyCode) {
        MediaRemoteService mrs = MediaRemoteService.getInstance();
        if (mrs != null && mrs.sendMediaKey(keyCode)) {
            return;
        }
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                long now = SystemClock.uptimeMillis();
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            long now = SystemClock.uptimeMillis();
            Intent down = new Intent(Intent.ACTION_MEDIA_BUTTON);
            down.putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            ctx.sendOrderedBroadcast(down, null);
            Intent up = new Intent(Intent.ACTION_MEDIA_BUTTON);
            up.putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
            ctx.sendOrderedBroadcast(up, null);
        } catch (Throwable ignored) {
        }
    }

    static void pauseForVideo(Context ctx) {
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            }
        } catch (Throwable ignored) {
        }
        sendMediaKey(ctx, KeyEvent.KEYCODE_MEDIA_PAUSE);
    }
}
