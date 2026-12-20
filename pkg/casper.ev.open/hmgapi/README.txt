Casper EV Open가 HMG-API에 넣는 모드 (svc/casper.sh가 설치·업데이트)

- wireless-carplay-aa.zip: 무선 모드 "HMG-API (Mod)" 3.0.62
  HMG-API 공식 Wireless CarPlay + Android Auto 모드(VysseCodes, AGPL-3.0, Open-HMG/hmgapi-wireless-cp-aa v2.2.0-rc.1)에
  캐스퍼 일렉트릭(AX1EV.KOR 260902) 지원(차 목록·패치 세트 ax1ev·방화벽 규칙·계기판 길안내 레시피 aa-tbt-dbfe7bd2)을 더하고,
  캐스퍼 일렉트릭 전용으로 정리한 빌드. 전체 다시 만들기: python scripts/build-all.py
  이 차의 지도는 패키지에 없다: 설치 때 HMG-API가 이 차의 파일로 지도를 만들고(engine map-car --write) 확인(verify-map)을
  통과해야 모드를 넣는다.
- casper-ev-open-vehicle.zip: 차량 데이터·제어 모드 "Casper EV Open (Vehicle)" 1.9.1. 다시 만들기: python scripts/build-all.py

각 모드는 빌드된 키로 서명되며, HMG-API는 같은 키로 서명한 업데이트만 받는다(서명이 다르면 설치기가 기존 모드를 제거 후 클린 설치한다).
