# MyPDF

안드로이드 PDF 뷰어 (Kotlin · `com.mdkdw1.mypdf`) — 기기에 있는 PDF를 앱 저장소로 복사해 두고
빠르게 읽는 개인용 뷰어입니다.

## 주요 기능
- **파일 목록**: 즐겨찾기 별 · 파일명 · 크기 · 읽기 진행률(`12/340쪽 (3%)`) · 최근 본 시각
- **정렬**: 최근 본 순 / 이름 순 / 즐겨찾기 우선
- **읽기**: 세로 스크롤 · 가로 넘김(이북) 모드 전환, 다크 배경, 페이지 슬라이더,
  볼륨 키로 이전/다음 페이지, 화면 켜짐 유지(설정 저장)
- **이어보기**: 파일별 마지막 페이지 자동 저장·복원, 뷰어 하단에 `3 / 120 · 3%` 표시
- **페이지 이동**: 🔍 버튼에 1~전체 페이지 번호 입력
- **파일 관리**: 길게 눌러 즐겨찾기·이북 모드로 열기·삭제·파일 정보(크기·진행률·마지막 열람)
- **외부에서 열기**: 다른 앱·파일 관리자에서 PDF를 보내면(`VIEW` 인텐트) 바로 열기

## 구조
- `MainActivity` — 파일 목록·정렬·파일 메뉴
- `FilePickerActivity` — 기기 저장소에서 PDF 고르기(모든 파일 액세스 권한)
- `ReaderActivity` — PDFView 렌더링·툴바·슬라이더
- `ReadingPrefs` — 페이지·페이지 수·즐겨찾기·열람 시각 저장
- `ProgressFormat` — 진행률·크기·경과 시간 표시 문자열(순수 Kotlin)

## 빌드
- `.github/workflows/build.yml`: push하면 `bump_version.py`가 `version.properties`를 올리고(0.001)
  `./gradlew assembleRelease`로 서명 APK를 만들어 아티팩트로 올립니다.
- 단위 테스트: `./gradlew testDebugUnitTest` (`ProgressFormatTest`)
