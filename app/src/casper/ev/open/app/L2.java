package casper.ev.open.app;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

/* loaded from: classes.dex */
final class L2 extends ImageView {
    L2(Context context) {
        super(context);
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i2);
        int size2 = View.MeasureSpec.getSize(i);
        if (View.MeasureSpec.getMode(i2) == 0) {
            size = size2;
        }
        if (View.MeasureSpec.getMode(i) != 0) {
            size = Math.min(size, (int) (size2 * 0.45f));
        }
        setMeasuredDimension(size, size);
    }
}
