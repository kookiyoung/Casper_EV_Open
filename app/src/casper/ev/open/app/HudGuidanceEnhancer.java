package casper.ev.open.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pure-Java guidance enhancer for Casper EV HUD (API 19 compatible, zero Android deps):
 *  1. Tunnel TBT distance dead-reckoning from calibrated vehicle speed (tx=33) when AA GPS stalls.
 *  2. GPS upward-spike guard for transient tunnel/bridge distance glitches.
 *  3. Near-destination early-drop compensation (holds final maneuver down to 0 m smoothly).
 *  4. AA recommended lane estimation (±50 m tolerance vs stock MNSoft 0xF1 lanes) + destination-change reset.
 */
public final class HudGuidanceEnhancer {

    public static final int LANE_MATCH_TOLERANCE_M = 50;
    public static final long TUNNEL_STALE_MS = 1800L;
    public static final long TUNNEL_MAX_DURATION_MS = 120000L;
    public static final float TUNNEL_MAX_DROP_M = 2500f;
    public static final float SPIKE_UP_THRESHOLD_M = 80f;
    public static final long SPIKE_CONFIRM_MS = 2000L;
    public static final int NEAR_DEST_MAX_M = 180;
    public static final int NEAR_FINAL_TURN_MAX_M = 100;
    public static final long NEAR_HOLD_MAX_MS = 12000L;
    public static final long NEAR_HOLD_STOP_MS = 4000L;

    public static final class TbtResult {
        public final boolean active;
        public final String dir;
        public final int distM;
        public final int ev;
        public final int side;
        public final int exit;
        public final int ang;
        public final String road;
        public final int code;
        public final boolean deadReckoning;
        public final boolean nearDestHold;

        TbtResult(boolean active, String dir, int distM, int ev, int side, int exit,
                  int ang, String road, int code, boolean deadReckoning, boolean nearDestHold) {
            this.active = active;
            this.dir = dir != null ? dir : "NONE";
            this.distM = distM;
            this.ev = ev;
            this.side = side;
            this.exit = exit;
            this.ang = ang;
            this.road = road != null ? road : "";
            this.code = code;
            this.deadReckoning = deadReckoning;
            this.nearDestHold = nearDestHold;
        }

        static TbtResult inactive() {
            return new TbtResult(false, "NONE", 0, 0, 0, 0, 0, "", 0, false, false);
        }
    }

    private String lastTurnKey = "";
    private String lastDestName = "";
    private boolean destChangedFlag = false;
    private int lastRawDistM = -1;
    private long lastRawDistChangedAtMs = 0L;
    private float deadReckonDistF = -1f;
    private long deadReckonStartMs = 0L;
    private long lastTickMs = 0L;
    private int lastSpeedKmh = 0;

    private String lastDir = "NONE";
    private int lastEv = 0;
    private int lastSide = 0;
    private int lastExit = 0;
    private int lastAng = 0;
    private String lastRoad = "";
    private int lastCode = 0;

    private int pendingJumpDistM = -1;
    private long pendingJumpSinceMs = 0L;

    private boolean holdActive = false;
    private String holdDir = "NONE";
    private int holdEv = 0;
    private int holdSide = 0;
    private int holdExit = 0;
    private int holdAng = 0;
    private String holdRoad = "";
    private int holdCode = 0;
    private float holdDistF = 0f;
    private long holdStartMs = 0L;
    private long holdStoppedSinceMs = 0L;

    public synchronized void onAaTbtPacket(long nowMs, boolean live, String dir, int rawDistM,
                                           int ev, int side, int rExit, int rAng, String road,
                                           int code, String destName, boolean destArrived) {
        String safeDir = (dir != null && dir.length() > 0) ? dir : "NONE";
        String safeRoad = road != null ? road : "";
        String safeDest = destName != null ? destName : "";

        if (safeDest.length() > 0 && lastDestName.length() > 0 && !safeDest.equals(lastDestName)) {
            destChangedFlag = true;
            holdActive = false;
            pendingJumpDistM = -1;
            pendingJumpSinceMs = 0L;
            deadReckonStartMs = 0L;
            lastRawDistM = -1;
            deadReckonDistF = -1f;
        }
        if (safeDest.length() > 0) {
            lastDestName = safeDest;
        }

        if (!live) {
            if (!holdActive && lastRawDistM >= 0) {
                float eff = (deadReckonDistF >= 0f) ? deadReckonDistF : (float) lastRawDistM;
                boolean nearDest = (lastEv == 19 && eff > 0f && eff <= NEAR_DEST_MAX_M);
                boolean nearFinalTurn = (!"NONE".equals(lastDir) && eff > 0f
                        && eff <= NEAR_FINAL_TURN_MAX_M && lastSpeedKmh >= 5);
                if (nearDest || nearFinalTurn) {
                    holdActive = true;
                    holdDir = lastDir;
                    holdEv = lastEv;
                    holdSide = lastSide;
                    holdExit = lastExit;
                    holdAng = lastAng;
                    holdRoad = lastRoad;
                    holdCode = lastCode;
                    holdDistF = eff;
                    holdStartMs = nowMs;
                    holdStoppedSinceMs = 0L;
                }
            }
            lastTurnKey = "";
            lastRawDistM = -1;
            deadReckonDistF = -1f;
            deadReckonStartMs = 0L;
            pendingJumpDistM = -1;
            pendingJumpSinceMs = 0L;
            return;
        }

        holdActive = false;
        holdStoppedSinceMs = 0L;
        lastDir = safeDir;
        lastEv = ev;
        lastSide = side;
        lastExit = rExit;
        lastAng = rAng;
        lastRoad = safeRoad;
        lastCode = code;

        String key = safeDir + "|" + ev + "|" + side + "|" + safeRoad;
        boolean turnChanged = !key.equals(lastTurnKey);
        int clampedDist = Math.max(0, rawDistM);
        if (turnChanged || lastRawDistM < 0 || destArrived) {
            lastTurnKey = key;
            lastRawDistM = clampedDist;
            deadReckonDistF = (float) clampedDist;
            lastRawDistChangedAtMs = nowMs;
            deadReckonStartMs = 0L;
            pendingJumpDistM = -1;
            pendingJumpSinceMs = 0L;
            return;
        }

        if (clampedDist != lastRawDistM) {
            if (lastSpeedKmh >= 15 && deadReckonDistF >= 0f
                    && clampedDist > deadReckonDistF + SPIKE_UP_THRESHOLD_M) {
                if (pendingJumpDistM < 0 || Math.abs(clampedDist - pendingJumpDistM) > 100) {
                    pendingJumpDistM = clampedDist;
                    pendingJumpSinceMs = nowMs;
                    return;
                } else if ((nowMs - pendingJumpSinceMs) < SPIKE_CONFIRM_MS) {
                    pendingJumpDistM = clampedDist;
                    return;
                }
            }
            lastRawDistM = clampedDist;
            deadReckonDistF = (float) clampedDist;
            lastRawDistChangedAtMs = nowMs;
            deadReckonStartMs = 0L;
            pendingJumpDistM = -1;
            pendingJumpSinceMs = 0L;
        }
    }

    public synchronized boolean consumeDestChanged() {
        boolean changed = destChangedFlag;
        destChangedFlag = false;
        return changed;
    }

    public synchronized void onAaEnded() {
        holdActive = false;
        holdStoppedSinceMs = 0L;
        lastDestName = "";
        destChangedFlag = false;
        lastTurnKey = "";
        lastRawDistM = -1;
        deadReckonDistF = -1f;
        deadReckonStartMs = 0L;
        pendingJumpDistM = -1;
        pendingJumpSinceMs = 0L;
        lastDir = "NONE";
        lastEv = 0;
        lastSide = 0;
        lastExit = 0;
        lastAng = 0;
        lastRoad = "";
        lastCode = 0;
    }

    public synchronized TbtResult tick(long nowMs, boolean aaTbtActive, String aaDir, int aaDistM,
                                       int aaEv, int aaSide, int aaExit, int aaAng, String aaRoad,
                                       int aaCode, int speedKmh, boolean aaDestArrived) {
        float dtSec = (lastTickMs > 0L && nowMs > lastTickMs)
                ? Math.min(1.0f, (nowMs - lastTickMs) / 1000.0f)
                : 0f;
        lastTickMs = nowMs;
        lastSpeedKmh = Math.max(0, speedKmh);

        if (aaTbtActive) {
            if (deadReckonDistF < 0f) {
                int clamped = Math.max(0, aaDistM);
                deadReckonDistF = (float) clamped;
                lastRawDistM = clamped;
                lastRawDistChangedAtMs = nowMs;
            }
            if (!aaDestArrived && lastSpeedKmh >= 5
                    && (nowMs - lastRawDistChangedAtMs) >= TUNNEL_STALE_MS) {
                if (deadReckonStartMs == 0L) {
                    deadReckonStartMs = nowMs;
                }
                if ((nowMs - deadReckonStartMs) <= TUNNEL_MAX_DURATION_MS) {
                    float floor = (aaEv == 19) ? 0f : 10f;
                    float minAllowed = Math.max(floor, lastRawDistM - TUNNEL_MAX_DROP_M);
                    deadReckonDistF = Math.max(minAllowed,
                            deadReckonDistF - (lastSpeedKmh / 3.6f) * dtSec);
                }
            }
            return new TbtResult(true, aaDir, Math.max(0, Math.round(deadReckonDistF)),
                    aaEv, aaSide, aaExit, aaAng, aaRoad, aaCode,
                    deadReckonStartMs > 0L, false);
        }

        if (holdActive) {
            if (lastSpeedKmh <= 2) {
                if (holdStoppedSinceMs == 0L) {
                    holdStoppedSinceMs = nowMs;
                }
                if ((nowMs - holdStoppedSinceMs) >= NEAR_HOLD_STOP_MS) {
                    holdActive = false;
                    return TbtResult.inactive();
                }
            } else {
                holdStoppedSinceMs = 0L;
                holdDistF = Math.max(0f, holdDistF - (lastSpeedKmh / 3.6f) * dtSec);
            }
            if ((nowMs - holdStartMs) >= NEAR_HOLD_MAX_MS) {
                holdActive = false;
                return TbtResult.inactive();
            }
            int outDist = Math.max(0, Math.round(holdDistF));
            if (outDist == 0 && (nowMs - holdStartMs) >= 2000L) {
                holdActive = false;
            }
            return new TbtResult(true, holdDir, outDist, holdEv, holdSide, holdExit,
                    holdAng, holdRoad, holdCode, true, true);
        }

        return TbtResult.inactive();
    }

    public static String resolveLanesJson(boolean aaLive, boolean aaDestArrived,
                                          String aaLanesJson, String stockLanesJson,
                                          int stockLaneDistM, long stockLanesAgeMs,
                                          String aaDir, int aaTbtEv, int aaTbtSide, int aaTbtAng,
                                          int effDistM, int speedKmh) {
        if (aaLive && !aaDestArrived && hasValidLanes(aaLanesJson)) {
            if (hasRecommendedLane(aaLanesJson)) {
                return aaLanesJson;
            }
            String target = (effDistM > 0 && effDistM <= 500)
                    ? mapTargetManeuver(aaDir, aaTbtEv, aaTbtSide, aaTbtAng)
                    : "STRAIGHT";
            return applyInferredRecommendations(aaLanesJson, target);
        }

        if (hasValidLanes(stockLanesJson) && stockLanesAgeMs >= 0L
                && (speedKmh <= 2 || stockLanesAgeMs <= 30000L)) {
            if (!aaLive || aaDestArrived) {
                return stockLanesJson;
            }
            int adjLaneDist = (stockLaneDistM > 0)
                    ? Math.max(0, stockLaneDistM - Math.round((speedKmh / 3.6f) * (stockLanesAgeMs / 1000.0f)))
                    : -1;
            String target;
            if (adjLaneDist > 0) {
                if (Math.abs(effDistM - adjLaneDist) <= LANE_MATCH_TOLERANCE_M) {
                    target = mapTargetManeuver(aaDir, aaTbtEv, aaTbtSide, aaTbtAng);
                } else if (adjLaneDist < effDistM - LANE_MATCH_TOLERANCE_M) {
                    target = "STRAIGHT";
                } else {
                    return stockLanesJson;
                }
            } else {
                if (effDistM > 0 && effDistM <= 450) {
                    target = mapTargetManeuver(aaDir, aaTbtEv, aaTbtSide, aaTbtAng);
                } else {
                    target = "STRAIGHT";
                }
            }
            return applyInferredRecommendations(stockLanesJson, target);
        }

        return "";
    }

    private static boolean hasValidLanes(String json) {
        return json != null && json.length() > 2 && json.charAt(0) == '[';
    }

    private static boolean hasRecommendedLane(String json) {
        return json.indexOf("\"rec\":true") >= 0 || json.indexOf("\"hi\":true") >= 0;
    }

    private static String mapTargetManeuver(String aaDir, int aaTbtEv, int aaTbtSide, int aaTbtAng) {
        String d = aaDir != null ? aaDir.toUpperCase(Locale.US) : "";
        if ("ROUNDABOUT".equals(d) || aaTbtEv == 11 || aaTbtEv == 12 || aaTbtEv == 13) {
            if (aaTbtAng >= 45 && aaTbtAng <= 135) {
                return "RIGHT";
            }
            if (aaTbtAng >= 136 && aaTbtAng <= 225) {
                return "STRAIGHT";
            }
            if (aaTbtAng >= 226 && aaTbtAng <= 315) {
                return "LEFT";
            }
            if (aaTbtAng > 315) {
                return "UTURN";
            }
            if (aaTbtSide == 1) {
                return "LEFT";
            }
            if (aaTbtSide == 2) {
                return "RIGHT";
            }
            return "STRAIGHT";
        }
        if ("LEFT".equals(d) || "SHARP_LEFT".equals(d)) {
            return "LEFT";
        }
        if ("SLIGHT_LEFT".equals(d)) {
            return "SLIGHT_LEFT";
        }
        if ("RIGHT".equals(d) || "SHARP_RIGHT".equals(d)) {
            return "RIGHT";
        }
        if ("SLIGHT_RIGHT".equals(d)) {
            return "SLIGHT_RIGHT";
        }
        if ("UTURN".equals(d) || "UTURN_LEFT".equals(d) || "UTURN_RIGHT".equals(d)) {
            return "UTURN";
        }
        if ("STRAIGHT".equals(d)) {
            return "STRAIGHT";
        }
        return "";
    }

    private static String primaryDir(String target) {
        return target != null ? target : "";
    }

    private static String fallbackDir(String target) {
        if ("LEFT".equals(target)) {
            return "SLIGHT_LEFT";
        }
        if ("SLIGHT_LEFT".equals(target)) {
            return "LEFT";
        }
        if ("RIGHT".equals(target)) {
            return "SLIGHT_RIGHT";
        }
        if ("SLIGHT_RIGHT".equals(target)) {
            return "RIGHT";
        }
        if ("UTURN".equals(target)) {
            return "LEFT";
        }
        return "";
    }

    private static final class ParsedLane {
        final List<String> dirs = new ArrayList<String>(4);
    }

    static String applyInferredRecommendations(String lanesJson, String target) {
        if (!hasValidLanes(lanesJson) || target == null || target.length() == 0) {
            return lanesJson != null ? lanesJson : "";
        }
        List<ParsedLane> lanes = parseLanes(lanesJson);
        if (lanes.isEmpty()) {
            return lanesJson;
        }
        String primary = primaryDir(target);
        String fallback = fallbackDir(target);

        boolean[] recFlags = new boolean[lanes.size()];
        int matches = 0;
        for (int i = 0; i < lanes.size(); i++) {
            if (containsDir(lanes.get(i).dirs, primary)) {
                recFlags[i] = true;
                matches++;
            }
        }
        if (matches == 0 && fallback.length() > 0) {
            for (int i = 0; i < lanes.size(); i++) {
                if (containsDir(lanes.get(i).dirs, fallback)) {
                    recFlags[i] = true;
                    matches++;
                }
            }
        }
        if (matches == 0) {
            return lanesJson;
        }

        StringBuilder sb = new StringBuilder(lanesJson.length() + 16);
        sb.append('[');
        for (int i = 0; i < lanes.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append("{\"dirs\":[");
            List<String> dirs = lanes.get(i).dirs;
            for (int j = 0; j < dirs.size(); j++) {
                if (j > 0) {
                    sb.append(',');
                }
                sb.append('"').append(dirs.get(j)).append('"');
            }
            sb.append("],\"rec\":").append(recFlags[i]).append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private static boolean containsDir(List<String> dirs, String target) {
        for (int i = 0; i < dirs.size(); i++) {
            if (target.equals(dirs.get(i))) {
                return true;
            }
        }
        return false;
    }

    private static List<ParsedLane> parseLanes(String json) {
        List<ParsedLane> out = new ArrayList<ParsedLane>(8);
        int n = json.length();
        int idx = 0;
        while (idx < n) {
            int objStart = json.indexOf('{', idx);
            if (objStart < 0) {
                break;
            }
            int objEnd = json.indexOf('}', objStart + 1);
            if (objEnd < 0) {
                break;
            }
            int dirsKey = json.indexOf("\"dirs\"", objStart);
            if (dirsKey >= 0 && dirsKey < objEnd) {
                int arrStart = json.indexOf('[', dirsKey);
                int arrEnd = (arrStart >= 0) ? json.indexOf(']', arrStart + 1) : -1;
                if (arrStart >= 0 && arrEnd > arrStart && arrEnd < objEnd) {
                    ParsedLane lane = new ParsedLane();
                    int p = arrStart + 1;
                    while (p < arrEnd) {
                        int q1 = json.indexOf('"', p);
                        if (q1 < 0 || q1 >= arrEnd) {
                            break;
                        }
                        int q2 = json.indexOf('"', q1 + 1);
                        if (q2 < 0 || q2 > arrEnd) {
                            break;
                        }
                        String d = json.substring(q1 + 1, q2);
                        if (d.length() > 0) {
                            lane.dirs.add(d);
                        }
                        p = q2 + 1;
                    }
                    if (!lane.dirs.isEmpty()) {
                        out.add(lane);
                    }
                }
            }
            idx = objEnd + 1;
        }
        return out;
    }
}
