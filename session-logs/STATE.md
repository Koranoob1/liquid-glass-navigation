# 현재 프로젝트 상태 (STATE)

마지막 갱신: 2026-12-10 20:55 KST. 이 파일은 스냅샷이며 매 세션 최신 HEAD/manifest를 다시 확인한다.

## 최신 확인된 배포

- 내부 개발: V12.9.7 / Navigation V10.6 (미니플레이어 중 PivotBar 보고 위치 어긋남 보정, V10.5 stale redraw 유지, NAV_DIAG 없음).
- Stable 3.0.93, 공식 v2.5.0, 소스 커밋 `3203c0b0e6db7dcae0a09076e7977588bce2e067`, upstream `26846266c8c5f747507cddb92fc3965bb02e4d0c`.
- Prerelease 3.0.94-dev.1, 공식 v2.6.0-dev.9, 소스 커밋 `cd143df868f058de7c045a208dce589345a1612b`, upstream `3cbceb6bf190a5ce0a562f0185d26e6fb19f385c`.
- 확인 근거: Actions #93/#94 성공, 양쪽 manifest와 Release 확인, 공개키 동일. APK 패치, 실기기, 성능 실측은 미수행.

## 진행 중인 작업

- 미니플레이어 하단바 어두움 문제: V12.9.7로 해결(실기기 로그 reportedY=2340/restY=2160 + 스크린샷에서 캡슐 내용이 뒤 콘텐츠와 위치 일치). 밝은 배경/스크롤/회전/다른 기기는 미검증, 보고 시 재조사.
- CLAUDE.md 6장(현재 작업)이 V12.9.4 기준으로 오래됨. 갱신은 사용자 결정.
- SHORTS_DIAG(최대 6회) 정리 여부는 별도 결정.
- 별개 관찰: Shorts 화면은 upstream 설계상 dark-player 스타일로 렌더러 미호출(불투명 바). 요청 시 과제.
- Shorts V12.9.3은 유지. 모든 레이아웃 및 재활용, 성능은 미검증.
- 향후 선택 과제: 메뉴 광학 표현, Shorts 상단 버튼, 진단 정리, 회귀/성능 테스트. 사용자 요청 우선.

## 필수 보존 사항

V7.4 PivotBar 전체 clip, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색 및 fallback, V11.2 맑은 메뉴, V11.2.1 커스텀 업데이트, 개별 상단 버튼, Shorts 하트/38dp 목표 및 Litho 보정, 세 독립 기본 선택 패치, 전체 공식 패치, 기존 signer 및 Manager manifest 자동 배포. 영상 SurfaceView/TextureView 캡처 금지.

자세한 규칙은 [CLAUDE.md](../CLAUDE.md), 이력은 [2026-12-10.md](2026-12-10.md), 테스트는 [TESTING.md](../liquid-glass/TESTING.md).
