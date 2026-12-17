package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Iterator;
import java.util.Locale;

/* loaded from: classes.dex */
final class W {
    static final String a = "persist.sys.evl.cpmusic";
    static final String b = "persist.sys.evl.cpscreen";
    static final String c = "com.hkmc.intent.action.ACTION_ACC_STATUS_CHANGED";
    static boolean d = false;
    static volatile boolean e = true;

    private W() {
    }

    static int a(Intent intent) {
        Bundle extras = null;
        try {
            extras = intent.getExtras();
        } catch (Throwable unused) {
        }
        if (extras == null) {
            return -1;
        }
        for (String str : extras.keySet()) {
            Object obj = extras.get(str);
            if ((obj instanceof Integer) && str.toLowerCase(Locale.US).contains("acc")) {
                return ((Integer) obj).intValue();
            }
        }
        Iterator<String> it = extras.keySet().iterator();
        while (it.hasNext()) {
            Object obj2 = extras.get(it.next());
            if (obj2 instanceof Integer) {
                return ((Integer) obj2).intValue();
            }
        }
        return -1;
    }

    static void b(Context context) throws Exception {
        if (d || context == null) {
            return;
        }
        d = true;
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        File file = new File(context.getFilesDir(), "Audio");
        String b2 = C0022l.b(a);
        String c2 = c(file);
        if (("T".equals(b2) || "F".equals(b2)) && !b2.equals(c2)) {
            Q.c("vehicle: CarPlay last audio put back to " + b2 + " (file had " + c2 + " from the switch-off, written " + d(file, b2) + ")");
        } else {
            Q.c("vehicle: CarPlay last audio " + c2 + " (kept " + b2 + ")");
        }
        File file2 = new File(context.getFilesDir(), "Screen");
        String b3 = C0022l.b(b);
        if (("T".equals(b3) || "F".equals(b3)) && !b3.equals(c(file2))) {
            d(file2, b3);
        }
        C0022l.f("sys.evl.acc", "1");
        context.registerReceiver(new V(file, file2), new IntentFilter(c));
    }

    static String c(File file) {
        FileInputStream fileInputStream;
        String str = null;
        try {
            fileInputStream = new FileInputStream(file);
            try {
                int read = fileInputStream.read();
                if (read == 84) {
                    str = "T";
                } else if (read == 70) {
                    str = "F";
                }
                try {
                    fileInputStream.close();
                } catch (Throwable unused) {
                }
                return str;
            } catch (Throwable unused2) {
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (Throwable unused3) {
                    }
                }
                return null;
            }
        } catch (Throwable unused4) {
            return null;
        }
    }

    static boolean d(File file, String str) {
        FileOutputStream fileOutputStream = null;
        try {
            FileOutputStream fileOutputStream2 = new FileOutputStream(file, false);
            try {
                fileOutputStream2.write(str.getBytes("US-ASCII"));
                fileOutputStream2.flush();
                try {
                    fileOutputStream2.close();
                } catch (Throwable unused) {
                }
                return true;
            } catch (Throwable unused2) {
                fileOutputStream = fileOutputStream2;
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable unused3) {
                    }
                }
                return false;
            }
        } catch (Throwable unused4) {
            return false;
        }
    }
}
