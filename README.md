# Casper EV Open 1.223 (GNU AGPL-3.0)

현대 캐스퍼 일렉트릭(`AX1EV.KOR 260902`, Gen5W 헤드유닛)용 오픈소스 차량 제어·정보 및 무선 CarPlay/Android Auto 통합 프로젝트입니다.  
로컬 PC(Windows/Linux/macOS)에서 모든 모듈(`CasperEVOpen.apk`, `casper-ev-open-vehicle.zip`, `casper.ev.open.zip`)과 USB 설치 번들을 직접 빌드·서명·검증할 수 있습니다.

## 프로젝트 구조

```
Casper-EV-Open/
├── app/                     # CasperEVOpen.apk 소스 (Android UI, 테마, 주행 로그, 앰비언트 등)
├── vehicle-mod/             # casper-ev-open-vehicle.zip HMG-API 차량 데이터/제어 모듈 소스
├── wireless-mod/            # wireless-carplay-aa.zip HMG-API 무선 CarPlay/AA 모듈 소스
├── pkg/casper.ev.open/      # NEMESIS 패키지 셸 스크립트 (bin/lib/svc/scripts/NEMESIS.data)
├── usb-installer/           # USB 자동 설치 부트스트랩 (NEMESIS.sh, NEMESIS.data, README.txt, LICENSE.txt)
├── sdk/hmgapi/              # HMG-API 1.1.0 Java 런타임 및 서명/검증 엔진 (AGPL-3.0)
├── vendor/                  # 업스트림 바이너리 (hmgapi.zip, wireless-carplay-aa-1.4.zip, busybox 1.36.1)
└── scripts/
    └── build-all.py         # 전체 컴파일·DEX·서명·NEMESIS/USB 번들 패키징
```

## 요구 사항

- JDK 17 이상 (`javac`, `java`, `keytool`)
- Android SDK (`ANDROID_HOME` 또는 기본 경로 `~/AppData/Local/Android/Sdk`)
  - `platforms/android-*/android.jar`
  - `build-tools/*/aapt2`, `d8`, `zipalign`, `apksigner`
- Python 3.10 이상

## 빌드 방법

```bash
python scripts/build-all.py
```

빌드가 완료되면 `out/` 폴더에 다음 산출물이 생성됩니다.
- `out/wireless-carplay-aa.zip` (HMG-API 서명 검증 완료)
- `out/casper-ev-open-vehicle.zip` (HMG-API 서명 완료)
- `out/CasperEVOpen.apk` (Android 4.4.2 / API 19, KitKat v1 JAR 서명 완료)
- `out/casper.ev.open.zip` (NEMESIS 패키지, POSIX 권한 및 LF 줄바꿈 보장)
- `out/Casper-EV-Open-1.223/` 및 `out/Casper-EV-Open-1.223.zip` (USB 배포 번들 + `SHA256SUMS.txt`)

> 서명 키는 최초 빌드 시 `keys/` 폴더에 로컬 개발용 키로 자동 생성되며 `.gitignore`에 의해 Git에 커밋되지 않습니다.

## 주요 변경 내역 (v1.223)

- **순수 USB CDC-ACM (`1d6b:0104`) 단방향 L2 직결 (무선 AA 무간섭)**
  - `HudUsbHost.java` / `HudBridgeService.java`: Gen5W 내장 모뎀(`VID 0x1d74`) 블랙리스트 차단, `1d6b:0104` / `ProductName="Casper-S9-HUD"` **ID 일치 안전 게이트**, 관리자 HUD 모드 ON/OFF(OFF 시 USB 화이트/블랙리스트 미적용), 20Hz 단방향 L2 CRC16-CCITT 프레임 송신 및 무선 AA 끊김 감지 시 자동 재연결 옵션(최대 3회·10초 간격 가드)
- **1차 · 2차 · 3차 연속 내비 안내(TBT) 파싱 및 HUD 전송**
  - `AaTurns.java` / `AaTurnsFit.java` (`wireless-mod`): `ahead[0]`/`ahead[1]`를 `next_dir`/`next_dist_m`, `third_dir`/`third_dist_m`로 추출·브로드캐스트
  - `J0.java` (`vehicle-mod`): `updateTBTSubInfo*` / `updateTPTurnList*` 훅에서 순정 내비 2차·3차 안내를 `op=11`로 전달
  - `HudSender.java` / `HudBridgeService.java` / `HudTestActivity.java`: 텔레메트리 JSON·LiveSnapshot·주행 시나리오·프리셋에 1/2/3차 안내 연동
- **단일 보정 속도 체계 (`SpeedCalibrator.java`)**
  - 2배로 스케일링되던 `vehicle-mod op=13` 경로를 제거하고 실차 검증된 `ISystemService tx=33` 단일 차량 속도 소스로 복원
  - 출력 `[0, 399]` 하한·상한 보장(0 미만 차단), 터널/교량 GPS 튐·지연 방어(정확도·신선도·가속 스파이크·터널 복귀 비율 `[0.88, 1.15]`·등속 샘플·EMA/slew 제한) 자동 보정 계수 기본 활성화
- **좌측 오버레이 독 Android Auto 레일 핏 확장 (`OverlayDockService.java`)**
  - 실차 화면 비율 측정 기반으로 독 폭 `68 dp → 80 dp` (`+17.6%`) 확장(AA 좌측 내비 레일 정합 및 하단 9점 앱 서랍 아이콘 중앙 정렬, `safeH` 하단 여유 유지)
  - 뒤쪽 AA 시계(`12:59`)·상태 아이콘 비침 방지를 위해 불투명도 상향(`0xFA0A0F18` / 버튼 `0xE6141C2B`), 아이콘 `36 dp → 40 dp`, 라벨 `10f → 11f` 조정
  - `HudTestActivity.java`(`84 dp`) · `YouTubeFallbackActivity.java`(`86 dp`) 좌측 여백 동기화

## 향후 확장 가능성: 비루팅 스마트폰 HUD 무선 연동 (외장 USB-to-BLE 브리지)

현재 실차 검증된 **순수 USB CDC-ACM(`/dev/ttyGS0`) 직결 방식**은 메인폰의 무선 Android Auto 간섭을 완전히 제거하지만, HUD 스마트폰 측에서 `DR-daemon` 중지·`sys.usb.configfs=2`·`android0/functions=acm` 전환이 필요해 **루팅(`su`)이 필수**입니다.

향후 **비루팅 스마트폰(또는 범용 Android/iOS 기기)**으로 확장할 경우, Gen5W 내장 블루투스를 건드리지 않고 외장 USB 시리얼-BLE 브리지 모듈을 두는 아키텍처를 후보로 검토합니다.

```text
[메인폰]      ◀── 무선 AA / 통화 ──▶  [Gen5W 내장 BT + Wi-Fi]          (순정 그대로 유지)
[Gen5W USB]   ──(USB 시리얼 20Hz)──▶  [외장 모듈 (ESP32-C3/S3 등)]  ──(BLE Notify)──▶  [비루팅 HUD 스마트폰]
```

- **기대 장점**
  - **기존 프로토콜 재사용**: Gen5W는 외장 모듈을 블루투스 어댑터가 아닌 기존 `HudSender` USB 시리얼 장치로만 취급(대상 VID:PID만 화이트리스트 추가)
  - **무선 AA / 통화 간섭 0%**: Gen5W 내장 BT·Wi-Fi·AOA 스택을 전혀 건드리지 않음
  - **비루팅 폰 호환 & 배선 자유도**: 표준 BLE 권한만으로 20Hz 수신(`~7 KB/s`) 가능, HUD 폰은 별도 전원만 연결해 대시보드 배치 자유
- **비추천 대안 (검토 메모)**
  - **PC용 일반 USB BT 동글(HCI)**: Android 4.4.2 Bluedroid 스택이 내장 BT 어댑터 1개에 고정되어 추가 BT 장치로 인식 불가
  - **Gen5W 내장 BT 2대 멀티 연결**: 순정 `btcm` 1대 관리 정책·무선 AA/HFP 간섭, Android 4.4.2(API 19) BLE Peripheral 미지원, Bluedroid 동시 운용 안정성 리스크

## 주요 변경 내역 (v1.22)

- **USB AOA/Bulk 독자 스트림 직결 (메인폰 무선 AA 유지)**
  - `HudUsbHost.java`: 삼성(`04e8`) 감지 시 커스텀 AOA(`CasperEV` / `CasperS9HUD`) 전환 및 `CHUD` 바이너리 Bulk 스트림 송수신 (`0x01` 텔레메트리 / `0x02` 미디어 / `0x03` 미디어 ACK / `0x04` 카메라 / `0x05` 카메라 ACK), `lsusb` 동등 USB 스캔 및 권한 요청
  - `UsbCarPlayFirst.java` (`wireless-mod 3.0.63`): `hud-usb-aoa.mark` 기반으로 S9 AOA 연결 시 메인폰 무선 Android Auto가 중단되지 않도록 보호
  - `HudTestActivity.java`: UDP/Wi-Fi UI를 제거하고 USB AOA 직결 제어 중심으로 정리
- **관리자 전용 카메라 · CAN(`hscan_mux`) 검증 화면 (`CameraLabActivity.java`)**
  - 1단계: `Camera.getNumberOfCameras()` / `/dev/video*` 탐색 + `Camera(0) -> SurfaceTexture` 제로카피 GPU 프리뷰 (`onPause`/`onStop`/`onDestroy`/즉시 해제/후진 기어 `R` 자동 해제 안전 가드)
  - 2단계: `320×240` / `480×270` **제로카피 샘플링 `RGB565`** (`nv21SampleToRgb565` 단일 패스 `sendPreFramed`), `NV21 Raw`, `JPEG Q75` USB 전송 벤치마크 (`MB/s` · `Mbps` · FPS · RTT · CPU 계측)
  - `vehicle-mod 1.9.2`: `op=11`에 `gear`/`sas`/방향지시등 추가, `op=12`(`xCanProbe`)로 `hscan`/`mux`/`bcm` 신호 탐색

## 주요 변경 내역 (v1.21)

- **갤럭시 S9 HUD (`Casper-S9-HUD`) 초저지연 연동**
  - UDP `:50500` 실시간 텔레메트리 송신 (`10~20Hz` 기본 `15Hz` 활성 / `2Hz` 정차 하트비트, 단조 증가 `seq`, 속도 `ISystemService tx=33`)
  - 무선 Android Auto 메인 (`AaTurns.java`: `HUD_AA_TBT`, `HUD_AA_LANES`, `EV_LANES=34`) + 순정 내비 보조 (`I0`/`J0`/`Entry.xHud()` Binder `op=11`, `0xF1` 81B 차로 디코더) 우선순위 병합 및 과속 카메라 병합 전송
  - HTTP POST `/media` · TCP NDJSON `:50501` 미디어 전송 (`<=160×160` JPEG Base64, `sha1_` + 16 hex `track_id`, 64곡 LRU 캐시, `need_art` 1회 재전송)
  - USB RNDIS 자동 탐색(`/proc/net/route` → `/proc/net/arp` → `NetworkInterface`) 및 `hud.conf` 5초 자동 리로드
  - 관리자 모드 전용 `S9 HUD 테스트 · 설정`(`HudTestActivity`: 키보드 자동 팝업 억제, 좌측 도크 `dp(72)` 여백, 실시간 모니터 및 시뮬레이션 프리셋)
  - `scripts/build-all.py` 기본값을 `wireless-mod` 소스 빌드로 전환 (`--use-vendor-wireless` 옵션 제공)
- **런처·차량 UI 및 주행 로그 업데이트 (`1a2f04b` 반영)**
  - 좌측 도크 AA 연동 및 UI 개선, 실시간 차속·전비 표시 개선
  - 앰비언트 음악 연동(`AmbientService` / `MusicBandAnalyzer`), 배터리 프리컨디셔닝 온도 표시, 2단 시트 표시 개선
  - 외부 저장소 주행 로그 저장(`WRITE_EXTERNAL_STORAGE`) 및 YouTube WebView 폴백 개선

## 사용자 매뉴얼

각 탭별 화면 구성과 상세 기능 설명은 [사용자 매뉴얼 (`docs/USER_MANUAL.md`)](docs/USER_MANUAL.md)에서 확인할 수 있습니다.

## 라이선스 및 출처

- **Casper EV Open 1.223**: GNU AGPL-3.0 (`LICENSE` 전문 및 `LICENSE.txt` 참조) — 비공식 오픈소스 프로젝트
- **참고 및 기반**: 본 프로젝트는 `CS EV-Link 1.4` (GNU AGPL-3.0)의 패키지 구조와 UX 형태를 참고하여 재구성하고, 캐스퍼 일렉트릭 실차 검증 및 자체 기능(주행 로그, 테마, 앰비언트 연동, S9 HUD 연동 등)을 더해 독립적으로 발전시킨 비공식 오픈소스 프로젝트입니다(원 배포자와 무관).
- **Danpung (단풍) 참고**: 좌측 고정 오버레이 독 및 무선 Android Auto 전환 UX 설계 과정에서 [WSLE816/Danpung](https://github.com/WSLE816/Danpung) (`v0.9.9-r5`)의 아키텍처 패턴을 참고했습니다.
- **HMG-API 1.1.0 & hmgapi-wireless-cp-aa**: GNU AGPL-3.0 (외부 공개 업스트림 프로젝트)
- **BusyBox 1.36.1**: GNU GPL-2.0 (`vendor/busybox-LICENSE.txt`)
- **SmartTube 32.99**: `org.smarttube.stable`, GNU GPL-3.0 ([yuliskov/SmartTube](https://github.com/yuliskov/SmartTube))
