wl_read() {
WL_ON=$(conf_bit wireless.conf wl 1)
WL_TBT=$(conf_bit cptbt.conf tbt 0)
}
wl_state() {
local sig="$WL_ON$WL_TBT$1"
[ "$sig" = "$WL_SIG" ] && return 0
kv_write "${SHR}-wireless.txt" "boot=$(boot_id)" "wl=$WL_ON" "tbt=$WL_TBT" "st=$1" "t=$(up_s)"
WL_SIG=$sig
}
wl_mark_reboot() { mkdir -p "$BK"; echo "$(boot_id)" > "$BK/wl.reboot"; }
wl_text() { if [ "$WL_ON" = 1 ]; then echo "무선 켜짐"; elif [ "$WL_TBT" = 1 ]; then echo "무선 꺼짐 + Turn By Turn"; else echo "무선 꺼짐"; fi; }
wl_mod() {
if [ "$1" = 1 ]; then
mod_on $WMOD && return 0
[ -f "$BK/wl.off" ] || return 2
hmgapid enable $WMOD >/dev/null 2>&1 || return 1
rm -f "$BK/wl.off"
log "무선 모드 켬"
else
mod_on $WMOD || return 0
hmgapid disable $WMOD >/dev/null 2>&1 || return 1
mkdir -p "$BK"; : > "$BK/wl.off"
log "무선 모드 끔"
fi
return 0
}
wl_sync() {
local files want r
wl_read
if ! mod_here $WMOD; then wl_state nomod; return 0; fi
files=$(cat "$BK/wl.files" 2>/dev/null); [ "$files" = 0 ] || files=1
if [ "$files" != "$WL_ON" ]; then
if [ "$(cat "$W/wl.wait" 2>/dev/null)" = "$(boot_id) $WL_ON" ] && [ "$(up_s)" -lt "${WL_RETRY_AT:-0}" ]; then
wl_state "${WL_LAST:-fail}"; return 0
fi
wl_mod "$WL_ON"; r=$?
[ $r = 2 ] && { log "무선 켜기 안 함: HMG-API 앱에서 무선 모드를 꺼 두었음"; wl_state user; return 0; }
[ $r = 1 ] && { wl_fail fail "무선 모드를 바꾸지 못함(hmgapid)"; return 0; }
hmg_apply; r=$?
case $r in
0|2) echo "$WL_ON" > "$BK/wl.files"; rm -f "$W/wl.wait"; wl_mark_reboot
log "무선 설정 적용: $(wl_text). 재부팅하면 끝남" ;;
*) if [ "$HMG_WHY" = plan ]; then
wl_fail other "HMG-API 계획에 다른 변경이 있어 적용하지 않음($W/plan.txt). HMG-API 앱에서 적용해 주세요"
else
wl_fail fail "HMG-API 적용 실패($W/apply.txt)"
fi
return 0 ;;
esac
fi
want=0; { [ "$WL_ON" = 1 ] || [ "$WL_TBT" = 1 ]; } && want=1
if [ "$want" = 1 ] && ! mod_on $WMOD; then
wl_mod 1; r=$?
[ $r = 2 ] && { wl_state user; return 0; }
[ $r = 1 ] && { wl_fail fail "무선 모드를 켜지 못함(hmgapid)"; return 0; }
wl_mark_reboot; log "Turn By Turn 켬: 모드의 훅만(기능 파일은 순정). 재부팅하면 계기판 길안내가 됨"
elif [ "$want" = 0 ] && mod_on $WMOD; then
wl_mod 0 || { wl_fail fail "무선 모드를 끄지 못함(hmgapid)"; return 0; }
log "Turn By Turn 끔"
fi
if [ "$(cat "$BK/wl.reboot" 2>/dev/null)" = "$(boot_id)" ]; then wl_state reboot; else wl_state ok; fi
}
wl_fail() {
WL_LAST=$1; WL_RETRY_AT=$(( $(up_s) + 300 ))
echo "$(boot_id) $WL_ON" > "$W/wl.wait"
log "무선 설정: $2"
wl_state "$1"
}
WL_RB_MINUP=${WL_RB_MINUP:-180}
WL_RB_DELAY=${WL_RB_DELAY:-30}
wl_autoreboot() {
local b u
b=$(boot_id)
[ "$(cat "$BK/wl.reboot" 2>/dev/null)" = "$b" ] || return 0
[ "$(cat "$W/wl.rbtried" 2>/dev/null)" = "$b" ] && return 0
u=$(up_s)
if [ "${u:-0}" -lt "$WL_RB_MINUP" ]; then
if [ "$WL_PLANSAID" != "$b" ]; then
WL_PLANSAID=$b
kv_write "${SHR}-wireless.txt" "boot=$b" "wl=$WL_ON" "tbt=$WL_TBT" "st=reboot" "t=$u" "at=$((WL_RB_MINUP + WL_RB_DELAY))"
WL_SIG="$WL_ON${WL_TBT}reboot"
fi
return 0
fi
[ "$(prog_state)" = run ] && return 0
parked || { [ "$WL_RBSAID" = "$b" ] || { WL_RBSAID=$b; log "무선 설정: 차가 P에 서면 자동으로 재부팅함"; }; return 0; }
echo "$b" > "$W/wl.rbtried"
notice "Casper EV Open: 무선 설정을 적용하려고 ${WL_RB_DELAY}초 뒤 재부팅합니다."
kv_write "${SHR}-wireless.txt" "boot=$b" "wl=$WL_ON" "tbt=$WL_TBT" "st=rebooting" "t=$u" "at=$((u + WL_RB_DELAY))"
WL_SIG=
sleep "$WL_RB_DELAY"
parked || { log "자동 재부팅 취소: 차가 움직임"; rm -f "$W/wl.rbtried"; wl_state reboot; return 0; }
log "무선 설정 적용 끝: 자동 재부팅"
sync
${REBOOT_CMD:-svc power reboot} >/dev/null 2>&1 &
}
