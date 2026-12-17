#!/system/bin/sh
case "$0" in
/storage/usb[0-9]/NEMESIS.sh|/mnt/media_rw/usb[0-9]/NEMESIS.sh) cd "${0%/*}" || exit 1 ;;
*) echo "USB에서 NEMESIS로 실행해 주세요."; exit 1 ;;
esac
export PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin
trap '' HUP INT PIPE
LOG="$PWD/CASPER-EV-OPEN-INSTALL-LOG.txt"
NEM=/system/xbin/nemesis
HMG_NEED=1.1.0
log() { echo "$1"; echo "$(date '+%m-%d %H:%M:%S') $1" >> "$LOG"; }
installed() { [ -d "/data/nemesis/apps/$1" ] || [ -d "/data/nemesis/packages/$1" ]; }
ver_lt() {
_a=${1%%-*}; _b=${2%%-*}
_oi=$IFS; IFS=.; set -- $_a 0 0 0; _a1=$1 _a2=$2 _a3=$3; set -- $_b 0 0 0; _b1=$1 _b2=$2 _b3=$3; IFS=$_oi
for _p in "$_a1 $_b1" "$_a2 $_b2" "$_a3 $_b3"; do
set -- $_p
case "$1$2" in *[!0-9]*) return 1 ;; esac
[ "$1" -lt "$2" ] && return 0
[ "$1" -gt "$2" ] && return 1
done
return 1
}
run_install() {
if installed "$1"; then _op="install --update"; else _op=install; fi
log "$1: nemesis $_op $2"
$NEM $_op "$PWD/$2" >> "$LOG" 2>&1
_rc=$?
log "$1: 끝 (코드 $_rc)"
return $_rc
}
purge_old_install() {
for _pkg in casper.ev.open cs.evlink; do
if installed "$_pkg"; then
log "이전 버전 패키지($_pkg) 감지: 깨끗한 클린 재설치를 위해 먼저 삭제합니다"
$NEM uninstall "$_pkg" >> "$LOG" 2>&1
log "이전 패키지($_pkg) 삭제 완료 (코드 $?)"
fi
done
if command -v hmgapid >/dev/null 2>&1 && hmgapid ping >/dev/null 2>&1; then
for _m in wireless-carplay-aa casper-ev-open-vehicle cs-evlink-vehicle; do
if [ -d "/data/hmgapi/mods/$_m" ]; then
log "기존 HMG-API 모드 정리: $_m"
hmgapid engine remove "$_m" >> "$LOG" 2>&1
fi
done
fi
for _app in casper.ev.open.app cs.evlink.app; do
if pm path "$_app" 2>/dev/null | grep -q '^package:'; then
log "기존 상태/런처 앱($_app) 제거"
pm uninstall "$_app" >> "$LOG" 2>&1
fi
done
rm -rf /data/local/tmp/casper.ev.open /data/nemesis/backup/casper.ev.open /data/local/tmp/cs.evlink /data/nemesis/backup/cs.evlink 2>/dev/null
rm -f /data/local/tmp/casper-ev-open-*.txt /data/local/tmp/casper-ev-open-*.tmp /data/local/tmp/cs-evlink-*.txt /data/local/tmp/cs-evlink-*.tmp 2>/dev/null
}
md5of() { set -- $(md5 "$1" 2>/dev/null || md5sum "$1" 2>/dev/null); echo "$1"; }
STAMP=/data/nemesis/backup/casper.ev.open/usb-installed
ZSUM=$(md5of "$PWD/packages/casper.ev.open.zip")
PROD=$(getprop ro.build.product)
log "Casper EV Open USB 클린 설치기 1.5-Unified · Gen5W 헤드유닛 $PROD"
case "$PROD" in
AX1EV.KOR.*.260902) ;;
*) log "캐스퍼 일렉트릭(AX1EV.KOR 260902) Gen5W 헤드유닛이 아닙니다. 아무것도 설치하지 않았습니다."; exit 1 ;;
esac
HV=
[ -f /data/hmgapi/installed.txt ] && while read -r k v; do [ "$k" = version ] && HV=$v; done < /data/hmgapi/installed.txt
HMG_OK=
installed hmgapi && [ -n "$HV" ] && ! ver_lt "$HV" $HMG_NEED && HMG_OK=1
if [ -n "$ZSUM" ] && [ -n "$HMG_OK" ] && installed casper.ev.open && [ "$(cat "$STAMP" 2>/dev/null)" = "$ZSUM" ] && pm path casper.ev.open.app 2>/dev/null | grep -q '^package:'; then
log "이 USB의 Casper EV Open 1.5-Unified가 이미 설치되어 있습니다. 다시 설치하지 않고 재부팅도 하지 않습니다. 이제 USB를 빼 주세요."
exit 0
fi
if [ -n "$HMG_OK" ]; then
log "HMG-API $HV 설치되어 있음: 그대로 유지"
else
[ -n "$HV" ] && log "HMG-API $HV → $HMG_NEED 업데이트" || log "HMG-API 새로 설치"
if ! run_install hmgapi packages/hmgapi.zip; then
log "HMG-API 설치 실패: Casper EV Open는 설치하지 않았습니다. 이 기록 파일을 개발자에게 보내 주세요."
exit 1
fi
fi
purge_old_install
log "casper.ev.open: 클린 신규 설치 시작 (packages/casper.ev.open.zip)"
$NEM install "$PWD/packages/casper.ev.open.zip" >> "$LOG" 2>&1
_rc=$?
log "casper.ev.open: 설치 끝 (코드 $_rc)"
if [ "$_rc" -ne 0 ]; then
log "Casper EV Open 설치 실패: 재부팅하지 않습니다. 이 기록 파일을 개발자에게 보내 주세요."
exit 1
fi
if pm path casper.ev.open.app 2>/dev/null | grep -q '^package:'; then
mkdir -p "${STAMP%/*}" 2>/dev/null && echo "$ZSUM" > "$STAMP"
else
log "상태 화면 앱이 아직 없습니다. 다시 켜진 뒤 서비스가 다시 설치합니다(NEMESIS의 Launch로도 설치됩니다)."
fi
log "클린 설치 완료: 5초 뒤 Gen5W 헤드유닛을 다시 시작합니다. 다시 켜지면 USB를 빼 주세요(다시 설치 창이 뜨면 '아니오'). 부팅 후 무선 설정이 자동 적용되며, 3~5분 안에 재부팅 안내가 나오면(또는 기어 P 자동 재부팅) 한 번 더 재부팅해 주세요."
sync; sleep 5
svc power reboot 2>/dev/null || setprop sys.powerctl reboot
