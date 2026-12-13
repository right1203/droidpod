# 이 포크에 대해

`HyunSeob/droidpod`(MIT)를 갤럭시 Z 폴드 4 · 한국 환경에 맞춰 쓴 사본입니다.
원본과 다른 점만 적습니다.

## 바뀐 것

- **Sensitive App Guard에 한국 앱 추가** (`android-app/src/me/hyunseob/droidpod/SensitiveApps.java`)
  - 거래소: 업비트 · 빗썸 · 코인원 · 고팍스
  - 간편결제: 네이버페이 · PAYCO · 뱅크페이
  - 카드: 삼성카드(레거시) · 모니모 · 현대카드 · 롯데카드 · 하나카드 · 우리카드 · 신한 SOL페이 · 페이북/ISP
  - 증권: 키움 · 한국투자 · 삼성증권 · 미래에셋 · NH나무
  - 본인인증·공공: PASS(SKT/KT/LGU+) · 삼성패스 · 모바일신분증 · 정부24
  - 패키지명은 각 앱의 Google Play 등록 정보로 확인했습니다. 스토어에서 내려간 앱(삼성카드 구버전, 고팍스)은 기존 설치자를 위해 남겼습니다.
  - HOME 앱(카카오톡, NAVER 앱 자체)은 차단하지 않습니다.
- **폴더블 좌표 가드** (`PhoneAccessibilityService.java`)
  - `phone_screenshot` 좌표(`coord_space: "screenshot"`)로 누를 때, 캡처 후 화면 크기가 바뀌었으면(접힘/펼침/회전) `screen_changed`로 거부하고 새 스크린샷을 요구합니다. 이전에는 이전 화면의 배율로 계산해 다른 곳을 누를 수 있었습니다.
- **버전 `0.7.1-fold4.1`** (versionCode 8) — Manifest, `tsfunnel/mcp.go`, 계약 JSON, 테스트 기대값, 문서 User-Agent까지 함께 맞췄습니다.
- 가드 목록 테스트 추가 (`android-app/test/.../SensitiveAppsTest.java`)

## 0.7.1-fold4.2 (후보)

- 액세스 토큰 24시간. 정상 갱신 시 90일 미사용 만료 시각을 계속 연장하므로 7일마다 다시 페어링하지 않습니다. 명시적 제어 동의 이전 버전의 토큰은 무효화합니다.
- OAuth 기본값은 읽기 전용입니다. 조작은 명시적으로 요청해야 하고, 지원하지 않는 권한은 거부합니다.
- 캡처 전후 화면 검사를 추가했습니다. 이미지 좌표 입력에는 해당 이미지의 `screenshot_id`가 필요하며, 30초가 지나거나 화면·창이 달라지면 입력을 거부합니다.
- NH올원뱅크와 NH투자증권 N2를 차단 목록에 추가했습니다.
- Tailnet Only가 강제됩니다. 공개 Funnel을 열지 않으며, 이전 설치에서 남은 Funnel 권한은 사설 HTTPS 연결 전에 제거합니다.

## 0.7.1-fold4.3 (후보)

- 스크린샷 좌표 검사는 DroidPod 자체의 식별된 터치 불가 표시창 이벤트만 제외합니다. 불명확한 이벤트, 화면 회전·크기·창·노드 위치 변화, 만료된 스크린샷은 계속 거부합니다.
- 이미지 좌표 탭은 표시 커서의 이동 애니메이션을 기다리지 않습니다. 실제 입력 직전 화면 검사 및 조작 표시와 눌림 효과는 유지합니다.

## 빌드

태그를 밀면 Release 워크플로우가 APK를 만듭니다.

```bash
git tag v0.7.1-fold4.3 && git push origin v0.7.1-fold4.3
```

결과물: `droidpod-v0.7.1-fold4.3.apk`. 정식 태그 빌드에는 릴리스 서명 키가 필요합니다.
