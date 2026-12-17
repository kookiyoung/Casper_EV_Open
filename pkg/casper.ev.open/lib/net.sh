IPT=${IPT:-iptables}
WIF=${WIF:-wlan0}
SDIO=${SDIO:-/sys/bus/sdio/devices}
PORTRANGE_F=${PORTRANGE_F:-/proc/sys/net/ipv4/ip_local_port_range}
PROCNET=${PROCNET:-/proc/net}
FW_CH=EVL_WLAN0_IN
FW_USB=WL_NCM0_IN
WADB_CH=EVL_WADB_IN
WADB_PORT=5555
stock_ap() { $BB pgrep hostapd >/dev/null 2>&1; }
wif_hex() {
local ip
ip=$($BB ip -4 addr show "$WIF" 2>/dev/null | $BB awk '$1 == "inet" { sub(/\/.*/, "", $2); print $2; exit }')
[ -n "$ip" ] || return 1
echo "$ip" | $BB awk -F. '{ printf "%02X%02X%02X%02X", $4, $3, $2, $1 }'
}
cp_count() {
local hex n4 n6
hex=$(wif_hex) && n4=$($BB awk -v h="$hex:1B58" '$2 == h && $4 == "01" { n++ } END { print n + 0 }' "$PROCNET/tcp" 2>/dev/null)
n6=$($BB awk '$2 ~ /^000080FE/ && $2 ~ /:1B58$/ && $4 == "01" { n++ } END { print n + 0 }' "$PROCNET/tcp6" 2>/dev/null)
echo $(( ${n4:-0} + ${n6:-0} ))
}
aa_conn() {
local hex
hex=$(wif_hex) || return 1
$BB awk -v h="$hex" 'index($2, h ":") == 1 && $4 == "01" && $2 != h ":1B58" && $2 != h ":15B3" { n++ } END { exit !n }' "$PROCNET/tcp" 2>/dev/null
}
chip_seen() { [ -n "$($BB ls "$SDIO" 2>/dev/null)" ] || [ -f "$HMG/public/wifi-chip" ]; }
chip_wake() {
local n b i
chip_seen && return 0
{ read -r n b < "$BK/chip.wake"; } 2>/dev/null
case "$n" in ''|*[!0-9]*) n=0 ;; esac
[ "$b" = "$(boot_id)" ] && return 1
[ "$n" -ge 3 ] && return 1
mkdir -p "$BK"; echo "$((n + 1)) $(boot_id)" > "$BK/chip.wake"
log "Wi-Fi 칩이 안 보여 Wi-Fi를 한 번 켬($((n + 1))/3)"
notice "Casper EV Open: 무선 설정을 위해 Wi-Fi를 한 번 켭니다. 블루투스가 잠시 끊길 수 있습니다."
svc wifi enable >/dev/null 2>&1 &
i=0
while [ $i -lt 30 ]; do sleep 2; chip_seen && { log "Wi-Fi 칩이 보임"; return 0; }; i=$((i + 1)); done
log "Wi-Fi를 켜도 칩이 보이지 않음(다음 부팅에 다시)"
return 1
}
fw_parent() { if $IPT -S WLIST_IN >/dev/null 2>&1; then echo WLIST_IN; else echo INPUT; fi; }
fw_rules() {
local lo hi
$IPT -S "$FW_USB" 2>/dev/null | $BB awk '$1 == "-A" && $NF == "ACCEPT" && / --[sd]ports? / {
      r = ""; for (i = 3; i <= NF; i++) { if ($i ~ /^-[iosd]$/) { i++; continue }; r = r " " $i }
      print substr(r, 2); gsub(/--sport/, "--dport", r); print substr(r, 2) }'
echo "-p tcp -m tcp --dport 7000 -j ACCEPT"
echo "-p tcp -m tcp --dport 5288 -j ACCEPT"
set -- $(cat "$PORTRANGE_F" 2>/dev/null)
case "$1$2" in ''|*[!0-9]*) set -- 32768 61000 ;; esac
echo "-p tcp -m tcp --dport $1:$2 -j ACCEPT"
echo "-p udp -m udp --dport $1:$2 -j ACCEPT"
}
fw_hooked() { $IPT -S "$(fw_parent)" 2>/dev/null | $BB grep -q -- "-i $WIF -j $FW_CH\$"; }
fw_on() {
local p r i n=0
fw_hooked && $IPT -S "$FW_CH" 2>/dev/null | $BB grep -q -- "--dport 7000 " && return 0
$IPT -N "$FW_CH" 2>/dev/null || $IPT -F "$FW_CH" 2>/dev/null || { log "방화벽: 체인을 만들지 못함"; return 1; }
fw_rules | $BB awk 'NF && !s[$0]++' > "$W/fw.rules"
while IFS= read -r r; do $IPT -A "$FW_CH" $r 2>/dev/null && n=$((n + 1)); done < "$W/fw.rules"
p=$(fw_parent)
i=0; while [ $i -lt 5 ] && $IPT -D "$p" -i "$WIF" -j "$FW_CH" 2>/dev/null; do i=$((i + 1)); done
$IPT -I "$p" 1 -i "$WIF" -j "$FW_CH" 2>/dev/null
log "방화벽: wlan0 포트 규칙 $n개를 엶($p 맨 앞)"
}
fw_off() {
local p i
for p in WLIST_IN INPUT; do i=0; while [ $i -lt 5 ] && $IPT -D "$p" -i "$WIF" -j "$FW_CH" 2>/dev/null; do i=$((i + 1)); done; done
$IPT -F "$FW_CH" 2>/dev/null; $IPT -X "$FW_CH" 2>/dev/null
return 0
}
wifi_state() {
case "$(dumpsys wifi 2>/dev/null | $BB head -n 1)" in
*"is enabled"*) echo on ;; *"is disabled"*) echo off ;; *) echo busy ;;
esac
}
STA_START=${STA_START:-60}
STA_SETTLE=${STA_SETTLE:-300}
sta_tick() {
local u s n t b x v pt
[ "$WL_ON" = 0 ] && [ "$(conf_bit wifista.conf sta 0)" = 1 ] || return 0
u=$(up_s); b=$(boot_id)
case "$u" in ''|*[!0-9]*) return 0 ;; esac
s=$(wifi_state)
if [ "$u" -lt "$STA_SETTLE" ]; then
[ "$(cat "$BK/sta.want" 2>/dev/null)" = 1 ] && [ "$(prop sys.boot_completed)" = 1 ] && [ "$u" -ge "$STA_START" ] || return 0
[ "$s" = on ] && { echo "$b" > "$W/sta.on"; return 0; }
[ "$s" = off ] || { rm -f "$W/sta.off1"; return 0; }
x=; t=0; { read -r x t < "$W/sta.off1"; } 2>/dev/null
[ "$x" = "$b" ] || { echo "$b $u" > "$W/sta.off1"; return 0; }
[ $((u - t)) -ge 4 ] || return 0
x=; n=0; t=0; { read -r x n t < "$W/sta.tries"; } 2>/dev/null
[ "$x" = "$b" ] || { n=0; t=0; }
[ "$n" -lt 3 ] || return 0
[ "$n" = 0 ] || [ $((u - t)) -ge 45 ] || return 0
echo "$b $((n + 1)) $u" > "$W/sta.tries"; rm -f "$W/sta.off1"
svc wifi enable >/dev/null 2>&1
log "Wi-Fi 연결: 부팅 뒤 ${u}초, 꺼진 채라 켬($((n + 1))번째)"
return 0
fi
if [ "$s" = on ]; then v=1; echo "$b" > "$W/sta.on"; elif [ "$s" = off ]; then v=0; else return 0; fi
x=
[ $v = 0 ] && [ "$(cat "$W/sta.on" 2>/dev/null)" != "$b" ] && { read -r x _ < "$W/sta.tries"; } 2>/dev/null && [ "$x" = "$b" ] && return 0
[ -n "$(prop sys.powerctl)$(prop sys.shutdown.requested)" ] && return 0
if [ "$(cat "$BK/sta.want" 2>/dev/null)" = "$v" ]; then rm -f "$W/sta.pend"; return 0; fi
x=; pt=; t=0; { read -r x pt t < "$W/sta.pend"; } 2>/dev/null
[ "$x $pt" = "$b $v" ] || { echo "$b $v $u" > "$W/sta.pend"; return 0; }
[ $((u - t)) -ge 60 ] || return 0
mkdir -p "$BK"; echo "$v" > "$BK/sta.want"; rm -f "$W/sta.pend"
log "Wi-Fi 연결: 지금 상태(Wi-Fi $([ $v = 1 ] && echo 켜짐 || echo 꺼짐))를 기억함"
}
adbd_state() { prop init.svc.adbd; }
adbd_wait() { local i=0; while [ "$(adbd_state)" "$1" running ] && [ $i -lt 20 ]; do sleep 0.5; i=$((i + 1)); done; }
adbd_restart() {
local i
if [ "$(prop sys.usb.config)" = adb ]; then
$SETPROP sys.usb.config none; adbd_wait =
[ "$(adbd_state)" = running ] && { stop adbd; adbd_wait =; }
$SETPROP sys.usb.config adb
else
stop adbd; adbd_wait =
fi
i=0
while [ $i -lt 6 ]; do
adbd_wait !=
[ "$(adbd_state)" = running ] && return 0
start adbd; i=$((i + 1))
done
log "adbd를 다시 켜지 못함(init.svc.adbd=$(adbd_state))"
return 1
}
usb_boot_rebind() {
[ "$(prop persist.sys.usb.config)" = adb ] && [ "$(prop sys.usb.config)" = adb ] || return 0
[ "$(cat "$W/usbfix" 2>/dev/null)" = "$(boot_id)" ] && return 0
echo "$(boot_id)" > "$W/usbfix"
usb_phy_rebind && log "USB ADB: 부팅 완료 때 한 번 다시 묶음(부팅 뒤 $(up_s)초, 묶기 전 $(cat "$USB_STATE" 2>/dev/null))"
}
USB_STATE=${USB_STATE:-/sys/class/android_usb/android0/state}
USBDEV=${USBDEV:-/sys/bus/usb/devices}
usb_link() {
local c d
c=$(prop sys.usb.config)
case "$c" in *carplay*) echo carplay; return ;; esac
for d in "$USBDEV"/*; do
[ "$(cat "$d/idVendor" 2>/dev/null)" = 18d1 ] || continue
case "$(cat "$d/idProduct" 2>/dev/null)" in 2d0[0-5]) echo aa; return ;; esac
done
$BB grep -qx 05ac "$USBDEV"/*/idVendor 2>/dev/null && { echo apple; return; }
[ "$c" = adb ] && [ "$(cat "$USB_STATE" 2>/dev/null)" = CONFIGURED ] && { echo adb; return; }
echo none
}
FFS_EP=${FFS_EP:-/dev/usb-ffs/adb/ep1}
usb_role_reset() {
local i
$SETPROP sys.usb.mode usb_host
i=0; while ! $BB grep -qi host /sys/devices/11980000.dwc_otg/drdmode 2>/dev/null && [ $i -lt 10 ]; do sleep 0.2; i=$((i + 1)); done
sleep 1
$SETPROP sys.usb.mode usb_device
i=0; while ! $BB grep -qi device /sys/devices/11980000.dwc_otg/drdmode 2>/dev/null && [ $i -lt 10 ]; do sleep 0.2; i=$((i + 1)); done
}
usb_phy_rebind() {
local i
$SETPROP sys.usb.config none; adbd_wait =
usb_role_reset
[ "$(adbd_state)" = running ] && { stop adbd; adbd_wait =; }
start adbd
i=0; while [ ! -e "$FFS_EP" ] && [ $i -lt 20 ]; do sleep 0.5; i=$((i + 1)); done
$SETPROP sys.usb.config adb
i=0
while [ $i -lt 6 ]; do
adbd_wait !=
[ "$(adbd_state)" = running ] && return 0
start adbd; i=$((i + 1))
done
log "adbd를 다시 켜지 못함(init.svc.adbd=$(adbd_state))"
return 1
}
wadb_listen() { $BB grep -qi ":15B3 [0-9A-F:]* 0A " "$PROCNET/tcp" "$PROCNET/tcp6" 2>/dev/null; }
MOD_DIR=${MOD_DIR:-$APP/lib/modules}
SYS_NET=${SYS_NET:-/sys/class/net}
usb_wifi_mod_loaded() { $BB grep -q "^$1 " /proc/modules 2>/dev/null; }
usb_wifi_detect() {
local d v p
for d in "$USBDEV"/*; do
[ -f "$d/idVendor" ] && [ -f "$d/idProduct" ] || continue
read -r v < "$d/idVendor" 2>/dev/null || continue
read -r p < "$d/idProduct" 2>/dev/null || continue
case "$v:$p" in
0846:9055|0b05:1841|0b05:184c|0bda:b812|0bda:b82c|13b1:0043|13b1:0045|2001:331c|2001:331e|2001:331f|20f4:808a|2357:0115|2357:012d|2357:012e|2357:0138|7392:b822|7392:c822)
echo 88x2bu; return 0 ;;
0bda:b831|0bda:b851|2001:332a|2c4e:0128|3625:010b|7392:e611)
echo 8851bu; return 0 ;;
esac
done
return 1
}
usb_wifi_tick() {
local m ko
m=$(usb_wifi_detect) || return 0
usb_wifi_mod_loaded "$m" && return 0
[ "$(cat "$W/usbwifi.try.$m" 2>/dev/null)" = "$(boot_id)" ] && return 0
ko="$MOD_DIR/$m.ko"
[ -f "$ko" ] || return 0
echo "$(boot_id)" > "$W/usbwifi.try.$m"
if insmod "$ko" 2>/dev/null; then
log "USB Wi-Fi: $m.ko 로드 성공"
else
log "USB Wi-Fi: $m.ko 로드 실패 (커널 vermagic 불일치 또는 권한 오류)"
fi
}
usb_wifi_if() {
local n
for n in "$SYS_NET"/*; do
[ -e "$n/wireless" ] || [ -e "$n/phy80211" ] || continue
case "$($BB readlink "$n" 2>/dev/null)" in */usb*) echo "${n##*/}"; return 0 ;; esac
done
return 1
}
wadb_ifs() {
local uif
echo "$WIF"
uif=$(usb_wifi_if) && [ "$uif" != "$WIF" ] && echo "$uif"
}
wadb_fw() {
local p i iface
p=$(fw_parent)
if [ "$1" = on ]; then
$IPT -N "$WADB_CH" 2>/dev/null; $IPT -F "$WADB_CH" 2>/dev/null
$IPT -A "$WADB_CH" -p tcp -m tcp --dport $WADB_PORT -j ACCEPT 2>/dev/null
for iface in $(wadb_ifs); do
$IPT -S "$p" 2>/dev/null | $BB grep -q -- "-i $iface -j $WADB_CH\$" || $IPT -I "$p" 1 -i "$iface" -j "$WADB_CH" 2>/dev/null
done
else
for iface in $(wadb_ifs) wlan1 rtwlan0; do
i=0; while [ $i -lt 5 ] && $IPT -D "$p" -i "$iface" -j "$WADB_CH" 2>/dev/null; do i=$((i + 1)); done
done
$IPT -F "$WADB_CH" 2>/dev/null; $IPT -X "$WADB_CH" 2>/dev/null
fi
}
wadb_tick() {
local want=0 u uif
uif=$(usb_wifi_if)
[ "$(conf_bit wadb.conf wadb 0)" = 1 ] && { [ "$WL_ON" = 0 ] || [ -n "$uif" ]; } && want=1
if [ $want = 1 ]; then
u=$(up_s)
[ "$(prop sys.boot_completed)" = 1 ] && [ "${u:-0}" -ge 60 ] || return 0
wadb_fw on
[ "$(prop service.adb.tcp.port)" = $WADB_PORT ] && wadb_listen && return 0
local x n
x=; n=0; { read -r x n < "$W/wadb.try"; } 2>/dev/null
[ "$x" = "$(boot_id)" ] || n=0
case "$n" in ''|*[!0-9]*) n=0 ;; esac
[ "$n" -ge 3 ] && return 0
echo "$(boot_id) $((n + 1))" > "$W/wadb.try"
$SETPROP service.adb.tcp.port $WADB_PORT
adbd_restart
echo "$(boot_id)" > "$W/wadb.ours"
log "Wi-Fi ADB: 5555 포트를 엶"
elif [ "$(cat "$W/wadb.ours" 2>/dev/null)" = "$(boot_id)" ]; then
rm -f "$W/wadb.ours" "$W/wadb.try"
$SETPROP service.adb.tcp.port -1
adbd_restart
wadb_fw off
log "Wi-Fi ADB: 닫음"
fi
return 0
}
