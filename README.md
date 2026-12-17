# Casper EV Open 1.4 — Reconstructed Source Project (GNU AGPL-3.0)

`Casper-EV-Open-1.0` 배포본(GNU AGPL-3.0)의 모든 바이너리(`CasperEVOpen.apk`, `casper-ev-open-vehicle.zip`, `wireless-carplay-aa.zip`)와 셸 스크립트·USB 인스톨러를 소스 코드 수준으로 재구성하여, 로컬 PC(Windows/Linux/macOS)에서 100% 재빌드·서명·검증할 수 있도록 구성한 프로젝트입니다.

## 프로젝트 구조

```
Casper-EV-Open/
├── app/                     # CasperEVOpen.apk 소스 (211 Java 파일 + AndroidManifest.xml + assets/)
├── vehicle-mod/             # casper-ev-open-vehicle.zip HMG-API 모드 소스 (96 Java 파일 + mod.json)
├── wireless-mod/            # wireless-carplay-aa.zip HMG-API 모드 소스 (14 Java 파일 + patches/recipes/files/stubs)
├── pkg/casper.ev.open/           # NEMESIS 패키지 셸 스크립트 (bin/lib/svc/scripts/NEMESIS.data)
├── usb-installer/           # USB 자동 설치 부트스트랩 (NEMESIS.sh, NEMESIS.data, README.txt, LICENSE.txt)
├── sdk/hmgapi/              # HMG-API 1.1.0 Java 런타임 및 서명/검증 엔진 (AGPL-3.0)
├── vendor/                  # 업스트림 바이너리 (hmgapi.zip, busybox 1.36.1)
├── scripts/
│   ├── build-all.py         # 전체 컴파일·DEX·서명·NEMESIS/USB 번들 패키징
│   └── run-emulator-sim.py  # Android 에뮬레이터(1920x720) 설치·실행·스크린샷 검증
└── Start-CSEVLink-Emulator.bat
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
- `out/wireless-carplay-aa.zip` (HMG-API 서명 완료)
- `out/casper-ev-open-vehicle.zip` (HMG-API 서명 완료)
- `out/CasperEVOpen.apk` (Android 4.4.2 / API 19, KitKat v1 JAR 서명 완료)
- `out/casper.ev.open.zip` (NEMESIS 패키지, POSIX 권한 및 LF 줄바꿈 보장)
- `out/Casper-EV-Open-1.0/` 및 `out/Casper-EV-Open-1.0.zip` (USB 배포 번들 + `SHA256SUMS.txt`)

> 서명 키는 최초 빌드 시 `keys/` 폴더에 로컬 개발용 키로 자동 생성되며 `.gitignore`에 의해 Git에 커밋되지 않습니다.

## 에뮬레이터 테스트

`Start-CSEVLink-Emulator.bat`를 실행하거나, 에뮬레이터(`CasperEV_Gen5W`, 1920×720)가 켜진 상태에서 아래 명령을 실행합니다.

```bash
python scripts/run-emulator-sim.py
```

## 라이선스 및 출처

- **Casper EV Open 1.4**: GNU AGPL-3.0 (`LICENSE.txt` 참조)
- **HMG-API 1.1.0 & hmgapi-wireless-cp-aa**: GNU AGPL-3.0
- **BusyBox 1.36.1**: GNU GPL-2.0 (`vendor/busybox-LICENSE.txt`)
