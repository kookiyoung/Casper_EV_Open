package casper.ev.open.app;

import android.media.AudioManager;

/* renamed from: casper.ev.open.app.n, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0052n implements AudioManager.OnAudioFocusChangeListener {
    C0052n() {
    }

    @Override // android.media.AudioManager.OnAudioFocusChangeListener
    public void onAudioFocusChange(int i) {
        if (i == -1) {
            r.z(null);
        }
    }
}
