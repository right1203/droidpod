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

## 빌드

태그를 밀면 Release 워크플로우가 APK를 만듭니다.

```bash
git tag v0.7.1-fold4.1 && git push origin v0.7.1-fold4.1
```

결과물: `droidpod-v0.7.1-fold4.1-debug.apk` (릴리스 키를 설정하지 않으면 디버그 서명).
