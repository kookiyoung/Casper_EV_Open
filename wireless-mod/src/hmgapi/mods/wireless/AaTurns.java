package hmgapi.mods.wireless;

import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import android.text.format.DateFormat;
import hmgapi.hook.Car;
import hmgapi.hook.Cluster;
import hmgapi.hook.ProjectionHooks;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;

/* loaded from: classes.dex */
final class AaTurns implements AaTbt {
    static final int BAR = 32;
    static final int BAR_ERR_NO_DIST = -2;
    static final int BAR_NO_DIST = 254;
    static final int CLEAR_BAR_ERR = -1;
    static final int CLEAR_DIST_ERR = -3;
    static final int CLEAR_EST_POINT = 15;
    static final int CLEAR_ICON = 8;
    static final int CLEAR_TIME = 3;
    static final int CLEAR_UNIT = 15;
    static final int DEPART = 1;
    static final int DESTINATION = 19;
    static final int EV_AHEAD = 64;
    static final int EV_AHEAD_END = 67;
    static final int EV_DEST_NAME = 32;
    static final int EV_DUMP = 33;
    static final int EV_LANES = 34;
    static final int FEET = 6;
    static final int FERRY_BOAT = 16;
    static final int FERRY_TRAIN = 17;
    static final int FLAG_AHEAD = 512;
    static final int FLAG_POINT = 2048;
    static final int FLAG_TRIP = 256;
    static final int FORK = 9;
    static final int HUD_CLEAR_TENTHS = 15;
    static final int HUD_CLEAR_UNIT = 15;
    static final byte HUD_LIST = -14;
    static final int HUD_NAME_MAX = 78;
    static final int HUD_NO_POINT = 65535;
    static final int ICON_NO_DIST = 2;
    static final int KILOMETERS = 2;
    static final int KILOMETERS_P1 = 3;
    static final byte LANES = -15;
    static final int LEFT = 1;
    static final int MERGE = 10;
    static final int METERS = 1;
    static final int MILES = 4;
    static final int MILES_P1 = 5;
    static final int NAME_CHANGE = 2;
    static final int OFF_RAMP = 8;
    static final int ON_RAMP = 7;
    static final int RIGHT = 2;
    static final int ROUNDABOUT_ENTER = 11;
    static final int ROUNDABOUT_ENTER_AND_EXIT = 13;
    static final int ROUNDABOUT_EXIT = 12;
    static final int SHARP_TURN = 5;
    static final int SIDE_STREET = 65535;
    static final int SLIGHT_TURN = 3;
    static final int STATUS_ACTIVE = 1;
    static final int STATUS_REROUTING = 3;
    static final int STRAIGHT = 14;
    static final int TURN = 4;
    static final int TURN_LOGS_MAX = 300;
    static final int UNKNOWN = 0;
    static final int UNSPECIFIED = 3;
    static final int U_TURN = 6;
    static final int YARDS = 7;
    boolean clearedByStop;
    final Cluster cluster;
    final Context context;
    String destName;
    int direction;
    int displayType;
    float distance;
    int estPoint;
    int event;
    boolean focusNative;
    final Handler handler;
    boolean hudFresh;
    int hudNext;
    String hudRoad;
    int hudThird;
    String laneKey;
    Sink log;
    boolean navLive;
    String road;
    int sentGen;
    boolean timerFailLogged;
    int tripGen;
    int tripUnit;
    int turnAngle;
    String turnKey;
    int turnLogs;
    int turnNumber;
    int turnSide;
    int unit;
    long clock = -1;
    final Runnable tick = new Runnable() { // from class: hmgapi.mods.wireless.AaTurns.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                AaTurns.this.unitTick();
            } catch (Throwable th) {
                AaTurns.this.timerFailed(th);
            }
        }
    };
    int tripMeters = -1;
    int tripSeconds = -1;
    int lastUsm = BAR_ERR_NO_DIST;
    int hudType = -1;
    int hudDistMeters = 0;
    String lastHudTbtSig = "";
    long lastHudTbtMs = 0L;
    String lastHudLanesJson = null;
    String hudNextDir = "NONE";
    int hudNextDistM = 0;
    String hudThirdDir = "NONE";
    int hudThirdDistM = 0;
    final String[] aheadName = new String[3];
    final int[] aheadEv = new int[3];
    final int[] aheadSide = new int[3];
    final int[] aheadAng = new int[3];
    final int[] aheadExit = new int[3];
    final int[] aheadMeters = new int[3];
    final int[] aheadUnit = new int[3];
    final int[] aheadE3 = new int[3];
    final boolean[] aheadOk = new boolean[3];
    final boolean[] aheadStepOk = new boolean[3];
    boolean protoAheadActive = false;
    String lastProtoStepsDiag = "";

    interface Sink {
        void line(String str);
    }

    static int aheadType(int i, int i2) {
        if (i == 3) {
            if (i2 == 2) {
                return 66;
            }
            if (i2 == 1) {
                return 71;
            }
            return EV_AHEAD;
        }
        if (i == 4) {
            if (i2 == 2) {
                return EV_AHEAD_END;
            }
            if (i2 == 1) {
                return 70;
            }
            return EV_AHEAD;
        }
        if (i == 5) {
            if (i2 == 2) {
                return 68;
            }
            if (i2 == 1) {
                return 69;
            }
            return EV_AHEAD;
        }
        if (i == 6) {
            return i2 == 2 ? 73 : 72;
        }
        if (i == MERGE || i == STRAIGHT) {
            return 65;
        }
        return EV_AHEAD;
    }

    static int hex(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c < 'a' || c > 'f') {
            return -1;
        }
        return c - 'W';
    }

    static int hexCharAny(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'a' + 10;
        }
        if (c >= 'A' && c <= 'F') {
            return c - 'A' + 10;
        }
        return -1;
    }

    static int hexByteAny(String str, int off) {
        if (str == null || off < 0 || off + 1 >= str.length()) {
            return -1;
        }
        int hi = hexCharAny(str.charAt(off));
        int lo = hexCharAny(str.charAt(off + 1));
        if (hi < 0 || lo < 0) {
            return -1;
        }
        return (hi << 4) | lo;
    }

    public static String mapHudDir(int ev, int side) {
        switch (ev) {
            case DEPART:
            case NAME_CHANGE:
            case STRAIGHT:
                return "STRAIGHT";
            case SLIGHT_TURN:
            case ON_RAMP:
            case OFF_RAMP:
            case FORK:
            case MERGE:
                return side == LEFT ? "SLIGHT_LEFT" : side == RIGHT ? "SLIGHT_RIGHT" : "STRAIGHT";
            case TURN:
                return side == LEFT ? "LEFT" : side == RIGHT ? "RIGHT" : "STRAIGHT";
            case SHARP_TURN:
                return side == LEFT ? "SHARP_LEFT" : side == RIGHT ? "SHARP_RIGHT" : "STRAIGHT";
            case U_TURN:
                return side == RIGHT ? "UTURN_RIGHT" : "UTURN_LEFT";
            case ROUNDABOUT_ENTER:
            case ROUNDABOUT_EXIT:
            case ROUNDABOUT_ENTER_AND_EXIT:
                return "ROUNDABOUT";
            case FERRY_BOAT:
                return "FERRY_BOAT";
            case FERRY_TRAIN:
                return "FERRY_TRAIN";
            case DESTINATION:
                return "DEST";
            default:
                return "NONE";
        }
    }

    public static String decodeClusterLaneDir(int code) {
        switch (code) {
            case 1:
                return "STRAIGHT";
            case 2:
                return "SLIGHT_RIGHT";
            case 3:
            case 4:
                return "RIGHT";
            case 5:
                return "UTURN";
            case 6:
            case 7:
                return "LEFT";
            case 8:
                return "SLIGHT_LEFT";
            default:
                return null;
        }
    }

    public static String parseAaLanesHexToJson(String str) {
        if (str == null || str.length() < 2) {
            return "";
        }
        int count = hexByteAny(str, 0);
        if (count <= 0 || count > 8) {
            return "";
        }
        StringBuilder out = new StringBuilder(128);
        int validLanes = 0;
        for (int i = 0; i < count; i++) {
            int base = (i * 8) + 2;
            if (base + 8 > str.length()) {
                break;
            }
            int recCode = hexByteAny(str, base);
            int d0 = hexByteAny(str, base + 2);
            int d1 = hexByteAny(str, base + 4);
            int d2 = hexByteAny(str, base + 6);
            if (recCode < 0 || d0 < 0 || d1 < 0 || d2 < 0) {
                break;
            }
            boolean rec = recCode != 0;
            int[] codes = {recCode, d0, d1, d2};
            String[] dirs = new String[4];
            int dirCount = 0;
            for (int c = 0; c < codes.length && dirCount < 4; c++) {
                if (codes[c] <= 0) {
                    continue;
                }
                String mapped = decodeClusterLaneDir(codes[c]);
                if (mapped == null) {
                    continue;
                }
                boolean dup = false;
                for (int k = 0; k < dirCount; k++) {
                    if (mapped.equals(dirs[k])) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) {
                    dirs[dirCount++] = mapped;
                }
            }
            if (dirCount > 0) {
                if (validLanes == 0) {
                    out.append('[');
                } else {
                    out.append(',');
                }
                out.append("{\"dirs\":[");
                for (int k = 0; k < dirCount; k++) {
                    if (k > 0) {
                        out.append(',');
                    }
                    out.append('"').append(dirs[k]).append('"');
                }
                out.append("],\"rec\":").append(rec).append('}');
                validLanes++;
            }
        }
        if (validLanes == 0) {
            return "";
        }
        out.append(']');
        return out.toString();
    }

    void broadcastHudTbt(boolean live) {
        if (this.context == null) {
            return;
        }
        try {
            String dir = live ? mapHudDir(this.event, this.turnSide) : "NONE";
            int distM = live ? Math.max(0, this.hudDistMeters) : 0;
            String nextDir = (live && this.hudNextDir != null && this.hudNextDir.length() > 0) ? this.hudNextDir : "NONE";
            int nextDistM = (live && !"NONE".equals(nextDir)) ? Math.max(0, this.hudNextDistM) : 0;
            String thirdDir = (live && this.hudThirdDir != null && this.hudThirdDir.length() > 0) ? this.hudThirdDir : "NONE";
            int thirdDistM = (live && !"NONE".equals(thirdDir)) ? Math.max(0, this.hudThirdDistM) : 0;
            String roadStr = (live && this.road != null) ? this.road : "";
            int ev = live ? this.event : 0;
            int side = live ? this.turnSide : 0;
            int rExit = live ? Math.max(0, this.turnNumber) : 0;
            int rAng = live ? Math.max(0, this.turnAngle) : 0;
            int code = live ? Math.max(0, this.displayType) : 0;
            String sig = live + "|" + dir + "|" + distM + "|" + ev + "|" + side + "|" + rExit + "|" + rAng + "|" + code
                    + "|" + nextDir + "|" + nextDistM + "|" + thirdDir + "|" + thirdDistM + "|" + roadStr;
            long nowMs = SystemClock.elapsedRealtime();
            if (sig.equals(this.lastHudTbtSig) && (nowMs - this.lastHudTbtMs) < 1000L) {
                return;
            }
            this.lastHudTbtSig = sig;
            this.lastHudTbtMs = nowMs;
            android.content.Intent intent = new android.content.Intent("casper.ev.open.app.HUD_AA_TBT");
            intent.setPackage("casper.ev.open.app");
            intent.addFlags(0x10000000 | 32);
            intent.putExtra("live", live);
            intent.putExtra("dir", dir);
            intent.putExtra("dist_m", distM);
            intent.putExtra("ev", ev);
            intent.putExtra("side", side);
            intent.putExtra("r_exit", rExit);
            intent.putExtra("r_ang", rAng);
            intent.putExtra("code", code);
            intent.putExtra("next_dir", nextDir);
            intent.putExtra("next_dist_m", nextDistM);
            intent.putExtra("third_dir", thirdDir);
            intent.putExtra("third_dist_m", thirdDistM);
            intent.putExtra("road", roadStr);
            this.context.sendBroadcast(intent);
        } catch (Throwable unused) {
        }
    }

    void broadcastHudLanes(String rawHex) {
        if (this.context == null) {
            return;
        }
        try {
            String safeRaw = rawHex != null ? rawHex : "";
            String json = parseAaLanesHexToJson(safeRaw);
            if (json.equals(this.lastHudLanesJson)) {
                return;
            }
            this.lastHudLanesJson = json;
            if (json.length() > 0) {
                android.util.Log.i("CasperHUD-AA", "AA lane guidance raw=" + safeRaw + " json=" + json);
                if (this.log != null) {
                    this.log.line("HUD AA lanes: " + json);
                }
            }
            android.content.Intent intent = new android.content.Intent("casper.ev.open.app.HUD_AA_LANES");
            intent.setPackage("casper.ev.open.app");
            intent.addFlags(0x10000000 | 32);
            intent.putExtra("lanes_json", json);
            intent.putExtra("raw", safeRaw);
            this.context.sendBroadcast(intent);
        } catch (Throwable unused) {
        }
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void focusPhone() {
        String str;
        if (this.focusNative) {
            this.focusNative = false;
            if (!this.navLive || (str = this.destName) == null || str.length() <= 0) {
                return;
            }
            sendDestName();
        }
    }

    private void sent() {
        this.clearedByStop = false;
    }

    AaTurns(Context context, Cluster cluster, Handler handler) {
        this.context = context;
        this.cluster = cluster;
        this.handler = handler;
    }

    long now() {
        long j = this.clock;
        return j >= 0 ? j : SystemClock.elapsedRealtime();
    }

    void timerFailed(Throwable th) {
        Sink sink;
        if (this.timerFailLogged || (sink = this.log) == null) {
            return;
        }
        this.timerFailLogged = true;
        sink.line("AA: timer error " + th.getClass().getSimpleName());
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void nextTurn(String str, int i, int i2, int i3, int i4) {
        if (i2 == EV_DUMP) {
            ProjectionHooks.navigationDump(str);
            handleProtoAheadDump(str);
            return;
        }
        if (i2 == EV_LANES) {
            sendLanes(str);
            return;
        }
        if (i2 == 32) {
            if (str == null || str.length() == 0) {
                this.destName = "";
                sendDestName();
                this.destName = null;
                return;
            } else {
                if (i4 >= 0) {
                    this.estPoint = i4;
                }
                if (str.equals(this.destName)) {
                    return;
                }
                this.destName = str;
                sendDestName();
                return;
            }
        }
        if (i2 == EV_AHEAD_END) {
            if (i4 > 0) {
                sendAhead(Math.min(i4, 3));
            } else if (!this.protoAheadActive) {
                this.hudNextDir = "NONE";
                this.hudNextDistM = 0;
                this.hudThirdDir = "NONE";
                this.hudThirdDistM = 0;
                if (this.navLive && !this.focusNative) {
                    broadcastHudTbt(true);
                }
            }
        } else {
            if (i2 >= EV_AHEAD && i2 < EV_AHEAD_END) {
                int i5 = i2 - EV_AHEAD;
                String[] strArr = this.aheadName;
                if (str == null) {
                    str = "";
                }
                strArr[i5] = str;
                this.aheadSide[i5] = i;
                this.aheadAng[i5] = i3;
                this.aheadEv[i5] = i4 & 255;
                this.aheadExit[i5] = (i4 >> 8) & 255;
                this.aheadMeters[i5] = 0;
                this.aheadOk[i5] = false;
                this.aheadStepOk[i5] = true;
                return;
            }
            setTurn(str, i, i2, i3, i4);
        }
    }

    void setTurn(String str, int i, int i2, int i3, int i4) {
        this.hudFresh = false;
        boolean z = this.road == null;
        this.event = i2;
        this.road = str;
        this.turnSide = i;
        this.turnAngle = i3;
        this.turnNumber = i4;
        switch (i2) {
            case UNKNOWN /* 0 */:
                this.displayType = EV_AHEAD;
                sendTurn();
                broadcastHudTbt(this.navLive && !this.focusNative);
                return;
            case 1:
                if (z) {
                    if (!this.focusNative) {
                        this.cluster.destinationName(UNKNOWN, str);
                        sent();
                    }
                    this.distance = -1.0f;
                    sendTurn();
                    broadcastHudTbt(this.navLive && !this.focusNative);
                    return;
                }
                break;
            case 2:
            case 3:
            case 4:
            case 5:
            case MERGE /* 10 */:
            case STRAIGHT /* 14 */:
                break;
            case 6:
                if (i == 3) {
                    this.turnSide = 1;
                    break;
                }
                break;
            case 7:
            case 8:
            case FORK /* 9 */:
            case FERRY_BOAT /* 16 */:
                sendCrossroad(str);
                setRampType(i2, this.turnSide);
                sendTurn();
                broadcastHudTbt(this.navLive && !this.focusNative);
                return;
            case ROUNDABOUT_ENTER /* 11 */:
                broadcastHudTbt(this.navLive && !this.focusNative);
                return;
            case FERRY_TRAIN /* 17 */:
                sendCrossroad(str);
                broadcastHudTbt(this.navLive && !this.focusNative);
                return;
            case 15:
            case 18:
            default:
                return;
            case ROUNDABOUT_EXIT /* 12 */:
            case ROUNDABOUT_ENTER_AND_EXIT /* 13 */:
                sendCrossroad(str);
                setRoundaboutType(i2, this.turnSide, this.turnAngle);
                sendTurn();
                broadcastHudTbt(this.navLive && !this.focusNative);
                return;
            case DESTINATION /* 19 */:
                this.displayType = 3;
                sendTurn();
                broadcastHudTbt(this.navLive && !this.focusNative);
                return;
        }
        sendCrossroad(str);
        setTurnType(i2, this.turnSide);
        sendTurn();
        broadcastHudTbt(this.navLive && !this.focusNative);
    }

    void sendCrossroad(String str) {
        if (!this.navLive || this.focusNative) {
            return;
        }
        this.cluster.crossroadName(str);
        sent();
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void nextTurnDistance(int i, int i2, int i3, int i4) {
        if ((i4 & FLAG_AHEAD) != 0) {
            int i5 = (i4 >> MERGE) & 3;
            if (i5 > 2) {
                return;
            }
            this.aheadMeters[i5] = i;
            this.aheadE3[i5] = i3;
            this.aheadUnit[i5] = i4 & 255;
            this.aheadOk[i5] = true;
            return;
        }
        if ((i4 & FLAG_TRIP) != 0) {
            if ((i4 & FLAG_POINT) != 0) {
                int i6 = (i4 >> ROUNDABOUT_EXIT) & 15;
                if (i6 > 4) {
                    i6 = UNKNOWN;
                }
                this.estPoint = i6;
            }
            this.tripMeters = i;
            this.tripSeconds = i2;
            this.tripUnit = i4 & 255;
            this.tripGen++;
            sendRemain();
            return;
        }
        this.hudDistMeters = Math.max(0, i);
        setDistance(i, i3, i4 & 255);
        setTurnType(this.event, this.turnSide);
        sendTurn();
        broadcastHudTbt(this.navLive && !this.focusNative);
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void status(int i) {
        if (i == 1 || i == 3) {
            this.navLive = true;
            return;
        }
        this.handler.removeCallbacks(this.tick);
        this.destName = null;
        this.navLive = false;
        this.tripMeters = -1;
        this.tripSeconds = -1;
        this.estPoint = UNKNOWN;
        if (!this.clearedByStop && !this.focusNative) {
            release();
        }
        this.clearedByStop = false;
        forgetTurn();
        this.distance = 0.0f;
        this.hudDistMeters = 0;
        broadcastHudTbt(false);
        broadcastHudLanes("");
    }

    void forgetTurn() {
        this.event = UNKNOWN;
        this.road = null;
        this.turnSide = UNKNOWN;
        this.turnAngle = UNKNOWN;
        this.turnNumber = UNKNOWN;
        this.unit = UNKNOWN;
        this.displayType = UNKNOWN;
        this.direction = UNKNOWN;
        this.hudNextDir = "NONE";
        this.hudNextDistM = 0;
        this.hudThirdDir = "NONE";
        this.hudThirdDistM = 0;
        this.protoAheadActive = false;
        for (int k = 0; k < 3; k++) {
            this.aheadOk[k] = false;
            this.aheadStepOk[k] = false;
        }
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void stop() {
        boolean z = this.focusNative;
        this.focusNative = true;
        if (!z && this.navLive && !this.clearedByStop) {
            this.handler.removeCallbacks(this.tick);
            release();
            this.clearedByStop = true;
        }
        forgetTurn();
        this.hudDistMeters = 0;
        broadcastHudTbt(false);
        broadcastHudLanes("");
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void end() {
        this.handler.removeCallbacks(this.tick);
        if (this.navLive) {
            status(2);
        } else {
            this.hudDistMeters = 0;
            broadcastHudTbt(false);
            broadcastHudLanes("");
        }
    }

    void sendTurn() {
        int i;
        int i2;
        float f = this.distance;
        if (f < 0.0f) {
            this.displayType = 2;
        }
        if (!this.navLive || this.focusNative) {
            return;
        }
        if (f < 0.0f) {
            i = BAR_NO_DIST;
            i2 = BAR_ERR_NO_DIST;
        } else {
            i = 32;
            i2 = UNKNOWN;
        }
        logTurn();
        this.cluster.tbtInfo(this.displayType, 65535, this.direction, this.distance, UNKNOWN, UNKNOWN, this.unit, i, i2);
        sent();
        sendHudList();
        sendHudDistance();
    }

    void logTurn() {
        int i;
        if (this.log == null) {
            return;
        }
        String str = this.event + " " + this.turnSide + " " + this.turnAngle + " " + this.displayType;
        if (str.equals(this.turnKey) || (i = this.turnLogs) >= TURN_LOGS_MAX) {
            return;
        }
        this.turnKey = str;
        this.turnLogs = i + 1;
        this.log.line("AA: turn ev " + this.event + " side " + this.turnSide + " angle " + this.turnAngle + " -> icon " + this.displayType);
    }

    void setDistance(int i, int i2, int i3) {
        double d = i2;
        Double.isNaN(d);
        Double.isNaN(d);
        this.distance = (float) (d / 1000.0d);
        if (i3 == 1) {
            if (i >= 1000) {
                double d2 = i;
                Double.isNaN(d2);
                Double.isNaN(d2);
                this.distance = (float) (d2 / 1000.0d);
                this.unit = 1;
                return;
            }
            this.distance = i;
            this.unit = UNKNOWN;
            return;
        }
        if (i3 == 2 || i3 == 3) {
            this.unit = 1;
            return;
        }
        if (i3 == 4 || i3 == 5) {
            this.unit = 2;
            return;
        }
        if (i3 == 6) {
            this.unit = 3;
        } else if (i3 == 7) {
            this.unit = 4;
        } else {
            this.unit = 15;
        }
    }

    void setTurnType(int i, int i2) {
        if (i == 2) {
            if (i2 == 2 || i2 == 1) {
                set(i2, EV_AHEAD_END, 90, 70, 270);
                return;
            } else {
                this.displayType = 65;
                this.direction = UNKNOWN;
                return;
            }
        }
        if (i == 3) {
            set(i2, 66, 45, 71, 315);
            return;
        }
        if (i == 4) {
            set(i2, EV_AHEAD_END, 90, 70, 270);
            return;
        }
        if (i == 5) {
            set(i2, 68, 135, 69, 225);
            return;
        }
        if (i == 6) {
            this.displayType = i2 == 2 ? 73 : 72;
            this.direction = 270;
        } else if (i == MERGE || i == STRAIGHT) {
            this.displayType = 65;
            this.direction = UNKNOWN;
        }
    }

    private void set(int i, int i2, int i3, int i4, int i5) {
        if (i == 2) {
            this.displayType = i2;
            this.direction = i3;
        } else if (i == 1) {
            this.displayType = i4;
            this.direction = i5;
        } else {
            this.displayType = EV_AHEAD;
            this.direction = UNKNOWN;
        }
    }

    void setRampType(int i, int i2) {
        if (i == 7) {
            this.displayType = i2 == 2 ? 161 : i2 == 1 ? 162 : 160;
            return;
        }
        if (i == 8) {
            this.displayType = i2 == 2 ? 164 : i2 == 1 ? 165 : 163;
            return;
        }
        if (i != FORK) {
            if (i == FERRY_BOAT) {
                this.displayType = 176;
                this.direction = UNKNOWN;
                return;
            }
            return;
        }
        if (i2 == 2) {
            this.displayType = 173;
        } else if (i2 == 1) {
            this.displayType = 174;
        }
        this.direction = UNKNOWN;
    }

    void setRoundaboutType(int i, int i2, int i3) {
        if (i == ROUNDABOUT_EXIT) {
            if (i2 == 2) {
                this.displayType = 32;
                return;
            } else if (i2 == 1) {
                this.displayType = EV_DUMP;
                return;
            } else {
                this.displayType = EV_AHEAD;
                this.direction = UNKNOWN;
                return;
            }
        }
        boolean z = i2 == 2;
        if (i3 == 180) {
            this.displayType = z ? 96 : 192;
            this.direction = UNKNOWN;
            return;
        }
        if (i3 >= 135 && i3 < 180) {
            this.displayType = z ? 97 : 193;
            this.direction = 45;
            return;
        }
        if (i3 >= 90 && i3 < 135) {
            this.displayType = z ? 99 : 195;
            this.direction = 90;
            return;
        }
        if (i3 >= 45 && i3 < 90) {
            this.displayType = z ? 100 : 196;
            this.direction = 135;
            return;
        }
        if ((i3 >= 0 && i3 < 45) || (i3 > 315 && i3 <= 360)) {
            this.displayType = z ? 102 : 198;
            this.direction = 180;
            return;
        }
        if (i3 > 270 && i3 <= 315) {
            this.displayType = z ? 103 : 199;
            this.direction = 225;
            return;
        }
        if (i3 > 225 && i3 <= 270) {
            this.displayType = z ? 105 : 201;
            this.direction = 270;
        } else if (i3 > 180 && i3 <= 225) {
            this.displayType = z ? 106 : 202;
            this.direction = 315;
        } else {
            this.displayType = EV_AHEAD;
            this.direction = UNKNOWN;
        }
    }

    static String hudName(String str, int i) {
        int min = Math.min(str.length(), i / 2);
        if (min > 0 && min < str.length() && Character.isHighSurrogate(str.charAt(min - 1)) && Character.isLowSurrogate(str.charAt(min))) {
            min--;
        }
        return str.substring(UNKNOWN, min);
    }

    void sendHudList() {
        int i;
        int i2;
        int i3 = this.displayType;
        if (i3 < EV_AHEAD) {
            return;
        }
        if (this.aheadOk[UNKNOWN]) {
            i = aheadType(this.aheadEv[UNKNOWN], this.aheadSide[UNKNOWN]);
            i2 = this.aheadOk[1] ? aheadType(this.aheadEv[1], this.aheadSide[1]) : UNKNOWN;
            this.hudFresh = true;
        } else if (this.hudFresh) {
            i = this.hudNext;
            i2 = this.hudThird;
        } else {
            i = UNKNOWN;
            i2 = UNKNOWN;
        }
        String str = this.road;
        if (str == null) {
            str = "";
        }
        if (this.hudType == i3 && this.hudNext == i && this.hudThird == i2 && str.equals(this.hudRoad)) {
            return;
        }
        try {
            byte[] bytes = hudName(str, HUD_NAME_MAX).getBytes("UTF-16LE");
            int length = bytes.length;
            byte[] bArr = new byte[length + 5];
            bArr[UNKNOWN] = HUD_LIST;
            bArr[1] = (byte) ((i != 0 ? 1 : UNKNOWN) + 1 + (i2 != 0 ? 1 : UNKNOWN));
            bArr[2] = (byte) i3;
            bArr[3] = (byte) i;
            bArr[4] = (byte) i2;
            System.arraycopy(bytes, UNKNOWN, bArr, 5, length);
            this.cluster.turnListNew(bArr);
            sent();
            this.hudType = i3;
            this.hudNext = i;
            this.hudThird = i2;
            this.hudRoad = str;
        } catch (UnsupportedEncodingException unused) {
        }
    }

    void sendHudDistance() {
        int i;
        int max;
        int i2;
        float f = this.distance;
        int i3 = this.unit;
        if (f < 0.0f || i3 < 0 || i3 > 4) {
            return;
        }
        if (i3 != 1 || f >= 1.0f) {
            int min = Math.min((int) f, 4095);
            if (i3 == 1 || i3 == 2) {
                i = i3;
                max = Math.max(UNKNOWN, Math.min(FORK, (int) (((f - min) * 10.0f) + 0.5f)));
                i2 = min;
                this.cluster.tbtSubInfo2C(i, max, i2, UNKNOWN, UNKNOWN, 65535, UNKNOWN, UNKNOWN, 65535);
                sent();
            }
            i = i3;
            i2 = min;
        } else {
            i2 = (int) ((f * 1000.0f) + 0.5f);
            i = UNKNOWN;
        }
        max = UNKNOWN;
        this.cluster.tbtSubInfo2C(i, max, i2, UNKNOWN, UNKNOWN, 65535, UNKNOWN, UNKNOWN, 65535);
        sent();
    }

    void hudBlank() {
        this.laneKey = "";
        this.cluster.tbtSubInfo2C(15, 15, 65535, 15, 15, 65535, 15, 15, 65535);
        byte[] bArr = new byte[81];
        bArr[UNKNOWN] = LANES;
        this.cluster.laneInfo(bArr);
        this.hudType = -1;
        this.hudNext = UNKNOWN;
        this.hudThird = UNKNOWN;
        this.hudNextDir = "NONE";
        this.hudNextDistM = 0;
        this.hudThirdDir = "NONE";
        this.hudThirdDistM = 0;
        this.protoAheadActive = false;
        for (int k = 0; k < 3; k++) {
            this.aheadOk[k] = false;
            this.aheadStepOk[k] = false;
        }
        this.hudFresh = false;
        this.hudRoad = null;
        this.cluster.turnListNew(new byte[]{HUD_LIST, 0});
        this.cluster.turnListNew(new byte[]{HUD_LIST, 0});
        broadcastHudLanes("");
    }

    void release() {
        this.destName = "";
        sendDestName();
        this.destName = null;
        this.cluster.tbtInfo(8, UNKNOWN, 0.0f, 0.0f, CLEAR_DIST_ERR, UNKNOWN, 15, UNKNOWN, -1);
        this.cluster.tbtSubInfo(0.0f, CLEAR_DIST_ERR, 15, UNKNOWN, UNKNOWN, 3, 3, 0.0f, -1, 15);
        this.cluster.crossroadName("");
        hudBlank();
    }

    void sendDestName() {
        String str = this.destName;
        if (str == null) {
            return;
        }
        if (!this.focusNative || str.length() <= 0) {
            this.cluster.destinationName(UNKNOWN, this.destName);
            if (this.destName.length() > 0) {
                sent();
            }
        }
    }

    void sendLanes(String str) {
        int i;
        if (str == null) {
            str = "";
        }
        if (str.length() >= 2) {
            i = hexByte(str, UNKNOWN);
            if (i < 0 || i > 8) {
                return;
            }
        } else {
            i = UNKNOWN;
        }
        byte[] bArr = new byte[81];
        bArr[UNKNOWN] = LANES;
        bArr[1] = (byte) i;
        for (int i2 = UNKNOWN; i2 < i; i2++) {
            int i3 = i2 * 8;
            int hexByte = hexByte(str, i3 + 2);
            if (hexByte < 0) {
                return;
            }
            bArr[i2 + 3] = (byte) hexByte;
            for (int i4 = UNKNOWN; i4 < 3; i4++) {
                int hexByte2 = hexByte(str, i3 + 4 + (i4 * 2));
                if (hexByte2 < 0) {
                    return;
                }
                bArr[(i2 * 3) + DESTINATION + i4] = (byte) hexByte2;
            }
        }
        if (this.focusNative) {
            return;
        }
        broadcastHudLanes(str);
        if (str.equals(this.laneKey)) {
            return;
        }
        this.cluster.laneInfo(bArr);
        sent();
        this.laneKey = str;
    }

    static int hexByte(String str, int i) {
        int i2 = i + 1;
        if (i2 >= str.length()) {
            return -1;
        }
        int hex = hex(str.charAt(i));
        int hex2 = hex(str.charAt(i2));
        if (hex < 0 || hex2 < 0) {
            return -1;
        }
        return hex2 | (hex << 4);
    }

    void handleProtoAheadDump(String str) {
        if (str == null || !str.startsWith("S ")) {
            return;
        }
        try {
            AaNavProtoParser.ParsedSteps ps = AaNavProtoParser.parseState(str);
            if (ps == null) {
                return;
            }
            if (!ps.summary.equals(this.lastProtoStepsDiag)) {
                this.lastProtoStepsDiag = ps.summary;
                android.util.Log.i("CasperHUD-AA", "AA 0x8006 " + ps.summary);
                if (this.log != null) {
                    this.log.line("HUD AA 0x8006 " + ps.summary);
                }
            }
            if (ps.stepCount >= 2 && !"NONE".equals(ps.nextDir)) {
                int nDist = ps.nextDistM > 0
                        ? ps.nextDistM
                        : (ps.nextDir.equals(this.hudNextDir) ? this.hudNextDistM : 0);
                int tDist = ps.thirdDistM > 0
                        ? ps.thirdDistM
                        : (ps.thirdDir.equals(this.hudThirdDir) ? this.hudThirdDistM : 0);
                this.hudNextDir = ps.nextDir;
                this.hudNextDistM = nDist;
                this.hudThirdDir = ps.thirdDir;
                this.hudThirdDistM = "NONE".equals(ps.thirdDir) ? 0 : tDist;
                this.protoAheadActive = true;
                if (this.navLive && !this.focusNative) {
                    broadcastHudTbt(true);
                }
            } else if (ps.stepCount == 1 && this.protoAheadActive) {
                this.protoAheadActive = false;
                this.hudNextDir = "NONE";
                this.hudNextDistM = 0;
                this.hudThirdDir = "NONE";
                this.hudThirdDistM = 0;
                if (this.navLive && !this.focusNative) {
                    broadcastHudTbt(true);
                }
            }
        } catch (Throwable unused) {
        }
    }

    void sendAhead(int i) {
        float f;
        int i2;
        if (this.focusNative) {
            return;
        }
        int i3 = UNKNOWN;
        int i4 = UNKNOWN;
        int maxAhead = Math.min(i, 3);
        for (int i5 = UNKNOWN; i5 < maxAhead; i5++) {
            if (this.aheadOk[i5]) {
                i4++;
            }
        }
        if (i4 > 0) {
            int distanceUnit = Car.distanceUnit(this.context);
            Cluster.Turn[] turnArr = new Cluster.Turn[i4];
            int i6 = UNKNOWN;
            int i7 = UNKNOWN;
            while (true) {
                int i8 = 3;
                if (i6 >= maxAhead || i7 >= i4) {
                    break;
                }
                if (this.aheadOk[i6]) {
                    Cluster.Turn turn = new Cluster.Turn();
                    turn.type = aheadType(this.aheadEv[i6], this.aheadSide[i6]);
                    turn.direction = Math.max(this.aheadAng[i6], i3);
                    turn.traffic = i3;
                    int i9 = i7 + 1;
                    turn.no = i9;
                    String str = this.aheadName[i6];
                    String str2 = "";
                    if (str == null) {
                        str = "";
                    }
                    turn.name = str;
                    int i10 = this.aheadExit[i6];
                    if (i10 != 255 && i10 >= 0) {
                        str2 = String.valueOf(i10);
                    }
                    turn.exitNumber = str2;
                    int i11 = this.aheadMeters[i6];
                    int i12 = this.aheadE3[i6];
                    int i13 = this.aheadUnit[i6];
                    float f2 = i11;
                    if (i12 < 0) {
                        f = f2;
                        i2 = UNKNOWN;
                    } else if (i13 == 2 || i13 == 3) {
                        f = i12 / 1000.0f;
                        i2 = 1;
                    } else if (i13 == 4 || i13 == 5) {
                        f = i12 / 1000.0f;
                        i2 = 2;
                    } else {
                        f = i13 == 6 ? i12 / 1000.0f : i13 == 7 ? (i12 / 1000.0f) * 3.0f : f2;
                        i2 = 3;
                    }
                    if (distanceUnit == 0) {
                        if (i11 < 1000) {
                            i8 = UNKNOWN;
                        } else {
                            f2 /= 1000.0f;
                            i8 = 1;
                        }
                    } else if (distanceUnit != 1) {
                        f2 = f;
                        i8 = i2;
                    } else if (i11 < 161) {
                        f2 *= 3.28084f;
                    } else {
                        f2 /= 1609.0f;
                        i8 = 2;
                    }
                    turn.distance = Math.max(0.0f, Math.min(65535.0f, f2));
                    turn.unit = i8;
                    turnArr[i7] = turn;
                    i7 = i9;
                }
                i6++;
                i3 = UNKNOWN;
            }
            this.cluster.turnList(turnArr);
            sent();
        }
        int firstValid = -1;
        int secondValid = -1;
        for (int k = 0; k < maxAhead; k++) {
            if (!this.aheadStepOk[k] && !this.aheadOk[k]) {
                continue;
            }
            String d = mapHudDir(this.aheadEv[k], this.aheadSide[k]);
            if ("NONE".equals(d)) {
                continue;
            }
            if (firstValid < 0) {
                firstValid = k;
            } else if (secondValid < 0) {
                secondValid = k;
                break;
            }
        }
        if (firstValid >= 0) {
            this.hudNext = aheadType(this.aheadEv[firstValid], this.aheadSide[firstValid]);
            this.hudThird = secondValid >= 0 ? aheadType(this.aheadEv[secondValid], this.aheadSide[secondValid]) : UNKNOWN;
            this.hudNextDir = mapHudDir(this.aheadEv[firstValid], this.aheadSide[firstValid]);
            this.hudNextDistM = this.aheadOk[firstValid] ? Math.max(0, this.aheadMeters[firstValid]) : 0;
            if (secondValid >= 0) {
                this.hudThirdDir = mapHudDir(this.aheadEv[secondValid], this.aheadSide[secondValid]);
                this.hudThirdDistM = this.aheadOk[secondValid] ? Math.max(0, this.aheadMeters[secondValid]) : 0;
            } else {
                this.hudThirdDir = "NONE";
                this.hudThirdDistM = 0;
            }
            this.protoAheadActive = false;
            this.hudFresh = true;
        } else if (!this.protoAheadActive) {
            this.hudNextDir = "NONE";
            this.hudNextDistM = 0;
            this.hudThirdDir = "NONE";
            this.hudThirdDistM = 0;
        }
        for (int i14 = UNKNOWN; i14 < 3; i14++) {
            this.aheadOk[i14] = false;
            this.aheadStepOk[i14] = false;
        }
        if (this.navLive && !this.focusNative) {
            broadcastHudTbt(true);
        }
    }

    void sendRemain() {
        int i;
        int i2;
        Calendar calendar;
        int i3;
        int i4;
        int i5;
        int i6;
        int distanceUnit;
        if (!this.navLive || this.focusNative || this.tripMeters < 0) {
            return;
        }
        if (this.tripGen == this.sentGen && ((distanceUnit = Car.distanceUnit(this.context)) == -1 || distanceUnit == this.lastUsm)) {
            return;
        }
        this.sentGen = this.tripGen;
        int i7 = this.tripMeters;
        int i8 = this.tripUnit;
        int distanceUnit2 = Car.distanceUnit(this.context);
        this.lastUsm = distanceUnit2;
        int i9 = 2;
        if (distanceUnit2 == 0) {
            i8 = i7 < 1000 ? 1 : 2;
        } else if (distanceUnit2 == 1) {
            i8 = i7 < 161 ? 6 : 4;
        }
        if (i8 == 2 || i8 == 3 || !(i8 == 4 || i8 == 5 || i8 == 6 || i8 == 7 || i7 < 1000)) {
            i = (i7 % 1000) / 100;
            i7 /= 1000;
            i2 = 1;
        } else if (i8 == 4 || i8 == 5) {
            int i10 = (i7 * MERGE) / 1609;
            i = i10 % MERGE;
            i7 = i10 / MERGE;
            i2 = 2;
        } else if (i8 == 6) {
            i7 = (i7 * 3281) / 1000;
            i = UNKNOWN;
            i2 = 3;
        } else if (i8 == 7) {
            i7 = (i7 * 1094) / 1000;
            i = UNKNOWN;
            i2 = 4;
        } else {
            i = UNKNOWN;
            i2 = UNKNOWN;
        }
        int i11 = this.tripSeconds;
        if (i11 >= 500000000) {
            calendar = Calendar.getInstance();
            calendar.setTimeInMillis(i11 * 1000);
        } else if (i11 < 0 || i11 > 604800) {
            calendar = null;
        } else {
            calendar = Calendar.getInstance();
            calendar.add(ROUNDABOUT_ENTER_AND_EXIT, i11);
        }
        if (calendar != null) {
            int i12 = calendar.get(ROUNDABOUT_ENTER);
            int i13 = calendar.get(ROUNDABOUT_EXIT);
            Context context = this.context;
            if (context != null && !DateFormat.is24HourFormat(context)) {
                i9 = 1;
            }
            i3 = i12;
            i4 = i13;
            i6 = i9;
            i5 = 1;
        } else {
            i3 = -1;
            i4 = -1;
            i5 = -1;
            i6 = -1;
        }
        float f = Heading.get(this.context);
        this.cluster.tbtSubInfo(i7 + (i / 10.0f), UNKNOWN, i2, i3, i4, i5, i6, f >= 0.0f ? f : 0.0f, f >= 0.0f ? UNKNOWN : -1, this.estPoint);
        sent();
        scheduleTick();
    }

    void scheduleTick() {
        if (this.tripMeters < 0) {
            return;
        }
        this.handler.removeCallbacks(this.tick);
        this.handler.postDelayed(this.tick, 250L);
    }

    void unitTick() {
        if (this.tripMeters < 0) {
            return;
        }
        sendRemain();
        scheduleTick();
    }
}
