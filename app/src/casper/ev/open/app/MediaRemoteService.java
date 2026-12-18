package casper.ev.open.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.media.MediaMetadataEditor;
import android.media.MediaMetadataRetriever;
import android.media.RemoteController;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.view.KeyEvent;
import java.io.ByteArrayOutputStream;

/**
 * API 19 RemoteController + NotificationListenerService bridge for Spotify, Melon,
 * YouTube Music, and other local Android media players (without touching audio streams).
 */
@SuppressWarnings("deprecation")
public class MediaRemoteService extends NotificationListenerService implements RemoteController.OnClientUpdateListener {

    private static volatile MediaRemoteService sInstance;
    private RemoteController remoteController;
    private String lastPkg = "";

    static MediaRemoteService getInstance() {
        return sInstance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sInstance = this;
        try {
            remoteController = new RemoteController(this, this);
            remoteController.setArtworkConfiguration(256, 256);
            ((AudioManager) getSystemService(Context.AUDIO_SERVICE)).registerRemoteController(remoteController);
        } catch (Throwable ignored) {
            remoteController = null;
        }
    }

    @Override
    public void onDestroy() {
        if (sInstance == this) {
            sInstance = null;
        }
        if (remoteController != null) {
            try {
                ((AudioManager) getSystemService(Context.AUDIO_SERVICE)).unregisterRemoteController(remoteController);
            } catch (Throwable ignored) {
            }
            remoteController = null;
        }
        super.onDestroy();
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn != null && sbn.getPackageName() != null) {
            String pkg = sbn.getPackageName();
            if (UnifiedMediaController.isKnownMediaPackage(pkg)) {
                lastPkg = pkg;
            }
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
    }

    @Override
    public void onClientChange(boolean clearing) {
        if (clearing) {
            UnifiedMediaController.onRemoteMetadata(this, "", "", "", false, null);
        }
    }

    @Override
    public void onClientPlaybackStateUpdate(int state) {
        boolean playing = (state == android.media.RemoteControlClient.PLAYSTATE_PLAYING);
        UnifiedMediaController.onRemotePlayState(this, playing);
    }

    @Override
    public void onClientPlaybackStateUpdate(int state, long stateChangeTimeMs, long currentPosMs, float speed) {
        onClientPlaybackStateUpdate(state);
    }

    @Override
    public void onClientTransportControlUpdate(int transportControlFlags) {
    }

    @Override
    public void onClientMetadataUpdate(RemoteController.MetadataEditor metadataEditor) {
        if (metadataEditor == null) return;
        String title = metadataEditor.getString(MediaMetadataRetriever.METADATA_KEY_TITLE, "");
        String artist = metadataEditor.getString(MediaMetadataRetriever.METADATA_KEY_ARTIST, "");
        if (artist.length() == 0) {
            artist = metadataEditor.getString(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST, "");
        }
        Bitmap art = metadataEditor.getBitmap(MediaMetadataEditor.BITMAP_KEY_ARTWORK, null);
        byte[] artBytes = null;
        if (art != null) {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                art.compress(Bitmap.CompressFormat.JPEG, 85, baos);
                artBytes = baos.toByteArray();
            } catch (Throwable ignored) {
            }
        }
        String src = UnifiedMediaController.resolveSourceLabel(lastPkg);
        UnifiedMediaController.onRemoteMetadata(this, src, title, artist, true, artBytes);
    }

    boolean sendMediaKey(int keyCode) {
        if (remoteController == null) return false;
        try {
            boolean down = remoteController.sendMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
            boolean up = remoteController.sendMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
            return down || up;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
