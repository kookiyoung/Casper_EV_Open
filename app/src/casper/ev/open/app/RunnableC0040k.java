package casper.ev.open.app;

import android.content.Context;
import android.content.SharedPreferences;

/* renamed from: casper.ev.open.app.k, reason: case insensitive filesystem */
/* loaded from: classes.dex */
class RunnableC0040k implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ Context f136a;
    final /* synthetic */ SharedPreferences b;

    RunnableC0040k(Context context, SharedPreferences sharedPreferences) {
        this.f136a = context;
        this.b = sharedPreferences;
    }

    @Override // java.lang.Runnable
    public void run() {
        AbstractC0044l.c(this.f136a, this.b.getInt("prev", 1));
    }
}
