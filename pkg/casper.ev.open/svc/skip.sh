#!/system/bin/sh
export PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin:$PATH
export LD_LIBRARY_PATH=/vendor/lib:/system/lib
SERVICE=${EVS_SERVICE_BIN:-/system/bin/service}
DUMPSYS=${EVS_DUMPSYS_BIN:-/system/bin/dumpsys}
GETPROP=${EVS_GETPROP_BIN:-/system/bin/getprop}
BOOT_ID_FILE=${EVS_BOOT_ID_FILE:-/proc/sys/kernel/random/boot_id}
UPTIME_FILE=${EVS_UPTIME_FILE:-/proc/uptime}
FB_BLANK=${EVS_FB_BLANK:-/sys/class/graphics/fb0/blank}
STATE=${EVS_STATE_DIR:-/data/nemesis/state/casper.ev.open-skip}
SESSION=${EVS_SESSION_MARKER:-/data/local/tmp/casper.ev.open-skip.session}
STATUS=${EVS_STATUS_FILE:-/data/local/tmp/casper-ev-open-skip-status.txt}
AUTO_ODEX=${EVS_AUTO_ODEX:-/system/framework/automotive.odex}
SYSUI_ODEX=${EVS_SYSUI_ODEX:-/system/priv-app/SystemUI.odex}
SETPROP=${EVS_SETPROP_BIN:-/system/bin/setprop}
LOGCAT=${EVS_LOGCAT_BIN:-/system/bin/logcat}
AM=${EVS_AM_BIN:-/system/bin/am}
OK_PRODUCT_PATTERN='AX1EV.KOR.*.260902'
OK_INCREMENTAL='eng.vmadmin.20260902.185204'
OK_ODEX_SIZE=5338976
OK_SYSUI_SIZE=785328
SKIP_LOG='Consentscreen was already confirmed. So do not display'
AGREE=com.hkmc.intent.action.AGREE_USER_LICENSE
OK_DESCRIPTOR='com.hkmc.factory.IMicomFactoryService'
TX=82
POLL=${EVS_POLL_SECONDS:-3}
CHECK_SLEEP=${EVS_CHECK_SLEEP:-0.5}
MIN_BOOT_UPTIME=${EVS_MIN_BOOT_UPTIME:-10}
BOOT_READY_WAIT=${EVS_BOOT_READY_WAIT:-3}
RETRY_READY_WAIT=${EVS_RETRY_READY_WAIT:-30}
GAP_SECONDS=${EVS_GAP_SECONDS:-45}
COOLDOWN=${EVS_COOLDOWN_SECONDS:-15}
REG_TRIES=${EVS_REG_TRIES:-240}
PREVENT_WINDOW=${EVS_PREVENT_WINDOW:-60}
log() { echo "skip: $(date 2>/dev/null) $*"; }
uptime_s() {
_u=0
[ -r "$UPTIME_FILE" ] && read -r _u _x < "$UPTIME_FILE"
_u=${_u%%.*}
case "$_u" in ''|*[!0-9]*) _u=0 ;; esac
echo "$_u"
}
status_write() {
{
echo "gate=$GATE"
echo "gate_why=$GATE_WHY"
echo "last_reason=$L_REASON"
echo "last_date=$L_DATE"
echo "last_uptime=$L_UP"
echo "last_outcome=$L_OUT"
echo "calls_this_boot=$CALLS"
} > "$STATUS.tmp" 2>/dev/null && chmod 644 "$STATUS.tmp" 2>/dev/null && mv "$STATUS.tmp" "$STATUS" 2>/dev/null
return 0
}
target_ok() {
_p=$($GETPROP ro.build.product 2>/dev/null)
case "$_p" in $OK_PRODUCT_PATTERN) ;; *) GATE_WHY="지원하지 않는 펌웨어($_p)"; return 1 ;; esac
_i=$($GETPROP ro.build.version.incremental 2>/dev/null)
[ "$_i" = "$OK_INCREMENTAL" ] || { GATE_WHY="펌웨어 빌드가 다름($_i)"; return 1; }
set -- $(ls -l "$AUTO_ODEX" 2>/dev/null)
[ "$4" = "$OK_ODEX_SIZE" ] || { GATE_WHY="automotive.odex 크기가 다름(${4:-없음})"; return 1; }
set -- $(ls -l "$SYSUI_ODEX" 2>/dev/null)
[ "$4" = "$OK_SYSUI_SIZE" ] || { GATE_WHY="SystemUI.odex 크기가 다름(${4:-없음})"; return 1; }
GATE_WHY=ok
return 0
}
descriptor_ok() {
_l=$($SERVICE list 2>/dev/null)
case "$_l" in *"com.hkmc.factory: [$OK_DESCRIPTOR]"*) return 0 ;; esac
return 1
}
boot_completed() { [ "$($GETPROP sys.boot_completed 2>/dev/null)" = 1 ]; }
FB_OK_FILE=$STATE/fb.ok
FB_SEEN=0
LAST_PS=
fb_read() {
_fb=
[ -r "$FB_BLANK" ] && read -r _fb < "$FB_BLANK" 2>/dev/null
case "$_fb" in 0) _fb=on ;; 1|2|3|4) _fb=off ;; *) _fb= ;; esac
}
pw_read() {
_ps=
[ -x "$DUMPSYS" ] || return 0
_pw=$($DUMPSYS power 2>/dev/null)
case "$_pw" in
*'mDisplayPowerRequest=policy=OFF'*|*'mDisplayPowerRequest=policy=0'*) _ps=off ;;
*'mDisplayPowerRequest=policy=BRIGHT'*|*'mDisplayPowerRequest=policy=DIM'*) _ps=on ;;
*'mScreenOn=false'*|*'mInteractive=false'*|*'mWakefulness=Asleep'*|*'mWakefulness=Dozing'*) _ps=off ;;
*'mScreenOn=true'*|*'mInteractive=true'*|*'mWakefulness=Awake'*) _ps=on ;;
esac
_pw=
}
display_read() {
fb_read
_fbok=; [ -r "$FB_OK_FILE" ] && read -r _fbok < "$FB_OK_FILE" 2>/dev/null
if [ "$_fbok" = 1 ] && [ -n "$_fb" ]; then DISP=$_fb; return 0; fi
pw_read
DISP=${_ps:-${_fb:-unknown}}
if [ "$_fbok" != 0 ] && [ -n "$_ps" ] && [ -n "$LAST_PS" ] && [ "$_ps" != "$LAST_PS" ]; then
if [ "$_fb" = "$_ps" ]; then
FB_SEEN=$((FB_SEEN + 1))
if [ "$FB_SEEN" -ge 2 ]; then echo 1 > "$FB_OK_FILE"; log "화면 상태: framebuffer가 맞게 따라감, 이제 dumpsys 없이 봄"; fi
else
echo 0 > "$FB_OK_FILE"; log "화면 상태: framebuffer가 따라가지 않음($_fb, 실제 $_ps), dumpsys를 계속 씀"
fi
fi
[ -n "$_ps" ] && LAST_PS=$_ps
return 0
}
marker_write() {
if ( echo "$(uptime_s) $BOOT_ID" > "$SESSION" ) 2>/dev/null; then SESSION_WATCH=1
else SESSION_WATCH=0; log '세션 표시를 쓸 수 없음: QuickBoot 감지는 끔'; fi
}
classify() {
case "$1" in
*'fffffffb 00000026 00610043'*|*'Cannot broadcast before boot completed'*) echo boot-incomplete ;;
*'Parcel(00000000'*) [ "$2" -eq 0 ] && echo ok || echo unverified ;;
*) echo unverified ;;
esac
}
call_once() {
_r=$($SERVICE call com.hkmc.factory $TX 2>&1); _rc=$?
CALLS=$((CALLS + 1))
log "호출 결과: 종료 $_rc, 응답 $_r"
OUT=$(classify "$_r" "$_rc")
}
prevent_early() {
_u=$(uptime_s)
if [ "$_u" -ge "$PREVENT_WINDOW" ]; then PREVENT=late; log "띄우지 않기 건너뜀: 부팅 뒤 ${_u}초(늦음)"; return; fi
if [ "$($GETPROP sys.boot.show_screen 2>/dev/null)" = true ] && [ "$($GETPROP sys.boot.confirm_screen 2>/dev/null)" != true ]; then
PREVENT=late; log "띄우지 않기 건너뜀: 경고창이 이미 떠 있음(부팅 뒤 ${_u}초)"; return
fi
$SETPROP sys.boot.enabled_screen true
$SETPROP sys.boot.show_screen true
$SETPROP sys.boot.confirm_screen true
PREVENT=set
log "띄우지 않기: 확인 뒤와 같은 값을 씀(부팅 뒤 ${_u}초, SystemUI가 시작하면 창을 만들지 않음)"
}
prevent_finish() {
_t=0
while ! boot_completed && [ "$_t" -lt "$RETRY_READY_WAIT" ]; do sleep 1; _t=$((_t + 1)); done
_lg=$($LOGCAT -d -b system -b main -s ConsentScreenUI 2>/dev/null)
case "$_lg" in
*"$SKIP_LOG"*) ;;
*) log "SystemUI가 창을 건너뛴 기록이 없음: 닫기로 넘어감"; return 1 ;;
esac
_r=$($AM broadcast -a $AGREE 2>&1)
log "띄우지 않음 확인(SystemUI 로그). 동의 방송 보냄: $_r"
return 0
}
apply_once() {
WHY=$1
NOW=$(uptime_s)
if [ "$NOW" -gt 0 ] && [ "$LAST_ATTEMPT" -gt 0 ]; then
_e=$((NOW - LAST_ATTEMPT))
if [ "$_e" -ge 0 ] && [ "$_e" -lt "$COOLDOWN" ]; then
log "깨어남 합침($WHY, 마지막 시도 ${_e}초 전)"; marker_write; return
fi
fi
LAST_ATTEMPT=$NOW
log "깨어남: $WHY (화면 $DISP, 부팅 뒤 ${NOW}초)"
_w=0
while [ "$_w" -lt "$REG_TRIES" ]; do
descriptor_ok && break
_w=$((_w + 1)); sleep "$CHECK_SLEEP"
done
if [ "$_w" -ge "$REG_TRIES" ]; then
log "com.hkmc.factory($OK_DESCRIPTOR)가 등록되지 않음: 부르지 않음"
L_REASON=$WHY; L_DATE=$(date 2>/dev/null); L_UP=$NOW; L_OUT=no-service; status_write; marker_write; return
fi
_d=2
if [ -r "$STATE/wake_delay_seconds" ]; then
read -r _cd < "$STATE/wake_delay_seconds"
case "$_cd" in ''|*[!0-9]*) ;; *) [ "$_cd" -le 15 ] && _d=$_cd ;; esac
fi
if [ "$PREVENT" = set ]; then
PREVENT=done
if prevent_finish; then
L_REASON=$WHY; L_DATE=$(date 2>/dev/null); L_UP=$NOW; L_OUT=prevented; status_write; marker_write; return
fi
fi
log "factory 서비스 확인(${_w}회 확인), 유예 ${_d}초"
[ "$_d" -gt 0 ] && sleep "$_d"
while [ "$(uptime_s)" -lt "$MIN_BOOT_UPTIME" ]; do sleep "$CHECK_SLEEP"; done
_t=0
while ! boot_completed && [ "$_t" -lt "$BOOT_READY_WAIT" ]; do sleep 1; _t=$((_t + 1)); done
log "hideConsentScreen 호출(Binder $TX): 부팅 뒤 $(uptime_s)초, sys.boot_completed=$($GETPROP sys.boot_completed 2>/dev/null)"
call_once
if [ "$OUT" = boot-incomplete ]; then
log '안드로이드 부팅 완료 전 응답: 부팅 완료를 기다려 한 번만 다시 부름'
_t=0
while ! boot_completed && [ "$_t" -lt "$RETRY_READY_WAIT" ]; do sleep 1; _t=$((_t + 1)); done
if boot_completed; then sleep 1; call_once
else log "부팅 완료가 ${RETRY_READY_WAIT}초 안에 오지 않음: 다시 부르지 않음"; fi
fi
log "결과: $OUT (ok는 서비스가 받아들였다는 뜻이고, 화면이 닫혔다는 증거는 아님)"
L_REASON=$WHY; L_DATE=$(date 2>/dev/null); L_UP=$NOW; L_OUT=$OUT
status_write
marker_write
}
mkdir -p "$STATE" 2>/dev/null; chmod 700 "$STATE" 2>/dev/null
BOOT_ID=unknown; [ -r "$BOOT_ID_FILE" ] && read -r BOOT_ID < "$BOOT_ID_FILE"
LAST_ATTEMPT=0; SESSION_WATCH=1; LAST_UP=0; LAST_DISP=unknown; CALLS=0
L_REASON=; L_DATE=; L_UP=; L_OUT=; GATE=; GATE_WHY=
log "Casper EV Open 경고창 생략 시작(boot_id=$BOOT_ID)"
SKIP_OFF=${EVS_SKIP_OFF:-/data/nemesis/backup/casper.ev.open/skip.off}
SKIP_CONF=${EVS_SKIP_CONF:-/data/data/casper.ev.open.app/files/skip.conf}
skip_off() {
if [ -r "$SKIP_CONF" ]; then
while IFS='=' read -r _sk _sv || [ -n "$_sk" ]; do
_sv=${_sv%%[!01]*}
case "$_sk=$_sv" in skip=0) return 0 ;; skip=1) return 1 ;; esac
done < "$SKIP_CONF"
fi
[ -f "$SKIP_OFF" ]
}
skip_idle() {
GATE=off; GATE_WHY="사용자가 끔"; status_write
log "경고창 생략을 꺼 둠(앱 설정 또는 $SKIP_OFF): 아무것도 하지 않음"
while :; do
sleep "${EVS_OFF_POLL:-30}"
if ! skip_off; then log "경고창 생략을 다시 켬: 서비스를 다시 시작함(다음 시동부터 적용)"; exit 0; fi
done
}
skip_off && skip_idle
if [ "${EVS_SKIP_GATE:-0}" != 1 ] && ! target_ok; then
GATE=off; status_write
log "부르지 않음: $GATE_WHY. 확인한 빌드(AX1EV.KOR 260902, $OK_INCREMENTAL)에서만 동작합니다."
while :; do sleep 3600; done
fi
_mb0=; [ -f "$SESSION" ] && read -r _mu0 _mb0 < "$SESSION"
if [ -n "$_mb0" ] && [ "$_mb0" = "$BOOT_ID" ] && [ -f "$STATUS" ]; then
while IFS='=' read -r _k _v; do
case "$_k" in
last_reason) L_REASON=$_v ;; last_date) L_DATE=$_v ;; last_uptime) L_UP=$_v ;; last_outcome) L_OUT=$_v ;;
calls_this_boot) case "$_v" in ''|*[!0-9]*) ;; *) CALLS=$_v ;; esac ;;
esac
done < "$STATUS"
fi
GATE=on; status_write
PREVENT=
_mb=; [ -f "$SESSION" ] && read -r _mu _mb < "$SESSION"
if [ "${EVS_PREVENT:-1}" = 1 ] && { [ -z "$_mb" ] || { [ "$BOOT_ID" != unknown ] && [ "$_mb" != "$BOOT_ID" ]; }; }; then
prevent_early
fi
FIRST=1
while :; do
display_read
NOW=$(uptime_s)
[ "$DISP" != "$LAST_DISP" ] && log "화면: $LAST_DISP -> $DISP"
REASON=
if [ "$FIRST" = 1 ]; then
FIRST=0
MB=
[ -f "$SESSION" ] && read -r _mu MB < "$SESSION"
if [ "$DISP" != off ]; then
if [ ! -f "$SESSION" ]; then REASON=service-start
elif [ -z "$MB" ]; then REASON=service-start-bad-marker
elif [ "$BOOT_ID" != unknown ] && [ "$MB" != "$BOOT_ID" ]; then REASON=new-boot
else log '이번 부팅에 이미 처리함: 다음 깨어남을 기다림'; fi
else
log '서비스 시작 때 화면이 꺼져 있음: 화면이 켜질 때 처리'
fi
else
if [ "$DISP" = on ] && [ "$LAST_DISP" = off ]; then REASON=display-wake
elif [ "$SESSION_WATCH" = 1 ] && [ ! -f "$SESSION" ] && [ "$DISP" != off ]; then REASON=quickboot
elif [ "$NOW" -gt 0 ] && [ "$LAST_UP" -gt 0 ] && [ "$DISP" != off ] && [ $((NOW - LAST_UP)) -ge "$GAP_SECONDS" ]; then
REASON="resume-gap-$((NOW - LAST_UP))s"
fi
fi
if [ -n "$REASON" ] && skip_off; then skip_idle; fi
if [ -n "$REASON" ]; then
apply_once "$REASON"
NOW=$(uptime_s)
fi
LAST_DISP=$DISP
LAST_UP=$NOW
[ -n "$EVS_ONE_PASS" ] && [ "$EVS_ONE_PASS" -le 1 ] && exit 0
[ -n "$EVS_ONE_PASS" ] && EVS_ONE_PASS=$((EVS_ONE_PASS - 1))
sleep "$POLL"
done
