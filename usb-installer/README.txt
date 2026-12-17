Casper EV Open 1.0 - USB 설치 파일 (캐스퍼 일렉트릭 AX1EV.KOR 260902 전용)

필요한 것: NEMESIS가 설치된 Gen5W 헤드유닛(권장 1.17.2 · 최소 1.16.9, 1.17.1은 사용 금지). HMG-API(1.1.0)는 이 USB가 함께 설치합니다.
주의: NEMESIS 1.17 이상을 쓰려면 HMG-API 1.1.0이 먼저 있어야 합니다. NEMESIS 1.17이 설치된 뒤에는 HMG-API를 지우지 마세요(헤드유닛이 켜지지 않습니다). 업데이트만 하세요.
주의: Casper EV Open는 NEMESIS와 HMG-API, Casper EV Open만 있는 상태를 기준으로 만들고 개발 · 테스트 · 안정화를 거쳤습니다.
      NEMESIS와 Casper EV Open 외의 다른 패키지 · 모드를 함께 설치하면 호환성과 안정성이 떨어질 수 있습니다.

1. USB를 FAT32로 포맷합니다(32GB 이하 권장).
2. 이 폴더 "안에 있는 것"을 USB 맨 위에 그대로 복사합니다.
     USB
     ├─ NEMESIS.data
     ├─ NEMESIS.sh
     ├─ README.txt
     ├─ LICENSE.txt
     └─ packages
         ├─ hmgapi.zip              ← 압축을 풀지 마세요
         └─ casper.ev.open.zip      ← 압축을 풀지 마세요
3. 시동을 켜고 Gen5W 헤드유닛 화면이 다 뜬 뒤 USB를 꽂고, NEMESIS 창에서 실행을 누릅니다.
4. HMG-API(없거나 옛 판일 때만) → Casper EV Open 순서로 설치하고 Gen5W 헤드유닛이 다시 시작합니다. 1~2분 걸릴 수 있으니 그동안 USB를 빼지 마세요.
5. 다시 켜지면 USB를 뺍니다. 설치 창이 또 뜨면 "아니오"를 누르세요(이미 설치된 상태입니다).
6. 3~5분 안에 "Gen5W 헤드유닛을 3분 후 재부팅해 주세요"가 뜨면 한 번 더 재부팅합니다.
   (Gen5W 헤드유닛 본체 RESET 버튼 또는 NEMESIS Manager의 재부팅)

결과는 USB의 CASPER-EV-OPEN-INSTALL-LOG.txt에 남습니다. 문제가 있으면 이 파일을 보내 주세요.
