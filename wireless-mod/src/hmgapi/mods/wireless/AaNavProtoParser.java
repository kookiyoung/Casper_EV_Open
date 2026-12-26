package hmgapi.mods.wireless;

/**
 * Lightweight zero-dependency protobuf wire decoder for Android Auto 0x8006
 * (NavigationNotification / NavigationState) raw hex dumps ("S <len> <hex>").
 * Extracts 2nd and 3rd lookahead NavigationStep maneuvers even when phone apps
 * (TMAP, KakaoNavi, Naver Map) omit separate per-step distances in 0x8007.
 *
 * Strictly compatible with Android 4.4.2 (API 19) / Java 7.
 */
final class AaNavProtoParser {

    private AaNavProtoParser() {
    }

    // 43-entry wire-verified ManeuverType table matching aa-tbt-dbfe7bd2.recipe.
    // Bits: side = (entry >> 5) & 3, ev = entry & 31.
    // Index 38 (FERRY_TRAIN) uses 0x71 (side=3, ev=17) so HUD renders rail ferry distinctly.
    private static final int[] MANEUVER_TABLE = {
            0x60, 0x6e, 0x62, 0x23, 0x43, 0x23, 0x43, 0x24, 0x44, 0x25,
            0x45, 0x26, 0x46, 0x23, 0x43, 0x27, 0x47, 0x27, 0x47, 0x27,
            0x47, 0x23, 0x43, 0x28, 0x48, 0x29, 0x49, 0x2a, 0x4a, 0x6a,
            0x6d, 0x4d, 0x4d, 0x4d, 0x2d, 0x2d, 0x6e, 0x70, 0x71, 0x73,
            0x73, 0x33, 0x53
    };

    static final class ParsedSteps {
        final int stepCount;
        final String nextDir;
        final int nextDistM;
        final String thirdDir;
        final int thirdDistM;
        final String summary;

        ParsedSteps(int stepCount, String nextDir, int nextDistM,
                    String thirdDir, int thirdDistM, String summary) {
            this.stepCount = stepCount;
            this.nextDir = nextDir != null ? nextDir : "NONE";
            this.nextDistM = Math.max(0, nextDistM);
            this.thirdDir = thirdDir != null ? thirdDir : "NONE";
            this.thirdDistM = Math.max(0, thirdDistM);
            this.summary = summary != null ? summary : "";
        }
    }

    private static final class Cursor {
        final byte[] buf;
        int pos;
        final int end;

        Cursor(byte[] buf, int pos, int end) {
            this.buf = buf;
            this.pos = pos;
            this.end = end;
        }

        boolean hasMore() {
            return pos < end;
        }

        long readVarint() {
            long result = 0L;
            int shift = 0;
            while (pos < end && shift < 64) {
                int b = buf[pos++] & 0xFF;
                result |= ((long) (b & 0x7F)) << shift;
                if ((b & 0x80) == 0) {
                    return result;
                }
                shift += 7;
            }
            pos = end;
            return -1L;
        }

        boolean skipField(int wireType) {
            switch (wireType) {
                case 0: // varint
                    return readVarint() >= 0L;
                case 1: // 64-bit
                    if (pos + 8 > end) {
                        pos = end;
                        return false;
                    }
                    pos += 8;
                    return true;
                case 2: { // length-delimited
                    long len = readVarint();
                    if (len < 0L || len > (end - pos)) {
                        pos = end;
                        return false;
                    }
                    pos += (int) len;
                    return true;
                }
                case 5: // 32-bit
                    if (pos + 4 > end) {
                        pos = end;
                        return false;
                    }
                    pos += 4;
                    return true;
                default:
                    pos = end;
                    return false;
            }
        }
    }

    static ParsedSteps parseState(String dumpLine) {
        if (dumpLine == null || dumpLine.length() < 4 || !dumpLine.startsWith("S ")) {
            return null;
        }
        try {
            int sp1 = dumpLine.indexOf(' ');
            if (sp1 < 0) {
                return null;
            }
            int sp2 = dumpLine.indexOf(' ', sp1 + 1);
            if (sp2 < 0 || sp2 + 1 >= dumpLine.length()) {
                return null;
            }
            int hexStart = sp2 + 1;
            int hexEnd = dumpLine.length();
            while (hexEnd > hexStart && dumpLine.charAt(hexEnd - 1) <= ' ') {
                hexEnd--;
            }
            int hexLen = hexEnd - hexStart;
            if (hexLen < 2 || (hexLen & 1) != 0) {
                return null;
            }
            int byteLen = hexLen >>> 1;
            byte[] data = new byte[byteLen];
            for (int i = 0; i < byteLen; i++) {
                int off = hexStart + (i << 1);
                int hi = AaTurns.hexCharAny(dumpLine.charAt(off));
                int lo = AaTurns.hexCharAny(dumpLine.charAt(off + 1));
                if (hi < 0 || lo < 0) {
                    return null;
                }
                data[i] = (byte) ((hi << 4) | lo);
            }
            return parseBytes(data);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static ParsedSteps parseBytes(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            Cursor root = new Cursor(data, 0, data.length);
            int stepCount = 0;
            String[] dirs = new String[4];
            int[] dists = new int[4];
            int[] rawTypes = new int[4];
            int maxStored = 4;
            int stored = 0;

            StringBuilder sum = new StringBuilder(64);
            while (root.hasMore() && stepCount < 8) {
                long tag = root.readVarint();
                if (tag < 0L) {
                    break;
                }
                int fieldNo = (int) (tag >>> 3);
                int wireType = (int) (tag & 0x07L);
                if (fieldNo == 1 && wireType == 2) {
                    long subLen = root.readVarint();
                    if (subLen < 0L || subLen > (root.end - root.pos)) {
                        break;
                    }
                    int subStart = root.pos;
                    int subEnd = subStart + (int) subLen;
                    root.pos = subEnd;

                    int mType = parseStepManeuverType(data, subStart, subEnd);
                    int sDist = parseStepOptionalDistM(data, subStart, subEnd);
                    String dir = mapManeuverTypeToHudDir(mType);
                    if (stored < maxStored) {
                        rawTypes[stored] = mType;
                        dirs[stored] = dir;
                        dists[stored] = sDist;
                        stored++;
                    }
                    if (stepCount > 0) {
                        sum.append(',');
                    }
                    sum.append(stepCount).append(':').append(mType).append('(').append(dir).append(')');
                    if (sDist > 0) {
                        sum.append('/').append(sDist).append('m');
                    }
                    if (stepCount == 1 || stepCount == 2) {
                        String instr = parseNestedUtf8(data, subStart, subEnd, 2, 1);
                        String road = parseNestedUtf8(data, subStart, subEnd, 4, 1);
                        if (instr.length() > 0) {
                            sum.append(" i='").append(truncDiag(instr, 16)).append('\'');
                        }
                        if (road.length() > 0) {
                            sum.append(" r='").append(truncDiag(road, 16)).append('\'');
                        }
                    }
                    stepCount++;
                } else {
                    if (!root.skipField(wireType)) {
                        break;
                    }
                }
            }

            if (stepCount <= 0) {
                return null;
            }

            String nextDir = "NONE";
            int nextDistM = 0;
            String thirdDir = "NONE";
            int thirdDistM = 0;
            for (int i = 1; i < stored; i++) {
                String d = dirs[i];
                if (d == null || "NONE".equals(d)) {
                    continue;
                }
                if ("NONE".equals(nextDir)) {
                    nextDir = d;
                    nextDistM = dists[i];
                } else if ("NONE".equals(thirdDir)) {
                    thirdDir = d;
                    thirdDistM = dists[i];
                    break;
                }
            }

            return new ParsedSteps(stepCount, nextDir, nextDistM, thirdDir, thirdDistM,
                    "steps=" + stepCount + " [" + sum.toString() + "]");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int parseStepManeuverType(byte[] data, int start, int end) {
        Cursor c = new Cursor(data, start, end);
        while (c.hasMore()) {
            long tag = c.readVarint();
            if (tag < 0L) {
                break;
            }
            int fieldNo = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x07L);
            if (fieldNo == 1 && wireType == 2) {
                long mLen = c.readVarint();
                if (mLen < 0L || mLen > (c.end - c.pos)) {
                    return 0;
                }
                int mStart = c.pos;
                int mEnd = mStart + (int) mLen;
                Cursor mc = new Cursor(data, mStart, mEnd);
                while (mc.hasMore()) {
                    long mTag = mc.readVarint();
                    if (mTag < 0L) {
                        break;
                    }
                    int mf = (int) (mTag >>> 3);
                    int mw = (int) (mTag & 0x07L);
                    if (mf == 1 && mw == 0) {
                        long v = mc.readVarint();
                        return (v >= 0L && v < 100L) ? (int) v : 0;
                    }
                    if (!mc.skipField(mw)) {
                        break;
                    }
                }
                return 0;
            }
            if (!c.skipField(wireType)) {
                break;
            }
        }
        return 0;
    }

    private static int parseStepOptionalDistM(byte[] data, int start, int end) {
        // Some newer AA navigation payloads include NavigationDistance at field 5 (or 6).
        // Safely validate wireType == 2 and varint field 1 in reasonable range (0..1000000m).
        Cursor c = new Cursor(data, start, end);
        while (c.hasMore()) {
            long tag = c.readVarint();
            if (tag < 0L) {
                break;
            }
            int fieldNo = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x07L);
            if (fieldNo == 5 && wireType == 2) {
                long dLen = c.readVarint();
                if (dLen < 0L || dLen > (c.end - c.pos)) {
                    return 0;
                }
                int dStart = c.pos;
                int dEnd = dStart + (int) dLen;
                Cursor dc = new Cursor(data, dStart, dEnd);
                while (dc.hasMore()) {
                    long dTag = dc.readVarint();
                    if (dTag < 0L) {
                        break;
                    }
                    int df = (int) (dTag >>> 3);
                    int dw = (int) (dTag & 0x07L);
                    if (df == 1 && dw == 0) {
                        long v = dc.readVarint();
                        return (v > 0L && v <= 1000000L) ? (int) v : 0;
                    }
                    if (!dc.skipField(dw)) {
                        break;
                    }
                }
                return 0;
            }
            if (!c.skipField(wireType)) {
                break;
            }
        }
        return 0;
    }

    private static String parseNestedUtf8(byte[] data, int start, int end, int outerField, int innerField) {
        Cursor c = new Cursor(data, start, end);
        while (c.hasMore()) {
            long tag = c.readVarint();
            if (tag < 0L) {
                break;
            }
            int fieldNo = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x07L);
            if (fieldNo == outerField && wireType == 2) {
                long subLen = c.readVarint();
                if (subLen < 0L || subLen > (c.end - c.pos)) {
                    return "";
                }
                int sStart = c.pos;
                int sEnd = sStart + (int) subLen;
                c.pos = sEnd;
                Cursor sc = new Cursor(data, sStart, sEnd);
                while (sc.hasMore()) {
                    long sTag = sc.readVarint();
                    if (sTag < 0L) {
                        break;
                    }
                    int sf = (int) (sTag >>> 3);
                    int sw = (int) (sTag & 0x07L);
                    if (sf == innerField && sw == 2) {
                        long tLen = sc.readVarint();
                        if (tLen <= 0L || tLen > (sc.end - sc.pos)) {
                            return "";
                        }
                        int safeLen = (int) Math.min(tLen, 128L);
                        try {
                            return new String(data, sc.pos, safeLen, "UTF-8").trim();
                        } catch (Throwable ignored) {
                            return "";
                        }
                    }
                    if (!sc.skipField(sw)) {
                        break;
                    }
                }
                return "";
            }
            if (!c.skipField(wireType)) {
                break;
            }
        }
        return "";
    }

    private static String truncDiag(String s, int maxChars) {
        if (s == null || s.length() == 0) {
            return "";
        }
        String clean = s.replace('\n', ' ').replace('\r', ' ').trim();
        if (clean.length() <= maxChars) {
            return clean;
        }
        return clean.substring(0, maxChars) + "..";
    }

    static String mapManeuverTypeToHudDir(int maneuverType) {
        if (maneuverType <= 0 || maneuverType >= MANEUVER_TABLE.length) {
            return "NONE";
        }
        int entry = MANEUVER_TABLE[maneuverType];
        int side = (entry >>> 5) & 3;
        int ev = entry & 31;
        return AaTurns.mapHudDir(ev, side);
    }
}
