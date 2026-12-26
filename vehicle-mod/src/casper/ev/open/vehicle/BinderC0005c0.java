package casper.ev.open.vehicle;

import android.os.Binder;
import android.os.Parcel;

/* renamed from: casper.ev.open.vehicle.c0, reason: case insensitive filesystem */
/* loaded from: classes.dex */
final class BinderC0005c0 extends Binder {
    BinderC0005c0() {
        attachInterface(null, "casper.ev.open.vehicle.IVehicle");
    }

    @Override // android.os.Binder
    protected boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) {
        long clearCallingIdentity;
        String sb;
        if (i != 1 && i != 2 && i != 3 && i != 4 && i != 5 && i != 6 && i != 7 && i != 8 && i != 9 && i != 10 && i != 11 && i != 12 && i != 13 && i != 14 && i != 15) {
            try {
                return super.onTransact(i, parcel, parcel2, i2);
            } catch (Throwable unused) {
                return false;
            }
        }
        if (!Entry.a(Binder.getCallingUid())) {
            parcel2.writeString("refused");
            return true;
        }
        if (i == 15) {
            try {
                parcel.enforceInterface("casper.ev.open.vehicle.IVehicle");
                String pkg = parcel.readString();
                android.hardware.usb.UsbDevice dev = android.hardware.usb.UsbDevice.CREATOR.createFromParcel(parcel);
                int callingUid = Binder.getCallingUid();
                // Strict gate: ONLY allow granting permission to S9 HUD pure-ACM gadget (1d6b:0104).
                // Built-in modem (1d74:*) and all other USB devices are always refused.
                if (dev == null || dev.getVendorId() != 0x1D6B || dev.getProductId() != 0x0104) {
                    parcel2.writeString("refused:vidpid");
                    return true;
                }
                clearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    Object usbBinder = Class.forName("android.os.ServiceManager")
                            .getMethod("getService", String.class)
                            .invoke(null, "usb");
                    if (usbBinder == null) {
                        parcel2.writeString("err:no_usb_service");
                        return true;
                    }
                    Object iUsb = Class.forName("android.hardware.usb.IUsbManager$Stub")
                            .getMethod("asInterface", android.os.IBinder.class)
                            .invoke(null, usbBinder);
                    if (iUsb == null) {
                        parcel2.writeString("err:no_iusb");
                        return true;
                    }
                    java.lang.reflect.Method grant = iUsb.getClass().getMethod(
                            "grantDevicePermission", android.hardware.usb.UsbDevice.class, int.class);
                    grant.invoke(iUsb, dev, Integer.valueOf(callingUid));
                    if (pkg != null && pkg.length() > 0) {
                        int userId = callingUid / 100000;
                        try {
                            java.lang.reflect.Method setPkg3 = iUsb.getClass().getMethod(
                                    "setDevicePackage", android.hardware.usb.UsbDevice.class, String.class, int.class);
                            setPkg3.invoke(iUsb, dev, pkg, Integer.valueOf(userId));
                        } catch (NoSuchMethodException nsme) {
                            try {
                                java.lang.reflect.Method setPkg2 = iUsb.getClass().getMethod(
                                        "setDevicePackage", android.hardware.usb.UsbDevice.class, String.class);
                                setPkg2.invoke(iUsb, dev, pkg);
                            } catch (Throwable ignored2) {
                            }
                        } catch (Throwable ignoredSet) {
                        }
                    }
                    parcel2.writeString("ok");
                } finally {
                    Binder.restoreCallingIdentity(clearCallingIdentity);
                }
                return true;
            } catch (Throwable t) {
                parcel2.writeString("err:" + t.getClass().getSimpleName());
                return true;
            }
        }
        if (i == 4) {
            C0013g0.d();
            parcel2.writeString("ok");
            return true;
        }
        if (i == 7) {
            try {
                parcel.enforceInterface("casper.ev.open.vehicle.IVehicle");
                int readInt = parcel.readInt();
                int readInt2 = parcel.readInt();
                int readInt3 = parcel.readInt();
                int readInt4 = parcel.readInt();
                clearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    parcel2.writeString(X.b(readInt, readInt2, readInt3, readInt4));
                    return true;
                } finally {
                }
            } catch (Throwable unused2) {
                parcel2.writeString("bad token");
                return true;
            }
        }
        if (i == 10) {
            try {
                int op = parcel.readInt();
                int val = parcel.readInt();
                clearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    parcel2.writeString(Entry.setAmbient(op, val));
                } finally {
                    Binder.restoreCallingIdentity(clearCallingIdentity);
                }
                return true;
            } catch (Throwable unusedAmb) {
                parcel2.writeString("err");
                return true;
            }
        }
        if (i == 14) {
            try {
                String query = parcel.readString();
                boolean toast = parcel.readInt() != 0;
                clearCallingIdentity = Binder.clearCallingIdentity();
                try {
                    String label = VoiceClimate.handleVoiceText(Entry.u, query, toast);
                    parcel2.writeString(label != null ? ("ok:" + label) : "unmatched");
                } finally {
                    Binder.restoreCallingIdentity(clearCallingIdentity);
                }
                return true;
            } catch (Throwable unusedVc) {
                parcel2.writeString("err");
                return true;
            }
        }
        if (i != 8) {
            clearCallingIdentity = Binder.clearCallingIdentity();
            try {
                sb = i == 1 ? Entry.x() : i == 2 ? Entry.b() : i == 5 ? u0.c() : i == 6 ? u0.d() : i == 9 ? Entry.xFast() : i == 11 ? Entry.xHud() : i == 12 ? Entry.xCanProbe() : i == 13 ? Entry.xClusterSpeed() : Entry.r();
            } catch (Throwable th) {
                sb = "error: " + th.getClass().getSimpleName();
            } finally {
                Binder.restoreCallingIdentity(clearCallingIdentity);
            }
            parcel2.writeString(sb);
            return true;
        }
        try {
            parcel.enforceInterface("casper.ev.open.vehicle.IVehicle");
            int readInt5 = parcel.readInt();
            int max = Math.max(0, Math.min(parcel.readInt(), 6));
            byte[] bArr = new byte[max];
            for (int i3 = 0; i3 < max; i3++) {
                bArr[i3] = (byte) parcel.readInt();
            }
            clearCallingIdentity = Binder.clearCallingIdentity();
            try {
                parcel2.writeString(Entry.f(readInt5, bArr));
            } finally {
                Binder.restoreCallingIdentity(clearCallingIdentity);
            }
            return true;
        } catch (Throwable unused3) {
            parcel2.writeString("bad token");
            return true;
        }
    }
}
