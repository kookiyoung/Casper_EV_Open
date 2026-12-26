# Gen5W `CasperEVOpen` 외부 디자인 테마 설계 및 납품 명세서

> **목적**: 크리스마스 테마(`fun_xmas`)를 제외한 모든 콕핏 테마를 외부(Figma · Photoshop · 3D 렌더 · AI 이미지 생성 등)에서 제작한 하이엔드 디자인(이미지 + 컬러 토큰)으로 손실 없이 교체·확장하기 위한 설계 명세서입니다.
> 본 문서의 `theme.json` 스키마는 앱 내 [`ExternalThemeManager.java`](../app/src/casper/ev/open/app/ExternalThemeManager.java) 파서와 **1:1로 일치**합니다.

---

## 1. Gen5W 테마 렌더링 아키텍처 (4계층 레이어)

```mermaid
flowchart TB
    L1["Layer 1: 페이지별 배경 아트워크 (C0059o2.java)\n0..10.jpg (RGB_565 캐시 + 센터 크롭 + 가독성 비네팅)"]
    L2["Layer 2: 앰비언트 광택 / 파티클 (AmbientSparkleView.java)\n~14fps 저부하 미세 광택(sheen) / 입자(particles) / OFF(none)"]
    L3["Layer 3: UI 레이아웃 & 반투명 글래스 카드 (M0.java)\n13종 컬러 토큰 · 카드 배경/테두리 알파 · 모서리 R · 레이아웃(cards/tiles/split)"]
    L4["Layer 4: 아이콘 & 차량 그래픽 (z2.java / assets/*.png)\n벡터 아이콘 선 스타일(0~3) · 차량/배터리/캐빈 오버레이"]

    L1 --> L2 --> L3 --> L4
```

- **크리스마스 테마(`fun_xmas`) 보호**: `fun_xmas`와 `app/assets/xmas_0..8.jpg`는 코드 레벨에서 외부 오버라이드가 차단되어 있으며 그대로 보존됩니다.
- **테마 개수 자유 확장**: 기존 5개 일반 슬롯(`lux_bmw`, `lux_mbux`, `lux_porsche`, `lux_audi`, `lux_lounge`)을 덮어써 교체할 수도 있고, 새 ID로 폴더를 추가해 **크리스마스(`fun_xmas`) 앞에 자유롭게 증감**할 수도 있습니다.
- **공유 범위**: `VehicleActivity`(우상단 `테마` 버튼)와 `StatusActivity`(런처 테마 선택기)가 `M0`와 `ExternalThemeManager`를 공유하므로 한 번에 반영됩니다.

---

## 2. 디스플레이 규격 & 안전 영역 (Safe Area)

Gen5W 순정 화면은 **1920 × 720 px (8 : 3 초와이드 가로 비율)**입니다.

```text
┌─────────────────────────────────────────────────────────────────────────┐ 0 px
│  [상단 상태바 ~52~64px]  페이지 타이틀 / 경고 / 날씨 / 시계 / [테마]      │
├─────────────────────────────────────────────────────────────────────────┤
│ 26dp │  ┌──────────────────────────┐   ┌───────────────────────┐ │ 26dp │
│      │  │ 좌측·중앙 UI 카드 밀집 구역 │   │  우측 30% 히어로 구역   │ │      │
│      │  │ (배경은 어둡고 차분하게)  │   │ (배경 아트가 가장 잘    │ │      │
│      │  └──────────────────────────┘   │  드러나는 포인트 존)   │ │      │
│      │                                 └───────────────────────┘ │      │
├─────────────────────────────────────────────────────────────────────────┤ 648~666 px
│  [하단 탭바 54/62/72dp] 홈·주행·차량·요약·무드·EQ·EV·충전·차박·배터리·로그·설정·닫기 │ 720 px
└─────────────────────────────────────────────────────────────────────────┘
```

| 영역 | 치수 / 비율 | 디자인 시 유의사항 |
| :--- | :--- | :--- |
| **마스터 캔버스** | **`1920 × 720 px`** (8:3) | 반드시 8:3 가로 비율로 작업 (센터 크롭 적용으로 잘림 방지) |
| **상단 헤더 바** | 상단 약 **7~9%** (`~52–64 px`) | 흰색/밝은 텍스트 가독성을 위해 상단 가장자리는 어둡게 처리 |
| **좌·우 외곽 패딩** | 각 `26 dp` (약 1.5%) | UI 카드가 화면 끝에 닿지 않고 배경이 테두리로 비침 |
| **하단 탭바** | `cards`: `54 dp` / `split`: `62 dp` / `tiles`: `72 dp` | 하단 가장자리는 깊은 다크 톤으로 자연스럽게 페이드 처리 |
| **중앙 콘텐츠 영역** | 세로 약 **81~85%** | 반투명 카드(`alpha 60~80%`)가 얹히므로 고대비 패턴/복잡한 선 지양 |
| **히어로 포커스 존** | 화면 **우측 30%** 또는 외곽 빛번짐 | 시각 포인트 오브젝트는 **우측 또는 카드 사이 여백**에 배치 권장 |

---

## 3. 페이지별 매핑표 (`0` ~ `10`, 총 11개 콘텐츠 탭)

| 인덱스 | 탭 이름 (`q7`) | 상단 타이틀 (`t7`) | 그룹명 (`grouped`) | UI 밀도 & 배경 연출 추천 포인트 |
| :---: | :--- | :--- | :---: | :--- |
| **`0`** | **홈** | *(없음 — 브랜드/시계)* | `home` | **메인 시그니처 페이지.** 테마의 소재감·라이팅·브랜드 무드가 가장 잘 드러나는 대표 컷 |
| **`1`** | **주행 정보** | 주행 정보 | `drive` | 속도·전비·파워 흐름 → 수평 속도감/라이트 블레이드 |
| **`2`** | **차량 · 편의** | 차량 · 편의 | `drive` | 도어·타이어·시트·공조 카드 다수 → 정돈된 가죽/건축 텍스처 |
| **`3`** | **주행 요약** | 주행 요약 | `drive` | 트립 통계·그래프 → 정갈한 다크 대시보드 톤 |
| **`4`** | **앰비언트** | 앰비언트 | `mood` | 실내 무드등 컨트롤 + 캐빈 그래픽 → 은은한 간접 조명 |
| **`5`** | **EQ** | 이퀄라이저 · 사운드 엔진 | `mood` | 5밴드 EQ·사운드 스테이지 → 스피커 그릴/어쿠스틱 웨이브 |
| **`6`** | **EV 설정** | EV 설정 | `ev` | 회생제동·주행 모드 옵션 → 미니멀 하이테크/클린 서피스 |
| **`7`** | **충전 모드** | 충전 모드 | `ev` | DC/AC 목표 충전량·케이블 잠금 → 에너지 플로우/광채 포인트 |
| **`8`** | **유틸리티(차박)** | 휴식 · 차박 · 유틸리티 모드 | `mood` | 차박/휴식 화면 → 가장 감성적인 라운지/야경 무드 |
| **`9`** | **배터리** | 고전압 배터리 | `ev` | `casper_battery.png` + 온도/셀 → 다크 엔지니어링 메탈 |
| **`10`** | **드라이빙 로그** | 드라이빙 로그 | `drive` | 텍스트 리스트 밀집 → 가장 어둡고 노이즈 없는 저대비 배경 |

### 3가지 이미지 모드 (`background.mode`)
1. **`"per_page"`** (기본, 풀 11장): `0.jpg` ~ `10.jpg` (누락된 페이지는 `<group>.jpg` → `0.jpg` 순서로 자동 폴백)
2. **`"grouped"`** (핵심 4장): `home.jpg` (`0`), `drive.jpg` (`1,2,3,10`), `mood.jpg` (`4,5,8`), `ev.jpg` (`6,7,9`) — 개별 `<page>.jpg`가 있으면 우선 사용
3. **`"single"`** (단일 마스터 1장): `0.jpg` (또는 `<id>_0.jpg`, `bg.jpg`)

---

## 4. 앱 내장 레이아웃 · 아이콘 · 앰비언트 옵션

| 필드 | 허용 값 | 설명 |
| :--- | :--- | :--- |
| **`layoutMode`** | `"cards"` *(기본)* / `"tiles"` / `"split"` | `cards`: 하단 `54dp` 얇은 탭바 + 유리 카드 / `tiles`: `72dp` 큰 탭바 + 타일 분할 / `split`: 상단 배지 + 좌우 분할 |
| **`iconStyle`** | `0` / `1` / `2` / `3` | `0`: Thin Line (`0.70×`) / `1`: Duotone Fill / `2`: Sharp Geometric (`1.12×`) / `3`: Bold Solid (`1.45×`) |
| **`sparkleMode`** | `"sheen"` *(기본)* / `"particles"` / `"none"` | `sheen`: 은은한 2색 빛 번짐 / `particles`: 부유하는 미세 보케·별빛(눈 제외) / `none`: 완전 정적(CPU 부하 0) |
| **`fontRegular`** | `"sans-serif-light"` *(기본)*, `"sans-serif"` | Android 4.4.2 내장 폴백 폰트 |
| **`fontBold`** | `"sans-serif-medium"` *(기본)*, `"sans-serif"` | Android 4.4.2 내장 폴백 폰트 |
| **`typography.fontRegularFile`** | `"font_regular.ttf"` *(선택)* | 테마 폴더 내 정적 TTF (경로 탐색 문자 `/`, `\`, `..` 금지; KitKat 호환 위해 Variable Font 금지) |
| **`typography.fontBoldFile`** | `"font_bold.ttf"` *(선택)* | 볼드/강조용 정적 TTF |
| **`typography.fontDisplayFile`** | `"font_display.ttf"` *(선택)* | 대형 숫자/KPI(`>= 26sp`) 전용 정적 TTF (미지정 시 `fontRegularFile` 사용) |
| **`typography.fontScale`** | `0.85` ~ `1.18` *(기본 `1.0`)* | 본문/탭/칩 폰트 크기 배율 |
| **`typography.kpiScale`** | `0.85` ~ `1.24` *(기본 `1.0`)* | 대형 KPI 숫자(`>= 26sp`) 크기 배율 |

---

## 5. Gen5W API 19 에셋 제작 & 최적화 기준

Gen5W 헤드유닛(Android 4.4.2 / API 19)은 RAM과 APK 용량 여유를 고려해 `ExternalThemeManager`가 **2패스 `inSampleSize` 다운샘플링 + `RGB_565` 디코딩(`inDither=true`)**으로 로드합니다.

| 항목 | 권장 스펙 | 비고 |
| :--- | :--- | :--- |
| **작업 마스터 해상도** | **`1920 × 720 px`** (8:3) | Figma / Photoshop / AI 생성 시 8:3 유지 |
| **앱 탑재 최종 해상도** | **`1280 × 480 px`** (고선명) 또는 **`960 × 360 px`** (초경량, 기존 `xmas_*.jpg` 규격) | `1920×720` 그대로 넣어도 안전하게 다운샘플링됨 |
| **파일 포맷** | **Baseline JPEG (`.jpg`), sRGB** (Progressive OFF) | 품질 **82~85%**, 장당 **50~130 KB** (11장 풀세트 약 0.8~1.3 MB) |
| **명도 / 가독성 (필수)** | 전체 평균 명도 **L < 22%** | 좌측·중앙 카드 뒤와 상·하단 바 영역에 밝은 흰색 오브젝트 금지 |
| **밴딩 방지 (`RGB_565`)** | 어두운 그라데이션에 **1~2% 미세 필름 그레인(Noise)** 추가 권장 | 16비트 변환 시 계단 현상 예방 |
| **차량 오버레이 PNG (선택)** | `car_top_xray.png` (`300×504`), `cabin_base.png` (`640×323`), `casper_battery.png` (`972×676`) | 투명 RGBA PNG (필수 아님) |

---

## 6. 크리스마스 제외 5개 슬롯 리뉴얼 제안 (S9 HUD 팔레트 연동)

| 슬롯 | 기존 ID (또는 신규) | 제안 컨셉명 | 핵심 소재 & 컬러 무드 | 추천 레이아웃 / 아이콘 |
| :---: | :--- | :--- | :--- | :--- |
| **1** | `lux_bmw` | **Hermès Feu & Atelier** | 딥 에스프레소 가죽/스웨이드 + 에르메스 오렌지(`#F3472B`) & 샴페인 골드 | `cards` / Thin (`0`) |
| **2** | `lux_mbux` | **Tiffany & Obsidian Glass** | 옵시디언 스모크 크리스탈 + 티파니 아쿠아(`#66F7E8`) & 퓨어 화이트 | `cards` / Duotone (`1`) |
| **3** | `lux_porsche` | **BMW Valencia Sport** | 포지드 카본·브러시드 티타늄 + 발렌시아 오렌지(`#FF5E1A`) | `tiles` / Bold (`3`) |
| **4** | `lux_audi` | **Rolex Emerald & Gold** | 브리티시 다크 그린/선버스트 + 롤렉스 에메랄드(`#2CFF9A`) & 골드(`#F6C567`) | `split` / Sharp (`2`) |
| **5** | `lux_lounge` | **Cartier Crimson Lounge** | 딥 버건디 벨벳·로즈골드 + 까르띠에 크림슨(`#E82E4A`) & 로즈골드(`#F5BC70`) | `cards` / Thin (`0`) |
| *(유지)* | `fun_xmas` | **크리스마스 (보호됨)** | 기존 `xmas_0..8.jpg` 그대로 보존 | `cards` / Duotone (`1`) |

---

## 7. 폴더 구조 & `theme.json` 표준 템플릿

### 7-1. 폴더 구조
```text
themes_handoff/
├── lux_bmw/
│   ├── theme.json          # 컬러·카드·레이아웃·타이포그래피·배경 메타데이터 (필수)
│   ├── preview.jpg         # (선택) 실제 브랜드 폰트·배율이 반영된 HUD 시안 이미지
│   ├── font_regular.ttf    # (선택) 본문용 정적 TTF (Android 4.4.2 호환)
│   ├── font_bold.ttf       # (선택) 강조용 정적 TTF
│   ├── font_display.ttf    # (선택) 대형 숫자/KPI용 정적 TTF
│   ├── 0.jpg               # 홈 (또는 <id>_0.jpg, bg.jpg, 0.png)
│   ├── 1.jpg ... 10.jpg    # per_page 모드용 페이지 이미지
│   └── (또는 home.jpg / drive.jpg / mood.jpg / ev.jpg  # grouped 모드용)
└── lux_mbux/
    ├── theme.json
    └── 0.jpg ...
```

### 7-2. `theme.json` 전체 스키마 (`ExternalThemeManager.java` 1:1 매핑)

> 모든 컬러 값은 **`#AARRGGBB`**, **`#RRGGBB`**, **`0xAARRGGBB`** 또는 ARGB 정수 형식을 지원합니다.
> `sparkleAccentA` / `sparkleAccentB`에 불투명 6자리(`#RRGGBB`)를 입력하면 자동으로 은은한 광택 알파(`0x2A` / `0x1E`)가 적용됩니다.
> 생략된 키는 안전한 다크 옵시디언 기본값으로 자동 채워집니다.

```json
{
  "id": "hermes_atelier",
  "name": "Atelier Hermès (Feu)",
  "desc": "딥 에스프레소 레더, 에르메스 오렌지 & 샴페인 골드 글래스",
  "swatch": "#FFF3472B",

  "layoutMode": "cards",
  "iconStyle": 0,
  "fontRegular": "sans-serif-light",
  "fontBold": "sans-serif-medium",

  "typography": {
    "family": "Cormorant Garamond",
    "fontRegularFile": "font_regular.ttf",
    "fontBoldFile": "font_bold.ttf",
    "fontDisplayFile": "font_display.ttf",
    "fontScale": 1.05,
    "kpiScale": 1.14,
    "koreanStyle": "serif"
  },

  "background": {
    "mode": "per_page",
    "fallbackGradient": ["#FF140E0C", "#FF1E1410", "#FF0C0806"],
    "vignetteAlpha": 0.35,
    "sparkleMode": "sheen",
    "sparkleAccentA": "#FFF3472B",
    "sparkleAccentB": "#FFF6C567"
  },

  "card": {
    "fillTop": "#B81B120E",
    "fillBottom": "#C8110B09",
    "fillActive": "#D8281912",
    "borderHighlight": "#66F6C567",
    "cornerRadiusDp": 18,
    "navBarBg": "#CC120C0A",
    "navTabActiveBg": "#38F3472B",
    "navTabBorder": "#55F6C567",
    "divider": "#26F6C567",
    "gaugeTrack": "#28FFFFFF"
  },

  "palette": {
    "bgFallback": "#FF120C0A",
    "cardBg": "#B81A110D",
    "textPrimary": "#FFFAF6F2",
    "textSecondary": "#FFC9B8AA",
    "textMuted": "#FF8C7A6E",
    "border": "#33F6C567",
    "chipBg": "#24FFFFFF",
    "borderHi": "#99F3472B",
    "chipBgHi": "#3AF3472B",
    "okGreen": "#FF2CFF9A",
    "accent": "#FFF3472B",
    "warnAmber": "#FFF6C567",
    "dangerRed": "#FFE8364F"
  }
}
```

---

## 8. 실차 배포 및 테스트 방법 (2가지 워크플로우)

### 방법 A. APK 재빌드 없는 즉시 미리보기 (`/sdcard/CasperThemes/`)
1. Gen5W 내장 저장소의 **`/sdcard/CasperThemes/<theme_id>/`** 경로에 `theme.json`과 JPG 파일들을 복사합니다.
   - *이미지 빠른 테스트*: `theme.json` 없이 `/sdcard/CasperThemes/lux_bmw/0.jpg`~`10.jpg`만 넣어도 기존 `lux_bmw` 컬러 토큰 위에 이미지만 즉시 덮어씌워집니다.
2. `CasperEVOpen`의 **`테마` 선택 창**을 열 때마다 자동으로 `/sdcard/CasperThemes/`를 다시 스캔합니다. (외부 팩은 설명 앞에 `[SD] ` 배지가 표시됩니다.)
3. 원하는 테마를 선택하면 즉시 반영되며, **이미 선택된 SD 테마를 다시 눌러도 수정된 `theme.json` / JPG가 즉시 리로드**됩니다.
4. `fun_xmas` ID 폴더는 보안상 자동 무시됩니다.

### 방법 B. 정식 APK 내장 (`app/assets/themes/`)
1. 검증이 끝난 테마 폴더를 **`app/assets/themes/<theme_id>/`**에 복사합니다.
2. `python scripts/build-all.py`로 APK를 빌드하면 자동 포함됩니다.
3. 동일한 ID가 `/sdcard/CasperThemes/<theme_id>/`에도 있으면 SD 카드 버전이 우선 적용되므로, 출시 후에도 차량에서 손쉽게 커스터마이징할 수 있습니다.
