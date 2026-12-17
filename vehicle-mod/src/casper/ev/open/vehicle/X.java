package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.Parcel;
import hmgapi.hook.ModContext;

/* loaded from: classes.dex */
final class X {
    static final int a = 1;
    static final int b = 2;
    static final int c = 3;

    private X() {
    }

    static boolean a(int i, int i2, int i3, int i4) {
        if (i != a || i2 != 65) {
            if (i == c) {
                return i3 == 116 || i3 == 115;
            }
            if (i == b) {
                if (i2 == 15 || i2 == 16) {
                    return i3 == 0 || i3 == a;
                }
                if (i2 == 30 || i2 == 31) {
                    return i3 == b || i3 == c || i3 == 5 || i3 == 6 || i3 == 8;
                }
            }
            return false;
        }
        if (i3 == 5) {
            return i4 >= b && i4 <= 9;
        }
        if (i3 != 24) {
            if (i3 != 51) {
                switch (i3) {
                    case 7:
                        return i4 == 0 || i4 == a;
                    case 8:
                    case 9:
                    case 10:
                    case 11:
                        return i4 == a || i4 == 4;
                }
                return false;
            }
            return i4 == a;
        }
        return i4 == 0 || i4 == a;
    }

    static String b(int i, int i2, int i3, int i4) {
        String sb;
        String str;
        if (!a(i, i2, i3, i4)) {
            return "refused";
        }
        if (i == c) {
            return c(i3);
        }
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            IBinder iBinder = (IBinder) Entry.w(i == a ? "com.hkmc.micom.datc" : "com.hkmc.vr");
            if (iBinder == null) {
                sb = "no service";
            } else {
                obtain.writeInterfaceToken(i == a ? "com.hkmc.datc.IDATCService" : "com.hkmc.vr.IVRService");
                obtain.writeInt(i3);
                if (i == a) {
                    obtain.writeInt(i4);
                }
                iBinder.transact(i2, obtain, obtain2, 0);
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append("vehicle: control ");
                    sb2.append(i == a ? "climate" : "body");
                    sb2.append(" ");
                    sb2.append(i2);
                    sb2.append(" ");
                    sb2.append(i3);
                    if (i == a) {
                        str = " " + i4;
                    } else {
                        str = "";
                    }
                    sb2.append(str);
                    modContext.log(sb2.toString());
                }
                sb = "ok";
            }
        } catch (Throwable th) {
            sb = "err: " + th.getClass().getSimpleName();
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return sb;
    }

    static String c(int i) {
        String sb;
        Parcel obtain = Parcel.obtain();
        Parcel obtain2 = Parcel.obtain();
        try {
            IBinder iBinder = (IBinder) Entry.w("com.hkmc.micom.mode");
            if (iBinder != null) {
                String interfaceDescriptor = iBinder.getInterfaceDescriptor();
                if (interfaceDescriptor != null && interfaceDescriptor.length() > 0) {
                    obtain.writeInterfaceToken(interfaceDescriptor);
                }
                obtain.writeInt(i);
                obtain.writeInt(0);
                obtain.writeString("casper.ev.open.app");
                obtain.writeString("casper.ev.open.app.focus");
                try {
                    iBinder.transact(a, obtain, obtain2, 0);
                } catch (Throwable unused) {
                }
            }
            Intent addFlags = new Intent().addFlags(268435456);
            if (i == 116) {
                addFlags.setClassName("com.google.android.projection.sink", "com.google.android.projection.sink.ui.MainActivity");
            } else {
                addFlags.setClassName("com.daudio.app.dipo", "com.daudio.app.dipo.ui.DipoActivity");
            }
            Context context = Entry.u;
            if (context == null) {
                sb = "no context";
            } else {
                context.startActivity(addFlags);
                ModContext modContext = Entry.t;
                if (modContext != null) {
                    modContext.log("vehicle: control screen " + i);
                }
                sb = "ok";
            }
        } catch (Throwable th) {
            sb = "err: " + th.getClass().getSimpleName();
        } finally {
            obtain.recycle();
            obtain2.recycle();
        }
        return sb;
    }
}
