package casper.ev.open.vehicle;

import hmgapi.hook.ModContext;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

/* renamed from: casper.ev.open.vehicle.q, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class C0032q {
    static final File a = new File("/securedata/com.android.bluetooth");
    static final byte[] b = "bt_dev_bonded_list".getBytes();
    static boolean c;

    private C0032q() {
    }

    static void a() {
        for (File file : b()) {
            String name = file.getName();
            if (name.startsWith("btcm_device_data") && name.endsWith(".xml")) {
                try {
                    byte[] d = d(file);
                    if (g(d)) {
                        File file2 = new File(a, "evl_" + name);
                        byte[] d2 = d(file2);
                        if (d2 == null || !Arrays.equals(d2, d)) {
                            h(file2, d);
                        }
                    }
                } catch (Throwable unused) {
                }
            }
        }
    }

    static File[] b() {
        File[] listFiles = a.listFiles();
        return listFiles == null ? new File[0] : listFiles;
    }

    static void c(String str) {
        try {
            ModContext modContext = Entry.t;
            if (modContext != null) {
                modContext.log(str);
            }
        } catch (Throwable unused) {
        }
    }

    static byte[] d(File file) {
        FileInputStream fileInputStream;
        if (file != null && file.isFile()) {
            try {
                fileInputStream = new FileInputStream(file);
                try {
                    int length = (int) file.length();
                    byte[] bArr = new byte[length];
                    int i = 0;
                    while (i < length) {
                        int read = fileInputStream.read(bArr, i, length - i);
                        if (read < 0) {
                            break;
                        }
                        i += read;
                    }
                    byte[] bArr2 = i == length ? bArr : null;
                    try {
                        fileInputStream.close();
                    } catch (Throwable unused) {
                    }
                    return bArr2;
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
                fileInputStream = null;
            }
        }
        return null;
    }

    static void e() {
        for (File file : b()) {
            String name = file.getName();
            if (name.startsWith("btcm_device_data") && name.endsWith(".xml")) {
                try {
                    byte[] d = d(file);
                    if (!g(d)) {
                        byte[] d2 = d(new File(a, "evl_" + name));
                        if (g(d2)) {
                            h(file, d2);
                            StringBuilder sb = new StringBuilder();
                            sb.append("vehicle: Bluetooth device data ");
                            sb.append(name);
                            sb.append(" had lost its device list (");
                            sb.append(d == null ? 0 : d.length);
                            sb.append(" bytes), put back from the copy (");
                            sb.append(d2.length);
                            sb.append(" bytes)");
                            c(sb.toString());
                        } else {
                            c("vehicle: Bluetooth device data " + name + " has no device list and no copy to put back");
                        }
                    }
                } catch (Throwable th) {
                    c("vehicle: Bluetooth device data check " + name + ": " + th);
                }
            }
        }
    }

    static void f() {
        if (c) {
            return;
        }
        c = true;
        e();
        Thread thread = new Thread(new RunnableC0030p(), "evl-bt-data");
        thread.setDaemon(true);
        thread.start();
    }

    /* JADX WARN: Code restructure failed: missing block: B:15:0x001f, code lost:
    
        r1 = r1 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    static boolean g(byte[] bArr) {
        if (bArr != null && bArr.length >= 40) {
            int i = 0;
            while (b.length + i <= bArr.length) {
                int i2 = 0;
                while (true) {
                    byte[] bArr2 = b;
                    if (i2 >= bArr2.length) {
                        return true;
                    }
                    if (bArr[i + i2] != bArr2[i2]) {
                        break;
                    }
                    i2++;
                }
                i++;
            }
        }
        return false;
    }

    static void h(File file, byte[] bArr) throws Exception {
        File file2 = new File(file.getPath() + ".evltmp");
        FileOutputStream fileOutputStream = new FileOutputStream(file2);
        try {
            fileOutputStream.write(bArr);
            fileOutputStream.getFD().sync();
            fileOutputStream.close();
            if (file2.renameTo(file)) {
                return;
            }
            file2.delete();
            throw new IOException("rename " + file);
        } catch (Throwable th) {
            fileOutputStream.close();
            throw th;
        }
    }
}
