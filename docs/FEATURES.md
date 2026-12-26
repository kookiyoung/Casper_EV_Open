# Casper EV Open v1.229 & Casper-S9-HUD 종합 기능 명세

현대 캐스퍼 일렉트릭(`AX1EV.KOR.*.260902`, Gen5W Android 4.4.2 / API 19)용 헤드유닛 통합 패키지 **`Casper EV Open v1.229`**와 루팅된 Galaxy S9(`SM-G960N`)용 전용 AMOLED HUD 앱 **`Casper-S9-HUD`**에 실제 구현된 전체 기능을 코드베이스 기준으로 정리한 마스터 명세 문서입니다.

- **대상 차량 / 펌웨어**: 현대 캐스퍼 일렉트릭 (`AX1EV.KOR.*.260902`, Gen5W)
- **기준 버전 및 커밋**:
  - `Casper EV Open`: **`v1.229`** (`kookiyoung/Casper_EV_Open`, `main` @ `6d0bd88`)
  - `Casper-S9-HUD`: **`main` @ `fe39b51`** (`kookiyoung/HUD-Project`, Pure Kotlin + Canvas, AndroidX/Material 미사용)
- **문서 성격**: 기존 [USER_MANUAL.md](USER_MANUAL.md)(v1.0, 10개 탭 기준) 이후 추가·개편된 모든 최신 기능(EQ 탭, 단방향 USB CDC-ACM HUD 브리지, 한국어 음성 공조 10종, GPS 통합 속도 보정, 좌측 오버레이 독, 48 kHz CarPlay 오디오, AA 폰 측 재연결 자동 열림, S9 5-씬 AMOLED HUD, ACC 40~50% 배터리 보호 등)을 포괄합니다.

> [!NOTE]
> `CameraLabActivity.java` 및 `Entry.xCanProbe(op=12)` 카메라 제로카피·CAN 탐색 연구 기능은 현재 **보류(실험/진단용, 수정 금지)** 상태입니다.

---

## 목차

1. [전체 시스템 아키텍처](#1-전체-시스템-아키텍처)
2. [Part 1. Gen5W 헤드유닛 (`Casper EV Open v1.229`) 상세 기능](#2-part-1-gen5w-헤드유닛-casper-ev-open-v1229-상세-기능)
   - [1.1 차량 런처 및 13개 메뉴/탭](#11-차량-런처-및-13개-메뉴탭-vehicleactivityjava)
   - [1.2 10밴드 EQ & 사운드 엔진](#12-10밴드-eq--사운드-엔진-eqaudiomanagerjava-eqcurveviewjava)
   - [1.3 앰비언트 무드등 제어](#13-앰비언트-무드등-제어-ambientservicejava-musicbandanalyzerjava)
   - [1.4 EV 설정 · 충전 모드 · 휴식/차박 유틸리티 모드](#14-ev-설정--충전-모드--휴식차박-유틸리티-모드)
   - [1.5 드라이빙 로그 & 클라우드 동기화](#15-드라이빙-로그--클라우드-동기화)
   - [1.6 좌측 상시 플로팅 오버레이 독](#16-좌측-상시-플로팅-오버레이-독-overlaydockservicejava)
   - [1.7 무선 CarPlay / Android Auto & 프로젝션](#17-무선-carplay--android-auto--프로젝션)
   - [1.8 한국어 음성 공조 & 런처 제어](#18-한국어-음성-공조--런처-제어)
   - [1.9 GPS 통합 속도 보정 엔진](#19-gps-통합-속도-보정-엔진-speedcalibratorjava)
   - [1.10 Gen5W → S9 HUD 단방향 USB 브리지 & 관리자 제어](#110-gen5w--s9-hud-단방향-usb-브리지--관리자-제어)
   - [1.11 실험·진단 항목 (현재 보류)](#111-실험진단-항목-현재-보류)
3. [Part 2. 갤럭시 S9 AMOLED HUD (`Casper-S9-HUD`) 상세 기능](#3-part-2-갤럭시-s9-amoled-hud-casper-s9-hud-상세-기능)
   - [2.1 디스플레이 & 앞유리 반사 최적화](#21-디스플레이--앞유리-반사-최적화)
   - [2.2 5개 주행 씬 + 필름 부착 정렬 모드](#22-5개-주행-씬--필름-부착-정렬-모드)
   - [2.3 Android Auto 29종 기동 스펙 & 도로 시설물 태그](#23-android-auto-29종-기동-스펙--도로-시설물-태그-maneuverspeckt)
   - [2.4 주·야간 색상 팔레트 & 조도센서 컨트롤러](#24-주야간-색상-팔레트--조도센서-컨트롤러)
   - [2.5 USB CDC-ACM 수신 & 커널 안전 가젯 전환](#25-usb-cdc-acm-수신--커널-안전-가젯-전환)
   - [2.6 배터리 40~50% 유지(ACC) · 발열 · 전원 관리](#26-배터리-4050-유지acc--발열--전원-관리)
   - [2.7 확장 인터페이스 & PC 보조 스크립트](#27-확장-인터페이스--pc-보조-스크립트)
4. [Part 3. 통신 프로토콜 & 엔드-투-엔드 레이턴시 최적화](#4-part-3-통신-프로토콜--엔드-투-엔드-레이턴시-최적화)
   - [3.1 단방향 USB L2 바이너리 프레이밍](#31-단방향-usb-l2-바이너리-프레이밍)
   - [3.2 주요 JSON 페이로드 스키마](#32-주요-json-페이로드-스키마)
   - [3.3 Gen5W & S9 레이턴시 최적화 내역](#33-gen5w--s9-레이턴시-최적화-내역)
5. [Part 4. 절대 안전 원칙 & 향후 로드맵](#5-part-4-절대-안전-원칙--향후-로드맵)

---

## 1. 전체 시스템 아키텍처

HUD 데이터 파이프라인(유선 단방향 USB CDC-ACM)과 메인폰 무선 프로젝션(Wi-Fi / Bluetooth)을 **완전히 분리**하여, S9 HUD 연결이 무선 Android Auto / CarPlay 및 내장 텔레매틱스 모뎀(`1d74`)에 간섭하지 않도록 설계했습니다.

```mermaid
flowchart LR
    subgraph Vehicle["차량 계층 (Casper EV AX1EV)"]
        CAN["CAN / HMG-API / ISystemService (tx=33)"]
        NAVI["순정 내비 (0xF1 차선 · 단속카메라)"]
        VR["순정 VR 음성 인식"]
    end

    subgraph Gen5WMod["Gen5W 시스템 모듈"]
        VMOD["vehicle-mod 1.9.3 (Entry · J0 · Q0/R0)"]
        WMOD["wireless-mod 3.0.63 (ProjectionHooks · AaTurnsFit · Dipo/Bridge)"]
    end

    subgraph Gen5WApp["Casper EV Open App v1.229"]
        LAUNCH["VehicleActivity (13개 메뉴 런처)"]
        EQ["EqAudioManager (10밴드 EQ)"]
        AMB["AmbientService (64색/음악/속도)"]
        LOG["DrivingLogService (5Hz GZIP)"]
        DOCK["OverlayDockService (80dp 좌측 독)"]
        SPD["SpeedCalibrator (GPS 보정)"]
        HUDTX["HudBridgeService · HudSender · HudGuidanceEnhancer"]
    end

    subgraph Phone["메인 스마트폰 (무선 프로젝션)"]
        MAINP["iPhone / Android (Wi-Fi · BT 독립 경로)"]
    end

    subgraph S9["Galaxy S9 (Casper-S9-HUD)"]
        TTY["/dev/ttyGS0 (1d6b:0104 CDC-ACM)"]
        RX["UsbAccessoryLink · UsbFrameCodec (Zero-Hop)"]
        RENDER["HudUiState · HudView · HudRenderers (AMOLED 5-씬)"]
        PWR["ACC (40~50%) · AmbientLight · ThermalPowerMonitor"]
    end

    CAN --> VMOD
    NAVI --> VMOD
    VR --> VMOD
    MAINP <-->|"무선 CarPlay / AA (Wi-Fi · BT)"| WMOD
    VMOD --> LAUNCH
    VMOD --> AMB
    VMOD --> LOG
    VMOD --> SPD
    WMOD --> HUDTX
    VMOD --> HUDTX
    SPD --> LAUNCH
    SPD --> HUDTX
    DOCK --> LAUNCH
    EQ --> LAUNCH
    HUDTX -->|"단방향 USB CDC-ACM L2 (20Hz, 비-AOA)"| TTY
    TTY --> RX --> RENDER
    PWR --> RENDER
```

---

## 2. Part 1. Gen5W 헤드유닛 (`Casper EV Open v1.229`) 상세 기능

### 1.1 차량 런처 및 13개 메뉴/탭 (`VehicleActivity.java`)

- **13개 메뉴/탭 구조** (좌우 스와이프 및 하단 인디케이터 이동 지원):

| 번호 | 탭 명칭 | 주요 기능 요약 |
| :---: | :--- | :--- |
| `0` | **홈** | 인사말, 시각/날짜, 20Hz 보정 실시간 속도, 외기온/열선 요약, 도어·TPMS·12V 이상 여부, 고전압 SOC, 통합 미디어 카드(앨범아트/곡정보/제어) |
| `1` | **주행 정보** | 원형 속도 게이지(`y2`), 주행가능거리, 누적거리, 이번 주행 거리/시간/전비/에너지, 실시간 속도 그래프, 조향각(SAS)·가속 페달(%)·브레이크 답력(bar)·전후 G-force |
| `2` | **차량 · 편의** | 캐스퍼 탑뷰 도어/창문/썬루프/제동등/후열선/충전구 상태, 운전석·조수석 열선/통풍 및 핸들 열선 제어, 공조 풍량 및 8버튼 원터치 제어 |
| `3` | **주행 요약** | 출발→도착 배터리/주행가능거리 비교, 에너지 사용 분해(`구동/공조/전장/배터리관리`), 회생제동량/회생률, 속도 구간별(`~30/30~60/60~90/90~120/120+`) 비율 |
| `4` | **앰비언트** | 실내 무드등 미리보기, 분위기 프리셋 4종, 속도/음악/하이브리드 마이크/후진 소등 연동, 12색 커스텀 순환 |
| `5` | **EQ** | 10밴드 그래픽 EQ, 인터랙티브 커브, 6종 프리셋, 헤드룸 프리앰프, A/B 비교, `Gen5W-EQ-Engine` 공존 감지 |
| `6` | **EV 설정** | 급속(DC)/완속(AC) 목표 충전량(`50~100%`), 완속 충전 전류(`100/90/60%`), 커넥터 잠금, 충전 음성 안내 음량 |
| `7` | **충전 모드** | 기어 `P` 화면·조명 끄기(터치 복원), 충전 시작 시 자동 진입, 충전 진행률·온도·출력·예상 시간 표시 |
| `8` | **유틸리티** | 차박/휴식 모드, 배터리 20% 보호선 기준 잔여 시간, 전력 분해 집계, `잠들기 준비` 원터치 3종 |
| `9` | **배터리** | 고전압 배터리 X-ray 그래픽, SOC/주행가능거리/SOH, 모듈·셀 최고/최저 온도 및 전압 편차, V2L 방전 제한, 누적 충·방전, 12V 보조배터리/LDC/오늘 최저 전압 |
| `10` | **드라이빙 로그** | 자동 주행·충전 기록, 7일 보관 정책, 기간별(`오늘/7일/30일/전체`) 누적 요약, 급가감속 G 경고 설정, 전체 삭제 |
| `11` | **설정** | 테마, 런처·표시·연동 세부 설정 |
| `12` | **닫기** | 런처 화면 종료 및 복귀 |

- **6종 콕핏 테마**: `Bavarian Glass`, `Hyper Aurora`, `Sport Chrono`, `Audi`, `Lounge`, `Christmas`
- **데이터 갱신 계층**:
  - **20Hz 보정 속도계**: `SpeedCalibrator` 단일 보정값과 원형 게이지(`y2`) 연동
  - **10Hz 고속 CAN 채널 (`xFast`)**: 스티어링 조향각(SAS), 가속 페달(%), 브레이크 압력(bar), 전후 가속도(G), 기어, 후방카메라 활성 상태
  - **1~2.5초 전체 스냅샷 (`x()`)**: 도어·트렁크·창문·썬루프, 시트 열선/통풍·핸들 열선·뒷유리 열선, 공조 8버튼/풍량, TPMS, 12V/LDC, 누적거리, 고전압 SOC·SOH·셀 온도/전압 편차(`op=2`), 주행가능거리, 충전 상태/전력/예상 시간, V2L
- **상태 및 진단 화면 (`StatusActivity.java`)**:
  - `HMG-API`, 무선 모드, 무선 Wi-Fi 연결, USB, Port 상태 실시간 표시
  - USB 저장소에 로그/진단 리포트 내보내기(`CasperEVOpen-report/`)
  - 관리자 모드 진입: `[HUD 모드 ON/OFF]` 토글 및 `HudTestActivity` 실행

### 1.2 10밴드 EQ & 사운드 엔진 (`EqAudioManager.java`, `EqCurveView.java`)

- **위치**: 탭 4(앰비언트) 바로 다음 **`탭 5: EQ`**
- **10밴드 파라미터**: `31 / 63 / 125 / 250 / 500 / 1k / 2k / 4k / 8k / 16k Hz`, 게인 범위 `±12 dB`, 정밀도 `0.5 dB` 스텝
- **인터랙티브 커브 그래프 (`EqCurveView`)**: 실시간 주파수 응답 곡선 시각화 및 직관적 조정
- **6종 프리셋**: `순정 플랫`, `캐스퍼 6스피커`, `보컬 선명`, `베이스 펀치`, `심야 라운지`, `사용자 설정`
- **오디오 프로세싱**:
  - 자동 클리핑 방지 **헤드룸 프리앰프** (`-12 ~ +6 dB`)
  - **A/B Flat 즉시 바이패스** 비교 기능
  - `BassBoost`, `Virtualizer`, `LoudnessEnhancer` 보조 효과
- **`Gen5W-EQ-Engine v0.8.8` 공존 안전 설계**:
  - UUID(`64b3439e-9662-4040-9fd1-83f116f74988`), NEMESIS 설치 경로, `com.eqengine.app` 패키지 존재 여부를 **읽기 전용**으로 감지
  - `/system` 영역 쓰기 **0건**, `mediaserver` 재시작 **0건**
  - EQ OFF 상태에서는 AudioFX 객체를 생성하지 않는 지연 생성(Lazy Instantiation)으로 순정 오디오 체인에 무간섭

### 1.3 앰비언트 무드등 제어 (`AmbientService.java`, `MusicBandAnalyzer.java`)

- **고속 하드웨어 제어**: 검증된 64색 Gen5W 순정 휠을 캐스퍼 9비트 SML 팔레트에 매핑, `Entry.setAmbient` UID-1000 `<1 ms` Binder(`op=10`)로 밝기(`1~11`) 및 RGB 즉시 반영
- **순정 드라이브 모드 색 잠금 해제**: 부팅당 1회 `ensureUnlinked()`를 자동 실행하여 드라이브 모드와 무관하게 사용자 RGB가 항상 유지되도록 처리
- **4종 분위기 프리셋**: `시티 라운지`, `오로라`, `스포츠`, `미드나잇`
- **속도 연동 5단계 히스테리시스**: 속도 임계치 `5 / 30 / 60 / 90 km/h` 기준(+4 / -2~4 km/h 히스테리시스)으로 색상과 밝기를 부드럽게 자동 전환
- **음악 연동 (`MusicBandAnalyzer`)**:
  - **내부 오디오 모드**: `Visualizer` FFT 대역/비트 분석(외부 소음 영향 없음)
  - **하이브리드 모드**: 내부 오디오 신호가 잡히지 않는 라디오/BT 구간에서만 `AudioRecord` 마이크 보조
  - `nowplaying` 및 `sys.evl.cp` / `sys.evl.aa` 상태 연동으로 일시정지/재생 정확 판별
- **부가 모드**:
  - 12색 커스텀 다색 순환 및 속도 슬라이더
  - 후진 기어(`R`) 진입 시 자동 소등 및 해제 시 원상 복원
  - 야간 시간대(`18:00 ~ 06:00`) 자동 감광
- 관련 컴포넌트: `AmbientSparkleView.java`, `SmlReceiver.java`

### 1.4 EV 설정 · 충전 모드 · 휴식/차박 유틸리티 모드

- **EV 설정 (탭 6)**:
  - 급속(DC) / 완속(AC · 예약 충전 포함) 목표 충전량: `50 / 60 / 70 / 80 / 90 / 100%`
  - 완속 충전 전류 제한: `100% / 90% / 60%`
  - 충전 커넥터 잠금 모드: `상시 잠금 / 충전 중 / 사용 안함`
  - 충전 시작 음성 안내 음량: `크게 / 중간 / 작게 / 끄기`
- **충전 모드 (탭 7 · `ChargeService.java`)**:
  - 기어 `P` 정차 상태에서 화면과 실내 무드등을 끄고(터치 시 즉시 복원), 기존 대기 화면 설정(`waiting_display_type_g/dr1/dr2`)과 밝기를 백업 후 종료 시 자동 복원
  - 충전 시작 인텐트(`CHARGE_START`) 연동 자동 켜기 / 종료(`CHARGE_END`) 자동 복귀
  - 충전 진행률 바, 목표 충전량, 급속/완속 예상 시간, 배터리 온도·출력 표시
- **휴식 · 차박 · 유틸리티 모드 (탭 8)**:
  - 배터리 20% 보호선 기준 예상 잔여 시간 게이지, 사용 시간·사용 전력·배터리 소모량·전력 내역 집계
  - **`잠들기 준비` 원터치 스위치 3종**: `수면 공조(22℃ · 1단 · 외기)`, `계기판 어둡게`, `화면 끄기`

### 1.5 드라이빙 로그 & 클라우드 동기화

- **저오버헤드 백그라운드 서비스 (`DrivingLogService.java`)**:
  - 주행 중 **`5Hz (200 ms)`** 샘플링, 정차·대기 시 **`3000 ms`** 자동 백오프
  - 메모리 버퍼링 후 5초(25샘플)마다 GZIP CSV 파일로 플러시
  - `VehicleActivity`의 `x()` 스냅샷을 `onVehicleSnapshot()`으로 공유받아 중복 CAN/Binder 호출 제거
- **세션 관리 & 보관 (`DrivingLogStore.java`)**:
  - 주행 세션 및 충전 세션 자동 생성/종료 기록
  - 기본 **7일 보관** 정책(`pruneOldLogs`)으로 저장 공간 자동 보호
  - 기간 필터(`오늘 / 7일 / 30일 / 전체`)별 누적 전비·주행 거리·소비/회생·충전량 통계 및 그래프(`SpeedGraphView`, `TelemetryTimelineView`)
- **급가감속 경고**: 설정 G-force 임계값(기본 `0.40G`) 초과 시 `ToneGenerator` 경고음 발생
- **내보내기 & 클라우드 동기화**: 외부 저장소 내보내기 및 선택적 `GoogleAppsScriptTransport` 기반 클라우드 동기화(`CloudSyncTransport`)

### 1.6 좌측 상시 플로팅 오버레이 독 (`OverlayDockService.java`)

- **정밀 레이아웃**: AA 좌측 내비게이션 레일에 맞춘 **`80 dp` 폭**, 하단 **`68 dp` 안전 여백**을 확보해 Android Auto 9-dot 앱 서랍 버튼이 가려지지 않음
- **고시인성 & 토글**: 고불투명 다크 백드롭(`0xFA0A0F18`), `24 dp` 폭으로 접기/펼치기 지원, 벡터 아이콘(`DockIconDrawable`)
- **원터치 5버튼 전환**: `홈` / `AA (Android Auto)` / `유튜브 (SmartTube 또는 내장 YouTubeFallbackActivity WebView)` / `공조 퀵 패널` / `차량 런처`
- **안전 가드**: 후진 기어(`R`) 및 후방카메라 활성 시 자동으로 숨김

### 1.7 무선 CarPlay / Android Auto & 프로젝션

- **구성 모듈**: `wireless-mod 3.0.63` + `vehicle-mod 1.9.3`
- **무선 연결 (`Dipo.java`, `Bridge.java`)**:
  - 무선 CarPlay Bluetooth 브리지 및 Wi-Fi 세션 제어
  - 유선 연결 시 `"USB를 읽고 있습니다"` 순정 OSD 숨김
  - `UsbCarPlayFirst`(90초 대기) 및 USB 저장장치 연결 시 유선 AA 팝업 차단
- **48 kHz CarPlay 오디오 (`PR #133 audio/wired-48k`)**:
  - `libCarPlayAudio.so` 레시피 패치로 Wi-Fi에서는 **AAC(음악) / Opus(음성)**, USB에서는 **네이티브 48 kHz PCM** 제공(불필요한 44.1 → 48 kHz 리샘플링 제거)
- **무선 AA 폰 측 재연결 시 차량 화면 자동 열림 (`C0018j`, `RunnableC0016i`, `A0`, `G0`)**:
  - 부팅 직후뿐만 아니라 주행 중 스마트폰 측에서 무선 AA가 재연결될 때도 `3초` 디바운스 후 `MainActivity` 자동 실행
  - `focus.conf` 정책 존중, 포그라운드 앱 화이트리스트, 후방카메라 보호 가드(`C0018j.e()`) 적용
- **HUD 연동 측 무선 AA 자동 재연결 가드 (`HudBridgeService`)**:
  - S9 USB 연결 직후 메인폰 무선 AA가 끊길 경우, USB 안정화 `4초` 대기 후 `10초` 간격 **최대 3회**까지만 재연결 시도(성공 시 즉시 중단, S9 USB 송신 파이프 무간섭)
- **TBT / 차선 / 카메라 원본 훅 (`ProjectionHooks`, `AaTurnsFit`, `AaTurns`, `CpTurns`, `StockTbt`, `J0`)**:
  - AA 원본 기동 필드(`ev`, `side`, `r_exit`, `r_ang`, `road`, `code`, `dest_name`) 누락 없이 추출해 `HUD_AA_TBT` 브로드캐스트로 전달
  - **1·2·3차 TBT 안내** 동시 파싱 및 `EV_LANES=34` 다차선 정보 추출
  - **목적지 변경(`EV_DEST_NAME=32`)** 감지 시 이전 차선/도착 상태 자동 리셋
  - 순정 클러스터 `0xF1` 차선(`lanesDistM`) 및 `J0.java` `updateNaviWarnDist` 단속 카메라 경고 훅 연동
- **통합 미디어 & Now Playing**: `NowPlayingReceiver`, `UnifiedMediaController`, `MediaRemoteService`, `C0021k0`, `Q.java`로 분할화면 곡명·아티스트·앨범아트 캡처, 스티어링 휠 미디어 키, CarPlay 오디오 자동 재개

### 1.8 한국어 음성 공조 & 런처 제어

- **관련 모듈**: `Q0.java`, `R0.java`, `VoiceClimate.java`, `ClimateVoiceReceiver.java`, `BinderC0005c0 (op=14)`
- **음성 런처 실행**: 순정 VR 음성 명령으로 **`"CS"`** 발화 시 `VehicleActivity` 즉시 실행
- **한국어 자연어 공조 제어 10종** (`1.2초` 중복 실행 디바운스 + 실행 토스트 피드백):
  1. 풍량 **`1~8단`** 설정
  2. 앞유리 성애 제거 ON / OFF
  3. 뒷유리 열선 ON / OFF
  4. 핸들 열선 ON / OFF
  5. 내기 순환 / 외기 유입 전환
  6. 운전석만(Driver Only) ON / OFF
  7. 공기청정 ON / OFF
  8. 공조 `AUTO` ON / OFF
  9. 공조 전체 `OFF`
  10. `A/C` 냉방 ON / OFF

### 1.9 GPS 통합 속도 보정 엔진 (`SpeedCalibrator.java`)

- **단일 속도 출력 원칙**: 검증된 `ISystemService tx=33` 단일 차량 속도 값을 `[0, 399]`로 클램프한 뒤, 학습된 **보정계수 하나만 적용**하여 Gen5W 런처와 S9 HUD에 동일한 실속도 근사값을 출력합니다(0 미만 불가, 내비 속도 + 차량 속도 이중 합산 원천 차단).
- **고신뢰 학습 필터**:
  - Passive GNSS 리스너 (`10초` 재등록 쿨다운)
  - `3.0초` 정속 링버퍼: 차속 `>= 30 km/h`, GPS 정확도 `<= 12 m`, 가감속 튐 `<= 12 km/h/s`, 구간 편차 `<= 2 km/h` 조건 충족 시에만 샘플 채택
- **터널·교량 방어**:
  - 보정 비율 클램프 `[0.88, 1.15]`
  - `2초`당 `±0.015` EMA 슬루 레이트 제한으로 GPS 튐 차단
  - 터널 진입 등 GPS 소실 시 직전 보정계수 유지
- **진단 및 수동 제어**: 속도 구간별(`30~60 / 60~90 / 90+ km/h`) 샘플 진단, 자동 보정 ON/OFF, 수동 `±1 km/h` 오프셋 조정, 보정 초기화(`1.0×`)

### 1.10 Gen5W → S9 HUD 단방향 USB 브리지 & 관리자 제어

- **핵심 파일**: `HudBridgeService.java`, `HudSender.java`, `HudUsbHost.java`, `HudGuidanceEnhancer.java`, `HudTestActivity.java`
- **순수 비-AOA 단방향 USB 전송**:
  - 네트워크(TCP/UDP/RNDIS) 및 AOA(`18d1:2d00~2d05`) **완전 미사용**
  - **장치 블랙리스트 하드 차단**: 내장 텔레매틱스 모뎀(`0x1D74`), Apple(`0x05AC`), Google/AOA(`0x18D1`)
  - **장치 화이트리스트**: S9 전용 커스텀 순수 ACM 가젯 **`1d6b:0104` / `ProductName="Casper-S9-HUD"`**만 연결 허용
  - **`[ID 일치 확인 후 송신]` 안전 게이트 (기본 ON)**: 감지된 `VID:PID`·`ProductName`이 목표 ID와 완전 일치(`Matched`)하지 않으면 TX를 즉시 차단
  - **관리자 모드 `[HUD 모드 ON/OFF]`**: OFF 전환 시 USB 화이트/블랙리스트 필터링과 HUD TX 파이프를 모두 비활성화
- **연결 내결함성**: `bulkTransfer` 타임아웃 `500 ms`, 연속 `5회` 오류 시에만 인터페이스 해제 후 `1~4초` 백오프 자동 재연결
- **주행 안내 지능 보정 (`HudGuidanceEnhancer.java`)**:
  - **AA 추천 차선 추정 (`±50 m` 허용오차)**: TMAP/카카오내비 등이 추천 차선을 보내지 않을 때 순정 클러스터 차선(`0xF1`)과 다음 회전 방향을 대조해 추천 차선을 자동 추정(선행 교차로는 직진 차선 추천)
  - **터널 TBT 거리 차속 적분 보완**: AA GPS 남은 거리가 `1.8초` 이상 정체되거나 튈 때 보정 차속(`tx=33`)으로 거리를 적분 보완(`2초` 상향 GPS 튐 가드, 일반 턴 하한 `10 m` / 목적지 `0 m`)
  - **목적지 직전 조기 소멸 방지 홀드**: 도착(`ev=19 <= 180 m`) 또는 최종 턴(`<= 100 m`) 신호가 잠시 끊겨도 최대 `12초`(정차 시 `4초`) 유지, 도착 완료 시 즉시 종료
- **Gen5W 관리자 원격 S9 HUD 옵션 제어 (`conf_ver=4`, `hud.conf` + `cfg` JSON)**:
  - 실시간 전송/반영 항목: `좌우 반전`, `상하 반전`, `주·야간/자동`, `야간 오렌지 밝기(50% / 70% / 85%, 기본 70%)`, `터널 야간 진입(2.5s / 5s)`, `주간 HBM`, `S9 CAM 모드`, `TBT 임박 강조 TTC(30초 / 1분, 기본 30초)`, `필름 부착 격자(런타임 전용 · 재부팅 시 OFF)`, `전체 옵션 재동기화`
  - **안전상 제외 항목**: S9의 ACM/USB 가젯 전환 컨트롤은 오조작 방지를 위해 Gen5W 원격 UI에서 의도적으로 제외(S9 앱에서만 직접 제어)
- **미디어 전송 & 캐시**: 별도 워커에서 앨범아트 `<= 160×160` JPEG(Q82) Base64 인코딩, 발신 측 **`sha1_` 64곡 LRU 캐시**로 동일 곡 재전송 시 `art_b64` 생략
- **내장 20Hz 시뮬레이터 (`HudTestActivity`)**:
  - `주행 시나리오 시작 (20Hz · 30초 루프)`: 가속 → 과속 50 구간 → 우/좌회전 → 정차 자동 반복
  - 고정 프리셋 4종: `72 km/h 우회전 150m`, `과속카메라 50 · 구간단속 300m`, `4차로 + 1/2/3차 안내`, `정차 고정 (0 km/h · NONE)`
  - 미디어 전송 테스트: 앨범아트 포함 전송, 동일 곡 재전송(LRU 캐시 히트), 캐시 초기화
  - **실차 주행 안전 차단**: 실제 차속 `>= 3 km/h` 감지 시 시뮬레이터 자동 정지 및 실차 데이터 송신 복귀

### 1.11 실험·진단 항목 (현재 보류)

- `CameraLabActivity.java` / `Entry.xCanProbe(op=12)`: 카메라 제로카피 전송 및 CAN 탐색 검증용 관리자 화면으로, 현재 **개발 보류 상태**이며 안정성 확보를 위해 수정하지 않습니다.

---

## 3. Part 2. 갤럭시 S9 AMOLED HUD (`Casper-S9-HUD`) 상세 기능

### 2.1 디스플레이 & 앞유리 반사 최적화

- **경량 아키텍처**: Pure Kotlin + Android `Canvas` 직접 렌더링(AndroidX / Material / Compose 미사용)
- **AMOLED 리얼 블랙**: 전체 배경 `#000000` 고정으로 야간 앞유리 테두리 빛번짐 및 잔상 완전 제거
- **몰입형 디스플레이**: Edge-to-edge 풀스크린, 상태바/내비게이션바 숨김, `FLAG_KEEP_SCREEN_ON`
- **방향 & 미러링**: 가로 기본 **`reverseLandscape`(180° 반전, 정방향/미러 동일 기준)**, 좌우/상하 반전(`scaleX` / `scaleY`) 토글 지원
- **안전 여백 (Safe Area)**: 앞유리 곡면 왜곡 회피를 위해 상단 `10%`, 하단 `9%`, 좌·우 각 `5%` 여백 확보
- **고정 좌측 앵커 (Fixed Anchor)**: `30% / 40% / 30%` 3분할 그리드에서 좌측 속도계 숫자(`116 dp`, 등폭 `tnum`, 3자리 자동 축소 피팅)의 X/Y 좌표가 모든 주행 씬에서 절대 이동하지 않음
- **OLED 번인 방지**: **`90초`** 주기로 루트 컨테이너를 9포인트 **`±3 px`** 범위에서 미세 이동(Pixel Shifting)

### 2.2 5개 주행 씬 + 필름 부착 정렬 모드

| 씬 / 모드 | 진입 조건 및 핵심 구성 요소 |
| :--- | :--- |
| **씬 1 · 자유주행** | 고정 속도 + 원형 적색 제한속도 표지판·단속 카메라 거리/구간 평균속도 + 도로명/행정동 + 자유주행 시 정면 교차로 차선 안내(`0xF1`) + 전용 하단 EV/ADAS 바 |
| **씬 2 · 길안내 (TBT)** | 대형 TBT 벡터 화살표 + 거리(`≥1km: 1.2 km`, `100~999m: 10m 단위`, `<100m: 5~10m 단위`) + 교차로/방면명(1줄 말줄임) + **3단계 계층(`1차` 메인 · `2차` 중형 · `3차` 소형 필)** + **TTC 임박 강조 & 잔여 거리 게이지 바** + 다차선 안내(추천: 순백+형광 연두 밑줄 / 비추천: 38% 음영) + ETA/남은 거리 + **하단 상시 미디어/앨범아트 카드**(곡 변경 시까지 유지) |
| **씬 3 · 야간 & 이벤트 오버레이** | 과속 시 속도 숫자 즉시 레드 전환, **BCW 후측방 경고**(좌/우 화면 끝 맥동 레드 Edge Glow), 상단 좌/우 녹색 **방향지시등 점멸**, 상단 중앙 **수신 전화 알림 필** |
| **씬 4 · R단 / 저속 PDW 주차 센서** | 좌측 앰버 `[R] 후진` 배지, 중앙 소형 EV SUV 탑뷰 라인아트 + 6구역 동심원 초음파 아크(초록/앰버/레드) + 최단 거리(`cm`) |
| **씬 5 · P단 주행 종료 요약** | 시안 `[P] 주행 요약` 상단 배지 + 4열 요약(`주행 거리`, `소요 시간`, `평균 전비`, `소모 배터리`) + 잔여 배터리/주행가능거리, `5초` 표시 후 `700 ms` 페이드아웃 → 완전 흑색 `STANDBY` |
| **필름 부착 정렬 모드** | 화면 최외곽 순백색(`#FFFFFF`) 테두리 + 코너 L-브래킷 + `8×4` 격자 + 중앙 녹색 십자선 + 앰버 Safe Area 가이드라인 |

- **전용 하단 EV & ADAS 상태 바**: 회생제동(`Lv 0~3` / `i-Pedal`), **LFA**(조향 휠 + 차선 벡터 아이콘), **SCC**(차량 + 속도계 + 설정속도 벡터 아이콘), **`HOLD`** 배지, 고전압 배터리 게이지 + `%` + 주행가능거리(`km`)
- **정차 중 신호 유지 정책**: 정차로 TBT/차선 신호가 일시 중단되어도 마지막 유효 안내·차선·앨범아트를 그대로 유지하며, 목적지 도착 또는 경로 안내 종료 시에만 즉시 숨김 처리
- **TTC 임박 강조 (`30초` / `1분`)**: 현재 속도 × 남은 거리로 계산한 도착 예상 시간(TTC)이 임계치(기본 `30초`, 옵션에서 `1분` 선택) 이내로 진입하면 깜빡임 방지 히스테리시스와 함께 화살표/거리 강조 색상 전환

### 2.3 Android Auto 29종 기동 스펙 & 도로 시설물 태그 (`ManeuverSpec.kt`)

- **29종 기동 타입 벡터 아이콘**:
  - 기본 주행: 직진, 완만 좌/우회전, 일반 좌/우회전, 급 좌/우회전, 유턴(좌/우)
  - **회전교차로 (Roundabout)**: 한국(우측통행) 기준 반시계(CCW) 기본, CW 타입 좌우 반전
    - 1순위: 진출 각도(`r_ang > 0`) → 해당 각도 방향 화살표 직접 렌더링
    - 2순위: 각도 없음 + 출구 번호(`r_exit > 0`) → 링 중앙 굵은 출구 번호 표시
    - 3순위: 둘 다 없음 → `code` 기반 회전교차로 기본 아이콘 폴백
  - **고속도로 분기/진출입 (`OFF_RAMP`, `ON_RAMP`, `FORK`, `MERGE`, `KEEP`)**: 흐린 본선 + 밝은 45° 대각선 진출 화살표를 분리 렌더링해 갈라지는 길 즉시 인지
  - **예외 기동**: 페리(선박/열차), 목적지(좌/우/정면)
- **6종 한국 도로 시설물 태그 자동 추출** (부정 문맥 필터링 적용):
  - `철길건널목`, `톨게이트`, `지하차도`, `고가차도`, `터널`, `휴게소`

### 2.4 주·야간 색상 팔레트 & 조도센서 컨트롤러

- **주간 팔레트 (`HudColorPalette.kt`)**:
  - 시감도가 높은 순백(`#FFFFFF`), 형광 연두(`#76FF03` / `#00FF66`), 밝은 앰버(`#FFC400`) 중심
  - 하드웨어 화면 밝기 `100%` 유지(선택적 주간 HBM `BRIGHTNESS_OVERRIDE_NONE`)
- **야간 팔레트 (BMW 605nm 웜 오렌지)**:
  - 야간 암순응 보존을 위해 BMW 스타일 오렌지(`#FF8C1A`) 기반 사용
  - 하드웨어 백라이트 밝기를 낮추지 않고 `100%`로 유지한 채 **RGB 색상 값 자체를 `50% / 70%(기본) / 85%`로 스케일링**하여 OLED 저휘도 PWM 플리커와 색 틀어짐 방지(단, 발열 CRITICAL 시 안전 상한 `0.75f` 적용)
- **조도센서 컨트롤러 (`AmbientLightController.kt`)**:
  - 최근 **`5초`** 샘플 **중앙값(Median)** 필터로 야간 가로등·헤드라이트 스파이크 차단
  - 이중 임계값 히스테리시스:
    - 야간 진입: `≤ 50 lux` 유지 (`2.5초` 터널 고속 모드 / `5초` 일반 모드)
    - 주간 복귀: `≥ 200 lux` `5초` 유지
  - 주·야간 전환 시 `ValueAnimator` **`1.2초`** 부드러운 색상 보간

### 2.5 USB CDC-ACM 수신 & 커널 안전 가젯 전환

- **수신 파이프라인 (`UsbAccessoryLink.kt`, `UsbFrameCodec.kt`, `MainActivity.kt`)**:
  - SELinux Enforcing 호환 읽기 전용 스트림: `su -c "exec cat /dev/ttyGS0"` + `stty -F /dev/ttyGS0 raw -echo ...`
  - 앱 시작 시 기본 **ACM** 모드 자동 선택
  - 실시간 진단 표시: 활성 가젯 `VID:PID` / `ProductName`, Raw 수신 바이트, `AA 55` Sync 매칭, CRC 오류, 정상 `RX` 카운트
- **Exynos 9810 커널 패닉 방지 가젯 전환**:
  - `stop DR-daemon`, `sys.usb.configfs=2`, `android0/functions=acm`, `1d6b:0104` / `Casper-S9-HUD` 런타임 전환
  - `configs/b.1/` 심볼릭 링크 직접 조작 금지 및 **부팅 스크립트 미설치** → 재부팅 시 순정 USB/ADB 100% 복구 보장

### 2.6 배터리 40~50% 유지(ACC) · 발열 · 전원 관리

- **배터리 스웰링 방지 (Magisk + ACC, `setup_s9_root_hud.ps1`)**:
  - 차량 상시 거치 환경에서 100% 만충 유지를 막고 **40~50% 구간을 유지**하도록 설정
  - 적용 파라미터: `pc=50 rc=40 cc=45 sc=10 mt=42 rt=37`, `dp=-`, `allow_idle_above_pcap=false`, `prioritize_batt_idle_mode=false`, `s="battery/batt_slate_mode 0 1"` (충전 중 `mcc=500`)
- **발열 및 전원 감시 (`ThermalPowerMonitor.kt`, `PowerConnectionReceiver.kt`)**:
  - 배터리 온도 `40°C` CAUTION / `45°C` CRITICAL(밝기 `0.75f` 상한 제한)
  - VBUS 감지 연동으로 ACC 충전 일시정지(Idle) 상태를 USB 케이블 탈거로 오인하지 않음
  - 실제 USB 탈거 시 **`15초`** 카운트다운 후 자동 흑색 절전, USB 재연결 시 즉시 자동 기상

### 2.7 확장 인터페이스 & PC 보조 스크립트

- **Phase 2 확장 인터페이스**: `LocationInfoProvider` (추후 S9 로컬 오프라인 도로명/행정동 경계 DB + GPS 매칭 플러그인 연결용)
- **`Casper-S9-HUD/scripts/` PC 보조 스크립트 목록**:

| 스크립트 | 용도 |
| :--- | :--- |
| `setup_s9_root_hud.ps1` | 루팅 확인, ACC Magisk 모듈 설치 및 40~50% 유지 설정 적용 |
| `toggle_s9_usb_hud_mode.ps1` | S9 USB ACM HUD 모드 ↔ 순정 모드 수동 전환 |
| `check_s9_usb_gadget.ps1` | 현재 활성 USB 가젯 VID:PID 및 인터페이스 상태 점검 |
| `check_root_prep.ps1` | 루팅 전 기기 환경 사전 점검 |
| `install_and_launch.ps1` | `Casper-S9-HUD` APK 설치 및 즉시 실행 |
| `bridge_emu_to_s9_com.ps1` | Gen5W 에뮬레이터 L2 로그를 S9 COM 포트로 브리지 |
| `debloat_s9.ps1` / `.bat` | HUD 전용 불필요 시스템 앱 비활성화 |
| `restore_s9.ps1` / `.bat` | 비활성화 앱 원복 (`disabled_packages.log` 참조) |
| `silence_notifications_s9.ps1` | 주행 방해 알림 무음/차단 처리 |
| `autopower_control.ps1` | 전원/화면 자동 제어 보조 |
| `backup_s9_media.ps1` | 기기 미디어 백업 |
| `inspect_s9.ps1` | 기기 상태·로그 진단 |

---

## 4. Part 3. 통신 프로토콜 & 엔드-투-엔드 레이턴시 최적화

### 3.1 단방향 USB L2 바이너리 프레이밍

| 필드 | 크기 | 설명 |
| :--- | :---: | :--- |
| `SYNC` | `2B` | 고정 매직 바이트 `0xAA 0x55` |
| `TYPE` | `1B` | `0x01`: 텔레메트리+TBT+원격설정 JSON (`L2_TYPE_HUD_JSON`), `0x02`: 미디어/앨범아트 JSON (`L2_TYPE_MEDIA_JSON`) |
| `LEN` | `2B` | `PAYLOAD` 바이트 길이 (`uint16 LE`, 최대 `65,535`) |
| `PAYLOAD` | `N B` | UTF-8 JSON 문자열 |
| `CRC16` | `2B` | `CRC-16/CCITT-FALSE` (poly `0x1021`, init `0xFFFF`, `uint16 LE`), 계산 범위: `[TYPE, LEN_LO, LEN_HI, PAYLOAD...]` |

### 3.2 주요 JSON 페이로드 스키마

- **텔레메트리 (`TYPE=0x01`, 기본 20Hz)**:
  - 기본/단속/신호: `type:"telemetry"`, `seq`, `speed_kmh`, `dir`, `dist_m`, `cam_limit`, `cam_dist_m`, `cam_section`, `turn_signal`, `bcw_left`, `bcw_right`, `gear`
  - EV/ADAS 하단 바: `ev_batt_pct`, `ev_range_km`, `regen_lv`, `i_pedal`, `scc_on`, `scc_set`, `lfa_on`, `hold`
  - ETA/차선/3단계 TBT: `eta`, `remain_dist_m`, `tbt:{ev, side, r_exit, r_ang, road, dist, code}`, `next_dir`, `next_dist_m`, `third_dir`, `third_dist_m`, `lanes:[...]`
  - 원격 HUD 옵션(설정 변경/동기화 시 포함): `cfg:{v, mh, mv, dn, nb, tf, hbm, cam, film, ttc}`
- **미디어 (`TYPE=0x02`, 변경 시 전송 + 64곡 LRU 캐시)**:
  - 곡 식별자(`sha1_` 16자리 해시), 곡명, 아티스트, `art_b64`(160×160 JPEG Q82; 캐시 히트 시 생략)

### 3.3 Gen5W & S9 레이턴시 최적화 내역

| 측 | 최적화 항목 | 효과 |
| :--- | :--- | :--- |
| **Gen5W** | `Entry.w()` `ServiceManager` 캐싱 + `triggerAsyncDump()` 사전 필터링(`cachedHudDumpFields`) | Binder 탐색 및 문자열 파싱 오버헤드 최소화 |
| **Gen5W** | `HudBridgeService` 워커 우선순위 상향(`THREAD_PRIORITY_MORE_FAVORABLE`) + 위상 고정 20Hz 루프 | 송신 지터 감소 및 일정한 주기 유지 |
| **Gen5W** | `VEH_POLL_MS` `200ms → 100ms`, `sys.evl.aa` 리플렉션 캐시 & 2Hz 스로틀, `getConfigRef()` | 속도·차량 상태 반영 지연 절반 단축 |
| **Gen5W** | `VehicleActivity` 홈 탭(`k==0`) 스테일 `c2()` 덮어쓰기 차단 + `v2(1)` 이후 속도 조회 + 60ms 캐시 | 런처 속도계 표시 지연·역행 방지 |
| **Gen5W** | `SpeedCalibrator` 10초 GPS 재등록 쿨다운 | 불필요한 GNSS 시스템 호출 제거 |
| **Gen5W** | `HudSender` 무할당 `escapeJson` 빠른 경로 & 미사용 오버로드 9개 제거 | 20Hz GC 부하 절감 |
| **Gen5W** | `HudUsbHost` 256-엔트리 CRC16 룩업 테이블 | 프레임 인코딩 CPU 절감 |
| **S9 HUD** | 긴급 RX 스레드 → `HudUiState` → `HudView.updateUiState()` 제로-홉 직접 전달(`adapterLock`, `AtomicBoolean blinkScheduled`) | 메인 Looper 큐 대기 및 프레임 지연 제거 |
| **S9 HUD** | 이중 `postInvalidateOnAnimation()` 제거 | 불필요한 중복 드로우 패스 차단 |
| **S9 HUD** | 컨트롤 바 숨김(주행) 중 5초 `su` 가젯 폴링 중단 | 백그라운드 root 셸 부하·지터 제거 |
| **S9 HUD** | `HudPrefs` `@Volatile` 메모리 캐시 + 레거시 네트워크 설정 키 제거 | 프레임/수신 경로 디스크 I/O 제거 |
| **S9 HUD** | `UsbFrameCodec` 256-엔트리 CRC16 테이블 + `UsbAccessoryLink` 중복 `BufferedInputStream(16KB)` 제거 | 스트림 복사 및 디코딩 CPU 절감 |
| **S9 HUD** | `HudColorPalette` 커스텀 야간 팔레트 캐싱 + `HudRenderers` 프레임당 객체 할당 제거 + Kotlin 경고 0건 | 60fps 렌더링 시 GC 스파이크 방지 |

---

## 5. Part 4. 절대 안전 원칙 & 향후 로드맵

### 절대 안전 원칙
1. **무선 AA / CarPlay 무간섭**: HUD 전송에는 TCP/UDP/RNDIS 및 AOA(`18d1:2d00~2d05`)를 절대 사용하지 않습니다.
2. **내장 모뎀 보호**: 캐스퍼 EV 내장 텔레매틱스 모뎀(`0x1D74`)은 블랙리스트로 하드 차단하여 송신하지 않습니다.
3. **S9 순정 복구 보장**: USB ConfigFS/가젯 전환은 수동/런타임 전용이며, 부팅 스크립트에 절대 넣지 않아 재부팅 시 순정 USB/ADB로 100% 복구됩니다.
4. **후방카메라 최우선**: 후진 기어(`R`) / 후방카메라 활성 시 오버레이 독 숨김 및 무선 AA 자동 화면 열림을 즉시 차단합니다.
5. **순정 오디오 안전**: EQ 기능은 `/system` 쓰기 및 `mediaserver` 재시작 없이 동작하며, `Gen5W-EQ-Engine`과 안전하게 공존합니다.
6. **보류 영역 보호**: `CameraLabActivity.java` 등 카메라 연구 코드는 임의로 수정하지 않습니다.

### 향후 로드맵
- **비루팅 일반 스마트폰 HUD 지원 (검토안)**: Gen5W에 외장 **USB-to-BLE 브리지(ESP32-C3 / S3 등)**를 연결해 메인폰 무선 AA와 별개로 비루팅 스마트폰에서도 HUD 데이터를 수신하는 확장 아키텍처
- **오프라인 도로명/행정동 매칭**: `LocationInfoProvider` 인터페이스에 S9 로컬 경량 SQLite(OSM / 행정동 경계) + GPS 매칭 모듈 연동
