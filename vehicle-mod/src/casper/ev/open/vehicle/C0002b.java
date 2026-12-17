package casper.ev.open.vehicle;

import android.graphics.Matrix;
import android.view.MotionEvent;
import hmgapi.hook.MethodHook;

/* renamed from: casper.ev.open.vehicle.b, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class C0002b extends MethodHook {
    C0002b() {
    }

    protected void beforeHookedMethod(MethodHook.Param param) {
        if (C0006d.e && (param.args[0] instanceof MotionEvent) && !"n".equals(C0022l.b("sys.evl.aatouch"))) {
            MotionEvent obtain = MotionEvent.obtain((MotionEvent) param.args[0]);
            Matrix matrix = new Matrix();
            matrix.setScale(1.0f, 0.6666667f);
            obtain.transform(matrix);
            param.args[0] = obtain;
        }
    }
}
