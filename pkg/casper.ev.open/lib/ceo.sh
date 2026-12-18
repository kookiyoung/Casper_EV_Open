export PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin:$PATH
APP=${APP:-/data/nemesis/apps/casper.ev.open}
BK=${BK:-/data/nemesis/backup/casper.ev.open}
W=${W:-/data/local/tmp/casper.ev.open}
AF=${AF:-/data/data/casper.ev.open.app/files}
SHR=${SHR:-/data/local/tmp/casper-ev-open}
APK_TMP=$SHR-app.$$.apk
LOG=${LOG:-/data/nemesis/logs/casper.ev.open/casper.log}
HMG=${HMG:-/data/hmgapi}
BB=${BB:-$APP/bin/busybox}
CAR=${CAR:-'AX1EV.KOR.*.260902'}
WMOD=wireless-carplay-aa
VMOD=casper-ev-open-vehicle
APP_ID=casper.ev.open.app
BOOTID_F=${BOOTID_F:-/proc/sys/kernel/random/boot_id}
UPTIME_F=${UPTIME_F:-/proc/uptime}
GETPROP=${GETPROP:-getprop}
SETPROP=${SETPROP:-setprop}
LOG_MAX=${LOG_MAX:-524288}
boot_id() {
[ -n "$BID" ] || { read -r BID < "$BOOTID_F"; } 2>/dev/null
echo "$BID"
}
up_s() {
local u
{ read -r u _ < "$UPTIME_F"; } 2>/dev/null
echo "${u%%.*}"
}
prop() { $GETPROP "$1" 2>/dev/null; }
car_ok() { case "$(prop ro.build.product)" in $CAR) return 0 ;; esac; return 1; }
log() {
local d
[ -d "${LOG%/*}" ] || mkdir -p "${LOG%/*}" 2>/dev/null
d=$(date '+%m-%d %H:%M:%S' 2>/dev/null)
echo "$d $*" >> "$LOG" 2>/dev/null
[ "$(wc -c < "$LOG" 2>/dev/null || echo 0)" -gt "$LOG_MAX" ] 2>/dev/null && $BB mv -f "$LOG" "$LOG.1" 2>/dev/null
return 0
}
kv_write() {
local f=$1
shift
( umask 022
for kv in "$@"; do echo "$kv"; done > "$f.tmp" && chmod 644 "$f.tmp" && $BB mv -f "$f.tmp" "$f" ) 2>/dev/null
}
kv_get() {
local k v
[ -r "$2" ] || return 1
while IFS='=' read -r k v || [ -n "$k" ]; do
[ "$k" = "$1" ] && { echo "$v"; return 0; }
done < "$2"
return 1
}
conf_bit() {
local v
v=$(kv_get "$2" "$AF/$1") || v=$3
case "$v" in 0*) echo 0 ;; 1*) echo 1 ;; *) echo "$3" ;; esac
}
has_line() {
local l
[ -r "$2" ] || return 1
while IFS= read -r l || [ -n "$l" ]; do [ "$l" = "$1" ] && return 0; done < "$2"
return 1
}
pid_alive() {
local p b
{ read -r p b < "$1"; } 2>/dev/null || return 1
[ -n "$p" ] && [ "$b" = "$(boot_id)" ] && kill -0 "$p" 2>/dev/null
}
pid_mark() { echo "$1 $(boot_id)" > "$2"; }
notice() {
local f=${SHR}-notice.txt
log "알림: $*"
( umask 022
{ [ -f "$f" ] && $BB tail -n 4 "$f"; echo "$(date +%s) $(boot_id) $*"; } > "$f.tmp" 2>/dev/null && chmod 644 "$f.tmp" && $BB mv -f "$f.tmp" "$f" ) 2>/dev/null
}
pm_lock_acquire() {
local lk=${SHR}-pm.lock i=0
while ! mkdir "$lk" 2>/dev/null; do
if ! pid_alive "$lk/pid"; then
rm -rf "$lk" 2>/dev/null
continue
fi
i=$((i + 1))
[ "$i" -ge 90 ] && return 1
sleep 1
done
pid_mark $$ "$lk/pid"
return 0
}
pm_lock_release() {
rm -rf "${SHR}-pm.lock" 2>/dev/null
}
pm_install() {
pm_lock_acquire || { echo "다른 앱 설치 대기 시간 초과"; return 1; }
if [ "$(prop sys.boot_completed)" = 1 ]; then
( trap '$SETPROP sys.boot_completed 1; pm_lock_release' EXIT; trap 'exit 1' TERM INT HUP
$SETPROP sys.boot_completed 0; pm install -r "$1" 2>&1 )
else
( trap 'pm_lock_release' EXIT; trap 'exit 1' TERM INT HUP
pm install -r "$1" 2>&1 )
fi
}
app_here() { pm path $APP_ID 2>/dev/null | $BB grep -q '^package:'; }
app_install() {
local apk=$APP/app/CasperEVOpen.apk r
[ -f "$apk" ] || { echo "앱 파일 없음"; return 1; }
$BB cp -f "$apk" "$APK_TMP" 2>/dev/null && chmod 644 "$APK_TMP" || { rm -f "$APK_TMP"; echo "앱 파일 복사 실패"; return 1; }
r=$(pm_install "$APK_TMP")
case "$r" in
*INCOMPATIBLE*|*INCONSISTENT_CERTIFICATES*|*SIGNATURE*)
log "기존 앱 서명 불일치 감지: 자동 제거 후 재설치"
pm uninstall $APP_ID >/dev/null 2>&1
sleep 1
r=$(pm_install "$APK_TMP")
;;
esac
rm -f "$APK_TMP"
case "$r" in
*Success*) mkdir -p "$BK"; $BB md5sum < "$apk" | $BB cut -d' ' -f1 > "$BK/app.md5"; return 0 ;;
esac
    echo "${r:-pm 응답 없음}" | $BB tr '\n' ' ' | $BB cut -c1-160
    return 1
}
SMARTTUBE_ID=org.smarttube.stable
data_free_kb() {
$BB df -k /data 2>/dev/null | $BB awk 'NR>1 && $(NF-2) ~ /^[0-9]+$/ {print $(NF-2); exit}'
}
smarttube_here() { pm path $SMARTTUBE_ID 2>/dev/null | $BB grep -q '^package:'; }
smarttube_install() {
    local apk=$APP/app/SmartTube.apk tmp=${SHR}-st.$$.apk free_kb r
    [ -f "$apk" ] || return 0
    smarttube_here && return 0
    [ "$(cat "$W/smarttube.tried" 2>/dev/null)" = "$(boot_id)" ] && return 0
    mkdir -p "$W" 2>/dev/null
    echo "$(boot_id)" > "$W/smarttube.tried"
    free_kb=$(data_free_kb)
    if [ -n "$free_kb" ] && [ "$free_kb" -lt 81920 ] 2>/dev/null; then
        log "SmartTube 자동 설치 건너뜀: /data 여유 공간 부족(${free_kb}KB)"
        return 1
    fi
    $BB cp -f "$apk" "$tmp" 2>/dev/null && chmod 644 "$tmp" || { rm -f "$tmp"; return 1; }
    r=$(pm_install "$tmp")
    rm -f "$tmp"
    case "$r" in
    *Success*) log "SmartTube 자동 설치 완료"; return 0 ;;
    esac
    log "SmartTube 자동 설치 실패: $(echo "${r:-응답 없음}" | $BB tr '\n' ' ' | $BB cut -c1-120)"
    return 1
}
prog() {
kv_write "${SHR}-progress.txt" "boot=$(boot_id)" "state=$1" "pct=$2" "stage=$3" "ust=${PROG_UST:-$(up_s)}" "ut=$(up_s)"
}
prog_state() {
[ "$(kv_get boot "${SHR}-progress.txt")" = "$(boot_id)" ] && kv_get state "${SHR}-progress.txt"
}
req_take() {
RQ_ID=; RQ_BOOT=; RQ_UP=; RQ_ARG=
[ -f "$1" ] || return 1
{ read -r RQ_ID RQ_BOOT RQ_UP RQ_ARG < "$1"; } 2>/dev/null
rm -f "$1"
case "$RQ_ID$RQ_UP" in ''|*[!0-9]*) return 2 ;; esac
[ "$RQ_BOOT" = "$(boot_id)" ] || return 3
return 0
}
res_write() { kv_write "$1" "id=$2" "boot=$(boot_id)" "code=$3" ${4:+"what=$4"}; }
parcel_int() {
local r
r=$(echo "$1" | $BB tr '()' '  ')
set -- $r
while [ $# -gt 0 ] && [ "$1" != "Parcel" ]; do shift; done
[ "$2" = 00000000 ] && [ -n "$3" ] && echo $((0x$3))
}
parked() {
[ "$(parcel_int "$(service call com.hkmc.micom.system 36 2>/dev/null)")" = 1 ] || return 1
[ "$(parcel_int "$(service call com.hkmc.micom.system 33 2>/dev/null)")" = 0 ]
}
ver_lt() {
local a b i x y
a=${1%%-*}; b=${2%%-*}
for i in 1 2 3; do
x=${a%%.*}; y=${b%%.*}
case "$x" in ''|*[!0-9]*) x=0 ;; esac
case "$y" in ''|*[!0-9]*) y=0 ;; esac
[ "$x" -lt "$y" ] && return 0
[ "$x" -gt "$y" ] && return 1
case "$a" in *.*) a=${a#*.} ;; *) a=0 ;; esac
case "$b" in *.*) b=${b#*.} ;; *) b=0 ;; esac
done
return 1
}
