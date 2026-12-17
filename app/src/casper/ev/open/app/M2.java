package casper.ev.open.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/* loaded from: classes.dex */
final class M2 extends View {

    /* renamed from: a, reason: collision with root package name */
    final Paint f51a;
    final int[] b;

    M2(Context context, int[] iArr) {
        super(context);
        this.f51a = new Paint(1);
        this.b = iArr;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int t;
        int i;
        float height = getHeight();
        float f = height / 2.0f;
        float width = (getWidth() - height) / 4.0f;
        for (int i2 = 0; i2 < 5; i2++) {
            int[] iArr = this.b;
            if (iArr == null) {
                t = (255 - (i2 * 45)) << 24;
                i = 15194037;
            } else {
                t = AbstractC0024g.t(iArr[i2]) & 16777215;
                i = -16777216;
            }
            this.f51a.setColor(t | i);
            canvas.drawCircle((i2 * width) + f, f, 0.86f * f, this.f51a);
        }
    }
}
