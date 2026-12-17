package casper.ev.open.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import java.io.File;
import java.io.FileOutputStream;

/* loaded from: classes.dex */
public class SmlReceiver extends BroadcastReceiver {

    /* renamed from: a, reason: collision with root package name */
    static final int[] f73a = {7954215, 8199831, 7200327, 4593895, 4250743, 6266228, 8362628, 8016868, 7262455, 6459991};
    static final int[] b = {15069946, 16050655, 12051708, 1609469, 247744, 8312597, 16689169, 15285822, 12259308, 9053692};

    static int a(int i) {
        int i2 = 0;
        while (true) {
            int[] iArr = f73a;
            if (i2 >= iArr.length) {
                return -1;
            }
            if (iArr[i2] == i) {
                return b[i2];
            }
            i2++;
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int i;
        int i2;
        int a2;
        int i3;
        int i4;
        Bundle extras = intent.getExtras();
        StringBuilder sb = new StringBuilder();
        if (extras != null) {
            i = -1;
            i2 = -1;
            for (String str : extras.keySet()) {
                Object obj = extras.get(str);
                sb.append(str);
                sb.append('=');
                if (obj instanceof byte[]) {
                    byte[] bArr = (byte[]) obj;
                    for (byte c : bArr) {
                        sb.append(String.format("%02x ", Integer.valueOf(c & 255)));
                    }
                    if (bArr.length >= 5 && i < 0) {
                        i = bArr[4] & 255;
                    }
                    if (bArr.length >= 3 && i2 < 0) {
                        i3 = ((bArr[0] & 255) << 16) | ((bArr[1] & 255) << 8);
                        i4 = bArr[2];
                        i2 = i3 | (i4 & 255);
                    }
                    sb.append('\n');
                } else {
                    if (obj instanceof int[]) {
                        int[] iArr = (int[]) obj;
                        for (int i5 : iArr) {
                            sb.append(i5);
                            sb.append(' ');
                        }
                        if (iArr.length >= 5 && i < 0) {
                            i = iArr[4];
                        }
                        if (iArr.length >= 3 && i2 < 0) {
                            i3 = ((iArr[0] & 255) << 16) | ((iArr[1] & 255) << 8);
                            i4 = iArr[2];
                            i2 = i3 | (i4 & 255);
                        }
                    } else {
                        sb.append(obj);
                    }
                    sb.append('\n');
                }
            }
        } else {
            i = -1;
            i2 = -1;
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(context.getFilesDir(), "sml.txt"));
            fileOutputStream.write(sb.toString().getBytes("UTF-8"));
            fileOutputStream.close();
        } catch (Exception unused) {
        }
        if (i >= 1 && i <= 11) {
            ChargeService.d(context).edit().putInt("sml_level", i).putLong("sml_level_t", System.currentTimeMillis()).apply();
        }
        if (i2 < 0 || AmbientService.h(context).getBoolean("on", false) || (a2 = a(i2)) == -1) {
            return;
        }
        AmbientService.h(context).edit().putInt("stock_rgb", a2).apply();
    }
}
