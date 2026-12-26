package hmgapi.mods.wireless;

import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;
import android.text.format.DateFormat;
import hmgapi.hook.Car;
import hmgapi.hook.Cluster;
import hmgapi.hook.ProjectionHooks;
import hmgapi.mods.wireless.AaTurns;
import hmgapi.mods.wireless.PhoneBar;
import java.io.UnsupportedEncodingException;
import java.util.Calendar;

/* loaded from: classes.dex */
final class AaTurnsFit implements AaTbt {
    static final int BAR_FAR = 0;
    static final int BAR_FAR_ERR = -1;
    static final int CLEAR_DIST_ERR = -3;
    static final int CLEAR_EST_POINT = 15;
    static final int CLEAR_ICON = 8;
    static final int CLEAR_TIME = 3;
    static final int CLEAR_UNIT = 15;
    static final long CROSSROAD_MS = 10000;
    static final int DEPART = 1;
    static final int DESTINATION = 19;
    static final int DIAG_DROP_STEP = 50;
    static final int DIAG_LOGS_MAX = 1200;
    static final int DISPLAY_RESEARCH = 10;
    static final int D_EXPRESSWAY = 1050;
    static final int D_GENERAL = 350;
    static final int D_MIN = 30;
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
    static final long JUMP_MAX_MS = 3000;
    static final int JUMP_SLACK = 20;
    static final int JUMP_SPEED = 40;
    static final int KILOMETERS = 2;
    static final int KILOMETERS_P1 = 3;
    static final byte LANES = -15;
    static final int LEFT = 1;
    static final int MERGE = 10;
    static final int METERS = 1;
    static final int MILES = 4;
    static final int MILES_P1 = 5;
    static final int NAME_CHANGE = 2;
    static final long NAME_HOLD_MS = 8000;
    static final int NEAR_EXIT_LEFT = 18;
    static final int NEAR_EXIT_MARGIN = 50;
    static final int NEAR_EXIT_RIGHT = 17;
    static final int NEAR_NEW_TURN_JUMP = 100;
    static final int NEAR_OVERPASS_L = 44;
    static final int NEAR_PASS_RISE = 20;
    static final int NEAR_ROUNDABOUT_R = 32;
    static final int NEAR_TURN = 13;
    static final int NEAR_UNDERPASS = 46;
    static final int NEAR_UTURN = 31;
    static final int OFF_RAMP = 8;
    static final int ON_RAMP = 7;
    static final int PASS_WOBBLE = 5;
    static final long PEND_WAIT_MS = 2000;
    static final long REROUTE_WAIT_MS = 3000;
    static final int RIGHT = 2;
    static final int ROUNDABOUT_ENTER = 11;
    static final int ROUNDABOUT_ENTER_AND_EXIT = 13;
    static final int ROUNDABOUT_EXIT = 12;
    static final boolean ROUNDABOUT_LEFT_IS_A = true;
    static final int SAME_PASSED_NEAR = 50;
    static final int SHARP_TURN = 5;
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
    String crossroad;
    long crossroadAt;
    boolean destArrived;
    String destName;
    AaTurns.Sink diag;
    int direction;
    int displayType;
    long distAt;
    boolean distStale;
    float distance;
    int estPoint;
    int event;
    String facilityDiagKey;
    boolean focusNative;
    final Handler handler;
    String heldKey;
    String heldName;
    boolean hudFresh;
    int hudNext;
    String hudRoad;
    int hudThird;
    long jumpSince;
    int laneCount;
    long laneFrameAt;
    boolean laneFrameShown;
    String laneKey;
    AaTurns.Sink log;
    int nameAngle;
    boolean nameHeld;
    int nameHoldLogs;
    int nameNumber;
    boolean namePend;
    String nameRoad;
    int nameSide;
    boolean navLive;
    int nearFirst;
    String nearKey;
    boolean nearOn;
    int nextGapM;
    boolean rerouting;
    String road;
    boolean samePend;
    int sentGen;
    boolean timerFailLogged;
    int tripGen;
    int tripUnit;
    int turnAngle;
    long turnAt;
    boolean turnInReroute;
    boolean turnInRoute;
    String turnKey;
    int turnLogs;
    int turnNumber;
    boolean turnPassed;
    int turnSide;
    boolean turnSinceDist;
    int unit;
    static final String[] UNDERPASS_WORDS = StockTbt.UNDERPASS_WORDS;
    static final String[] OVERPASS_WORDS = StockTbt.OVERPASS_WORDS;
    static final String[] FACILITY_NOT_WORDS = StockTbt.FACILITY_NOT_WORDS;
    final PhoneBar.Sender barOut = new PhoneBar.Sender();
    int diagLast = -1;
    int diagPrev = -1;
    long clock = -1;
    int remainMeters = -1;
    int nearLast = -1;
    boolean nameHold = ROUNDABOUT_LEFT_IS_A;
    int nameBase = -1;
    int holdLast = -1;
    int sameBase = -1;
    String lastHudTbtSig = "";
    String lastHudTbtState = "";
    long lastHudTbtMs = 0L;
    String lastHudLanesJson = null;
    long lastHudLanesMs = 0L;
    String hudNextDir = "NONE";
    int hudNextDistM = 0;
    String hudThirdDir = "NONE";
    int hudThirdDistM = 0;
    final Runnable nameDue = new Runnable() { // from class: hmgapi.mods.wireless.AaTurnsFit.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                AaTurnsFit.this.onNameDue();
            } catch (Throwable th) {
                AaTurnsFit.this.timerFailed(th);
            }
        }
    };
    final Runnable rerouteDue = new Runnable() { // from class: hmgapi.mods.wireless.AaTurnsFit.2
        @Override // java.lang.Runnable
        public void run() {
            try {
                AaTurnsFit.this.onRerouteDue();
            } catch (Throwable th) {
                AaTurnsFit.this.timerFailed(th);
            }
        }
    };
    final Runnable tick = new Runnable() { // from class: hmgapi.mods.wireless.AaTurnsFit.3
        @Override // java.lang.Runnable
        public void run() {
            try {
                AaTurnsFit.this.unitTick();
            } catch (Throwable th) {
                AaTurnsFit.this.timerFailed(th);
            }
        }
    };
    int tripMeters = -1;
    int tripSeconds = -1;
    int lastUsm = -2;
    int hudType = -1;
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
        if (i == 10 || i == STRAIGHT) {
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

    static int stockSide(int i) {
        if (i == 1) {
            return 1;
        }
        return i == 2 ? 2 : 0;
    }

    static int dynamicD(int i, int i2) {
        return StockTbt.dynamicD(i, i2);
    }

    void dropRerouteDue() {
        this.handler.removeCallbacks(this.rerouteDue);
    }

    void onRerouteDue() {
        if (!this.navLive || this.focusNative || this.rerouting || !this.turnInRoute || this.samePend || this.namePend) {
            return;
        }
        if (this.event == 0 && this.displayType == 0) {
            return;
        }
        AaTurns.Sink sink = this.log;
        if (sink != null) {
            sink.line("AA: no turn or distance 3 s after rerouting, turn resent without distance");
        }
        sendTurn();
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void focusPhone() {
        String str;
        if (this.focusNative) {
            this.focusNative = false;
            dropRerouteDue();
            if (this.navLive && (str = this.destName) != null && str.length() > 0) {
                sendDestName();
            }
            if (this.navLive && this.rerouting) {
                sendRerouting();
            }
        }
    }

    private void sent() {
        this.clearedByStop = false;
    }

    static AaTbt make(boolean z, boolean z2, Context context, Cluster cluster, Handler handler, AaTurns.Sink sink) {
        if (z) {
            AaTurnsFit aaTurnsFit = new AaTurnsFit(context, cluster, handler);
            aaTurnsFit.nameHold = z2;
            aaTurnsFit.log = sink;
            return aaTurnsFit;
        }
        AaTurns aaTurns = new AaTurns(context, cluster, handler);
        aaTurns.log = sink;
        return aaTurns;
    }

    AaTurnsFit(Context context, Cluster cluster, Handler handler) {
        this.context = context;
        this.cluster = cluster;
        this.handler = handler;
    }

    long now() {
        long j = this.clock;
        return j >= 0 ? j : SystemClock.elapsedRealtime();
    }

    void sendCrossroad(String str) {
        if (this.focusNative) {
            return;
        }
        String str2 = str == null ? "" : str;
        long now = now();
        if (!str2.equals(this.crossroad) || now - this.crossroadAt >= 10000) {
            this.cluster.crossroadName(str);
            sent();
            this.crossroad = str2;
            this.crossroadAt = now;
        }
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
                this.destArrived = false;
                this.laneKey = "";
                this.lastHudLanesJson = null;
                if (this.laneFrameShown) {
                    lanesClear("dest");
                }
                broadcastHudLanes("");
                this.destName = "";
                sendDestName();
                this.destName = null;
            } else {
                if (i4 >= 0) {
                    this.estPoint = i4;
                }
                if (!str.equals(this.destName)) {
                    this.destArrived = false;
                    this.laneKey = "";
                    this.lastHudLanesJson = null;
                    if (this.laneFrameShown) {
                        lanesClear("dest");
                    }
                    broadcastHudLanes("");
                    this.destName = str;
                    sendDestName();
                }
            }
        } else {
            if (i2 != EV_AHEAD_END) {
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
                dropRerouteDue();
                if (!this.nameHold) {
                    if (setTurn(str, i, i2, i3, i4)) {
                        sendTurn();
                        return;
                    }
                    return;
                }
                if (i2 == 2) {
                    if (this.nameHeld || this.namePend) {
                        keepName(str, i, i3, i4);
                        if (!this.nameHeld || this.samePend) {
                            return;
                        }
                        sendTurn();
                        return;
                    }
                    if (holdsName()) {
                        keepName(str, i, i3, i4);
                        this.namePend = ROUNDABOUT_LEFT_IS_A;
                        this.nameBase = this.samePend ? -1 : this.remainMeters;
                        armDue();
                        return;
                    }
                } else {
                    String str2 = this.heldKey;
                    if (str2 != null) {
                        if (!str2.equals(i2 + " " + i + " " + i3)) {
                            this.heldName = null;
                            this.heldKey = null;
                        }
                    }
                    this.turnAt = now();
                    this.turnPassed = false;
                    this.namePend = false;
                    this.nameHeld = false;
                    this.nameRoad = null;
                }
                if (setTurn(str, i, i2, i3, i4) && !this.samePend) {
                    sendTurn();
                }
                armDue();
                return;
            }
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
        }
    }

    private void keepName(String str, int i, int i2, int i3) {
        this.nameRoad = str;
        this.nameSide = i;
        this.nameAngle = i2;
        this.nameNumber = i3;
    }

    boolean holdsName() {
        if (!this.navLive || this.rerouting || this.turnPassed || this.turnAt == 0 || now() - this.turnAt >= NAME_HOLD_MS) {
            return false;
        }
        switch (this.event) {
        }
        return false;
    }

    void armDue() {
        this.handler.removeCallbacks(this.nameDue);
        if (this.samePend || this.namePend) {
            this.handler.postDelayed(this.nameDue, PEND_WAIT_MS);
        } else if (this.nameHeld) {
            this.handler.postDelayed(this.nameDue, Math.max(0L, (this.turnAt + NAME_HOLD_MS) - now()));
        }
    }

    void onNameDue() {
        boolean z;
        boolean z2 = this.samePend;
        boolean z3 = ROUNDABOUT_LEFT_IS_A;
        if (z2) {
            this.samePend = false;
            int i = this.remainMeters;
            if (i >= 0 && i <= 50) {
                newTurnNoDistance();
            }
            if (this.namePend && this.nameBase < 0) {
                this.nameBase = this.remainMeters;
            }
            z = ROUNDABOUT_LEFT_IS_A;
        } else {
            z = false;
        }
        if (this.namePend && heldAgain()) {
            this.namePend = false;
            this.nameHeld = ROUNDABOUT_LEFT_IS_A;
            this.holdLast = this.remainMeters;
        } else if (this.namePend) {
            this.namePend = false;
            releaseName();
        } else if (!this.nameHeld || now() - this.turnAt < NAME_HOLD_MS) {
            z3 = z;
        } else {
            releaseName();
        }
        if (z3) {
            sendTurn();
        }
        armDue();
    }

    boolean heldAgain() {
        String str;
        String str2 = this.heldName;
        if (str2 != null && str2.equals(this.nameRoad) && (str = this.heldKey) != null) {
            if (str.equals(this.event + " " + this.turnSide + " " + this.turnAngle) && !this.turnPassed && this.turnAt != 0 && now() - this.turnAt < NAME_HOLD_MS) {
                return ROUNDABOUT_LEFT_IS_A;
            }
        }
        return false;
    }

    private void newTurnNoDistance() {
        lanesClear("passed");
        this.remainMeters = -1;
        this.nearOn = false;
        this.nearLast = -1;
        this.nearKey = null;
        this.turnSinceDist = ROUNDABOUT_LEFT_IS_A;
    }

    void timerFailed(Throwable th) {
        AaTurns.Sink sink;
        if (this.timerFailLogged || (sink = this.log) == null) {
            return;
        }
        this.timerFailLogged = ROUNDABOUT_LEFT_IS_A;
        sink.line("AA: timer error " + th.getClass().getSimpleName());
    }

    void forgetName() {
        this.namePend = false;
        this.nameHeld = false;
        this.heldName = null;
        this.heldKey = null;
        this.samePend = false;
        this.nameRoad = null;
        this.turnAt = 0L;
        this.turnPassed = false;
        this.handler.removeCallbacks(this.nameDue);
    }

    void releaseName() {
        this.nameHeld = false;
        this.namePend = false;
        this.heldName = null;
        this.heldKey = null;
        String str = this.nameRoad;
        this.nameRoad = null;
        this.turnAt = 0L;
        this.holdLast = -1;
        setTurn(str, this.nameSide, 2, this.nameAngle, this.nameNumber);
    }

    String shownRoad() {
        String str;
        return (!this.nameHeld || (str = this.nameRoad) == null || str.length() <= 0) ? this.road : this.nameRoad;
    }

    boolean setTurn(String str, int i, int i2, int i3, int i4) {
        boolean equals;
        this.hudFresh = false;
        if (this.rerouting) {
            this.turnInReroute = ROUNDABOUT_LEFT_IS_A;
        }
        this.turnInRoute = ROUNDABOUT_LEFT_IS_A;
        String str2 = this.road;
        boolean z = str2 == null ? ROUNDABOUT_LEFT_IS_A : false;
        boolean z2 = (i2 == this.event && i == this.turnSide && i3 == this.turnAngle) ? ROUNDABOUT_LEFT_IS_A : false;
        if (str == null) {
            equals = str2 == null ? ROUNDABOUT_LEFT_IS_A : false;
        } else {
            equals = str.equals(str2);
        }
        if (!z2) {
            this.remainMeters = -1;
        }
        if (i2 != DESTINATION) {
            this.destArrived = false;
        }
        if (!z2) {
            lanesClear("turn");
        }
        facilityDiag(str, i, i2);
        boolean z3 = (!this.nameHold || i2 == 2 || !z2 || equals || this.remainMeters < 0) ? false : ROUNDABOUT_LEFT_IS_A;
        this.samePend = z3;
        if (z3) {
            this.sameBase = this.remainMeters;
        }
        this.turnSinceDist = (z2 && equals) ? false : ROUNDABOUT_LEFT_IS_A;
        this.event = i2;
        this.road = str;
        this.turnSide = i;
        this.turnAngle = i3;
        this.turnNumber = i4;
        switch (i2) {
            case 0:
                this.displayType = EV_AHEAD;
                return ROUNDABOUT_LEFT_IS_A;
            case 1:
                if (z) {
                    if (!this.focusNative) {
                        this.cluster.destinationName(0, str);
                        sent();
                    }
                    this.distance = -1.0f;
                } else {
                    setTurnType(i2, i);
                }
                return ROUNDABOUT_LEFT_IS_A;
            case 2:
            case 3:
            case 4:
            case 5:
            case 10:
            case STRAIGHT /* 14 */:
                setTurnType(i2, i);
                return ROUNDABOUT_LEFT_IS_A;
            case 6:
                if (i == 3) {
                    this.turnSide = 1;
                }
                setTurnType(i2, this.turnSide);
                return ROUNDABOUT_LEFT_IS_A;
            case 7:
            case 8:
            case FORK /* 9 */:
            case FERRY_BOAT /* 16 */:
                setRampType(i2, i);
                return ROUNDABOUT_LEFT_IS_A;
            case ROUNDABOUT_ENTER /* 11 */:
                if (this.navLive && !this.focusNative && !this.rerouting) {
                    broadcastHudTbt(true);
                }
                return false;
            case FERRY_TRAIN /* 17 */:
                if (this.navLive && !this.focusNative && !this.rerouting) {
                    broadcastHudTbt(true);
                }
                return false;
            case 15:
            case NEAR_EXIT_LEFT /* 18 */:
            default:
                return false;
            case ROUNDABOUT_EXIT /* 12 */:
            case 13:
                setRoundaboutType(i2, i, i3);
                return ROUNDABOUT_LEFT_IS_A;
            case DESTINATION /* 19 */:
                setTurnType(i2, i);
                return ROUNDABOUT_LEFT_IS_A;
        }
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void nextTurnDistance(int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        if ((i4 & FLAG_AHEAD) != 0) {
            int i7 = (i4 >> 10) & 3;
            if (i7 > 2) {
                return;
            }
            this.aheadMeters[i7] = i;
            this.aheadE3[i7] = i3;
            this.aheadUnit[i7] = i4 & 255;
            this.aheadOk[i7] = ROUNDABOUT_LEFT_IS_A;
            return;
        }
        if ((i4 & FLAG_TRIP) != 0) {
            if ((i4 & FLAG_POINT) != 0) {
                int i8 = (i4 >> ROUNDABOUT_EXIT) & 15;
                this.estPoint = i8 <= 4 ? i8 : 0;
            }
            this.tripMeters = i;
            this.tripSeconds = i2;
            this.tripUnit = i4 & 255;
            this.tripGen++;
            sendRemain();
            return;
        }
        dropRerouteDue();
        diagDistance(i, this.turnSinceDist);
        if (nameJump(i)) {
            return;
        }
        boolean z = this.turnSinceDist;
        this.turnSinceDist = false;
        if (this.samePend) {
            this.samePend = false;
            if (i > this.sameBase + 5) {
                newTurnNoDistance();
                this.turnSinceDist = false;
                z = ROUNDABOUT_LEFT_IS_A;
            } else {
                z = false;
            }
        }
        boolean z2 = (z || (i6 = this.remainMeters) < 0 || i <= i6 + 5) ? false : ROUNDABOUT_LEFT_IS_A;
        if (z2 && this.turnAt != 0) {
            this.turnPassed = ROUNDABOUT_LEFT_IS_A;
        }
        if (this.namePend) {
            if (this.nameBase < 0) {
                this.nameBase = i;
            } else {
                this.namePend = false;
                if (z2 || now() - this.turnAt >= NAME_HOLD_MS) {
                    releaseName();
                } else {
                    this.nameHeld = ROUNDABOUT_LEFT_IS_A;
                    this.holdLast = i;
                    this.heldName = this.nameRoad;
                    this.heldKey = this.event + " " + this.turnSide + " " + this.turnAngle;
                    AaTurns.Sink sink = this.log;
                    if (sink != null && (i5 = this.nameHoldLogs) < 20) {
                        this.nameHoldLogs = i5 + 1;
                        sink.line("AA: name change kept icon " + this.displayType + " (ev " + this.event + ")");
                    }
                }
            }
        } else if (this.nameHeld) {
            int i9 = this.holdLast;
            if ((i9 < 0 || i <= i9 + 5) && now() - this.turnAt < NAME_HOLD_MS) {
                this.holdLast = i;
            } else {
                releaseName();
            }
        }
        armDue();
        this.remainMeters = i;
        this.distAt = now();
        setDistance(i, i3, i4);
        setTurnType(this.event, this.turnSide);
        sendTurn();
    }

    boolean nameJump(int i) {
        int i2;
        int i3;
        int i4;
        long now = now();
        if ((this.namePend && this.nameBase >= 0) || this.nameHeld) {
            long j = this.turnAt;
            if (j != 0 && now - j < NAME_HOLD_MS && (i2 = this.remainMeters) >= 0 && !this.distStale && !this.rerouting && i < i2) {
                if (i2 - i <= ((Math.max(0L, now - this.distAt) * 40) / 1000) + 20) {
                    this.jumpSince = 0L;
                    return false;
                }
                if (this.jumpSince == 0) {
                    this.jumpSince = now;
                }
                if (now - this.jumpSince >= 3000) {
                    this.jumpSince = 0L;
                    AaTurns.Sink sink = this.log;
                    if (sink != null && (i4 = this.nameHoldLogs) < 20) {
                        this.nameHoldLogs = i4 + 1;
                        sink.line("AA: low distance for 3 s, taken as the turn's distance");
                    }
                    return false;
                }
                if (this.namePend && this.nameBase >= 0) {
                    this.namePend = false;
                    this.nameHeld = ROUNDABOUT_LEFT_IS_A;
                    this.heldName = this.nameRoad;
                    this.heldKey = this.event + " " + this.turnSide + " " + this.turnAngle;
                    AaTurns.Sink sink2 = this.log;
                    if (sink2 != null && (i3 = this.nameHoldLogs) < 20) {
                        this.nameHoldLogs = i3 + 1;
                        sink2.line("AA: name change kept icon " + this.displayType + " (ev " + this.event + ")");
                    }
                }
                if (this.nameHeld) {
                    this.holdLast = this.remainMeters;
                }
                armDue();
                AaTurns.Sink sink3 = this.diag;
                if (sink3 != null) {
                    try {
                        sink3.line("AA diag: dist " + i + "m ignored (low jump) kept " + this.remainMeters + "m ev " + this.event + " side " + this.turnSide);
                    } catch (Throwable unused) {
                    }
                }
                return ROUNDABOUT_LEFT_IS_A;
            }
        }
        this.jumpSince = 0L;
        return false;
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void status(int i) {
        if (i == 1 || i == 3) {
            if (!this.navLive) {
                this.crossroad = null;
                this.remainMeters = -1;
                this.nearKey = null;
                this.nearLast = -1;
                forgetName();
            }
            this.navLive = ROUNDABOUT_LEFT_IS_A;
            if (i == 3 && !this.rerouting) {
                this.rerouting = ROUNDABOUT_LEFT_IS_A;
                this.destArrived = false;
                this.turnInReroute = false;
                this.distStale = ROUNDABOUT_LEFT_IS_A;
                for (int i2 = 0; i2 < 3; i2++) {
                    this.aheadOk[i2] = false;
                    this.aheadStepOk[i2] = false;
                }
                this.protoAheadActive = false;
                dropRerouteDue();
                this.nearKey = null;
                this.nearLast = -1;
                forgetName();
                this.remainMeters = -1;
                lanesClear("reroute");
                this.laneCount = 0;
                this.laneKey = "";
                broadcastHudLanes("");
                AaTurns.Sink sink = this.log;
                if (sink != null) {
                    sink.line("AA: rerouting, display 10");
                }
                sendRerouting();
                return;
            }
            if (i == 1 && this.rerouting) {
                this.rerouting = false;
                AaTurns.Sink sink2 = this.log;
                if (sink2 != null) {
                    sink2.line("AA: rerouting over");
                }
                if (!this.turnInReroute) {
                    dropRerouteDue();
                    if (this.turnInRoute) {
                        this.handler.postDelayed(this.rerouteDue, 3000L);
                        AaTurns.Sink sink3 = this.log;
                        if (sink3 != null) {
                            sink3.line("AA: rerouting over, waiting for the phone's next distance");
                        }
                    }
                } else if ((this.event != 0 || this.displayType != 0) && !this.samePend && !this.namePend) {
                    sendTurn();
                }
                this.turnInReroute = false;
                return;
            }
            return;
        }
        this.rerouting = false;
        this.destArrived = false;
        this.handler.removeCallbacks(this.tick);
        dropRerouteDue();
        this.turnInRoute = false;
        this.distStale = false;
        this.destName = null;
        this.navLive = false;
        this.remainMeters = -1;
        this.nearKey = null;
        this.nearLast = -1;
        this.tripMeters = -1;
        this.tripSeconds = -1;
        this.estPoint = 0;
        forgetName();
        if (!this.clearedByStop && !this.focusNative) {
            release();
        }
        this.clearedByStop = false;
        this.event = 0;
        this.road = null;
        this.turnSide = 0;
        this.turnAngle = 0;
        this.turnNumber = 0;
        this.unit = 0;
        this.displayType = 0;
        this.direction = 0;
        this.distance = 0.0f;
        this.hudNextDir = "NONE";
        this.hudNextDistM = 0;
        this.hudThirdDir = "NONE";
        this.hudThirdDistM = 0;
        this.protoAheadActive = false;
        for (int k = 0; k < 3; k++) {
            this.aheadOk[k] = false;
            this.aheadStepOk[k] = false;
        }
        this.lastHudLanesMs = 0L;
        broadcastHudTbt(false);
        broadcastHudLanes("");
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void stop() {
        PhoneBar.send(this.context, this.barOut, -1, now());
        boolean z = this.focusNative;
        this.focusNative = ROUNDABOUT_LEFT_IS_A;
        this.destArrived = false;
        dropRerouteDue();
        this.turnInRoute = false;
        this.remainMeters = -1;
        this.nearKey = null;
        this.nearLast = -1;
        forgetName();
        if (!z && this.navLive && !this.clearedByStop) {
            this.handler.removeCallbacks(this.tick);
            release();
            this.clearedByStop = ROUNDABOUT_LEFT_IS_A;
        }
        this.crossroad = null;
        this.event = 0;
        this.road = null;
        this.turnSide = 0;
        this.turnAngle = 0;
        this.turnNumber = 0;
        this.unit = 0;
        this.displayType = 0;
        this.direction = 0;
        this.hudNextDir = "NONE";
        this.hudNextDistM = 0;
        this.hudThirdDir = "NONE";
        this.hudThirdDistM = 0;
        this.protoAheadActive = false;
        for (int k = 0; k < 3; k++) {
            this.aheadOk[k] = false;
            this.aheadStepOk[k] = false;
        }
        this.lastHudLanesMs = 0L;
        broadcastHudTbt(false);
        broadcastHudLanes("");
    }

    @Override // hmgapi.mods.wireless.AaTbt
    public void end() {
        this.handler.removeCallbacks(this.tick);
        dropRerouteDue();
        this.distStale = false;
        forgetName();
        this.nameHoldLogs = 0;
        PhoneBar.send(this.context, this.barOut, -1, now());
        if (this.navLive) {
            status(2);
        } else {
            this.hudNextDir = "NONE";
            this.hudNextDistM = 0;
            this.hudThirdDir = "NONE";
            this.hudThirdDistM = 0;
            this.protoAheadActive = false;
            for (int k = 0; k < 3; k++) {
                this.aheadOk[k] = false;
                this.aheadStepOk[k] = false;
            }
            this.lastHudLanesMs = 0L;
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
        if (this.rerouting) {
            this.cluster.tbtInfo(10, 0, 0.0f, 0.0f, CLEAR_DIST_ERR, 0, 15, 0, 0);
            PhoneBar.send(this.context, this.barOut, 0, now());
            sent();
            return;
        }
        float f2 = this.distStale ? -1.0f : f;
        if (f2 < 0.0f) {
            i = 254;
            i2 = -2;
        } else {
            i = 0;
            i2 = -1;
        }
        int[] near = f2 < 0.0f ? null : near();
        logTurn(near);
        sendCrossroad(near != null ? shownRoad() : "");
        Cluster cluster = this.cluster;
        if (near != null) {
            cluster.tbtInfo(near[0], near[1], near[2] * 7.5f, f2, 0, 0, this.unit, near[3], 0);
        } else {
            cluster.tbtInfo(this.displayType, 0, 0.0f, f2, 0, 0, this.unit, i, i2);
        }
        PhoneBar.send(this.context, this.barOut, near != null ? near[3] : 0, now());
        sent();
        sendHudList();
        sendHudDistance();
        broadcastHudTbt(true);
    }

    void diagDistance(int i, boolean z) {
        String str;
        String str2;
        AaTurns.Sink sink = this.diag;
        if (sink == null) {
            return;
        }
        int i2 = this.diagPrev;
        this.diagPrev = i;
        String str3 = "new";
        if (!z && i2 >= 0) {
            try {
                int i3 = this.diagLast;
                if (i3 >= 0) {
                    if (i > i2 + 5) {
                        str2 = "rise";
                    } else if (i > i3 - 50) {
                        return;
                    } else {
                        str2 = "drop";
                    }
                    str3 = str2;
                }
            } catch (Throwable unused) {
                return;
            }
        }
        StringBuilder sb = new StringBuilder("AA diag: dist ");
        sb.append(i);
        sb.append("m prev ");
        if (i2 < 0) {
            str = "-";
        } else {
            str = i2 + "m";
        }
        sb.append(str);
        sb.append(" (");
        sb.append(str3);
        sb.append(") ev ");
        sb.append(this.event);
        sb.append(" side ");
        sb.append(this.turnSide);
        sink.line(sb.toString());
        this.diagLast = i;
    }

    void logTurn(int[] iArr) {
        String str;
        int i;
        String str2;
        if (this.log == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(this.event);
        sb.append(" ");
        sb.append(this.turnSide);
        sb.append(" ");
        sb.append(this.turnAngle);
        sb.append(" ");
        sb.append(this.displayType);
        sb.append(" ");
        if (iArr == null) {
            str = "far";
        } else {
            str = iArr[0] + " " + iArr[4];
        }
        sb.append(str);
        String sb2 = sb.toString();
        if (sb2.equals(this.turnKey) || (i = this.turnLogs) >= TURN_LOGS_MAX) {
            return;
        }
        this.turnKey = sb2;
        this.turnLogs = i + 1;
        AaTurns.Sink sink = this.log;
        StringBuilder sb3 = new StringBuilder("AA: turn ev ");
        sb3.append(this.event);
        sb3.append(" side ");
        sb3.append(this.turnSide);
        sb3.append(" angle ");
        sb3.append(this.turnAngle);
        sb3.append(" -> icon ");
        sb3.append(this.displayType);
        if (iArr == null) {
            str2 = " far";
        } else {
            str2 = " near display " + iArr[0] + " bar " + iArr[3] + " d " + iArr[4];
        }
        sb3.append(str2);
        sink.line(sb3.toString());
    }

    void sendRerouting() {
        if (this.focusNative) {
            return;
        }
        this.cluster.tbtInfo(10, 0, 0.0f, 0.0f, CLEAR_DIST_ERR, 0, 15, 0, 0);
        PhoneBar.send(this.context, this.barOut, 0, now());
        this.cluster.crossroadName("");
        this.crossroad = "";
        this.crossroadAt = now();
        this.cluster.tbtSubInfo2C(15, 15, HUD_NO_POINT, 15, 15, HUD_NO_POINT, 15, 15, HUD_NO_POINT);
        this.cluster.turnListNew(new byte[]{HUD_LIST, 0});
        this.hudType = -1;
        this.hudNext = 0;
        this.nextGapM = 0;
        this.hudThird = 0;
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
        broadcastHudTbt(false);
        broadcastHudLanes("");
        sent();
    }

    int[] near() {
        int i;
        if (this.remainMeters < 0) {
            return null;
        }
        String str = this.event + " " + this.turnSide + " " + this.turnAngle;
        int i2 = this.nearLast;
        boolean z = (!str.equals(this.nearKey) || (i2 >= 0 && i2 <= D_MIN && this.remainMeters > i2 + 20) || ((i = this.nearLast) >= 0 && this.remainMeters > i + 100)) ? ROUNDABOUT_LEFT_IS_A : false;
        if (z && str.equals(this.nearKey)) {
            lanesClear("passed");
        }
        if (z) {
            this.nearOn = false;
            this.nearFirst = this.remainMeters;
        } else {
            int i3 = this.remainMeters;
            if (i3 > this.nearFirst) {
                this.nearFirst = i3;
            }
        }
        this.nearLast = this.remainMeters;
        this.nearKey = str;
        int[] nearDisplay = nearDisplay(this.event, this.turnSide, this.displayType, this.direction);
        if (nearDisplay == null) {
            return null;
        }
        int dynamicD = dynamicD((this.event == 8 || this.displayType == 178) ? D_EXPRESSWAY : D_GENERAL, this.nearFirst);
        if (this.remainMeters > (this.nearOn ? dynamicD + 50 : dynamicD)) {
            this.nearOn = false;
            return null;
        }
        this.nearOn = ROUNDABOUT_LEFT_IS_A;
        int[] facilityNear = facilityNear(this.event, this.turnSide, this.road);
        if (facilityNear != null) {
            return new int[]{facilityNear[0], 0, facilityNear[1], bar(this.remainMeters, dynamicD), dynamicD};
        }
        int i4 = nearDisplay[1];
        int i5 = i4 < 0 ? 0 : 1 << i4;
        if (this.event == FORK) {
            i5 |= StockTbt.forkNear(this.turnSide == 1 ? ROUNDABOUT_LEFT_IS_A : false)[1];
        }
        if (this.event == 7) {
            i5 |= StockTbt.onRampNear(stockSide(this.turnSide))[1];
        }
        return new int[]{nearDisplay[0], i5, nearDisplay[2], bar(this.remainMeters, dynamicD), dynamicD};
    }

    static int bar(int i, int i2) {
        return StockTbt.bar(i, i2);
    }

    static int streetBit(int i) {
        return StockTbt.streetBit(i);
    }

    static int slotBit(int i) {
        return streetBit((int) (i * 7.5f));
    }

    static int[] nearDisplay(int i, int i2, int i3, int i4) {
        int i5;
        int i6 = 0;
        if (i3 == 178) {
            return new int[]{178, -1, 0};
        }
        int i7 = NEAR_EXIT_LEFT;
        int i8 = STRAIGHT;
        switch (i) {
            case 3:
            case 4:
            case 5:
                if (i2 != 1 && i2 != 2) {
                    return null;
                }
                if (i == 3) {
                    i7 = 6;
                } else if (i == 4) {
                    i7 = ROUNDABOUT_EXIT;
                }
                if (i2 == 1) {
                    i7 = 48 - i7;
                }
                return new int[]{13, slotBit(i7), i7};
            case 6:
                return new int[]{NEAR_UTURN, -1, i2 == 2 ? ROUNDABOUT_EXIT : 36};
            case 7:
                int[] onRampNear = StockTbt.onRampNear(stockSide(i2));
                return new int[]{onRampNear[0], i2 == 1 ? STRAIGHT : 1, onRampNear[2]};
            case 8:
                int[] iArr = new int[3];
                if (i2 == 1) {
                    iArr[0] = NEAR_EXIT_LEFT;
                    iArr[1] = -1;
                    iArr[2] = 36;
                    return iArr;
                }
                iArr[0] = 17;
                iArr[1] = -1;
                iArr[2] = ROUNDABOUT_EXIT;
                return iArr;
            case FORK /* 9 */:
                if (i2 != 1 && i2 != 2) {
                    return null;
                }
                if (i2 != 1) {
                    i8 = 1;
                }
                return new int[]{13, i8, StockTbt.forkNear(i2 == 1 ? ROUNDABOUT_LEFT_IS_A : false)[2]};
            case 10:
            case STRAIGHT /* 14 */:
                return new int[]{13, 0, 0};
            case ROUNDABOUT_ENTER /* 11 */:
            default:
                return null;
            case ROUNDABOUT_EXIT /* 12 */:
                if (i3 != StockTbt.roundaboutExitFar()) {
                    return null;
                }
                int[] roundaboutExitNear = StockTbt.roundaboutExitNear();
                return new int[]{roundaboutExitNear[0], Integer.numberOfTrailingZeros(roundaboutExitNear[1]), roundaboutExitNear[2]};
            case 13:
                if (i3 == EV_AHEAD || i3 <= 0) {
                    return null;
                }
                if (i3 >= 96 && i3 <= 107) {
                    int[] roundaboutNear = StockTbt.roundaboutNear(i4);
                    return new int[]{roundaboutNear[0], Integer.numberOfTrailingZeros(roundaboutNear[1]), roundaboutNear[2]};
                }
                int i9 = ((i4 % 360) + 360) % 360;
                if (i9 >= 348 || i9 <= ROUNDABOUT_EXIT) {
                    i5 = 0;
                } else {
                    if (i9 <= 168 || i9 >= 192) {
                        i5 = streetBit(i9);
                        i6 = i5 <= 7 ? i5 * 3 : (i5 + 1) * 3;
                    } else {
                        int i10 = i9 > 179 ? 8 : 7;
                        i6 = i9 <= 179 ? (char) 21 : (char) 27;
                        i5 = i10;
                    }
                }
                if (i3 >= 96 && i3 <= 107) {
                    i3 = 32;
                }
                return new int[]{i3, i5, i6};
        }
    }

    static int[] facilityNear(int i, int i2, String str) {
        if (i == 4 || i == 3 || i == FORK) {
            return StockTbt.facilityNear(stockSide(i2), str);
        }
        return null;
    }

    static int facilityWord(String str, String[] strArr) {
        return StockTbt.facilityWord(str, strArr);
    }

    void facilityDiag(String str, int i, int i2) {
        if (this.diag == null) {
            return;
        }
        try {
            String facilityDiag = StockTbt.facilityDiag(null, str);
            if ("none".equals(facilityDiag)) {
                return;
            }
            String str2 = i2 + " " + i + " " + facilityDiag;
            if (str2.equals(this.facilityDiagKey)) {
                return;
            }
            this.facilityDiagKey = str2;
            this.diag.line("AA diag: facility " + facilityDiag + " ev " + i2 + " side " + i);
        } catch (Throwable unused) {
        }
    }

    static boolean tollTurn(int i, int i2, String str) {
        if ((i == STRAIGHT || !(i != 2 || i2 == 1 || i2 == 2)) && StockTbt.toll(str)) {
            return ROUNDABOUT_LEFT_IS_A;
        }
        return false;
    }

    void setDistance(int i, int i2, int i3) {
        int distanceUnit = Car.distanceUnit(this.context);
        if (i >= 0) {
            if (distanceUnit == 0) {
                if (i >= 1000 && (i % 1000 != 0 || i3 >= 4)) {
                    i2 = i;
                    i3 = 2;
                } else if (i3 >= 4) {
                    i3 = 1;
                }
            } else if (distanceUnit == 1) {
                if (i >= 161) {
                    if (i3 < 4) {
                        i2 = (i * 1000) / 1609;
                        i3 = 5;
                    }
                } else if (i3 != 6 && i3 != 7) {
                    i2 = i * 3281;
                    i3 = 6;
                }
            }
        }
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
            } else {
                this.distance = i;
                this.unit = 0;
            }
        } else if (i3 == 2 || i3 == 3) {
            this.unit = 1;
        } else if (i3 == 4 || i3 == 5) {
            this.unit = 2;
        } else if (i3 == 6) {
            this.unit = 3;
        } else if (i3 == 7) {
            this.unit = 4;
        } else {
            this.unit = 15;
        }
        if (this.rerouting) {
            return;
        }
        this.distStale = false;
    }

    void setTurnType(int i, int i2) {
        if (i == 2) {
            if (i2 == 2 || i2 == 1) {
                set(i2, EV_AHEAD_END, 90, 70, 270);
                return;
            } else {
                this.displayType = tollTurn(i, i2, this.road) ? 178 : 65;
                this.direction = 0;
                return;
            }
        }
        if (i == 3) {
            set(i2, 66, D_MIN, 71, 330);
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
            return;
        }
        if (i == 10 || i == STRAIGHT) {
            this.displayType = 65;
            this.direction = 0;
            if (tollTurn(i, i2, this.road)) {
                this.displayType = 178;
                return;
            }
            return;
        }
        if (i != DESTINATION) {
            return;
        }
        if (this.destArrived && this.remainMeters > 130) {
            this.destArrived = false;
        }
        if (StockTbt.arriving(this.remainMeters)) {
            this.destArrived = ROUNDABOUT_LEFT_IS_A;
        }
        this.displayType = StockTbt.destination(stockSide(i2), this.destArrived);
        this.direction = 0;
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
            this.direction = 0;
        }
    }

    void setRampType(int i, int i2) {
        boolean z = ROUNDABOUT_LEFT_IS_A;
        if (i == 7) {
            if (i2 == 2) {
                this.displayType = 161;
                this.direction = D_MIN;
                return;
            } else if (i2 == 1) {
                this.displayType = 162;
                this.direction = 330;
                return;
            } else {
                this.displayType = 160;
                this.direction = 0;
                return;
            }
        }
        int i3 = 8;
        if (i == 8) {
            if (i2 == 2) {
                this.displayType = 164;
                this.direction = D_MIN;
                return;
            } else if (i2 == 1) {
                this.displayType = 165;
                this.direction = 330;
                return;
            } else {
                this.displayType = 163;
                this.direction = 0;
                return;
            }
        }
        if (i != FORK) {
            if (i == FERRY_BOAT) {
                this.displayType = 176;
                this.direction = 0;
                return;
            }
            return;
        }
        if (i2 == 2 || i2 == 1) {
            if (i2 != 1) {
                z = false;
            }
            i3 = StockTbt.forkFar(z);
        }
        this.displayType = i3;
        this.direction = 0;
    }

    void setRoundaboutType(int i, int i2, int i3) {
        if (i == ROUNDABOUT_EXIT) {
            if (i2 == 2) {
                this.displayType = 32;
                return;
            } else {
                this.displayType = StockTbt.roundaboutExitFar();
                this.direction = 0;
                return;
            }
        }
        boolean z = i2 != 2 ? ROUNDABOUT_LEFT_IS_A : false;
        if (z && i3 >= 0 && i3 <= 360) {
            int i4 = (((180 - i3) % 360) + 360) % 360;
            this.displayType = StockTbt.roundaboutFar(i4);
            this.direction = StockTbt.roundaboutClock(i4);
            return;
        }
        if (i3 == 180) {
            this.displayType = z ? 96 : 192;
            this.direction = 0;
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
            this.direction = 0;
        }
    }

    static String hudName(String str, int i) {
        int min = Math.min(str.length(), i / 2);
        if (min > 0 && min < str.length() && Character.isHighSurrogate(str.charAt(min - 1)) && Character.isLowSurrogate(str.charAt(min))) {
            min--;
        }
        return str.substring(0, min);
    }

    void sendHudList() {
        int i;
        int i2;
        int i3 = this.displayType;
        if (i3 == 3 || i3 == 8) {
            if (this.hudType == -2) {
                return;
            }
            this.cluster.turnListNew(new byte[]{HUD_LIST, 0});
            sent();
            this.hudType = -2;
            this.hudNext = 0;
            this.nextGapM = 0;
            this.hudThird = 0;
            this.hudRoad = null;
            return;
        }
        if (i3 < EV_AHEAD) {
            return;
        }
        if (this.aheadOk[0]) {
            i = aheadType(this.aheadEv[0], this.aheadSide[0], this.aheadName[0]);
            i2 = this.aheadOk[1] ? aheadType(this.aheadEv[1], this.aheadSide[1], this.aheadName[1]) : 0;
            this.hudFresh = ROUNDABOUT_LEFT_IS_A;
        } else if (this.hudFresh) {
            i = this.hudNext;
            i2 = this.hudThird;
        } else {
            i = 0;
            i2 = 0;
        }
        String shownRoad = shownRoad();
        if (shownRoad == null) {
            shownRoad = "";
        }
        if (this.hudType == i3 && this.hudNext == i && this.hudThird == i2 && shownRoad.equals(this.hudRoad)) {
            return;
        }
        try {
            byte[] bytes = hudName(shownRoad, HUD_NAME_MAX).getBytes("UTF-16LE");
            int length = bytes.length;
            byte[] bArr = new byte[length + 5];
            bArr[0] = HUD_LIST;
            bArr[1] = (byte) ((i != 0 ? 1 : 0) + 1 + (i2 != 0 ? 1 : 0));
            bArr[2] = (byte) i3;
            bArr[3] = (byte) i;
            bArr[4] = (byte) i2;
            System.arraycopy(bytes, 0, bArr, 5, length);
            this.cluster.turnListNew(bArr);
            sent();
            this.hudType = i3;
            this.hudNext = i;
            this.hudThird = i2;
            this.hudRoad = shownRoad;
        } catch (UnsupportedEncodingException unused) {
        }
    }

    void sendHudDistance() {
        int max;
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        int min;
        if (this.distStale) {
            return;
        }
        float f = this.distance;
        int i7 = this.unit;
        if (f < 0.0f || i7 < 0 || i7 > 4) {
            return;
        }
        float f2 = 1000.0f;
        if (i7 != 1 || f >= 1.0f) {
            int min2 = Math.min((int) f, 4095);
            if (i7 == 1 || i7 == 2) {
                max = Math.max(0, Math.min(FORK, (int) (((f - min2) * 10.0f) + 0.5f)));
                i = i7;
                i2 = min2;
                if (this.hudNext != 0 || (i6 = this.nextGapM) <= 0) {
                    i3 = 0;
                    i4 = 0;
                    i5 = HUD_NO_POINT;
                } else {
                    float f3 = i6;
                    int i8 = Car.distanceUnit(this.context) == 1 ? f3 < 161.0f ? 3 : 2 : f3 < 1000.0f ? 0 : 1;
                    if (i8 != 1) {
                        if (i8 == 2) {
                            f2 = 1609.0f;
                        } else {
                            if (i8 == 3) {
                                f3 *= 3.28084f;
                            }
                            int i9 = (int) f3;
                            min = Math.min(i9, 4095);
                            if (i8 != 1 || i8 == 2) {
                                i3 = i8;
                                i5 = min;
                                i4 = Math.max(0, Math.min(FORK, (int) (((f3 - i9) * 10.0f) + 0.5f)));
                            } else {
                                i3 = i8;
                                i5 = min;
                                i4 = 0;
                            }
                        }
                    }
                    f3 /= f2;
                    int i92 = (int) f3;
                    min = Math.min(i92, 4095);
                    if (i8 != 1) {
                    }
                    i3 = i8;
                    i5 = min;
                    i4 = Math.max(0, Math.min(FORK, (int) (((f3 - i92) * 10.0f) + 0.5f)));
                }
                this.cluster.tbtSubInfo2C(i, max, i2, i3, i4, i5, 0, 0, HUD_NO_POINT);
                sent();
            }
            i = i7;
            i2 = min2;
        } else {
            i2 = (int) ((f * 1000.0f) + 0.5f);
            i = 0;
        }
        max = 0;
        if (this.hudNext != 0) {
        }
        i3 = 0;
        i4 = 0;
        i5 = HUD_NO_POINT;
        this.cluster.tbtSubInfo2C(i, max, i2, i3, i4, i5, 0, 0, HUD_NO_POINT);
        sent();
    }

    void hudBlank() {
        this.laneKey = "";
        this.crossroad = null;
        this.cluster.tbtSubInfo2C(15, 15, HUD_NO_POINT, 15, 15, HUD_NO_POINT, 15, 15, HUD_NO_POINT);
        byte[] bArr = new byte[81];
        bArr[0] = LANES;
        this.cluster.laneInfo(bArr);
        this.hudType = -1;
        this.hudNext = 0;
        this.nextGapM = 0;
        this.hudThird = 0;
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
        this.laneCount = 0;
        this.lastHudLanesMs = 0L;
        this.cluster.turnListNew(new byte[]{HUD_LIST, 0});
        this.cluster.turnListNew(new byte[]{HUD_LIST, 0});
        broadcastHudLanes("");
    }

    void release() {
        PhoneBar.send(this.context, this.barOut, -1, now());
        this.destName = "";
        sendDestName();
        this.destName = null;
        this.cluster.tbtInfo(8, 0, 0.0f, 0.0f, CLEAR_DIST_ERR, 0, 15, 0, -1);
        this.cluster.tbtSubInfo(0.0f, CLEAR_DIST_ERR, 15, 0, 0, 3, 3, 0.0f, -1, 15);
        this.cluster.crossroadName("");
        hudBlank();
        this.laneFrameShown = false;
    }

    void sendDestName() {
        String str = this.destName;
        if (str == null) {
            return;
        }
        if (!this.focusNative || str.length() <= 0) {
            this.cluster.destinationName(0, this.destName);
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
            i = AaTurns.hexByteAny(str, 0);
            if (i < 0 || i > 8) {
                return;
            }
        } else {
            i = 0;
        }
        byte[] bArr = new byte[81];
        bArr[0] = LANES;
        bArr[1] = (byte) i;
        for (int i2 = 0; i2 < i; i2++) {
            int i3 = i2 * 8;
            int hexByte = AaTurns.hexByteAny(str, i3 + 2);
            if (hexByte < 0) {
                return;
            }
            bArr[i2 + 3] = (byte) hexByte;
            for (int i4 = 0; i4 < 3; i4++) {
                int hexByte2 = AaTurns.hexByteAny(str, i3 + 4 + (i4 * 2));
                if (hexByte2 < 0) {
                    return;
                }
                bArr[(i2 * 3) + DESTINATION + i4] = (byte) hexByte2;
            }
        }
        this.laneCount = i;
        if (this.focusNative || this.rerouting) {
            return;
        }
        broadcastHudLanes(str);
        if (str.equals(this.laneKey)) {
            return;
        }
        this.cluster.laneInfo(bArr);
        sent();
        this.laneKey = str;
        this.laneFrameShown = i > 0 ? ROUNDABOUT_LEFT_IS_A : false;
        this.laneFrameAt = now();
        laneDiag(i, "new");
    }

    void broadcastHudTbt(boolean live) {
        if (this.context == null) {
            return;
        }
        try {
            String dir = live ? AaTurns.mapHudDir(this.event, this.turnSide) : "NONE";
            int distM = (live && !this.distStale && this.remainMeters >= 0) ? this.remainMeters : 0;
            String nextDir = (live && this.hudNextDir != null && this.hudNextDir.length() > 0) ? this.hudNextDir : "NONE";
            int nextDistM = (live && !"NONE".equals(nextDir)) ? Math.max(0, this.hudNextDistM) : 0;
            String thirdDir = (live && this.hudThirdDir != null && this.hudThirdDir.length() > 0) ? this.hudThirdDir : "NONE";
            int thirdDistM = (live && !"NONE".equals(thirdDir)) ? Math.max(0, this.hudThirdDistM) : 0;
            String roadStr = live ? shownRoad() : "";
            if (roadStr == null) {
                roadStr = "";
            }
            String destStr = (live && this.destName != null) ? this.destName : "";
            int ev = live ? this.event : 0;
            int side = live ? this.turnSide : 0;
            int rExit = live ? Math.max(0, this.turnNumber) : 0;
            int rAng = live ? Math.max(0, this.turnAngle) : 0;
            int code = live ? Math.max(0, this.displayType) : 0;
            String sig = live + "|" + dir + "|" + distM + "|" + ev + "|" + side + "|" + rExit + "|" + rAng + "|" + code
                    + "|" + nextDir + "|" + nextDistM + "|" + thirdDir + "|" + thirdDistM + "|" + roadStr + "|" + destStr;
            long nowMs = SystemClock.elapsedRealtime();
            if (sig.equals(this.lastHudTbtSig) && (nowMs - this.lastHudTbtMs) < 1000L) {
                return;
            }
            this.lastHudTbtSig = sig;
            this.lastHudTbtMs = nowMs;
            String state = live + "|" + dir + "|" + ev + "|" + side + "|" + rExit + "|" + rAng + "|" + nextDir + "|" + thirdDir;
            if (!state.equals(this.lastHudTbtState)) {
                this.lastHudTbtState = state;
                android.util.Log.i("CasperHUD-AA", "AA TBT live=" + live + " dir=" + dir + " dist=" + distM
                        + " ev=" + ev + " side=" + side + " rExit=" + rExit + " rAng=" + rAng + " code=" + code
                        + " next=" + nextDir + "/" + nextDistM + " third=" + thirdDir + "/" + thirdDistM + " road=" + roadStr);
                if (this.log != null) {
                    this.log.line("HUD AA TBT: live=" + live + " dir=" + dir + " dist=" + distM
                            + " ev=" + ev + " side=" + side + " rExit=" + rExit + " rAng=" + rAng
                            + " next=" + nextDir + "/" + nextDistM + " third=" + thirdDir + "/" + thirdDistM);
                }
            }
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
            intent.putExtra("dest_name", destStr);
            intent.putExtra("dest_arrived", live && (this.destArrived || (ev == DESTINATION && StockTbt.arriving(distM))));
            intent.putExtra("trip_m", (live && this.tripMeters >= 0) ? this.tripMeters : 0);
            if (live && this.tripSeconds >= 0 && this.tripSeconds <= 604800) {
                Calendar etaCal = Calendar.getInstance();
                etaCal.add(Calendar.SECOND, this.tripSeconds);
                int eh = etaCal.get(Calendar.HOUR_OF_DAY);
                int em = etaCal.get(Calendar.MINUTE);
                intent.putExtra("eta_text", String.format(java.util.Locale.US, "%02d:%02d", eh, em));
            } else {
                intent.putExtra("eta_text", "");
            }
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
            String json = AaTurns.parseAaLanesHexToJson(safeRaw);
            long nowMs = SystemClock.elapsedRealtime();
            if (json.equals(this.lastHudLanesJson) && (json.length() == 0 || (nowMs - this.lastHudLanesMs) < 3000L)) {
                return;
            }
            this.lastHudLanesJson = json;
            this.lastHudLanesMs = nowMs;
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

    void lanesClear(String str) {
        if (this.focusNative || !StockTbt.clearLanes(this.laneFrameShown, now() - this.laneFrameAt)) {
            return;
        }
        this.cluster.laneInfo(StockTbt.emptyLanes());
        sent();
        this.laneFrameShown = false;
        this.laneKey = "";
        // Do NOT clear S9 HUD lanes on minor same-intersection "turn" refinements (e.g. angle/name change);
        // only clear when maneuver is actually passed, rerouting, or stopped/ended.
        if (!"turn".equals(str)) {
            broadcastHudLanes("");
        }
        AaTurns.Sink sink = this.diag;
        if (sink != null) {
            try {
                sink.line("AA diag: lanes 0 cleared (" + str + ")");
            } catch (Throwable unused) {
            }
        }
    }

    void laneDiag(int i, String str) {
        AaTurns.Sink sink = this.diag;
        if (sink == null) {
            return;
        }
        try {
            sink.line("AA diag: lanes " + i + " " + str + " (turn " + this.event + " side " + this.turnSide + ")");
        } catch (Throwable unused) {
        }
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

    static int aheadType(int i, int i2, String str) {
        if (tollTurn(i, i2, str)) {
            return 178;
        }
        return aheadType(i, i2);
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
        int i3 = 0;
        int i4 = 0;
        int maxAhead = Math.min(i, 3);
        for (int i5 = 0; i5 < maxAhead; i5++) {
            if (this.aheadOk[i5]) {
                i4++;
            }
        }
        if (i4 > 0) {
            int distanceUnit = Car.distanceUnit(this.context);
            Cluster.Turn[] turnArr = new Cluster.Turn[i4];
            int i6 = 0;
            int i7 = 0;
            while (true) {
                int i8 = 3;
                if (i6 >= maxAhead || i7 >= i4) {
                    break;
                }
                if (this.aheadOk[i6]) {
                    Cluster.Turn turn = new Cluster.Turn();
                    turn.type = aheadType(this.aheadEv[i6], this.aheadSide[i6], this.aheadName[i6]);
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
                        i2 = 0;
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
                            i8 = 0;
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
                i3 = 0;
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
            String d = AaTurns.mapHudDir(this.aheadEv[k], this.aheadSide[k]);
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
            int fDist = this.aheadOk[firstValid] ? Math.max(0, this.aheadMeters[firstValid]) : 0;
            this.nextGapM = fDist;
            this.hudNext = aheadType(this.aheadEv[firstValid], this.aheadSide[firstValid], this.aheadName[firstValid]);
            this.hudThird = secondValid >= 0 ? aheadType(this.aheadEv[secondValid], this.aheadSide[secondValid], this.aheadName[secondValid]) : 0;
            this.hudNextDir = AaTurns.mapHudDir(this.aheadEv[firstValid], this.aheadSide[firstValid]);
            this.hudNextDistM = fDist;
            if (secondValid >= 0) {
                this.hudThirdDir = AaTurns.mapHudDir(this.aheadEv[secondValid], this.aheadSide[secondValid]);
                this.hudThirdDistM = this.aheadOk[secondValid] ? Math.max(0, this.aheadMeters[secondValid]) : 0;
            } else {
                this.hudThirdDir = "NONE";
                this.hudThirdDistM = 0;
            }
            this.protoAheadActive = false;
            this.hudFresh = ROUNDABOUT_LEFT_IS_A;
        } else if (!this.protoAheadActive) {
            this.hudNextDir = "NONE";
            this.hudNextDistM = 0;
            this.hudThirdDir = "NONE";
            this.hudThirdDistM = 0;
        }
        for (int i14 = 0; i14 < 3; i14++) {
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
            int i10 = (i7 * 10) / 1609;
            i = i10 % 10;
            i7 = i10 / 10;
            i2 = 2;
        } else if (i8 == 6) {
            i7 = (i7 * 3281) / 1000;
            i = 0;
            i2 = 3;
        } else if (i8 == 7) {
            i7 = (i7 * 1094) / 1000;
            i = 0;
            i2 = 4;
        } else {
            i = 0;
            i2 = 0;
        }
        int i11 = this.tripSeconds;
        if (i11 >= 500000000) {
            calendar = Calendar.getInstance();
            calendar.setTimeInMillis(i11 * 1000);
        } else if (i11 < 0 || i11 > 604800) {
            calendar = null;
        } else {
            calendar = Calendar.getInstance();
            calendar.add(13, i11);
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
        this.cluster.tbtSubInfo(i7 + (i / 10.0f), 0, i2, i3, i4, i5, i6, f >= 0.0f ? f : 0.0f, f >= 0.0f ? 0 : -1, this.estPoint);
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
