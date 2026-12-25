#!/system/bin/sh
APP=${APP:-/data/nemesis/apps/casper.ev.open}
. "$APP/lib/ceo.sh"
. "$APP/lib/hmg.sh"
. "$APP/lib/net.sh"
. "$APP/lib/wl.sh"
. "$APP/lib/extra.sh"
PKG_VER=$($BB sed -n 's/^package-version=//p' "$APP/NEMESIS.data" 2>/dev/null)
APK=$APP/app/CasperEVOpen.apk
app_sync() {
local sum r
[ -f "$APK" ] || return 0
sum=$($BB md5sum < "$APK" | $BB cut -d' ' -f1)
if ! app_here || [ "$(cat "$BK/app.md5" 2>/dev/null)" != "$sum" ]; then
    if r=$(app_install); then log "상태 화면 앱 설치함"
    else log "상태 화면 앱 설치 실패: $r"; return 1; fi
fi
return 0
}
smarttube_kick() {
[ -f "$APP/app/SmartTube.apk" ] || return 0
smarttube_here && return 0
pid_alive "$W/stinstall.pid" && return 0
[ "$(cat "$W/smarttube.tried" 2>/dev/null)" = "$(boot_id)" ] && return 0
( sleep 4; smarttube_install ) &
pid_mark $! "$W/stinstall.pid"
}
setup_run() {
local r
PROG_UST=$(up_s)
[ "$(prog_state)" = reboot ] && return 0
prog run 5 "설치를 확인하는 중입니다"
app_sync
if ! hmg_up; then
prog fail 100 "HMG-API가 없거나 아직 켜지지 않았습니다. HMG-API를 설치하고 Gen5W 헤드유닛을 재부팅해 주세요."
return 1
fi
prog run 20 "Wi-Fi 칩을 확인하는 중입니다"
if ! chip_wake; then
prog reboot 100 "Wi-Fi를 켜는 중입니다. Gen5W 헤드유닛을 3분 후 재부팅해 주세요."
return 1
fi
if ! map_ready; then
prog fail 100 "차량 호환 정보(HMG-API)를 확인하지 못했습니다. USB를 꽂고 [진단 파일 저장]으로 알려 주세요."
notice "Casper EV Open: 차량 호환 정보 확인에 실패했습니다."
return 1
fi
mod_gone_mark $WMOD; mod_gone_mark $VMOD
prog run 70 "무선 모드를 확인하는 중입니다"
if ! mod_sync $WMOD; then
prog fail 100 "HMG-API 무선 모드를 넣지 못했습니다. 다음 부팅에 다시 시도합니다."
return 1
fi
mod_sync $VMOD
wl_read
if [ "$WL_ON" = 0 ]; then
if [ "$MOD_NEW" = 1 ]; then prog reboot 100 "Casper EV Open 모드를 새로 넣었습니다. Gen5W 헤드유닛을 3분 후 재부팅해 주세요."
else prog done 100 "무선 연결을 꺼 두었습니다(유선만)."; fi
smarttube_kick
return 0
fi
prog run 85 "설정을 적용하는 중입니다"
hmg_apply; r=$?
case $r in
0) echo 1 > "$BK/wl.files"
prog reboot 100 "무선 카플레이 설정을 마쳤습니다. Gen5W 헤드유닛을 3분 후 재부팅해 주세요."
notice "Casper EV Open: 무선 카플레이 설정을 마쳤습니다. Gen5W 헤드유닛을 3분 후 재부팅해 주세요." ;;
2)
if [ "$MOD_NEW" = 1 ]; then
prog reboot 100 "Casper EV Open 모드를 새로 넣었습니다. Gen5W 헤드유닛을 3분 후 재부팅해 주세요."
notice "Casper EV Open: 모드를 새로 넣었습니다. Gen5W 헤드유닛을 3분 후 재부팅해 주세요."
else
prog done 100 "무선 카플레이·안드로이드 오토 준비됨."
fi ;;
*) if [ "$HMG_WHY" = plan ]; then
prog fail 100 "HMG-API에 다른 변경이 있어 적용하지 않았습니다. HMG-API 앱에서 적용한 뒤 재부팅해 주세요."
else
prog fail 100 "HMG-API 적용에 실패했습니다. 다음 부팅에 다시 시도합니다."
fi ;;
esac
smarttube_kick
return 0
}
setup_key() { echo "$(boot_id) $(cat "$APK" "$APP"/hmgapi/*.zip 2>/dev/null | $BB md5sum | $BB cut -d' ' -f1)"; }
setup_start() {
local k
k=$(setup_key)
[ "$(cat "$W/setup.boot" 2>/dev/null)" = "$k" ] && return 0
echo "$k" > "$W/setup.boot"
setup_run &
pid_mark $! "$W/setup.pid"
}
setup_busy() { pid_alive "$W/setup.pid"; }
watch_kick() {
pid_alive "$W/watch.pid" && return 0
[ -f "$AF/app.open" ] || [ -n "$($BB ls "$AF"/*.req 2>/dev/null)" ] || return 0
$BB setsid sh "$APP/bin/status.sh" --watch </dev/null >/dev/null 2>&1 &
}
boot_watch() {
local u
usb_wifi_tick
[ "$(conf_bit wifista.conf sta 0)" = 1 ] || [ "$(conf_bit wadb.conf wadb 0)" = 1 ] || [ -n "$(usb_wifi_detect)" ] || return 0
while :; do
u=$(up_s); [ "${u:-0}" -lt 120 ] || break
wl_read; usb_wifi_tick; sta_tick; wadb_tick
sleep 2
done
}
stop_all() {
local f p
$BB pkill -f "inotifyd - $AF" 2>/dev/null
$BB pkill -f "logcat .*MzSdsTmuComm" 2>/dev/null
for f in setup focus art boot confwatch news recon stinstall; do
pid_alive "$W/$f.pid" && { read -r p _ < "$W/$f.pid"; kill "$p" 2>/dev/null; }
rm -f "$W/$f.pid"
done
fw_off
log "서비스 멈춤"
}
main() {
umask 077
mkdir -p "$W" "$BK"
rm -f "${SHR}"-app.*.apk "${SHR}"-st.*.apk 2>/dev/null
log "서비스 시작(Casper EV Open $PKG_VER, 부팅 뒤 $(up_s)초)"
[ -f "$BK/wl.ours" ] && $BB mv -f "$BK/wl.ours" "$BK/wl.off"
[ -f "$BK/mod.ours" ] && $BB mv -f "$BK/mod.ours" "$BK/$WMOD.ours"
[ -f "$BK/veh.ours" ] && $BB mv -f "$BK/veh.ours" "$BK/$VMOD.ours"
if [ -f "$BK/wl.cptbt" ] || [ -f "$BK/wl.apply" ]; then
[ -f "$BK/wl.cptbt" ] && echo 0 > "$BK/wl.files"
rm -f "$BK/wl.cptbt" "$BK/wl.apply" "$BK/wl.cptbt.rb"
fi
if ! car_ok; then
log "지원하지 않는 차: $(prop ro.build.product)"
prog fail 100 "캐스퍼 일렉트릭(AX1EV 260902) 전용입니다. 이 Gen5W 헤드유닛에서는 아무것도 바꾸지 않았습니다."
while :; do sleep 3600 & wait $!; done
fi
while [ "$(prop sys.boot_completed)" != 1 ]; do sleep 2; done
usb_boot_rebind
trap 'stop_all; exit 0' TERM INT HUP
wl_read
boot_watch & pid_mark $! "$W/boot.pid"
art_start
focus_start
recon_watch_start
setup_start
settings_pass
conf_watch_start
news_watch_start
local n=0
while :; do
wl_read
conf_poll && settings_pass
chg_tick
if wl_pending; then wl_read; setup_busy || { wl_sync; wl_autoreboot; }; fi
if [ "$WL_ON" = 1 ] && [ $((n % 10)) = 0 ]; then fw_on; fi
usb_wifi_tick
if ! pid_alive "$W/boot.pid"; then
if [ "$WL_ON" = 0 ]; then sta_tick; wadb_tick; elif [ -n "$(usb_wifi_if)" ]; then wadb_tick; fi
fi
conf_watch_alive || conf_watch_start
news_watch_alive || news_watch_start
recon_watch_alive || recon_watch_start
n=$((n + 1))
sleep 30 & wait $!
done
}
settings_pass() {
watch_kick
wl_read
setup_busy || { wl_sync; wl_autoreboot; }
if [ "$WL_ON" = 1 ]; then fw_on; else fw_off; fi
ota_tick
pbap_tick
pid_alive "$W/boot.pid" || { sta_tick; wadb_tick; }
}
wl_pending() {
local b x
b=$(boot_id)
[ "$(cat "$BK/wl.reboot" 2>/dev/null)" = "$b" ] && [ "$(cat "$W/wl.rbtried" 2>/dev/null)" != "$b" ] && return 0
{ read -r x _ < "$W/wl.wait"; } 2>/dev/null && [ "$x" = "$b" ] && return 0
return 1
}
conf_watch_run() {
local ev f t0
t0=$(up_s)
$BB inotifyd - "$AF:nwy" 2>/dev/null | while read -r ev _ f; do
case "$f" in
hud.conf|eq.conf|*.tmp) ;;
*.conf) sleep 1; settings_pass ;;
*.req|app.open) watch_kick ;;
esac
done
log "설정 감시 끝남($(( $(up_s) - ${t0:-0} ))초 동안)"
[ $(( $(up_s) - ${t0:-0} )) -lt 5 ] && { boot_id > "$W/confwatch.poll"; log "설정 감시(inotifyd)를 쓸 수 없어 30초 점검으로 동작"; }
}
conf_watch_start() {
[ -d "$AF" ] || { log "설정 감시: 앱 폴더가 아직 없음"; return 0; }
conf_poll && return 0
conf_watch_run &
pid_mark $! "$W/confwatch.pid"
log "설정 감시 시작(부팅 뒤 $(up_s)초)"
}
conf_watch_alive() { pid_alive "$W/confwatch.pid"; }
conf_poll() { [ "$(cat "$W/confwatch.poll" 2>/dev/null)" = "$(boot_id)" ]; }
news_watch_run() {
_wt=$(date +%s); WARMUP=5
logcat -b main -b system -s vhandler:I 2>/dev/null | while IFS= read -r _line; do
case "$_line" in
*Scene_AV_BROADCAST_LIST*221000*Scene_PARTIAL_RESULT*)
[ $(( $(date +%s) - _wt )) -ge $WARMUP ] || continue
[ "$(conf_bit vrlaunch.conf on 1)" = 1 ] || continue
_now=$(date +%s); _last=$(cat "$W/vrlaunch.at" 2>/dev/null); [ -n "$_last" ] || _last=0
if [ $((_now - _last)) -ge 4 ]; then
echo "$_now" > "$W/vrlaunch.at" 2>/dev/null
am start -n $APP_ID/.VehicleActivity -f 0x14000000 >/dev/null 2>&1
log "음성 '씨에스'(VR) 감지 → 런처 실행"
fi
;;
*cdnvod.yonhapnews.co.kr*_summary.mp3*)
[ $(( $(date +%s) - _wt )) -ge $WARMUP ] || continue
_u=$($BB printf '%s\n' "$_line" | $BB grep -oE 'https://cdnvod\.yonhapnews\.co\.kr/[A-Za-z0-9/_.-]+_summary\.mp3' | $BB head -n 1)
[ -n "$_u" ] || continue
_t=$($BB printf '%s\n' "$_line" | $BB grep -oE '"title":"[^"]*"' | $BB head -n 1 | $BB sed 's/^"title":"//; s/"$//')
( umask 022; { echo "url=$_u"; echo "title=$_t"; echo "at=$(date +%s)"; } > "${SHR}-news.tmp" \
&& chmod 644 "${SHR}-news.tmp" && $BB mv -f "${SHR}-news.tmp" "${SHR}-news.txt" ) 2>/dev/null
log "연합뉴스 음성 주소 저장"
;;
esac
done
}
news_watch_start() { news_watch_run & pid_mark $! "$W/news.pid"; log "뉴스 음성 감시 시작"; }
news_watch_alive() { pid_alive "$W/news.pid"; }
[ "$EVL_LIB" = 1 ] || main
