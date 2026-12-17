package casper.ev.open.app;

import android.media.AudioManager;
import android.media.MediaPlayer;

/* renamed from: casper.ev.open.app.o, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0056o implements MediaPlayer.OnCompletionListener {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ AudioManager f151a;

    C0056o(AudioManager audioManager) {
        this.f151a = audioManager;
    }

    @Override // android.media.MediaPlayer.OnCompletionListener
    public void onCompletion(MediaPlayer mediaPlayer) {
        this.f151a.abandonAudioFocus(r.c);
        try {
            mediaPlayer.release();
        } catch (Throwable unused) {
        }
        r.b = null;
    }
}
