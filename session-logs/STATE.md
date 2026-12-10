# 현재 프로젝트 상태 (STATE)

마지막 갱신: 2026-12-10 21:03 KST. 이 파일은 스냅샷이며 매 세션 최신 HEAD/manifest를 다시 확인한다. 새 세션은 CLAUDE.md 0장(빠른 시작)부터 따른다.

## 최신 확인된 배포

- 내부 개발: V12.9.8 (SHORTS_DIAG 제거) / Navigation V10.6 (미니플레이어 휴식 위치 샘플링 + V10.5 stale redraw). 진단 로그 없음.
- Stable 3.0.95, 공식 v2.5.0, 소스 커밋 `cba8724bf6e9b147580ea74b4dec738451b16f92`, upstream `26846266c8c5f747507cddb92fc3965bb02e4d0c`.
- Prerelease 3.0.96-dev.1, 공식 v2.6.0-dev.9, 소스 커밋 `fc02b313c125b0e8292448895c0311c611b56608`, upstream `3cbceb6bf190a5ce0a562f0185d26e6fb19f385c`.
- 확인 근거: Actions #95/#96 성공, 양쪽 manifest와 Release 확인, 공개키 동일. APK 패치, 실기기, 성능 실측은 미수행.

## 진행 중인 작업

- 미니플레이어 하단바 어두움 문제: V12.9.7로 해결(실기기 로그 reportedY=2340/restY=2160 + 스크린샷). 밝은 배경/스크롤/회전/다른 기기는 미검증, 보고 시 재조사.
- V12.9.8 실기기 확인 대기: Shorts 원형 버튼 동일 여부, 진단 로그 부재.
- 별개 관찰: Shorts 화면은 upstream 설계상 dark-player 스타일로 렌더러 미호출(불투명 바). 요청 시 과제.
- Shorts V12.9.3 레이아웃 유지. 모든 레이아웃 및 재활용, 성능은 미검증.
- 향후 선택 과제: Shorts 화면 하단바 유리, 메뉴 광학 표현, Shorts 상단 버튼, 회귀/성능 테스트. 사용자 요청 우선.

## 필수 보존 사항

V7.4 PivotBar 전체 clip, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색 및 fallback, V10.5 stale redraw, V10.6 휴식 위치 샘플링, V11.2 맑은 메뉴, V11.2.1 커스텀 업데이트, 개별 상단 버튼, Shorts 하트/38dp 목표 및 Litho 보정, 세 독립 기본 선택 패치, 전체 공식 패치, 기존 signer 및 Manager manifest 자동 배포. 영상 SurfaceView/TextureView 캡처 금지.

자세한 규칙은 [CLAUDE.md](../CLAUDE.md), 이력은 [2026-12-10.md](2026-12-10.md), 테스트는 [TESTING.md](../liquid-glass/TESTING.md).
