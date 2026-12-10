# 현재 프로젝트 상태 (STATE)

마지막 초기 기록: 2026-12-10 19:50 KST. 이 파일은 스냅샷이며 매 세션 최신 HEAD/manifest를 다시 확인한다.

## 최신 확인된 배포

- 내부 개발: V12.9.4 / Navigation V10.4 (미니플레이어 진단).
- Stable 3.0.87, 공식 v2.5.0, 소스 커밋 `e980a1341f67563088d4791193c7fd207eddbc7b`, upstream `26846266c8c5f747507cddb92fc3965bb02e4d0c`.
- Prerelease 3.0.88-dev.1, 공식 v2.6.0-dev.8, 소스 커밋 `f8d46e7d5be39ef63fc49a534a001629cca82367`, upstream `8e5005326d9c0425ea29bc80978779dee6c46e74`.
- 확인 근거: 두 브랜치의 patches-bundle.json 및 소스 커밋. 배포 manifest 갱신 확인. 이 기록 작성 시 Release 파일 재다운로드/서명 재검증, APK 패치, 성능 실측은 수행하지 않음.

## 진행 중인 작업

- 미니플레이어 전환 후 하단바 배경이 과도하게 불투명해지는 문제. V12.9.4에서 `LiquidGlassRenderer.java`, `apply.py`, `TESTING.md`에 bounded NAV_DIAG를 추가(디자인 변경 없이 진단). 실제 사용자 NAV_DIAG는 아직 이 기록에서 확인하지 못함.
- 다음: 새 배포 APK에서 홈→일반 영상→미니플레이어→홈/탭 이동을 재현하고 `logcat -d -v threadtime -s LiquidGlassNavigation | grep NAV_DIAG`를 확보. raw/native/declined, player 상태, coverage 및 소스 변경을 분석. 픽셀 alpha는 이 로그만으로 확정 불가.
- Shorts V12.9.3은 최신 사용자 스크린샷에서 큰 원/중앙 정렬/텍스트 분리 상당 부분 개선. 별도 요청 없으면 유지. 모든 레이아웃 및 재활용, 성능은 미검증.
- 향후 선택 과제: 메뉴 광학 표현, Shorts 상단 버튼, 진단 정리, 회귀/성능 테스트. 사용자 요청 우선.

## 필수 보존 사항

V7.4 PivotBar 전체 clip, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색 및 fallback, V11.2 맑은 메뉴, V11.2.1 커스텀 업데이트, 개별 상단 버튼, Shorts 하트/38dp 목표 및 Litho 보정, 세 독립 기본 선택 패치, 전체 공식 패치, 기존 signer 및 Manager manifest 자동 배포. 영상 SurfaceView/TextureView 캡처 금지.

자세한 규칙은 [CLAUDE.md](../CLAUDE.md), 이력은 [2026-12-10.md](2026-12-10.md), 테스트는 [TESTING.md](../liquid-glass/TESTING.md).
