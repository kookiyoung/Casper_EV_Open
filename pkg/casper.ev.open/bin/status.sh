#!/system/bin/sh
APP=${APP:-/data/nemesis/apps/casper.ev.open}
. "$APP/lib/ceo.sh"
. "$APP/lib/hmg.sh"
. "$APP/lib/net.sh"
. "$APP/lib/wl.sh"
ST=${SHR}-status.txt
RPROG=${SHR}-report-progress.txt
HMGLOGS=${HMGLOGS:-$HMG/logs/hmgapi}
REQ_MAX_AGE=${REQ_MAX_AGE:-40}
GUARD_MIN_UP=${GUARD_MIN_UP:-180}
WATCH_IDLE=${WATCH_IDLE:-60}
yesno() { if "$@" >/dev/null 2>&1; then echo yes; else echo no; fi; }
hooks_on() {
$BB cat "$HMGLOGS/log.log.1" "$HMGLOGS/log.log" 2>/dev/null | $BB awk -v id="$WMOD" '
    index($0, "mods: loaded " id " ") > 0 { s = 1 } index($0, "mods: " id " not loaded") > 0 { s = 0 } END { exit !s }'
}
map_state() {
local v; v=$(hmg_ver)
if [ -n "$v" ] && [ "$(cat "$BK/map.ok" 2>/dev/null)" = "$v" ]; then echo verified
elif [ -n "$v" ] && [ "$(cat "$BK/map.bad" 2>/dev/null)" = "$v" ]; then echo mismatch
else echo none; fi
}
usb_apple() { $BB grep -qx 05ac "$USBDEV"/*/idVendor 2>/dev/null; }
step_install() { case "$(prog_state)" in run) echo "진행 중" ;; reboot) echo "재부팅 필요" ;; fail) echo "실패" ;; *) echo "끝남" ;; esac; }
step_phone() {
if [ "$K_CP" != 0 ]; then echo "무선 CarPlay 연결됨"
elif [ "$K_AA" = yes ]; then echo "무선 Android Auto 연결됨"
elif [ "$K_USB" = carplay ]; then echo "USB CarPlay 연결됨"
elif [ "$K_USB" = aa ]; then echo "USB Android Auto 연결됨"
else echo "연결된 폰 없음"; fi
}
S_AT=-999
static_refresh() {
local u
u=$(up_s)
[ $(( ${u:-0} - S_AT )) -lt 60 ] && return 0
S_AT=${u:-0}
C_HV=$(hmg_ver); C_CAR=$(yesno car_ok); C_GUARD=$(yesno boot_guard)
C_MODHERE=$(yesno mod_here $WMOD); C_MODON=$(yesno mod_on $WMOD); C_MODVER=$(mod_ver $WMOD)
C_HOOKS=$(if hooks_on; then echo on; else echo off; fi); C_MAP=$(map_state); C_STARTS=$(hook_starts)
C_PROD=$(prop ro.build.product)
}
verdict() {
local ps
static_refresh
ps=$(prog_state)
wl_read
if [ "$C_CAR" != yes ]; then V=untested; LV=1; MSG="캐스퍼 일렉트릭(AX1EV 260902) 전용입니다."
elif [ "$ps" = run ]; then V=installing; LV=1; MSG="설치 중입니다. 끝날 때까지 기다려 주세요."
elif [ -z "$C_HV" ]; then V=nohmgapi; LV=2; MSG="HMG-API가 없습니다. Casper EV Open USB 설치기로 다시 설치해 주세요."
elif [ "$C_GUARD" = yes ]; then V=bootguard; LV=2; MSG="HMG-API가 재부팅이 너무 잦다고 보고 무선 기능을 껐습니다. [부팅 보호 풀기]를 누른 뒤 재부팅하세요."
elif [ "$(cat "$BK/wl.reboot" 2>/dev/null)" = "$(boot_id)" ]; then V=wlreboot; LV=1; MSG="무선 설정을 바꿨습니다. 차를 세우고 Gen5W 헤드유닛을 재부팅하면 적용됩니다."
elif [ "$WL_ON" = 0 ]; then V=wired; LV=0; MSG="무선 연결을 꺼 두었습니다. USB 케이블로 CarPlay · Android Auto를 연결하세요."
elif [ "$ps" = reboot ]; then V=reboot; LV=1; MSG=$(kv_get stage "${SHR}-progress.txt")
elif [ "$ps" = fail ]; then V=failed; LV=2; MSG=$(kv_get stage "${SHR}-progress.txt")
elif [ "$C_MODHERE" != yes ]; then V=nomod; LV=2; MSG="무선 모드가 없습니다. Gen5W 헤드유닛을 재부팅하면 다시 넣습니다."
elif [ "$C_MODON" != yes ]; then V=modoff; LV=2; MSG="HMG-API 앱에서 무선 모드가 꺼져 있습니다. HMG-API 앱에서 켜고 적용해 주세요."
elif [ "$K_CP" != 0 ]; then V=connected; LV=0; MSG="무선 CarPlay 연결됨"
elif [ "$K_AA" = yes ]; then V=connected; LV=0; MSG="무선 Android Auto 연결됨"
elif [ "$K_USB" = carplay ]; then V=connected; LV=0; MSG="USB CarPlay 연결됨"
elif [ "$K_USB" = aa ]; then V=connected; LV=0; MSG="USB Android Auto 연결됨"
elif [ "$K_AP" = stock ]; then V=ready; LV=0; MSG="무선 카플레이·안드로이드 오토 준비됨."
else V=apwait; LV=1; MSG="순정 카플레이 Wi-Fi가 아직 켜지지 않았습니다. 아이폰을 연결해 보고, 안 되면 Gen5W 헤드유닛을 3분 후 재부팅해 주세요."
fi
}
status_write() {
local hv
K_CP=$(cp_count); K_AA=$(yesno aa_conn); K_USB=$(usb_link)
if stock_ap; then K_AP=stock; else K_AP=none; fi
verdict
hv=$C_HV
kv_write "$ST" "boot=$(boot_id)" "product=$C_PROD" "tested=$C_CAR" \
"hmgapi=${hv:+version $hv}" "hooks=$C_HOOKS" "hookmap=$C_MAP" \
"mod=$C_MODHERE" "mod_on=$C_MODON" "modver=$C_MODVER" \
"ap_mode=$K_AP" "other_ap=no" "stock_ssid=$([ $K_AP = stock ] && echo carplay || echo none)" \
"fw=$(if fw_hooked; then echo on; else echo off; fi)" "cp_conn=$K_CP" "aa_conn=$K_AA" "usb_apple=$(yesno usb_apple)" \
"guard=$C_GUARD" "hook_starts=$C_STARTS" "first=" \
"usb_link=$K_USB" "verdict=$V" "verdict_lv=$LV" "verdict_msg=$MSG" \
"s1=설치: $(step_install)" "s2=무선 Wi-Fi: $([ $K_AP = stock ] && echo 켜짐 || echo 꺼짐)" "s3=폰 연결: $(step_phone)" \
"made=$(date '+%Y-%m-%d %H:%M')"
}
req_fresh() { local a; a=$(( $(up_s) - RQ_UP )); [ $a -ge 0 ] && [ $a -le "$REQ_MAX_AGE" ]; }
do_reboot() { sync; ${REBOOT_CMD:-svc power reboot} >/dev/null 2>&1; }
report_busy() { pid_alive "$W/report.pid"; }
take_reboot() {
local f=${SHR}-reboot-result.txt r
req_take "$AF/reboot.req"; r=$?
[ $r = 1 ] && return 0
S_AT=-999
[ $r = 0 ] && req_fresh || { res_write "$f" "${RQ_ID:-0}" old; return 0; }
if [ "$(prog_state)" = run ]; then res_write "$f" "$RQ_ID" install; return 0; fi
if [ "$(up_s)" -lt "$GUARD_MIN_UP" ]; then res_write "$f" "$RQ_ID" guard; return 0; fi
if report_busy; then res_write "$f" "$RQ_ID" collect; return 0; fi
res_write "$f" "$RQ_ID" ok
log "상태 화면 요청으로 재부팅"
do_reboot || res_write "$f" "$RQ_ID" cmd
}
take_guard() {
local f=${SHR}-guard-result.txt r n
req_take "$AF/guardreset.req"; r=$?
[ $r = 1 ] && return 0
S_AT=-999
[ $r = 0 ] && req_fresh || { res_write "$f" "${RQ_ID:-0}" old; return 0; }
[ -n "$(hmg_ver)" ] || { res_write "$f" "$RQ_ID" nohmg; return 0; }
hook_armed || { res_write "$f" "$RQ_ID" off; return 0; }
n=$(hook_starts)
[ -n "$n" ] && [ "$n" -ge 4 ] || { res_write "$f" "$RQ_ID" notguard; return 0; }
[ "$(up_s)" -ge "$GUARD_MIN_UP" ] || { res_write "$f" "$RQ_ID" early; return 0; }
if echo 0 > "$HOOKDIR/starts.tmp" && $BB mv -f "$HOOKDIR/starts.tmp" "$HOOKDIR/starts"; then
log "부팅 보호 풀기: HMG-API 시작 횟수 $n → 0"
res_write "$f" "$RQ_ID" ok
else
res_write "$f" "$RQ_ID" bad
fi
}
take_report() {
req_take "$AF/report.req" || return 0
report_busy && return 0
REQID=$RQ_ID $BB setsid sh "$APP/bin/status.sh" --report </dev/null >/dev/null 2>&1 &
}
take_admin() {
local f=${SHR}-admin-result.txt r v
req_take "$AF/admin-adb.req"; r=$?
if [ $r != 1 ]; then
if [ $r = 0 ] && req_fresh; then
case "$RQ_ARG" in on) v=adb ;; off) v=host,adb ;; *) v= ;; esac
if [ -n "$v" ]; then $SETPROP persist.sys.usb.config "$v"; log "관리자: USB 모드 $v"; res_write "$f" "$RQ_ID" ok "adb-$RQ_ARG"
[ "$v" = host,adb ] && { sleep 1; $SETPROP sys.boot.vbus on; log "관리자: USB 전원(VBUS) 켬"; }
else res_write "$f" "$RQ_ID" bad adb; fi
else res_write "$f" "${RQ_ID:-0}" old adb; fi
fi
req_take "$AF/admin-reboot.req"; r=$?
if [ $r != 1 ]; then
if [ $r = 0 ] && req_fresh; then
res_write "$f" "$RQ_ID" ok reboot; log "관리자: 재부팅"
do_reboot || res_write "$f" "$RQ_ID" cmd reboot
else res_write "$f" "${RQ_ID:-0}" old reboot; fi
fi
}
watch_loop() {
local n=0 last= wrote=
pid_alive "$W/watch.pid" && exit 0
pid_mark $$ "$W/watch.pid"
trap 'rm -f "$W/watch.pid"; exit 0' TERM INT HUP
rm -f "$AF/app.open"; last=$(up_s)
while :; do
[ -f "$AF/app.open" ] && { rm -f "$AF/app.open"; last=$(up_s); }
[ $(( $(up_s) - last )) -lt "$WATCH_IDLE" ] || break
[ "$last" = "$wrote" ] || { kv_write "${SHR}-watch.txt" "boot=$(boot_id)" "until=$((last + WATCH_IDLE))"; wrote=$last; }
take_admin; take_reboot; take_guard; take_report
[ $((n % 10)) = 0 ] && status_write
n=$((n + 1))
sleep 1
done
rm -f "$W/watch.pid"
}
REPORT_MAIL=https://github.com/kookiyoung/Casper_EV_Open/issues
rprog() { kv_write "$RPROG" "boot=$(boot_id)" "req=${REQID:-0}" "state=$1" "pct=$2" "stage=$3"; }
mask() { $BB sed -E 's/([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}/xx:xx:xx:xx:xx:xx/g; s/psk=.*/psk=(지움)/; s/wpa_passphrase=.*/wpa_passphrase=(지움)/'; }
report() {
local u d
pid_mark $$ "$W/report.pid"
rprog run 5 "USB를 찾는 중입니다"
for u in /storage/usb0 /storage/usb1 /storage/usb2; do $BB grep -q " $u " /proc/mounts 2>/dev/null && break; u=; done
[ -n "$u" ] || { rprog fail 100 "USB가 없습니다. USB를 꽂고 다시 눌러 주세요."; rm -f "$W/report.pid"; return 1; }
d=$u/CasperEVOpen-report/$(date +%Y%m%d-%H%M%S)
mkdir -p "$d" || { rprog fail 100 "USB에 쓰지 못했습니다."; rm -f "$W/report.pid"; return 1; }
{ echo "Casper EV Open 진단 파일"
echo "만든 시각: $(date '+%Y-%m-%d %H:%M:%S')"
echo
echo "문제 제보: $REPORT_MAIL"
echo "이 폴더(${d##*/})를 통째로 압축해 위 주소로 보내 주세요. 증상과 그때 상황(시각, 폰 기종, 무선/유선)을 함께 적어 주시면 빠릅니다."
} > "$d/0-README.txt"
rprog run 20 "상태를 모으는 중입니다"
status_write; cp "$ST" "$d/status.txt"
{ echo "## 패키지"; cat "$APP/NEMESIS.data"; echo; echo "## 진행"; cat "${SHR}-progress.txt" "${SHR}-wireless.txt"
echo; echo "## 기록"; $BB ls -l "$BK" "$W"; echo; echo "## 방화벽"; $IPT -S 2>&1
echo; echo "## 속성"; getprop | $BB grep -E 'ro.build.product|usb.config|adb|wifi|wlan|iap2|ium|boot_completed'
echo; echo "## HMG-API"; cat "$HMG/installed.txt"; hmgapid engine status 2>&1; hmgapid engine plan 2>&1
} 2>/dev/null | mask > "$d/1-state.txt"
rprog run 50 "로그를 모으는 중입니다"
$BB cat "$LOG.1" "$LOG" 2>/dev/null | mask > "$d/2-casper.log"
$BB cat "$HMGLOGS/log.log.1" "$HMGLOGS/log.log" 2>/dev/null | mask > "$d/3-hmgapi.log"
$BB cat "${LOG%/*}/cpdrop.log.1" "${LOG%/*}/cpdrop.log" 2>/dev/null | mask > "$d/7-cpdrop.log"
for f in "$W"/*.txt; do [ -f "$f" ] && { echo "## ${f##*/}"; mask < "$f"; echo; }; done > "$d/4-steps.txt" 2>/dev/null
rprog run 75 "시스템 로그를 모으는 중입니다"
logcat -d -v time 2>/dev/null | $BB tail -n 4000 | mask > "$d/5-logcat.txt"
dumpsys wifi 2>/dev/null | $BB head -n 80 | mask > "$d/6-wifi.txt"
sync
rprog done 100 "진단 파일을 USB의 CasperEVOpen-report 폴더에 저장했습니다. 제보: $REPORT_MAIL"
log "진단 파일 저장: $d"
rm -f "$W/report.pid"
}
mkdir -p "$W" 2>/dev/null
case "$1" in
--watch) watch_loop ;;
--report) report ;;
*)
if ! app_here; then
if r=$(app_install); then log "상태 화면 앱 설치함(Launch)"
else log "상태 화면 앱 설치 실패(Launch): $r"; echo "Casper EV Open: 상태 화면 앱을 설치하지 못했습니다: $r"; fi
fi
status_write
pid_alive "$W/watch.pid" || { { : > "$AF/app.open"; } 2>/dev/null; $BB setsid sh "$APP/bin/status.sh" --watch </dev/null >/dev/null 2>&1 & }
echo "Casper EV Open: $MSG"
;;
esac
exit 0
