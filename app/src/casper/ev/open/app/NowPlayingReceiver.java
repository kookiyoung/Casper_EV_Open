package casper.ev.open.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.io.File;
import java.io.FileOutputStream;

/* loaded from: classes.dex */
public class NowPlayingReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("nowplaying", 0);
        if ("casper.ev.open.app.DRIVE_MODE".equals(intent.getAction())) {
            sharedPreferences.edit().putString("driveMode", intent.getStringExtra("driveMode")).putLong("driveModeTime", System.currentTimeMillis()).apply();
            VehicleActivity.onNowPlayingPush();
            return;
        }
        String stringExtra = intent.getStringExtra("title");
        String string = sharedPreferences.getString("title", null);
        if ((stringExtra == null || stringExtra.length() == 0) && string != null && string.length() > 0 && System.currentTimeMillis() - sharedPreferences.getLong("time", 0L) < 600000) {
            return;
        }
        SharedPreferences.Editor edit = sharedPreferences.edit();
        String str = intent.getIntExtra("app", -1) + "|" + intent.getStringExtra("title") + "|" + intent.getStringExtra("artist");
        if (!str.equals(sharedPreferences.getString("track", ""))) {
            edit.putString("track", str).putLong("since", System.currentTimeMillis());
        }
        edit.putString("title", intent.getStringExtra("title"));
        edit.putString("artist", intent.getStringExtra("artist"));
        edit.putLong("current", intent.getLongExtra("current", -1L));
        edit.putLong("total", intent.getLongExtra("total", -1L));
        edit.putInt("playState", intent.getIntExtra("playState", -1));
        edit.putInt("playPause", intent.getIntExtra("playPause", -1));
        edit.putInt("app", intent.getIntExtra("app", -1));
        edit.putLong("time", System.currentTimeMillis());
        for (String str2 : sharedPreferences.getAll().keySet()) {
            if (str2.startsWith("dbg_")) {
                edit.remove(str2);
            }
        }
        byte[] byteArrayExtra = intent.getByteArrayExtra("art");
        if (byteArrayExtra != null && byteArrayExtra.length > 0) {
            try {
                File file = new File(context.getFilesDir(), "nowplaying-art.tmp");
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                fileOutputStream.write(byteArrayExtra);
                fileOutputStream.close();
                if (file.renameTo(new File(context.getFilesDir(), "nowplaying-art"))) {
                    String stringExtra2 = intent.getStringExtra("artKey");
                    if (stringExtra2 == null) {
                        stringExtra2 = intent.getStringExtra("title") + "|" + intent.getStringExtra("artist");
                    }
                    edit.putString("artKey", stringExtra2);
                    edit.putLong("artTime", System.currentTimeMillis());
                }
            } catch (Exception unused) {
            }
        }
        edit.apply();
        VehicleActivity.onNowPlayingPush();
        try {
            HudBridgeService.onNowPlaying(context, intent.getStringExtra("title"), intent.getStringExtra("artist"), byteArrayExtra);
        } catch (Throwable ignored) {
        }
    }
}
