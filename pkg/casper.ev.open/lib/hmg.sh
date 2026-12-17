hmg_up() { command -v hmgapid >/dev/null 2>&1 && hmgapid ping >/dev/null 2>&1; }
hmg_ver() { $BB awk '$1 == "version" { print $2; exit }' "$HMG/installed.txt" 2>/dev/null; }
mod_dir() { echo "$HMG/mods/$1"; }
mod_here() { [ -f "$(mod_dir "$1")/mod.json" ]; }
mod_on() { mod_here "$1" && [ ! -f "$(mod_dir "$1")/.disabled" ]; }
json_ver() { $BB sed -n 's/.*"version" *: *"\([^"]*\)".*/\1/p' | $BB head -n 1; }
mod_ver() { { json_ver < "$(mod_dir "$1")/mod.json"; } 2>/dev/null; }
zip_ver() { $BB unzip -p "$APP/hmgapi/$1.zip" mod.json 2>/dev/null | json_ver; }
plan_check() {
local l n=0
hmgapid engine plan > "$W/plan.txt" 2>&1 || return 1
while IFS= read -r l; do
case "$l" in
"problem  "*|"rebase   "*|"nothing changed"*) return 1 ;;
"setting  "*" back to stock") n=$((n + 1)) ;;
"change   "*|"update   "*|"setting  "*|"bind     "*)
case "$l" in *"$WMOD"*|*"$VMOD"*) n=$((n + 1)) ;; *) return 1 ;; esac ;;
"restore  "*|"unbind   "*) n=$((n + 1)) ;;
esac
done < "$W/plan.txt"
[ $n -gt 0 ] || return 2
return 0
}
hmg_apply() {
local r
HMG_WHY=
plan_check; r=$?
[ $r = 1 ] && HMG_WHY=plan
[ $r = 0 ] || return $r
HMG_WHY=apply
if hmgapid engine apply > "$W/apply.txt" 2>&1; then
HMG_WHY=
echo "$(boot_id)" > "$BK/apply.boot"
log "HMG-API 적용함(재부팅하면 끝남)"
return 0
fi
log "HMG-API 적용 실패($W/apply.txt)"
return 1
}
map_ready() {
local v
v=$(hmg_ver)
[ -n "$v" ] && [ "$(cat "$BK/map.ok" 2>/dev/null)" = "$v" ] && return 0
[ -n "$v" ] && [ "$(cat "$BK/map.bad" 2>/dev/null)" = "$v" ] && return 1
prog run 40 "차량 호환 정보를 확인하는 중입니다"
if ! hmgapid engine verify-map > "$W/map-verify.txt" 2>&1; then
prog run 45 "차량 호환 정보를 만드는 중입니다(1~2분)"
hmgapid engine map-car --write > "$W/map-car.txt" 2>&1
if ! hmgapid engine verify-map > "$W/map-verify.txt" 2>&1; then
echo "$v" > "$BK/map.bad"
log "지도 확인 실패(HMG-API $v, $W/map-verify.txt): 이 판에서는 다시 하지 않음"
return 1
fi
log "지도: 이 차의 파일로 만들고 확인함(HMG-API $v)"
fi
rm -f "$BK/map.bad"; echo "$v" > "$BK/map.ok"
return 0
}
mod_sync() {
local id=$1 want have
[ -f "$APP/hmgapi/$id.zip" ] || return 0
want=$(zip_ver "$id"); have=$(mod_ver "$id")
[ -n "$want" ] && [ "$want" = "$have" ] && return 0
[ -z "$have" ] && [ -f "$BK/$id.ours" ] && [ -f "$BK/$id.gone" ] && return 0
if hmgapid engine install "$APP/hmgapi/$id.zip" > "$W/install-$id.txt" 2>&1; then
mkdir -p "$BK"; : > "$BK/$id.ours"; MOD_NEW=1
log "모드 $id ${have:+$have → }$want 넣음"
return 0
fi
if [ -n "$have" ] && { [ "$id" = "$VMOD" ] || [ "$id" = "$WMOD" ]; }; then
log "모드 $id 서명/버전 충돌: 기존 모듈 제거 후 재설치 시도"
hmgapid engine remove "$id" > "$W/remove-$id.txt" 2>&1
if hmgapid engine install "$APP/hmgapi/$id.zip" > "$W/install-$id.txt" 2>&1; then
mkdir -p "$BK"; : > "$BK/$id.ours"; MOD_NEW=1
log "모드 $id 교체 완료 ($have → $want)"
return 0
fi
fi
log "모드 $id 넣기 실패($W/install-$id.txt)"
return 1
}
mod_gone_mark() {
[ -f "$BK/$1.ours" ] && ! mod_here "$1" && : > "$BK/$1.gone"
mod_here "$1" && rm -f "$BK/$1.gone"
return 0
}
mod_remove() {
[ -f "$BK/$1.ours" ] && mod_here "$1" || return 1
hmgapid engine remove "$1" > "$W/remove-$1.txt" 2>&1
}
HOOKDIR=${HOOKDIR:-$HMG/hook}
hook_starts() { local n; { read -r n < "$HOOKDIR/starts"; } 2>/dev/null; case "$n" in ''|*[!0-9]*) ;; *) echo "$n" ;; esac; }
hook_armed() { [ -f "$HOOKDIR/enable" ] && [ ! -f "$HOOKDIR/disable" ]; }
boot_guard() { local n; n=$(hook_starts); hook_armed && [ -n "$n" ] && [ "$n" -ge 4 ]; }
