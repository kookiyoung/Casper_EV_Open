package casper.ev.open.app;

import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/* loaded from: classes.dex */
class Z implements L0 {

    /* renamed from: a, reason: collision with root package name */
    final /* synthetic */ TextView f93a;
    final /* synthetic */ Button b;
    final /* synthetic */ LinearLayout c;
    final /* synthetic */ StatusActivity d;

    Z(StatusActivity statusActivity, TextView textView, Button button, LinearLayout linearLayout) {
        this.d = statusActivity;
        this.f93a = textView;
        this.b = button;
        this.c = linearLayout;
    }

    @Override // casper.ev.open.app.L0
    public void a(List list, String str) {
        if (list == null) {
            this.f93a.setText("받지 못했습니다 (" + str + ")");
            return;
        }
        TextView textView = this.f93a;
        StringBuilder sb = new StringBuilder();
        sb.append(((C0060p) list.get(0)).c.length() > 0 ? ((C0060p) list.get(0)).c + " · " : "");
        sb.append(list.size());
        sb.append("건 · 제목을 누르면 기사 전문을 봅니다");
        textView.setText(sb.toString());
        this.b.setOnClickListener(new X(this, list));
        for (int i = 0; i < list.size(); i++) {
            C0060p c0060p = (C0060p) list.get(i);
            LinearLayout linearLayout = new LinearLayout(this.d);
            linearLayout.setGravity(16);
            linearLayout.setBackgroundDrawable(this.d.F0(-13749702, 0, 14));
            linearLayout.setPadding(this.d.B(18.0f), this.d.B(14.0f), this.d.B(18.0f), this.d.B(14.0f));
            LinearLayout linearLayout2 = new LinearLayout(this.d);
            linearLayout2.setOrientation(1);
            TextView textView2 = new TextView(this.d);
            textView2.setTextSize(2, 19.0f);
            textView2.setTextColor(-855310);
            textView2.setIncludeFontPadding(false);
            textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView2.setMaxLines(2);
            TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
            textView2.setEllipsize(truncateAt);
            textView2.setLineSpacing(0.0f, 1.12f);
            textView2.setText(c0060p.f155a);
            TextView textView3 = new TextView(this.d);
            textView3.setTextSize(2, 14.0f);
            textView3.setTextColor(-6643546);
            textView3.setIncludeFontPadding(false);
            textView3.setMaxLines(1);
            textView3.setEllipsize(truncateAt);
            textView3.setText(c0060p.b);
            textView3.setPadding(0, this.d.B(4.0f), 0, 0);
            linearLayout2.addView(textView2);
            if (c0060p.b.length() > 0) {
                linearLayout2.addView(textView3);
            }
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView4 = new TextView(this.d);
            textView4.setTextSize(2, 13.0f);
            textView4.setTextColor(-6643546);
            textView4.setIncludeFontPadding(false);
            textView4.setSingleLine(true);
            textView4.setText(c0060p.c);
            textView4.setPadding(this.d.B(14.0f), 0, 0, 0);
            linearLayout.addView(textView4);
            linearLayout.setClickable(true);
            linearLayout.setOnClickListener(new Y(this, list, i));
            if (i > 0) {
                this.c.addView(new View(this.d), new LinearLayout.LayoutParams(-1, this.d.B(8.0f)));
            }
            this.c.addView(linearLayout);
        }
    }
}
