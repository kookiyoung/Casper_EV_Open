#!/system/bin/sh
APP=${APP:-/data/nemesis/apps/casper.ev.open}
. "$APP/lib/ceo.sh"
. "$APP/lib/hmg.sh"
. "$APP/lib/net.sh"
umask 077
p=
for f in watch report setup focus art boot; do
{ read -r p _ < "$W/$f.pid"; } 2>/dev/null && [ -n "$p" ] && kill "$p" 2>/dev/null
done
fw_off; wadb_fw off
case "$(cat /proc/$PPID/cmdline 2>/dev/null)" in
*uninstall*) ;;
*) if grep -q '^id=casper\.ev\.open$' /data/local/tmp/nemesis/stage/casper.ev.open/NEMESIS.data 2>/dev/null; then
echo "casper.ev.open 업데이트: 이전 판 정리"; exit 0
fi ;;
esac
msg=
if hmg_up; then
n=0
for id in $WMOD $VMOD; do mod_remove "$id" && { n=$((n + 1)); echo "모드 $id 지움"; }; done
if [ $n -gt 0 ]; then
if hmg_apply || [ $? = 2 ]; then echo "HMG-API 적용함"
else msg=" HMG-API 앱에서 변경 사항을 적용해 주세요."; fi
fi
else
{ [ -f "$BK/$WMOD.ours" ] || [ -f "$BK/$VMOD.ours" ]; } && msg=" HMG-API 앱에서 \"HMG-API (Mod)\"·\"Casper EV Open (Vehicle)\" 모드를 지우고 적용해 주세요."
fi
if [ -f "$BK/ota.ours" ]; then
for c in com.hkmc.system.app.OTAClient/com.hkmc.system.app.OTAClient.utils.popups.OTAPopupService \
com.hkmc.system.app.DMClient/com.hkmc.system.app.DMClient.utils.PopupService \
com.hkmc.system.app.DMClient/com.hkmc.system.app.DMClient.controller.ControllerPopupService; do pm enable "$c" >/dev/null 2>&1; done
fi
for k in carplay_ss_osd carplay_ss_osd_dr1 carplay_ss_osd_dr2 androidauto_ss_osd androidauto_ss_osd_dr1 androidauto_ss_osd_dr2; do
[ "$(settings get system $k 2>/dev/null)" = 1 ] && settings put system $k 0
done
[ "$(cat "$BK/wifi_on" 2>/dev/null)" = 1 ] && [ "$(settings get global wifi_on 2>/dev/null)" != 1 ] && settings put global wifi_on 1
[ -f "$BK/wifi_on" ] && [ "$(cat "$BK/wifi_on" 2>/dev/null)" != 1 ] && svc wifi disable
pm uninstall $APP_ID >/dev/null 2>&1
pm uninstall org.smarttube.stable >/dev/null 2>&1
rm -rf "$W" "$BK"
rm -f "${SHR}"-*.txt "${SHR}"-*.tmp
echo "Casper EV Open를 삭제했습니다. Gen5W 헤드유닛을 재부팅하면 원래대로 돌아옵니다.$msg"
exit 0
