# 현재 프로젝트 상태 (STATE)

마지막 갱신: 2026-12-10 22:50 KST. 이 파일은 스냅샷이며 매 세션 최신 HEAD/manifest를 다시 확인한다. 새 세션은 CLAUDE.md 0장(빠른 시작)부터 따른다.

## 최신 확인된 배포

- 내부 개발: V12.10.3 = V12.10(Shorts 화면 하단바 정적 유리 / Navigation V10.7, V10.6 휴식 위치 샘플링) + **임시 진단 SHORTS_DIAG2**(Shorts 이미지 게시물 원 조사용, 원인 확인 후 제거 예정).
- Stable 3.0.103, 공식 v2.5.0, 소스 커밋 `7c9567a411d2b13d2b4e27244ae300650eb6b0da`, upstream `26846266c8c5f747507cddb92fc3965bb02e4d0c`.
- Prerelease 3.0.104-dev.1, 공식 v2.6.0-dev.9, 소스 커밋 `fa1ee49d8da41cf0aabed52f4c43fa48ebf1fc6e`, upstream `3cbceb6bf190a5ce0a562f0185d26e6fb19f385c`.
- 확인 근거: Actions #103/#104 성공, 양쪽 manifest·Release(draft=false, 자산 7개) 확인, 공개키 동일. APK 패치, 실기기, 성능 실측은 미수행.

## 진행 중인 작업

- **다음 작업**: Shorts 이미지 게시물 화면 유리 원 미표시 조사. V12.10.2 로그: n=0은 실행 직후 일시 상태, 이후 일반 영상은 n=5 정상, 게시물 줄은 없음(중복 제거 또는 upstream이 빈 탐색 시 이전 버튼 유지). 후보: (A) 이전 Short의 분리된 버튼 유지 → visibleAlpha 0으로 숨김, (B) 이미지가 원 레이어(overlay index 0) 위에 그려짐, (C) 게시물 버튼 탐색 실패. V12.10.3 진단(`shown=`, `id=`, `z=레이어/호스트`, `cov:` 가림 View)이 3.0.103 / 3.0.104-dev.1에 배포됨. 사용자: 재시작 → 일반 Shorts → 게시물까지 넘김 → 3초 → logcat 대기. 원인 확인·수정 후 SHORTS_DIAG2 제거.
- 세션 기록 훅(`.claude/settings.json`, `session_guard.py`): 이전 세션 후반부터 UserPromptSubmit 동작 확인. 새 세션에서 SessionStart/Stop 동작 확인 필요.
- 미니플레이어 하단바 어두움 문제: V12.9.7로 해결(실기기 로그 reportedY=2340/restY=2160 + 스크린샷). 밝은 배경/스크롤/회전/다른 기기는 미검증, 보고 시 재조사.
- V12.10 실기기: Shorts 게시물·일반 영상 화면에서 정적 유리 캡슐 정상(위 45→중간 8→아래 25). 일반 영상 Shorts 유리 원 4개 정상(V12.9.8 회귀 없음). 이미지 게시물 화면에서만 오른쪽 버튼 유리 원 미표시(원인 미확인, 별도 과제). 남은 확인: ambient on/off, logcat DIAG 부재.
- Shorts 하단바: upstream STYLE_DARK_PLAYER(플레이어가 바 위에서 끝나 바는 검정)라 실제 굴절 불가. V10.7은 캡처/셰이더 없는 세로 그라데이션만 사용(배터리 영향 최소 목표, 미측정).
- Shorts V12.9.3 레이아웃 유지. 모든 레이아웃 및 재활용, 성능은 미검증.
- 향후 선택 과제: 메뉴 광학 표현, Shorts 상단 버튼, 회귀/성능 테스트. 사용자 요청 우선.

## 필수 보존 사항

V7.4 PivotBar 전체 clip, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색 및 fallback, V10.5 stale redraw, V10.6 휴식 위치 샘플링, V11.2 맑은 메뉴, V11.2.1 커스텀 업데이트, 개별 상단 버튼, Shorts 하트/38dp 목표 및 Litho 보정, 세 독립 기본 선택 패치, 전체 공식 패치, 기존 signer 및 Manager manifest 자동 배포. 영상 SurfaceView/TextureView 캡처 금지.

자세한 규칙은 [CLAUDE.md](../CLAUDE.md), 이력은 [2026-12-10.md](2026-12-10.md), 테스트는 [TESTING.md](../liquid-glass/TESTING.md).
