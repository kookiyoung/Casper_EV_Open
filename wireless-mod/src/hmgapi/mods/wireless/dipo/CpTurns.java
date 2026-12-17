package hmgapi.mods.wireless.dipo;

import android.content.Context;
import android.os.SystemClock;
import android.text.format.DateFormat;
import com.tcc.iap2.Iap2NotiMsg;
import hmgapi.hook.Car;
import hmgapi.hook.Cluster;
import hmgapi.mods.wireless.Heading;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
final class CpTurns {
    int aheadDistLogs;
    String aheadWhy;
    final Cluster cluster;
    final Context context;
    String fallbackLogged;
    int hudNext;
    String hudRoad;
    int hudType;
    String liveKey;
    boolean liveSeen;
    String nearKey;
    int nextGapM;
    final Runnable restart;
    boolean shown;
    String source;
    long sourceAt;
    final LinkedHashMap<Integer, Update> updates = new LinkedHashMap<>();
    final LinkedHashMap<Integer, LinkedHashMap<Integer, Maneuver>> maneuvers = new LinkedHashMap<>();
    int lastIcon = -1;
    int lastType = -99;
    final PhoneBarOut barOut = new PhoneBarOut();
    int nearD = -1;

    static int aheadIcon(int i, int i2, int i3, int i4) {
        if (i == 12) {
            return 112;
        }
        if (i == 1) {
            if (i4 == -120 && i3 == 0) {
                return 69;
            }
            return (!(i4 == -90 && i2 == 0 && i3 == 0) && i4 == -60 && i3 == 0) ? 71 : 70;
        }
        if (i == 2) {
            if (i4 == 60 && i3 == 0) {
                return 66;
            }
            return (!(i4 == 90 && i2 == 0 && i3 == 0) && i4 == 120 && i3 == 0) ? 68 : 67;
        }
        if (i == 3) {
            return 65;
        }
        if (i == 4) {
            return i2 == 0 ? 72 : 73;
        }
        if (i == 13 || i == 49) {
            return 71;
        }
        return (i == 14 || i == 50) ? 66 : 64;
    }

    static int icon(int i, int i2, int i3, int i4, int i5) {
        if (i == 1) {
            if (i3 == 0 && i4 == -120) {
                return 69;
            }
            if ((i2 == 0 || i2 == 1) && i3 == 0 && (i4 == -90 || i4 == 0)) {
                return 70;
            }
            if (i3 == 0 && i4 == -60) {
                return 71;
            }
            if (i3 == 0 && i4 == -45) {
                return 145;
            }
            if (i2 == 1 && i3 == 1 && i4 == -120) {
                return 200;
            }
            if (i2 == 1 && i3 == 1 && i4 == -90) {
                return 201;
            }
            return (i2 == 1 && i3 == 1 && i4 == -30) ? 203 : 0;
        }
        if (i == 2) {
            if (i3 == 0 && i4 == 60) {
                return 66;
            }
            if ((i2 == 0 || i2 == 1) && i3 == 0 && (i4 == 90 || i4 == 0)) {
                return 67;
            }
            if (i3 == 0 && i4 == 120) {
                return 68;
            }
            if (i2 == 0 && i3 == 1 && i4 == 0) {
                return 96;
            }
            if (i2 == 1 && i3 == 1 && i4 == 0) {
                return 193;
            }
            if (i2 == 1 && i3 == 1 && i4 == 90) {
                return 195;
            }
            if (i2 == 1 && i3 == 1 && i4 == 120) {
                return 196;
            }
            if (i2 == 1 && i3 == 1 && i4 == 180) {
                return 198;
            }
            return (i2 == 0 && i3 == 0 && i4 == 45) ? 144 : 0;
        }
        if (i == 3) {
            return ((i2 == 0 || i2 == 1) && i3 == 0 && i4 == 0) ? 65 : 0;
        }
        if (i == 4) {
            if (i2 == 0 && i3 == 0) {
                return 72;
            }
            return (i2 == 1 && i3 == 0) ? 73 : 0;
        }
        if (i == 5) {
            return (i2 == 0 && i3 == 0 && i4 == 0) ? 172 : 0;
        }
        if (i == 9) {
            return (i2 == 0 && i3 == 0 && i4 == 0) ? 160 : 0;
        }
        if (i == 19) {
            return (i2 == 0 && i3 == 1 && i4 == -180) ? 102 : 0;
        }
        if (i == 28) {
            return (i2 == 0 && i3 == 1 && i4 == 135) ? 100 : 0;
        }
        if (i == 29) {
            return (i2 == 0 && i3 == 1 && i4 == 90) ? 99 : 0;
        }
        if (i == 52) {
            return (i2 == 0 && i3 == 0 && i4 == 0) ? 174 : 0;
        }
        if (i == 53) {
            return (i2 == 0 && i3 == 0 && i4 == 0) ? 173 : 0;
        }
        switch (i) {
            case 11:
                return ((i2 == 0 || i2 == 1) && i3 == 0 && i4 == 0) ? 1 : 0;
            case 12:
                int i6 = (i2 == 0 && i3 == 0) ? 112 : 0;
                if (i5 == 2) {
                    return 3;
                }
                return i6;
            case 13:
                return i3 == 0 ? 71 : 0;
            case 14:
                return i3 == 0 ? 66 : 0;
            case 15:
                return (i2 == 0 && i3 == 0 && i4 == 0) ? 176 : 0;
            default:
                switch (i) {
                    case 22:
                        return (i2 == 0 && i3 == 0 && i4 == 0) ? 165 : 0;
                    case 23:
                        return (i2 == 0 && i3 == 0 && i4 == 0) ? 164 : 0;
                    case 24:
                        return (i2 == 0 && i3 == 0 && i4 == 0) ? 114 : 0;
                    case 25:
                        return (i2 == 0 && i3 == 0 && i4 == 0) ? 113 : 0;
                    default:
                        switch (i) {
                            case 31:
                                if (i2 == 0 && i3 == 1 && i4 == 0) {
                                    return 97;
                                }
                                return (i2 == 1 && i3 == 1 && i4 == 0) ? 192 : 0;
                            case 32:
                                return (i2 == 0 && i3 == 1 && i4 == -45) ? 104 : 0;
                            case 33:
                                return (i2 == 0 && i3 == 1 && i4 == -90) ? 105 : 0;
                            case 34:
                                return (i2 == 0 && i3 == 1 && i4 == -135) ? 104 : 0;
                            case 35:
                                return (i2 == 0 && i3 == 1 && i4 == -180) ? 102 : 0;
                            default:
                                switch (i) {
                                    case 47:
                                        if (i3 != 0 || i4 > -135 || i4 < -150) {
                                            return (i3 == 0 && i4 == -30) ? 71 : 0;
                                        }
                                        return 69;
                                    case 48:
                                        if (i3 == 0 && i4 == 30) {
                                            return 66;
                                        }
                                        return (i3 != 0 || i4 < 135 || i4 > 150) ? 0 : 68;
                                    case 49:
                                        return (i3 == 0 && i4 == -45) ? 71 : 0;
                                    case 50:
                                        return (i3 == 0 && i4 == 45) ? 66 : 0;
                                    default:
                                        return 0;
                                }
                        }
                }
        }
    }

    static int laneIcon(int i) {
        if (i > 180) {
            i -= 360;
        } else if (i < -180) {
            i += 360;
        }
        if (i >= 0) {
            if (i <= 22) {
                return 1;
            }
            if (i <= 67) {
                return 2;
            }
            if (i <= 112) {
                return 3;
            }
            return i <= 157 ? 4 : 5;
        }
        int i2 = -i;
        if (i2 <= 22) {
            return 1;
        }
        if (i2 <= 67) {
            return 8;
        }
        if (i2 <= 112) {
            return 7;
        }
        return i2 <= 157 ? 6 : 5;
    }

    CpTurns(Context context, Cluster cluster, Runnable runnable) {
        this.context = context;
        this.cluster = cluster;
        this.restart = runnable;
    }

    void routeGuidance(Iap2NotiMsg iap2NotiMsg) {
        if (iap2NotiMsg == null) {
            return;
        }
        sourceCheck(iap2NotiMsg);
        int[] componentIds = componentIds(iap2NotiMsg);
        if (componentIds == null) {
            for (Integer num : this.updates.keySet()) {
                Update update = this.updates.get(num);
                if (update != null) {
                    update.read(num.intValue(), iap2NotiMsg);
                }
                turn(num, update);
            }
            return;
        }
        for (int i : componentIds) {
            Integer valueOf = Integer.valueOf(i);
            Update update2 = this.updates.get(valueOf);
            if (update2 != null) {
                valueOf.getClass();
                update2.read(i, iap2NotiMsg);
            } else {
                valueOf.getClass();
                update2 = new Update(i, iap2NotiMsg);
                this.updates.put(valueOf, update2);
            }
            turn(valueOf, update2);
        }
    }

    static int[] componentIds(Iap2NotiMsg iap2NotiMsg) {
        Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg.getItemGroup();
        if (itemGroup == null) {
            return null;
        }
        int[] iArr = null;
        for (int i = 0; i < itemGroup.getItemCnt(); i++) {
            Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i);
            if (objItem == null) {
                return null;
            }
            if (objItem.getItemParamType() == 5 && objItem.getItemId() == 0 && objItem.getItemObjCount() > 0) {
                iArr = objItem.getItemIntArray();
            }
        }
        return iArr;
    }

    void maneuver(Iap2NotiMsg iap2NotiMsg) {
        int[] itemIntArray;
        if (iap2NotiMsg == null) {
            return;
        }
        Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg.getItemGroup();
        int[] iArr = null;
        int i = -1;
        if (itemGroup != null) {
            int[] iArr2 = null;
            int i2 = 0;
            while (true) {
                if (i2 >= itemGroup.getItemCnt()) {
                    iArr = iArr2;
                    break;
                }
                Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i2);
                if (objItem == null) {
                    break;
                }
                int itemId = objItem.getItemId();
                if (objItem.getItemObjCount() > 0 && ((itemId == 0 || itemId == 1) && (itemIntArray = objItem.getItemIntArray()) != null && itemIntArray.length != 0)) {
                    if (itemId == 0) {
                        iArr2 = itemIntArray;
                    } else {
                        i = itemIntArray[0];
                    }
                }
                i2++;
            }
        }
        if (i < 0) {
            return;
        }
        if (iArr == null) {
            for (Integer num : this.maneuvers.keySet()) {
                LinkedHashMap<Integer, Maneuver> linkedHashMap = this.maneuvers.get(num);
                if (linkedHashMap != null) {
                    Maneuver maneuver = linkedHashMap.get(Integer.valueOf(i));
                    if (maneuver != null) {
                        maneuver.read(i, num.intValue(), iap2NotiMsg);
                    } else {
                        linkedHashMap.put(Integer.valueOf(i), new Maneuver(i, num.intValue(), iap2NotiMsg));
                    }
                }
            }
            return;
        }
        for (int i3 : iArr) {
            LinkedHashMap<Integer, Maneuver> linkedHashMap2 = this.maneuvers.get(Integer.valueOf(i3));
            if (linkedHashMap2 != null) {
                Maneuver maneuver2 = linkedHashMap2.get(Integer.valueOf(i));
                if (maneuver2 != null) {
                    maneuver2.read(i, i3, iap2NotiMsg);
                } else {
                    linkedHashMap2.put(Integer.valueOf(i), new Maneuver(i, i3, iap2NotiMsg));
                }
            } else {
                LinkedHashMap<Integer, Maneuver> linkedHashMap3 = new LinkedHashMap<>();
                linkedHashMap3.put(Integer.valueOf(i), new Maneuver(i, i3, iap2NotiMsg));
                this.maneuvers.put(Integer.valueOf(i3), linkedHashMap3);
            }
        }
    }

    void lanes(Iap2NotiMsg iap2NotiMsg) {
        int i;
        Iap2NotiMsg.Iap2ObjGroup[] iap2ObjGroupArr = null;
        Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg == null ? null : iap2NotiMsg.getItemGroup();
        if (itemGroup == null) {
            return;
        }
        int[] iArr = new int[8];
        int[] iArr2 = new int[8];
        int[] iArr3 = new int[8];
        int[] iArr4 = new int[8];
        for (int i2 = 0; i2 < itemGroup.getItemCnt(); i2++) {
            Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i2);
            if (objItem != null && objItem.getItemParamType() == 13 && objItem.getItemId() == 2) {
                iap2ObjGroupArr = objItem.getItemGroupArray();
            }
        }
        if (iap2ObjGroupArr != null) {
            i = 0;
            for (int i3 = 0; i3 < iap2ObjGroupArr.length && i < 8; i3++) {
                int[] laneOne = laneOne(iap2ObjGroupArr[i3]);
                iArr[i] = laneOne[0];
                iArr2[i] = laneOne[1];
                iArr3[i] = laneOne[2];
                iArr4[i] = laneOne[3];
                i++;
            }
        } else {
            i = 0;
        }
        byte[] bArr = new byte[81];
        bArr[0] = -15;
        bArr[1] = (byte) i;
        for (int i4 = 0; i4 < i; i4++) {
            bArr[i4 + 3] = (byte) iArr[i4];
            int i5 = i4 * 3;
            bArr[i5 + 19] = (byte) iArr2[i4];
            bArr[i5 + 20] = (byte) iArr3[i4];
            bArr[i5 + 21] = (byte) iArr4[i4];
        }
        this.cluster.laneInfo(bArr);
    }

    static int[] laneOne(Iap2NotiMsg.Iap2ObjGroup iap2ObjGroup) {
        int itemParamType;
        int[] itemIntArray;
        int[] iArr = new int[4];
        iArr[0] = 1;
        if (iap2ObjGroup != null) {
            int[] iArr2 = null;
            int[] iArr3 = null;
            for (int i = 0; i < iap2ObjGroup.getItemCnt(); i++) {
                Iap2NotiMsg.Iap2ObjItem objItem = iap2ObjGroup.getObjItem(i);
                if (objItem != null && (((itemParamType = objItem.getItemParamType()) == 5 || itemParamType == 8) && (itemIntArray = objItem.getItemIntArray()) != null && itemIntArray.length != 0)) {
                    int itemId = objItem.getItemId();
                    if (itemId == 1) {
                        if (itemIntArray[0] == 2) {
                            iArr[0] = 2;
                        }
                    } else if (itemId == 2) {
                        iArr3 = itemIntArray;
                    } else if (itemId == 3) {
                        iArr2 = itemIntArray;
                    }
                }
            }
            if (iArr2 != null && iArr2.length > 0) {
                iArr[0] = 2;
            }
            if (iArr3 != null) {
                int i2 = 0;
                for (int i3 = 0; i3 < iArr3.length && i2 < 3; i3++) {
                    int laneIcon = laneIcon(iArr3[i3]);
                    if (laneIcon != 0) {
                        i2++;
                        iArr[i2] = laneIcon;
                    }
                }
            }
        }
        return iArr;
    }

    void disconnected() {
        reset();
        hudBlank();
        this.source = null;
    }

    void stop() {
        hudBlank();
        if (this.shown) {
            this.shown = false;
            try {
                this.barOut.send(this.context, -1, SystemClock.elapsedRealtime());
                this.cluster.destinationName(0, "");
                this.cluster.tbtInfo(8, 0, 0.0f, 0.0f, -3, 0, 15, 0, -1);
                this.cluster.tbtSubInfo(0.0f, -3, 15, 0, 0, 3, 3, 0.0f, -1, 15);
                this.cluster.crossroadName("");
                this.liveKey = null;
                Dipo.log("CarPlay TBT: route guidance ended, cluster turn-by-turn cleared");
            } catch (Throwable unused) {
            }
        }
    }

    void reset() {
        for (LinkedHashMap<Integer, Maneuver> linkedHashMap : this.maneuvers.values()) {
            if (linkedHashMap != null) {
                linkedHashMap.clear();
            }
        }
        for (Update update : this.updates.values()) {
            if (update != null) {
                update.clear();
            }
        }
    }

    void sourceCheck(Iap2NotiMsg iap2NotiMsg) {
        Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg.getItemGroup();
        if (itemGroup == null) {
            return;
        }
        for (int i = 0; i < itemGroup.getItemCnt(); i++) {
            Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i);
            if (objItem != null && objItem.getItemId() == 19 && objItem.getItemParamType() == 10 && objItem.getItemObjCount() > 0) {
                String[] itemStringArray = objItem.getItemStringArray();
                String str = (itemStringArray == null || itemStringArray.length == 0) ? null : itemStringArray[0];
                if (str != null && str.length() != 0) {
                    String str2 = this.source;
                    this.source = str;
                    long elapsedRealtime = SystemClock.elapsedRealtime();
                    if (str2 == null) {
                        this.sourceAt = elapsedRealtime;
                        return;
                    }
                    if (str2.equals(str)) {
                        return;
                    }
                    if (elapsedRealtime - this.sourceAt < 60000) {
                        Dipo.log("CarPlay: route guidance source " + str2 + " is now called " + str + " (same app, kept)");
                        return;
                    }
                    this.sourceAt = elapsedRealtime;
                    Dipo.log("CarPlay: route guidance source changed from " + str2 + " to " + str + ", clearing turn-by-turn");
                    reset();
                    hudBlank();
                    if (this.restart != null) {
                        new Thread(this.restart, "hmgapi-cp-rg-restart").start();
                        return;
                    }
                    return;
                }
            }
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:20:0x0045, code lost:
    
        if (java.lang.Float.isInfinite(r2) != false) goto L24;
     */
    /* JADX WARN: Removed duplicated region for block: B:65:0x0189  */
    /* JADX WARN: Removed duplicated region for block: B:74:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void turn(Integer num, Update update) {
        float f;
        Maneuver maneuver;
        int i;
        float f2;
        int i2;
        int icon;
        int i3;
        if (num.intValue() < 0 || update == null) {
            return;
        }
        if (update.state == 0) {
            stop();
            return;
        }
        int[] iArr = update.list == null ? null : (int[]) update.list.clone();
        if (update.nextStr != null && !update.nextStr.equals("")) {
            try {
                f = Float.parseFloat(update.nextStr);
                if (!Float.isNaN(f)) {
                }
            } catch (NumberFormatException unused) {
            }
        }
        f = 0.0f;
        if (update.state == 6) {
            this.cluster.destinationName(0, update.destination);
        }
        LinkedHashMap<Integer, Maneuver> linkedHashMap = this.maneuvers.get(num);
        if (linkedHashMap == null || iArr == null || (maneuver = linkedHashMap.get(Integer.valueOf(iArr[0]))) == null) {
            return;
        }
        int i4 = update.nextUnits;
        if (i4 == 0) {
            i = 1;
        } else if (i4 != 1) {
            i = 4;
            if (i4 != 3) {
                i = i4 != 4 ? 0 : 3;
            }
        } else {
            i = 2;
        }
        String str = num + "/" + iArr[0] + "/" + maneuver.type + "/" + maneuver.afterRoad;
        if (!str.equals(this.liveKey)) {
            this.liveKey = str;
            this.liveSeen = false;
        }
        if (update.distNext > 0 || f > 0.0f) {
            this.liveSeen = true;
        } else if (!this.liveSeen && maneuver.distance > 0) {
            int i5 = maneuver.distance;
            float[] ownDistance = ownDistance(i5, Car.distanceUnit(this.context) == 1);
            float f3 = ownDistance[0];
            int i6 = (int) ownDistance[1];
            if (!str.equals(this.fallbackLogged)) {
                this.fallbackLogged = str;
                Dipo.log("CarPlay TBT: no distance from the phone yet, the turn's own " + i5 + "m shown");
            }
            i2 = i6;
            f2 = f3;
            icon = icon(maneuver.type, maneuver.side, maneuver.junction, maneuver.exit, update.state);
            if (icon == this.lastIcon || maneuver.type != this.lastType) {
                this.lastIcon = icon;
                this.lastType = maneuver.type;
                Dipo.log("CarPlay TBT: maneuver type=" + maneuver.type + " side=" + maneuver.side + " junction=" + maneuver.junction + " exit=" + maneuver.exit + " state=" + update.state + " -> icon " + icon + " dist=" + f2);
            }
            if (maneuver.type == 11 && icon == 1) {
                hudBlank();
            }
            this.cluster.crossroadName(maneuver.afterRoad);
            if (icon != 0) {
                return;
            }
            this.shown = true;
            int nearBar = nearBar(iArr[0], maneuver, update, f2, i2);
            if (nearBar > 0) {
                this.cluster.tbtInfo(icon, 0, 0.0f, f2, 0, 0, i2, nearBar, 0);
                i3 = nearBar;
            } else {
                i3 = nearBar;
                this.cluster.tbtInfo(icon, 0, 0.0f, f2, 0, 0, i2, 0, -1);
            }
            int i7 = i2;
            this.barOut.send(this.context, i3 > 0 ? i3 : 0, SystemClock.elapsedRealtime());
            sendHud(icon, num, update);
            sendHudDist(f2, i7);
            sendTrip(update);
            sendAhead(num, update);
            return;
        }
        f2 = f;
        i2 = i;
        icon = icon(maneuver.type, maneuver.side, maneuver.junction, maneuver.exit, update.state);
        if (icon == this.lastIcon) {
        }
        this.lastIcon = icon;
        this.lastType = maneuver.type;
        Dipo.log("CarPlay TBT: maneuver type=" + maneuver.type + " side=" + maneuver.side + " junction=" + maneuver.junction + " exit=" + maneuver.exit + " state=" + update.state + " -> icon " + icon + " dist=" + f2);
        if (maneuver.type == 11) {
            hudBlank();
        }
        this.cluster.crossroadName(maneuver.afterRoad);
        if (icon != 0) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:32:0x0085  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0087  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void sendHud(int i, Integer num, Update update) {
        if (i < 64) {
            return;
        }
        this.nextGapM = 0;
        LinkedHashMap<Integer, Maneuver> linkedHashMap = this.maneuvers.get(num);
        int[] withNext = withNext(num, update);
        String str2 = "";
        int i2 = 0;
        if (linkedHashMap != null && withNext != null && withNext.length > 0) {
            Maneuver maneuver2 = linkedHashMap.get(Integer.valueOf(withNext[0]));
            if (maneuver2 != null && maneuver2.afterRoad != null) {
                str2 = maneuver2.afterRoad;
            }
            if (withNext.length > 1) {
                Maneuver maneuver = linkedHashMap.get(Integer.valueOf(withNext[1]));
                if (maneuver != null) {
                    i2 = aheadIcon(maneuver.type, maneuver.side, maneuver.junction, maneuver.exit);
                    this.nextGapM = Math.max(0, maneuver.distance);
                }
            }
        }
        if (this.hudType == i && this.hudNext == i2 && this.hudRoad != null && this.hudRoad.equals(str2)) {
            return;
        }
        try {
            byte[] bytes = str2.getBytes("UTF-16LE");
            int min = Math.min(bytes.length, 78);
            byte[] bArr = new byte[min + 5];
            bArr[0] = -14;
            bArr[1] = (byte) (i2 == 0 ? 2 : 1);
            bArr[2] = (byte) i;
            bArr[3] = (byte) i2;
            System.arraycopy(bytes, 0, bArr, 5, min);
            Dipo.log("CarPlay: hud list type " + i + " next " + i2);
            this.cluster.turnListNew(bArr);
            this.hudType = i;
            this.hudNext = i2;
            this.hudRoad = str2;
        } catch (UnsupportedEncodingException unused) {
        }
    }

    void sendHudDist(float f, int i) {
        int i2;
        int i3;
        int i4;
        int i5;
        int r7 = 0;
        if (f < 0.0f || i < 0 || i > 4) {
            return;
        }
        int i6 = (int) f;
        int i7 = i6 > 4095 ? 4095 : i6;
        if (i == 1 || i == 2) {
            i2 = (int) (((f - i7) * 10.0f) + 0.5f);
            if (i2 < 0) {
                i2 = 0;
            }
            if (i2 > 9) {
                i2 = 9;
            }
        } else {
            i2 = 0;
        }
        if (this.hudNext == 0 || (i5 = this.nextGapM) <= 0) {
            i3 = 0;
            i4 = 0;
        } else {
            float f2 = i5;
            int i8 = Car.distanceUnit(this.context) == 1 ? f2 < 161.0f ? 3 : 2 : f2 < 1000.0f ? 0 : 1;
            if (i8 == 1) {
                f2 /= 1000.0f;
            } else if (i8 == 2) {
                f2 /= 1609.0f;
            } else if (i8 == 3) {
                f2 *= 3.28084f;
            }
            int i9 = (int) f2;
            int min = Math.min(i9, 4095);
            r7 = (i8 == 1 || i8 == 2) ? Math.max(0, Math.min(9, (int) (((f2 - i9) * 10.0f) + 0.5f))) : 0;
            i4 = min;
            i3 = i8;
        }
        this.cluster.tbtSubInfo2C(i, i2, i7, i3, r7, i4, 0, 0, 0);
    }

    void hudBlank() {
        this.cluster.tbtSubInfo2C(0, 0, 0, 0, 0, 0, 0, 0, 0);
        byte[] bArr = new byte[81];
        bArr[0] = -15;
        this.cluster.laneInfo(bArr);
        this.hudType = -1;
        this.hudNext = 0;
        this.hudRoad = null;
        byte[] bArr2 = {-14};
        this.cluster.turnListNew(bArr2);
        this.cluster.turnListNew(bArr2);
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x0067  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x009c  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x00be A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:37:0x00d3  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x00d8  */
    /* JADX WARN: Removed duplicated region for block: B:42:0x00e0  */
    /* JADX WARN: Removed duplicated region for block: B:45:0x00e9  */
    /* JADX WARN: Removed duplicated region for block: B:48:0x00ec  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x00e3  */
    /* JADX WARN: Removed duplicated region for block: B:50:0x00da  */
    /* JADX WARN: Removed duplicated region for block: B:51:0x00d5  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x00b8  */
    /* JADX WARN: Removed duplicated region for block: B:54:0x0083  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void sendTrip(Update update) {
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i7 = update.distLeft;
        int i8 = update.distLeftUnits;
        int i9 = 2;
        if (i7 > 0) {
            int distanceUnit = Car.distanceUnit(this.context);
            if (distanceUnit == 0) {
                i8 = i7 < 1000 ? 2 : 0;
            } else if (distanceUnit == 1) {
                i8 = i7 < 161 ? 4 : 1;
            }
            if (i8 == 0) {
                i = i7 / 1000;
                i2 = (i7 % 1000) / 100;
                i3 = 1;
            } else if (i8 == 1) {
                int i10 = (i7 * 10) / 1609;
                i2 = i10 % 10;
                i = i10 / 10;
                i3 = 2;
            } else if (i8 == 2) {
                i = i7;
                i2 = 0;
                i3 = 0;
            } else if (i8 == 3) {
                i = (i7 * 1094) / 1000;
                i2 = 0;
                i3 = 4;
            } else if (i8 == 4) {
                i = (i7 * 3281) / 1000;
                i2 = 0;
                i3 = 3;
            } else if (i7 >= 1000) {
                i = i7 / 1000;
                i2 = (i7 % 1000) / 100;
                i3 = 1;
            } else {
                i = i7;
                i2 = 0;
                i3 = 0;
            }
        }
        long j = update.eta;
        Calendar calendar;
        if (j < 500000000) {
            long j2 = update.timeLeft;
            if (j2 <= 0 || j2 > 604800) {
                calendar = null;
            } else {
                calendar = Calendar.getInstance();
                calendar.add(13, (int) j2);
            }
        } else {
            if (j < 1500000000) {
                j += 978307200;
            }
            calendar = Calendar.getInstance();
            calendar.setTimeInMillis(j * 1000);
        }
        int i4;
        int i5;
        int i6;
        if (calendar != null) {
            i4 = calendar.get(11);
            i5 = calendar.get(12);
            Context context = this.context;
            if (context != null && !DateFormat.is24HourFormat(context)) {
                i9 = 1;
            }
            i6 = 1;
        } else {
            i9 = -1;
            i4 = -1;
            i5 = -1;
            i6 = -1;
        }
        if (i7 > 0 || i6 >= 0) {
            float f = Heading.get(this.context);
            this.cluster.tbtSubInfo(i + (i2 / 10.0f), i7 > 0 ? 0 : -1, i3, i4, i5, i6, i6 < 0 ? -1 : i9, f >= 0.0f ? f : 0.0f, f >= 0.0f ? 0 : -1, 0);
        }
    }

    int nearBar(int i, Maneuver maneuver, Update update, float f, int i2) {
        float f2;
        int i3;
        if (update.distNext > 0) {
            i3 = update.distNext;
        } else {
            if (i2 == 1) {
                f *= 1000.0f;
            } else if (i2 == 2) {
                f *= 1609.0f;
            } else if (i2 == 3) {
                f /= 3.28084f;
            } else if (i2 == 4) {
                f *= 0.9144f;
            }
            i3 = (int) f;
        }
        if (i3 <= 0) {
            return 0;
        }
        String str = i + "/" + maneuver.type + "/" + maneuver.afterRoad;
        int i4 = (maneuver.type == 8 || maneuver.type == 22 || maneuver.type == 23 || maneuver.type == 51 || maneuver.type == 52 || maneuver.type == 53) ? 1050 : 350;
        if (!str.equals(this.nearKey)) {
            this.nearKey = str;
            this.nearD = Math.max(30, Math.min(i4, i3));
        }
        int i5 = this.nearD;
        if (i3 > i5) {
            return 0;
        }
        int i6 = (int) ((i3 * 10) / i5);
        int i7 = i6 >= 1 ? i6 : 1;
        if (i7 > 9) {
            i7 = 9;
        }
        return i7 * 10;
    }

    static float[] ownDistance(int i, boolean z) {
        return z ? i < 161 ? new float[]{i * 3.28084f, 3.0f} : new float[]{i / 1609.0f, 2.0f} : i >= 1000 ? new float[]{i / 1000.0f, 1.0f} : new float[]{i, 0.0f};
    }

    int[] withNext(Integer num, Update update) {
        Maneuver maneuver;
        int[] iArr = update == null ? null : update.list;
        if (num != null && iArr != null && iArr.length != 0) {
            LinkedHashMap<Integer, Maneuver> linkedHashMap = this.maneuvers.get(num);
            if (linkedHashMap != null) {
                ArrayList arrayList = new ArrayList();
                for (int i : iArr) {
                    arrayList.add(Integer.valueOf(i));
                }
                int i2 = iArr[iArr.length - 1];
                Maneuver maneuver2 = linkedHashMap.get(Integer.valueOf(iArr[0]));
                if (maneuver2 == null || maneuver2.type != 12) {
                    int i3 = 0;
                    for (Integer num2 : linkedHashMap.keySet()) {
                        if (num2 != null && num2.intValue() + 1 > i3) {
                            i3 = num2.intValue() + 1;
                        }
                    }
                    int min = update.count > 0 ? Math.min(4, update.count) : 4;
                    while (arrayList.size() < min && i3 > 0) {
                        i2 = (i2 + 1) % i3;
                        if (arrayList.contains(Integer.valueOf(i2)) || (maneuver = linkedHashMap.get(Integer.valueOf(i2))) == null || (maneuver2 != null && maneuver.at < maneuver2.at - 5000)) {
                            break;
                        }
                        arrayList.add(Integer.valueOf(i2));
                        if (maneuver.type == 12) {
                            break;
                        }
                    }
                    if (arrayList.size() != iArr.length) {
                        int size = arrayList.size();
                        int[] iArr2 = new int[size];
                        for (int i4 = 0; i4 < size; i4++) {
                            iArr2[i4] = ((Integer) arrayList.get(i4)).intValue();
                        }
                        return iArr2;
                    }
                }
            }
        }
        return iArr;
    }

    void aheadLog(String str) {
        if (str.equals(this.aheadWhy)) {
            return;
        }
        this.aheadWhy = str;
        Bridge.log("CarPlay TBT ahead: " + str);
    }

    /* JADX WARN: Removed duplicated region for block: B:57:0x0146  */
    /* JADX WARN: Removed duplicated region for block: B:60:0x014e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    void sendAhead(Integer num, Update update) {
        int i;
        int i2;
        String sb;
        int[] withNext = withNext(num, update);
        if (num == null || withNext == null || withNext.length <= 1) {
            LinkedHashMap<Integer, Maneuver> linkedHashMap = num == null ? null : this.maneuvers.get(num);
            StringBuilder sb2 = new StringBuilder("maneuver list ");
            sb2.append(withNext == null ? "none" : Arrays.toString(withNext));
            sb2.append(", count ");
            sb2.append(update == null ? -1 : update.count);
            sb2.append(", known maneuvers ");
            sb2.append(linkedHashMap != null ? linkedHashMap.keySet().toString() : "none");
            aheadLog(sb2.toString());
            return;
        }
        LinkedHashMap<Integer, Maneuver> linkedHashMap2 = this.maneuvers.get(num);
        if (linkedHashMap2 == null) {
            aheadLog("no maneuvers for component " + num);
            return;
        }
        StringBuilder sb3 = new StringBuilder();
        int i3 = 1;
        int i4 = 0;
        while (true) {
            if (i3 >= withNext.length || i4 >= 3) {
                break;
            }
            Maneuver maneuver = linkedHashMap2.get(Integer.valueOf(withNext[i3]));
            sb3.append(' ');
            sb3.append(withNext[i3]);
            if (maneuver == null) {
                sb = ":?";
            } else {
                StringBuilder sb4 = new StringBuilder();
                sb4.append(maneuver.distance > 0 ? ":d" : ":0");
                sb4.append("/");
                sb4.append(maneuver.type);
                sb = sb4.toString();
            }
            sb3.append(sb);
            if (maneuver != null && maneuver.distance > 0) {
                i4++;
            }
            i3++;
        }
        aheadLog("list " + withNext.length + "," + ((Object) sb3) + " -> " + i4 + " ahead");
        if (i4 == 0) {
            return;
        }
        int distanceUnit = Car.distanceUnit(this.context);
        Cluster.Turn[] turnArr = new Cluster.Turn[i4];
        if (update.distNext > 0) {
            int i5 = update.distNext;
        }
        StringBuilder sb5 = new StringBuilder();
        int i6 = 1;
        int i7 = 0;
        for (i = 3; i6 < withNext.length && i7 < i; i = 3) {
            Maneuver maneuver2 = linkedHashMap2.get(Integer.valueOf(withNext[i6]));
            if (maneuver2 != null && maneuver2.distance > 0 && i7 < i4) {
                Cluster.Turn turn = new Cluster.Turn();
                turn.type = aheadIcon(maneuver2.type, maneuver2.side, maneuver2.junction, maneuver2.exit);
                turn.direction = 0;
                turn.traffic = 0;
                int i8 = i7 + 1;
                turn.no = i8;
                turn.name = maneuver2.afterRoad == null ? "" : maneuver2.afterRoad;
                turn.exitNumber = "";
                int i9 = maneuver2.distance;
                int i10 = maneuver2.distance;
                sb5.append(' ');
                sb5.append(maneuver2.distance);
                sb5.append("->");
                sb5.append(i10);
                float f = i10;
                if (distanceUnit == 0) {
                    if (i10 >= 1000) {
                        f /= 1000.0f;
                        i2 = 1;
                        if (f < 0.0f) {
                            f = 0.0f;
                        }
                        if (f > 65535.0f) {
                            f = 65535.0f;
                        }
                        turn.distance = f;
                        turn.unit = i2;
                        turnArr[i7] = turn;
                        i7 = i8;
                    }
                    i2 = 0;
                    if (f < 0.0f) {
                    }
                    if (f > 65535.0f) {
                    }
                    turn.distance = f;
                    turn.unit = i2;
                    turnArr[i7] = turn;
                    i7 = i8;
                } else {
                    if (distanceUnit == 1) {
                        if (i10 < 161) {
                            f *= 3.28084f;
                            i2 = 3;
                        } else {
                            f /= 1609.0f;
                            i2 = 2;
                        }
                        if (f < 0.0f) {
                        }
                        if (f > 65535.0f) {
                        }
                        turn.distance = f;
                        turn.unit = i2;
                        turnArr[i7] = turn;
                        i7 = i8;
                    }
                    i2 = 0;
                    if (f < 0.0f) {
                    }
                    if (f > 65535.0f) {
                    }
                    turn.distance = f;
                    turn.unit = i2;
                    turnArr[i7] = turn;
                    i7 = i8;
                }
            }
            i6++;
        }
        if (i7 > 0) {
            this.cluster.turnList(turnArr);
        }
        int i11 = this.aheadDistLogs + 1;
        this.aheadDistLogs = i11;
        if (i11 % 30 == 1) {
            Dipo.log("CarPlay TBT ahead distances: now " + update.distNext + "m" + ((Object) sb5));
        }
    }

    static final class Update {
        int count;
        String destination;
        int distLeft;
        String distLeftStr;
        int distLeftUnits;
        int distNext;
        long eta;
        int laneCount;
        int laneIndex;
        boolean lanesShown;
        int[] list;
        int maneuverState;
        String nextStr;
        int nextUnits;
        String road;
        String sourceName;
        int state;
        boolean supports;
        long timeLeft;
        boolean visible;

        Update(int i, Iap2NotiMsg iap2NotiMsg) {
            if (iap2NotiMsg == null || i <= 0) {
                return;
            }
            clear();
            read(i, iap2NotiMsg);
        }

        void clear() {
            this.state = 0;
            this.maneuverState = 1;
            this.road = "";
            this.destination = "";
            this.eta = 0L;
            this.timeLeft = 0L;
            this.distLeft = 0;
            this.distLeftStr = "";
            this.distLeftUnits = 0;
            this.distNext = 0;
            this.nextStr = "";
            this.nextUnits = 0;
            this.list = null;
            this.count = 0;
            this.visible = false;
            this.laneIndex = 0;
            this.laneCount = 0;
            this.lanesShown = false;
            this.sourceName = "";
            this.supports = false;
        }

        void read(int i, Iap2NotiMsg iap2NotiMsg) {
            Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg == null ? null : iap2NotiMsg.getItemGroup();
            if (itemGroup == null) {
                return;
            }
            for (int i2 = 0; i2 < itemGroup.getItemCnt(); i2++) {
                Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i2);
                int itemId = objItem.getItemId();
                int itemObjCount = objItem.getItemObjCount();
                switch (objItem.getItemParamType()) {
                    case 1:
                    case 5:
                        int[] itemIntArray = itemObjCount > 0 ? objItem.getItemIntArray() : null;
                        switch (itemId) {
                            case 13:
                                if (itemIntArray != null) {
                                    this.list = new int[itemObjCount];
                                    for (int i3 = 0; i3 < itemObjCount; i3++) {
                                        this.list[i3] = itemIntArray[i3];
                                    }
                                    break;
                                } else {
                                    this.list = null;
                                    break;
                                }
                            case 14:
                                this.count = itemIntArray != null ? itemIntArray[0] : 0;
                                break;
                            case 16:
                                this.laneIndex = itemIntArray != null ? itemIntArray[0] : 0;
                                break;
                            case 17:
                                this.laneCount = itemIntArray != null ? itemIntArray[0] : 0;
                                break;
                        }
                    case 2:
                    case 6:
                        int[] itemIntArray2 = itemObjCount > 0 ? objItem.getItemIntArray() : null;
                        if (itemIntArray2 != null) {
                            if (itemId == 7) {
                                this.distLeft = itemIntArray2[0];
                                break;
                            } else if (itemId == 10) {
                                this.distNext = itemIntArray2[0];
                                break;
                            } else {
                                break;
                            }
                        } else {
                            break;
                        }
                    case 3:
                    case 7:
                        long[] itemLongArray = itemObjCount > 0 ? objItem.getItemLongArray() : null;
                        if (itemLongArray != null) {
                            if (itemId == 5) {
                                this.eta = itemLongArray[0];
                                break;
                            } else if (itemId == 6) {
                                this.timeLeft = itemLongArray[0];
                                break;
                            } else {
                                break;
                            }
                        } else {
                            break;
                        }
                    case 8:
                        int[] itemIntArray3 = objItem.getItemIntArray();
                        if (itemIntArray3 != null) {
                            if (itemId != 1) {
                                if (itemId != 2) {
                                    if (itemId != 9) {
                                        if (itemId != 12) {
                                            break;
                                        } else {
                                            this.nextUnits = itemIntArray3[0];
                                            break;
                                        }
                                    } else {
                                        this.distLeftUnits = itemIntArray3[0];
                                        break;
                                    }
                                } else {
                                    this.maneuverState = itemIntArray3[0];
                                    break;
                                }
                            } else {
                                this.state = itemIntArray3[0];
                                break;
                            }
                        } else {
                            break;
                        }
                    case 9:
                        int[] itemIntArray4 = itemObjCount > 0 ? objItem.getItemIntArray() : null;
                        if (itemIntArray4 != null) {
                            if (itemId == 15) {
                                this.visible = itemIntArray4[0] != 0;
                                break;
                            } else if (itemId == 18) {
                                this.lanesShown = itemIntArray4[0] != 0;
                                break;
                            } else if (itemId != 20) {
                                break;
                            } else {
                                this.supports = itemIntArray4[0] != 0;
                                break;
                            }
                        } else {
                            break;
                        }
                    case 10:
                        String[] itemStringArray = itemObjCount > 0 ? objItem.getItemStringArray() : null;
                        if (itemStringArray != null) {
                            if (itemId != 3) {
                                if (itemId != 4) {
                                    if (itemId != 8) {
                                        if (itemId != 11) {
                                            if (itemId != 19) {
                                                break;
                                            } else {
                                                this.sourceName = itemStringArray[0];
                                                break;
                                            }
                                        } else {
                                            this.nextStr = itemStringArray[0];
                                            break;
                                        }
                                    } else {
                                        this.distLeftStr = itemStringArray[0];
                                        break;
                                    }
                                } else {
                                    this.destination = itemStringArray[0];
                                    break;
                                }
                            } else {
                                this.road = itemStringArray[0];
                                break;
                            }
                        } else {
                            break;
                        }
                }
            }
        }
    }

    static final class Maneuver {
        String afterRoad;
        int[] angles;
        long at;
        String description;
        String distStr;
        int distUnits;
        int distance;
        int exit;
        int index;
        int junction;
        int linkedLane;
        int side;
        int type;

        Maneuver(int i, int i2, Iap2NotiMsg iap2NotiMsg) {
            if (iap2NotiMsg == null) {
                return;
            }
            clear();
            read(i, i2, iap2NotiMsg);
        }

        void clear() {
            this.index = -1;
            this.description = "";
            this.type = 0;
            this.afterRoad = "";
            this.distance = 0;
            this.distStr = "";
            this.distUnits = 2;
            this.side = 0;
            this.junction = 0;
            this.angles = null;
            this.exit = 0;
            this.linkedLane = 0;
        }

        void read(int i, int i2, Iap2NotiMsg iap2NotiMsg) {
            int[] itemIntArray;
            Iap2NotiMsg.Iap2ObjGroup itemGroup = iap2NotiMsg.getItemGroup();
            this.index = i;
            this.at = SystemClock.elapsedRealtime();
            this.exit = 0;
            for (int i3 = 0; i3 < itemGroup.getItemCnt(); i3++) {
                Iap2NotiMsg.Iap2ObjItem objItem = itemGroup.getObjItem(i3);
                int itemId = objItem.getItemId();
                int itemObjCount = objItem.getItemObjCount();
                int itemParamType = objItem.getItemParamType();
                if (itemParamType == 1) {
                    int[] itemIntArray2 = itemObjCount > 0 ? objItem.getItemIntArray() : null;
                    if (itemId == 10) {
                        if (itemIntArray2 != null) {
                            this.angles = new int[itemObjCount];
                            for (int i4 = 0; i4 < itemObjCount; i4++) {
                                this.angles[i4] = itemIntArray2[i4];
                            }
                        } else {
                            this.angles = null;
                        }
                    } else if (itemId == 11 && itemIntArray2 != null) {
                        this.exit = itemIntArray2[0];
                    }
                } else if (itemParamType == 8) {
                    itemIntArray = itemObjCount > 0 ? objItem.getItemIntArray() : null;
                    if (itemIntArray != null) {
                        if (itemId == 3) {
                            this.type = itemIntArray[0];
                        } else if (itemId == 7) {
                            this.distUnits = itemIntArray[0];
                        } else if (itemId == 8) {
                            this.side = itemIntArray[0];
                        } else if (itemId == 9) {
                            this.junction = itemIntArray[0];
                        }
                    }
                } else if (itemParamType == 10) {
                    String[] itemStringArray = objItem.getItemStringArray();
                    if (itemStringArray != null) {
                        if (itemId == 2) {
                            this.description = itemStringArray[0];
                        } else if (itemId == 4) {
                            this.afterRoad = itemStringArray[0];
                        } else if (itemId == 6) {
                            this.distStr = itemStringArray[0];
                        }
                    }
                } else if (itemParamType == 5) {
                    int[] itemIntArray3 = objItem.getItemIntArray();
                    if (itemId == 12 && itemIntArray3 != null) {
                        this.linkedLane = itemIntArray3[0];
                    }
                } else if (itemParamType == 6) {
                    itemIntArray = itemObjCount > 0 ? objItem.getItemIntArray() : null;
                    if (itemId == 5 && itemIntArray != null) {
                        this.distance = itemIntArray[0];
                    }
                }
            }
        }
    }
}
