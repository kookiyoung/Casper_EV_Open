package casper.ev.open.vehicle;

import android.content.Context;
import android.content.Intent;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Korean natural-language HVAC voice command matcher & executor.
 * Uses verified DATC / Body opcodes from X.b(target, tx, cmd, val).
 */
final class VoiceClimate {
    private static final Pattern BLOWER_NUM = Pattern.compile("(?:풍량|바람|송풍|팬)(?:세기|속도|을|를)?([1-8일이삼사오육칠팔])(?:단|단계)?");
    static volatile long lastClimateAt = 0L;

    static final class Cmd {
        final int target;
        final int tx;
        final int cmd;
        final int val;
        final String label;
        final String rawOrLabel;

        Cmd(int target, int tx, int cmd, int val, String label, String rawOrLabel) {
            this.target = target;
            this.tx = tx;
            this.cmd = cmd;
            this.val = val;
            this.label = label;
            this.rawOrLabel = rawOrLabel;
        }
    }

    private VoiceClimate() {
    }

    private static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ' || c == '\u00a0' || c == '\t' || c == '\r' || c == '\n'
                    || c == '.' || c == ',' || c == '?' || c == '!') {
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean hasAny(String s, String... keys) {
        for (int i = 0; i < keys.length; i++) {
            if (s.indexOf(keys[i]) >= 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOff(String s) {
        return hasAny(s, "꺼", "끄", "오프", "off", "해제", "종료", "중지", "정지", "멈춰");
    }

    private static boolean isOn(String s) {
        return hasAny(s, "켜", "키", "온", "on", "틀어", "작동", "시작", "활성");
    }

    private static int parseLevel(String tok) {
        if (tok == null || tok.length() == 0) {
            return -1;
        }
        char c = tok.charAt(0);
        if (c >= '1' && c <= '8') {
            return c - '0';
        }
        if (c == '일') return 1;
        if (c == '이') return 2;
        if (c == '삼') return 3;
        if (c == '사') return 4;
        if (c == '오') return 5;
        if (c == '육') return 6;
        if (c == '칠') return 7;
        if (c == '팔') return 8;
        return -1;
    }

    static Cmd match(String raw) {
        String s = normalize(raw);
        if (s.length() == 0) {
            return null;
        }

        // 1. Blower level 1..8
        Matcher m = BLOWER_NUM.matcher(s);
        if (m.find()) {
            int lv = parseLevel(m.group(1));
            if (lv >= 1 && lv <= 8) {
                return new Cmd(1, 65, 5, lv + 1, "풍량 " + lv + "단", raw);
            }
        }

        // 2. Front defog
        if (hasAny(s, "앞유리성에", "전면성에", "성에제거", "디프로스트", "앞유리김서림", "전면김서림")) {
            if (isOff(s)) {
                return new Cmd(1, 65, 10, 4, "앞유리 성에 제거 끄기", raw);
            }
            return new Cmd(1, 65, 10, 1, "앞유리 성에 제거 켜기", raw);
        }

        // 3. Rear defog
        if (hasAny(s, "뒷유리열선", "후면열선", "뒷유리성에", "뒷유리김서림")) {
            if (isOff(s)) {
                return new Cmd(2, 15, 0, 0, "뒷유리 열선 끄기", raw);
            }
            return new Cmd(2, 15, 1, 0, "뒷유리 열선 켜기", raw);
        }

        // 4. Steering wheel heater
        if (hasAny(s, "핸들열선", "스티어링열선", "운전대열선")) {
            if (isOff(s)) {
                return new Cmd(2, 16, 0, 0, "핸들 열선 끄기", raw);
            }
            return new Cmd(2, 16, 1, 0, "핸들 열선 켜기", raw);
        }

        // 5. Recirculation / Fresh air
        if (hasAny(s, "내기순환", "내기모드", "외기차단", "실내순환")) {
            return new Cmd(1, 65, 11, 1, "내기 순환", raw);
        }
        if (hasAny(s, "외기유입", "외기모드", "외기순환", "환기모드")) {
            return new Cmd(1, 65, 11, 4, "외기 유입", raw);
        }

        // 6. Driver-only HVAC
        if (hasAny(s, "운전석만", "드라이버온리", "혼자타기")) {
            if (isOff(s) || hasAny(s, "전체")) {
                return new Cmd(1, 65, 24, 0, "운전석 단독 공조 해제", raw);
            }
            return new Cmd(1, 65, 24, 1, "운전석 단독 공조 켜기", raw);
        }

        // 7. Air purifier
        if (hasAny(s, "공기청정", "청정모드")) {
            if (isOff(s)) {
                return new Cmd(1, 65, 7, 0, "공기청정 끄기", raw);
            }
            return new Cmd(1, 65, 7, 1, "공기청정 켜기", raw);
        }

        // 8. AUTO HVAC
        if (hasAny(s, "공조자동", "자동공조", "오토공조", "오토에어컨", "에어컨자동", "에어컨오토", "풀오토")) {
            if (isOff(s)) {
                return new Cmd(1, 65, 8, 4, "자동 공조 해제", raw);
            }
            return new Cmd(1, 65, 8, 1, "자동 공조(AUTO) 켜기", raw);
        }

        // 9. HVAC Full OFF
        if (hasAny(s, "공조꺼", "공조끄", "공조오프", "공조종료", "히터꺼", "히터끄", "히터종료", "송풍꺼", "송풍끄")) {
            return new Cmd(1, 65, 51, 1, "공조 끄기", raw);
        }

        // 10. A/C Cooling ON / OFF
        if (hasAny(s, "에어컨", "냉방")) {
            if (isOff(s)) {
                return new Cmd(1, 65, 9, 4, "에어컨 냉방 끄기", raw);
            }
            if (isOn(s)) {
                return new Cmd(1, 65, 9, 1, "에어컨 냉방 켜기", raw);
            }
        }

        return null;
    }

    static String execute(Context ctx, Cmd cmd, boolean showToast) {
        if (cmd == null) {
            return "unmatched";
        }
        String res = X.b(cmd.target, cmd.tx, cmd.cmd, cmd.val);
        if (!"ok".equals(res) && ctx != null) {
            try {
                Intent fallback = new Intent("casper.ev.open.app.VOICE_CLIMATE");
                fallback.setPackage("casper.ev.open.app");
                fallback.putExtra("query", cmd.rawOrLabel != null ? cmd.rawOrLabel : cmd.label);
                fallback.putExtra("from_vr", true);
                ctx.sendBroadcast(fallback);
            } catch (Throwable unused) {
            }
        }
        if (showToast && ctx != null) {
            try {
                ctx.sendBroadcast(
                    new Intent("com.hkmc.intent.action.TOAST")
                        .putExtra("com.hkmc.intent.extra.TOAST_MESSAGE", "음성 공조: " + cmd.label)
                        .putExtra("com.hkmc.intent.extra.TOAST_POPUPSHOWING", true)
                );
            } catch (Throwable unused) {
            }
        }
        return res;
    }

    static String handleVoiceText(Context ctx, String rawText, boolean showToast) {
        Cmd cmd = match(rawText);
        if (cmd == null) {
            return null;
        }
        execute(ctx, cmd, showToast);
        return cmd.label;
    }
}
