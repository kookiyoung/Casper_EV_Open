# Casper EV Open 1.0 (GNU AGPL-3.0)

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
- `out/Casper-EV-Open-1.0/` 및 `out/Casper-EV-Open-1.0.zip` (USB 배포 번들 + `SHA256SUMS.txt`)

> 서명 키는 최초 빌드 시 `keys/` 폴더에 로컬 개발용 키로 자동 생성되며 `.gitignore`에 의해 Git에 커밋되지 않습니다.

## 사용자 매뉴얼

각 탭별 화면 구성과 상세 기능 설명은 [사용자 매뉴얼 (`docs/USER_MANUAL.md`)](docs/USER_MANUAL.md)에서 확인할 수 있습니다.

## 라이선스 및 출처

- **Casper EV Open 1.0**: GNU AGPL-3.0 (`LICENSE` 전문 및 `LICENSE.txt` 참조) — 비공식 오픈소스 프로젝트
- **참고 및 기반**: 본 프로젝트는 `CS EV-Link 1.4` (GNU AGPL-3.0)의 패키지 구조와 UX 형태를 참고하여 재구성하고, 캐스퍼 일렉트릭 실차 검증 및 자체 기능(주행 로그, 테마, 앰비언트 연동 등)을 더해 독립적으로 발전시킨 비공식 오픈소스 프로젝트입니다(원 배포자와 무관).
- **Danpung (단풍) 참고**: 좌측 고정 오버레이 독 및 무선 Android Auto 전환 UX 설계 과정에서 [WSLE816/Danpung](https://github.com/WSLE816/Danpung) (`v0.9.9-r5`)의 아키텍처 패턴을 참고했습니다.
- **HMG-API 1.1.0 & hmgapi-wireless-cp-aa**: GNU AGPL-3.0 (외부 공개 업스트림 프로젝트)
- **BusyBox 1.36.1**: GNU GPL-2.0 (`vendor/busybox-LICENSE.txt`)
- **SmartTube 32.99**: `org.smarttube.stable`, GNU GPL-3.0 ([yuliskov/SmartTube](https://github.com/yuliskov/SmartTube))
