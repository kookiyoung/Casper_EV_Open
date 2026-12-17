package casper.ev.open.app;

import android.app.IntentService;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;

/* loaded from: classes.dex */
public final class News$Briefing extends IntentService {
    public News$Briefing() {
        super("evl-news-brief");
    }

    @Override // android.app.IntentService
    protected void onHandleIntent(Intent intent) {
        if (r.b(this)) {
            String str = "";
            for (int i = 0; i < 3 && str.length() == 0; i++) {
                try {
                    str = r.i(r.f(), 3);
                } catch (Exception e) {
                    Log.w("EVL_NEWS", "fetch: " + e);
                    SystemClock.sleep(20000L);
                }
            }
            for (int i2 = 0; i2 < 360 && r.k(this); i2++) {
                SystemClock.sleep(5000L);
            }
            if (r.k(this)) {
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(r.A());
            sb.append(str.length() > 0 ? "주요 뉴스입니다. " + str : "");
            r.u(this, sb.toString());
        }
    }
}
