package hmgapi.mods.wireless;

/* loaded from: classes.dex */
final class StockTbt {
    static final int ARRIVED = 3;
    static final int ARRIVE_M = 30;
    static final int D_EXPRESSWAY = 1050;
    static final int D_GENERAL = 350;
    static final int D_MIN = 30;
    static final long LANES_FRESH_MS = 500;
    static final int NEAR_OVERPASS_L = 44;
    static final int NEAR_ROUNDABOUT_R = 32;
    static final int NEAR_TURN = 13;
    static final int NEAR_UNDERPASS = 46;
    static final int NO_ICON = 8;
    static final int SIDE_LEFT = 1;
    static final int SIDE_NONE = 0;
    static final int SIDE_RIGHT = 2;
    static final int STRAIGHT = 65;
    static final int TOLL = 178;
    static final String[] UNDERPASS_WORDS = {"지하차도", "지하도로"};
    static final String[] OVERPASS_WORDS = {"고가차도", "고가도로"};
    static final String[] FACILITY_NOT_WORDS = {"옆길", "측도", "아래", "밑", "하부", "진입하지", "하지 마", "금지", "지나", "나와", "통과 후", "방면", "사거리", "삼거리", "오거리", "교차로", "입구", "앞"};
    static final String[] TOLL_WORDS = {"톨게이트", "요금소"};
    static final String[] TOLL_NOT_WORDS = {"지나", "통과 후", "방면", "입구", "앞", "옆길"};
    static final String[] REST_WORDS = {"휴게소", "졸음쉼터"};

    static boolean arriving(int i) {
        return i >= 0 && i <= 30;
    }

    static boolean clearLanes(boolean z, long j) {
        return z && j > LANES_FRESH_MS;
    }

    static int destination(int i, boolean z) {
        if (z) {
            return ARRIVED;
        }
        if (i == SIDE_RIGHT) {
            return 113;
        }
        if (i == SIDE_LEFT) {
            return 114;
        }
        return STRAIGHT;
    }

    static int forkFar(boolean z) {
        return z ? 71 : 66;
    }

    static int onRampFar(int i) {
        if (i == SIDE_RIGHT) {
            return 161;
        }
        return i == SIDE_LEFT ? 162 : 160;
    }

    static int roundaboutExitFar() {
        return 66;
    }

    static int slotOf(int i) {
        return i <= 7 ? i * ARRIVED : (i + SIDE_LEFT) * ARRIVED;
    }

    private StockTbt() {
    }

    static int dynamicD(int i, int i2) {
        return Math.max(30, Math.min(i, i2));
    }

    static int bar(int i, int i2) {
        int i3 = (int) ((i * 10) / i2);
        if (i3 < SIDE_LEFT) {
            i3 = SIDE_LEFT;
        }
        if (i3 > 9) {
            i3 = 9;
        }
        return i3 * 10;
    }

    static int streetBit(int i) {
        int i2 = ((i % 360) + 360) % 360;
        if (i2 >= 348 || i2 <= 12) {
            return SIDE_NONE;
        }
        if (i2 > 168 && i2 < 192) {
            return -1;
        }
        if (i2 < 180) {
            double d = i2 - 12;
            Double.isNaN(d);
            Double.isNaN(d);
            return Math.min(7, ((int) (d / 22.5d)) + SIDE_LEFT);
        }
        double d2 = 348 - i2;
        Double.isNaN(d2);
        Double.isNaN(d2);
        return 15 - Math.min(7, ((int) (d2 / 22.5d)) + SIDE_LEFT);
    }

    static int roundaboutClock(int i) {
        return ((((((i % 360) + 360) % 360) + 22) / 45) % NO_ICON) * 45;
    }

    static int roundaboutFar(int i) {
        int roundaboutClock = roundaboutClock(i);
        if (roundaboutClock == 0) {
            return 96;
        }
        if (roundaboutClock == 45) {
            return 97;
        }
        if (roundaboutClock == 90) {
            return 99;
        }
        if (roundaboutClock == 135) {
            return 100;
        }
        if (roundaboutClock == 180) {
            return 102;
        }
        if (roundaboutClock != 225) {
            return roundaboutClock != 270 ? 107 : 105;
        }
        return 104;
    }

    static int[] roundaboutNear(int i) {
        int roundaboutClock = roundaboutClock(i);
        if (roundaboutClock == 180) {
            return new int[]{NEAR_ROUNDABOUT_R, 256, 27};
        }
        int streetBit = streetBit(roundaboutClock);
        return new int[]{NEAR_ROUNDABOUT_R, SIDE_LEFT << streetBit, slotOf(streetBit)};
    }

    static int[] roundaboutExitNear() {
        return new int[]{NEAR_TURN, SIDE_RIGHT, ARRIVED};
    }

    static int[] forkNear(boolean z) {
        return z ? new int[]{NEAR_TURN, 16386, 45} : new int[]{NEAR_TURN, ARRIVED, ARRIVED};
    }

    static int[] onRampNear(int i) {
        return i == SIDE_LEFT ? new int[]{NEAR_TURN, 16385, 45} : new int[]{NEAR_TURN, ARRIVED, ARRIVED};
    }

    static int facilityWord(String str, String[] strArr) {
        if (str == null || str.length() == 0) {
            return SIDE_NONE;
        }
        int length = strArr.length;
        boolean z = false;
        for (int i = SIDE_NONE; i < length; i += SIDE_LEFT) {
            if (str.indexOf(strArr[i]) >= 0) {
                z = true;
            }
        }
        if (!z) {
            return SIDE_NONE;
        }
        String[] strArr2 = FACILITY_NOT_WORDS;
        int length2 = strArr2.length;
        for (int i2 = SIDE_NONE; i2 < length2; i2 += SIDE_LEFT) {
            if (str.indexOf(strArr2[i2]) >= 0) {
                return SIDE_RIGHT;
            }
        }
        return SIDE_LEFT;
    }

    static int[] facilityNear(int i, String str) {
        if (i != SIDE_LEFT) {
            return null;
        }
        int facilityWord = facilityWord(str, UNDERPASS_WORDS);
        int facilityWord2 = facilityWord(str, OVERPASS_WORDS);
        if ((facilityWord | facilityWord2) < SIDE_RIGHT && (facilityWord == 0 || facilityWord2 == 0)) {
            if (facilityWord == SIDE_LEFT) {
                return new int[]{NEAR_UNDERPASS, 36};
            }
            if (facilityWord2 == SIDE_LEFT) {
                return new int[]{NEAR_OVERPASS_L, 36};
            }
        }
        return null;
    }

    static byte[] emptyLanes() {
        byte[] bArr = new byte[81];
        bArr[SIDE_NONE] = -15;
        return bArr;
    }

    static boolean has(String str, String[] strArr) {
        if (str != null && str.length() != 0) {
            int length = strArr.length;
            for (int i = SIDE_NONE; i < length; i += SIDE_LEFT) {
                if (str.indexOf(strArr[i]) >= 0) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean toll(String str) {
        return has(str, TOLL_WORDS) && !has(str, TOLL_NOT_WORDS);
    }

    static int[] tollNear() {
        return new int[]{TOLL, SIDE_NONE, SIDE_NONE};
    }

    static String facilityDiag(String str, String str2) {
        String str3;
        String str4;
        String[] strArr = TOLL_WORDS;
        if (has(str, strArr) || has(str2, strArr)) {
            str3 = "toll";
        } else {
            strArr = REST_WORDS;
            if (has(str, strArr) || has(str2, strArr)) {
                str3 = "rest";
            } else {
                return "none";
            }
        }
        boolean has = has(str, strArr);
        boolean has2 = has(str2, strArr);
        String[] strArr2 = TOLL_NOT_WORDS;
        boolean z = has(str, strArr2) || has(str2, strArr2);
        StringBuilder sb = new StringBuilder();
        sb.append(str3);
        sb.append(" in ");
        if (has && has2) {
            str4 = "both";
        } else {
            str4 = has ? "desc" : "road";
        }
        sb.append(str4);
        sb.append(z ? " not" : "");
        return sb.toString();
    }
}
