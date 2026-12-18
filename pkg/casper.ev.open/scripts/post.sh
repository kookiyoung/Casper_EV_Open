#!/system/bin/sh
APP=${APP:-/data/nemesis/apps/casper.ev.open}
. "$APP/lib/ceo.sh"
umask 077
mkdir -p "$BK" "$W"
[ -x "$BB" ] || chmod 755 "$BB" 2>/dev/null
[ -f "$BK/wifi_on" ] || settings get global wifi_on > "$BK/wifi_on" 2>/dev/null
if r=$(app_install); then
echo "상태 화면 앱 설치함"
else
echo "상태 화면 앱 설치 실패: $r"
log "상태 화면 앱 설치 실패: $r"
notice "Casper EV Open: 상태 화면 앱을 설치하지 못했습니다(서비스가 다시 시도합니다)."
fi
smarttube_install && log "SmartTube 설치함"
log "Casper EV Open 설치됨"
exit 0
