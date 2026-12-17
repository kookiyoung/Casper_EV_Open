package casper.ev.open.app;

import android.graphics.Bitmap;
import android.widget.ImageView;

/* renamed from: casper.ev.open.app.b0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0005b0 implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ String f101a;
    final /* synthetic */ Bitmap b;
    final /* synthetic */ RunnableC0009c0 c;

    RunnableC0005b0(RunnableC0009c0 runnableC0009c0, String str, Bitmap bitmap) {
        this.c = runnableC0009c0;
        this.f101a = str;
        this.b = bitmap;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.c.b.isShowing()) {
            int length = this.f101a.length();
            this.c.c.setTextSize(2, length <= 60 ? 20 : length <= 200 ? 18 : length <= 450 ? 16 : 15);
            this.c.c.setText(this.f101a);
            Bitmap bitmap = this.b;
            if (bitmap != null) {
                RunnableC0009c0 runnableC0009c0 = this.c;
                ImageView imageView = runnableC0009c0.d;
                StatusActivity statusActivity = runnableC0009c0.e;
                imageView.setImageDrawable(statusActivity.G0(bitmap, statusActivity.B(16.0f)));
                this.c.d.setVisibility(0);
            }
        }
    }
}
