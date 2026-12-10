# 현재 프로젝트 상태 (STATE)

마지막 갱신: 2026-12-10 20:00 KST. 이 파일은 스냅샷이며 매 세션 최신 HEAD/manifest를 다시 확인한다.

## 최신 확인된 배포

- 내부 개발: V12.9.5 / Navigation V10.5 (미니플레이어 화면 밖 stale 프레임 수정 + NAV_DIAG 유지).
- Stable 3.0.89, 공식 v2.5.0, 소스 커밋 `312e3495821415761d48e26e7e82ce4a8ee1ac1e`, upstream `26846266c8c5f747507cddb92fc3965bb02e4d0c`.
- Prerelease 3.0.90-dev.1, 공식 v2.6.0-dev.9, 소스 커밋 `2edbbe760a631423a9fa216c4fad4e42c1bf80e5`, upstream `3cbceb6bf190a5ce0a562f0185d26e6fb19f385c`.
- 확인 근거: Actions #89/#90 성공, 양쪽 manifest와 Release(v3.0.89, v3.0.90-dev.1) 확인, 공개키 동일. APK 패치, 실기기, 성능 실측은 미수행.

## 진행 중인 작업

- 미니플레이어 후 하단바가 어둡고 불투명해지는 문제: V12.9.4 NAV_DIAG로 원인 특정(바가 화면 밖일 때 그린 프레임이 빈 bounds native 배경을 기록, 이후 translation만으로 올라와 유지). V12.9.5에서 수정. 실기기 재검증 대기.
- 다음: V12.9.5 설치 후 미니플레이어 5회 이상 반복, `logcat -d -v threadtime -s LiquidGlassNavigation | grep NAV_DIAG` 확보. 정상 확인 시 NAV_DIAG 정리 여부를 사용자와 결정.
- 별개 관찰: Shorts 화면은 upstream 설계상 dark-player 스타일로 렌더러 미호출(불투명 바). 요청 시 과제.
- Shorts V12.9.3은 유지. 모든 레이아웃 및 재활용, 성능은 미검증.
- 향후 선택 과제: 메뉴 광학 표현, Shorts 상단 버튼, 진단 정리, 회귀/성능 테스트. 사용자 요청 우선.

## 필수 보존 사항

V7.4 PivotBar 전체 clip, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색 및 fallback, V11.2 맑은 메뉴, V11.2.1 커스텀 업데이트, 개별 상단 버튼, Shorts 하트/38dp 목표 및 Litho 보정, 세 독립 기본 선택 패치, 전체 공식 패치, 기존 signer 및 Manager manifest 자동 배포. 영상 SurfaceView/TextureView 캡처 금지.

자세한 규칙은 [CLAUDE.md](../CLAUDE.md), 이력은 [2026-12-10.md](2026-12-10.md), 테스트는 [TESTING.md](../liquid-glass/TESTING.md).
