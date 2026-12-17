MODE_SVC=com.hkmc.micom.mode
FOCUS_WINDOW=${FOCUS_WINDOW:-300}
FOCUS_POLL=${FOCUS_POLL:-3}
FOCUS_SETTLE=${FOCUS_SETTLE:-3}
FOCUS_TRIES=${FOCUS_TRIES:-30}
mode_list() {
service call $MODE_SVC 16 2>/dev/null | $BB tr '\n' ' ' | $BB sed -e "s/'[^']*'//g" -e 's/0x[0-9a-fA-F]*://g' -e 's/[()]/ /g'
}
mode_has() {
local want=$1 n v
set -- $(mode_list)
while [ $# -gt 0 ] && [ "$1" != Parcel ]; do shift; done
[ "$2" = 00000000 ] && [ -n "$3" ] || return 1
n=$((0x$3)); shift 3
while [ $# -gt 0 ] && [ "$n" -gt 0 ]; do
case "$1" in *[!0-9a-fA-F]*) shift; continue ;; esac
v=$((0x$1)); n=$((n - 1)); shift
[ "$v" = "$want" ] && return 0
done
return 1
}
front_app() { dumpsys activity activities 2>/dev/null | $BB sed -n 's/.*mFocusedActivity: ActivityRecord{[^ ]* [^ ]* \([^/]*\)\/.*/\1/p' | $BB head -n 1; }
rear_cam() { [ "$(parcel_int "$(service call $MODE_SVC 29 2>/dev/null)")" = 1 ]; }
may_take() { case "$1" in ''|com.android.launcher3|com.mnsoft.navi|com.hkmc.av.*|com.daudio.av.*|$APP_ID) return 0 ;; esac; return 1; }
focus_do() {
local m=$1 pk=$2 ac=$3 f n=0 r
while :; do
f=$(front_app)
[ "$f" = "$pk" ] && { [ $n = 0 ] || log "자동 화면 전환: 넘어감(요청 ${n}번)"; return 0; }
[ $n -ge "$FOCUS_TRIES" ] && { log "자동 화면 전환: ${FOCUS_TRIES}번 청해도 안 넘어와 그만둠(앞 화면 $f)"; return 1; }
n=$((n + 1))
if rear_cam || ! may_take "$f"; then sleep "$FOCUS_SETTLE"; continue; fi
if [ $n = 1 ]; then
r=$(service call $MODE_SVC 1 i32 $m i32 0 s16 $APP_ID s16 $APP_ID.focus 2>&1)
case "$r" in *'Parcel(00000000'*|*'N.o.t. .'*) ;; *) log "자동 화면 전환: 요청 거절"; return 1 ;; esac
elif mode_has $m || [ "$(cp_count)" != 0 ]; then
am start -n "$ac" >/dev/null 2>&1
elif [ $n -ge 5 ]; then
log "자동 화면 전환: 순정에서 그 모드를 쓸 수 없어 그만둠"; return 1
fi
sleep "$FOCUS_SETTLE"
done
}
focus_run() {
local m pk ac u
while :; do
u=$(up_s)
[ "${u:-0}" -lt "$FOCUS_WINDOW" ] || { log "자동 화면 전환: 부팅 뒤 ${FOCUS_WINDOW}초 안에 폰 연결이 없음"; break; }
if [ "$(cp_count)" != 0 ] || mode_has 115; then m=115; pk=com.daudio.app.dipo; ac=$pk/.ui.DipoActivity
elif mode_has 116; then m=116; pk=com.google.android.projection.sink; ac=$pk/.ui.MainActivity
else sleep "$FOCUS_POLL"; continue; fi
log "자동 화면 전환: $([ $m = 115 ] && echo CarPlay || echo 'Android Auto') 연결됨(부팅 뒤 ${u}초)"
focus_do "$m" "$pk" "$ac"
break
done
echo "$(boot_id)" > "$W/focus.done"
}
focus_start() {
[ "$(conf_bit focus.conf focus 1)" = 1 ] || return 0
[ "$(cat "$W/focus.done" 2>/dev/null)" = "$(boot_id)" ] && return 0
pid_alive "$W/focus.pid" && return 0
focus_run &
pid_mark $! "$W/focus.pid"
}
RECON_POLL=${RECON_POLL:-8}
proj_mode() { if [ "$(cp_count)" != 0 ]; then echo 115; elif aa_conn; then echo 116; else echo 0; fi; }
recon_watch_run() {
local was now m
m=$(proj_mode); [ "$m" != 0 ] && was=up || was=down
CP_WAS=$(prop sys.evl.cp)
while :; do
sleep "$RECON_POLL"
cp_drop_tick
if [ "$(conf_bit focus.conf focus 1)" != 1 ]; then was=down; continue; fi
m=$(proj_mode); [ "$m" != 0 ] && now=up || now=down
if [ "$was" = down ] && [ "$now" = up ] && [ "$(cat "$W/focus.done" 2>/dev/null)" = "$(boot_id)" ]; then
local pk ac
if [ "$m" = 115 ]; then pk=com.daudio.app.dipo; ac=$pk/.ui.DipoActivity
else pk=com.google.android.projection.sink; ac=$pk/.ui.MainActivity; fi
log "자동 화면 전환(재연결): $([ "$m" = 115 ] && echo CarPlay || echo 'Android Auto')"
focus_do "$m" "$pk" "$ac"
m=$(proj_mode); [ "$m" != 0 ] && now=up || now=down
fi
was=$now
done
}
CPDROP=${CPDROP:-/data/nemesis/logs/casper.ev.open/cpdrop.log}
CPDROP_MAX=${CPDROP_MAX:-262144}
CPDROP_RE='DiPO|DIPO|Dipo|iAP2|Iap2|IAP2|iap2|CarPlay|AirPlay|USBVideo|UsbDeviceManager|UsbHostManager|usb_|USB|hostapd|wpa_supplicant|WifiStateMachine|GalReceiver|GPM|HMG-API|BTCM|PhoneProjection|ActivityManager: (Process|Force|ANR)'
CPDROP_SKIP='NAVI_GPS_CHANGED'
cp_drop_tick() {
local c
c=$(prop sys.evl.cp)
[ "${CP_WAS:-0}" = 1 ] && [ "$c" != 1 ] && cp_drop_save
CP_WAS=$c
}
cp_drop_save() {
local s
s=$($BB stat -c %s "$CPDROP" 2>/dev/null)
[ "${s:-0}" -gt "$CPDROP_MAX" ] && $BB mv -f "$CPDROP" "$CPDROP.1"
{
echo "==== $(date '+%m-%d %H:%M:%S' 2>/dev/null) CarPlay 세션 끝(부팅 뒤 $(up_s)초, usb=$(prop sys.usb.config), acc=$(prop sys.evl.acc), aa=$(prop sys.evl.aa))"
logcat -d -v time -b main -b system 2>/dev/null | $BB grep -E "$CPDROP_RE" | $BB grep -v -E "$CPDROP_SKIP" | $BB tail -n 400
} >> "$CPDROP" 2>/dev/null
log "CarPlay 끊김: 그때 로그를 cpdrop.log에 남김"
}
recon_watch_start() { recon_watch_run & pid_mark $! "$W/recon.pid"; log "재연결 화면 전환 감시 시작"; }
recon_watch_alive() { pid_alive "$W/recon.pid"; }
charging() {
dumpsys com.hkmc.micom.hev 2>/dev/null | $BB awk -F': *' '
    $1 ~ /^ *fastCharging$/ && $2 + 0 == 1 { c = 1 }
    $1 ~ /^ *mStdCha$/ && $2 + 0 == 1 { c = 1 }
    $1 ~ /^ *mChgSts$/ && $2 + 0 != 0 && $2 + 0 != 255 { c = 1 }
    END { exit !c }'
}
chg_tick() {
local p=0
[ "$(conf_bit autocharge.conf auto 1)" = 1 ] || { CHG_ON=0; return 0; }
[ "$(parcel_int "$(service call com.hkmc.micom.system 36 2>/dev/null)")" = 1 ] && charging && p=1
[ "$p" = "${CHG_ON:-0}" ] && return 0
CHG_ON=$p
if [ $p = 1 ]; then log "충전 시작(P): 충전 모드 켬"; am startservice -n $APP_ID/.ChargeService -a $APP_ID.CHARGE_START >/dev/null 2>&1
else log "충전 끝(또는 P 아님): 충전 모드 끔"; am startservice -n $APP_ID/.ChargeService -a $APP_ID.CHARGE_END >/dev/null 2>&1; fi
}
art_in_use() {
[ -f "$AF/app.open" ] && return 0
local p b
{ read -r p b < "$W/watch.pid"; } 2>/dev/null || return 1
[ -n "$p" ] && kill -0 "$p" 2>/dev/null
}
ART_DIR=${ART_DIR:-/mnt/bt_cover_art}
art_run() {
local f k seen= last= o
while :; do
if ! art_in_use; then seen=; sleep 5; continue; fi
set -- "$ART_DIR"/*/*.jpg
if [ ! -e "$1" ]; then seen=; sleep 2; continue; fi
f=$($BB ls -t "$@" 2>/dev/null | $BB head -n 1)
k="$f $($BB stat -c %s "$f" 2>/dev/null)"
if [ -n "$f" ] && [ "$k" = "$seen" ] && [ "$k" != "$last" ] && [ -d "$AF" ]; then
if $BB cp -f "$f" "$AF/bt-art.jpg.tmp" 2>/dev/null; then
o=$($BB stat -c %u:%g "$AF" 2>/dev/null)
[ -n "$o" ] && $BB chown "$o" "$AF/bt-art.jpg.tmp"
$BB chmod 600 "$AF/bt-art.jpg.tmp"
$BB mv -f "$AF/bt-art.jpg.tmp" "$AF/bt-art.jpg" && last=$k
fi
fi
seen=$k
sleep 3
done
}
art_start() {
pid_alive "$W/art.pid" && return 0
art_run &
pid_mark $! "$W/art.pid"
}
OTA_COMPS="com.hkmc.system.app.OTAClient/com.hkmc.system.app.OTAClient.utils.popups.OTAPopupService
com.hkmc.system.app.DMClient/com.hkmc.system.app.DMClient.utils.PopupService
com.hkmc.system.app.DMClient/com.hkmc.system.app.DMClient.controller.ControllerPopupService"
ota_tick() {
local want c
want=$(conf_bit otapopup.conf block 1)
[ "$want" = "$OTA_DONE" ] && return 0
if [ "$want" = 1 ]; then
for c in $OTA_COMPS; do pm disable "$c" >/dev/null 2>&1; done
mkdir -p "$BK"; : > "$BK/ota.ours"; log "업데이트 팝업 끔"
elif [ -f "$BK/ota.ours" ]; then
for c in $OTA_COMPS; do pm enable "$c" >/dev/null 2>&1; done
rm -f "$BK/ota.ours"; log "업데이트 팝업 다시 켬"
fi
OTA_DONE=$want
}
PBAP_COMP="com.hkmc.bluetooth/com.android.contacts.custom.BluetoothPbapDialog"
pbap_tick() {
local want
want=$(conf_bit pbappopup.conf block 1)
[ "$want" = "$PBAP_DONE" ] && return 0
if [ "$want" = 1 ]; then
pm disable "$PBAP_COMP" >/dev/null 2>&1
mkdir -p "$BK"; : > "$BK/pbap.ours"; log "전화번호부 실패 팝업 끔"
elif [ -f "$BK/pbap.ours" ]; then
pm enable "$PBAP_COMP" >/dev/null 2>&1
rm -f "$BK/pbap.ours"; log "전화번호부 실패 팝업 다시 켬"
fi
PBAP_DONE=$want
}
