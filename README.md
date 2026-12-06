# 🏠 부동산 임장(방문) 기록 다이어리

관심 있는 부동산 단지를 직접 방문(임장)하고, 현장의 상세 정보와 사진, 체크리스트 기반의 평가를 체계적으로 기록·관리하는 웹서비스입니다.

---

## 📌 기획 배경
부동산 임장 시 메모장, 사진첩, 지도 앱 등에 흩어지기 쉬운 현장 정보를 한곳에 모아 관리하고, 정량적인 체크리스트 평가를 통해 객관적인 단지 비교를 돕기 위해 기획했습니다.

## ✨ 주요 기능

기능 29개 중 필수 21개를 1차로 구현하고, `(선택)` 표시한 8개는 필수 기능 완료 후 2차로 구현합니다.

### 1. 회원 및 보안 관리
* 회원가입, 로그인 및 로그아웃 (세션 기반 인증)
* 비밀번호 암호화 및 본인 데이터만 조회·수정할 수 있는 접근 제어
* 내 정보 및 임장 요약 통계 / 닉네임·관심지역 변경 `(선택)` / 회원 탈퇴 `(선택)`

### 2. 임장 대상 매물 관리
* 매물(단지) 등록, 조회, 수정 및 삭제
* 매물 목록 검색·필터·정렬
* 지도에서 방문 상태별 매물 위치 확인

### 3. 임장 기록(다이어리) 작성 및 평가
* 방문 일자별 임장 다이어리 작성, 상세 조회, 수정 및 삭제
* 현장 사진(최대 10장) 업로드 및 메모 첨부
* 4개 카테고리 체크리스트(1~5점) 평가와 카테고리별·종합 평점 자동 산출
* 임장 기록 임시 저장 `(선택)` / 사용자 정의 체크리스트 항목 `(선택)`

### 4. 비교 및 부가 기능
* 매물 2~3개의 임장 평가 비교
* 공지사항·임장 가이드 조회, 관리자의 공지·기본 체크리스트 템플릿 관리
* 방문 일정 관리 `(선택)` / 방문 예정일 알림 `(선택)` / 최종 후보 북마크 `(선택)` / 리포트 인쇄·공유 `(선택)`

---

## 🛠️ 사용 기술 및 개발 환경

### 사용 기술
* Java
* JSP / Servlet
* JDBC
* Oracle Database
* HTML5 / CSS3 / JavaScript
* 카카오맵 JavaScript API, 다음 우편번호 서비스 (지도·주소)
* Chart.js (평점 차트)

### 개발 환경 (수업 MVC 실습 환경 기준, 명세서 Q-08)
* **JDK:** 21
* **WAS:** Apache Tomcat 11 (Dynamic Web Module 6.0)
* **DB:** Oracle Database (서비스 이름 FREE), JDBC 드라이버 ojdbc11
* **라이브러리:** JSTL 3, JUnit 5
* **IDE:** Eclipse, VS Code
* **VCS:** Git, GitHub

---

## 🧭 프로젝트 진행 순서

1. 요구사항 및 기능명세서 작성
2. 유스케이스 다이어그램 작성
3. 개념 ERD 설계
4. 화면 설계 (와이어프레임)
5. 논리·물리 ERD 및 테이블 정의서 작성
6. 클래스·시퀀스 다이어그램 작성 (핵심 흐름)
7. 구현 가이드 작성
8. 기능 구현 (기능별 이슈 → 브랜치 → PR)
9. 테스트 및 오류 수정

---

## 📂 프로젝트 문서

| 순서 | 위치 | 파일명 | 용도 | 이슈번호 |
| --- | --- | --- | --- | --- |
| - | [guides/](guides/commit-policy.md) | commit-policy.md | 커밋 메시지 정책 | - |
| 1 | [docs/00_SRS/](docs/00_SRS/요구사항명세서_기능명세서_v.2.1.xlsx) | 요구사항명세서_기능명세서_v.2.1.xlsx | 요구사항 및 기능명세서 (수정이력·정책 결정 시트 포함) | [#1](https://github.com/EthanH0428/WEB-JAVA_Project/issues/1) |
| 2 | [docs/01_UseCase/](docs/01_UseCase/UseCase_v.1.png) | UseCase_v.1.png · [.drawio](docs/01_UseCase/UseCase_v.1.drawio) | 유스케이스 다이어그램 | [#2](https://github.com/EthanH0428/WEB-JAVA_Project/issues/2) |
| 3 | [docs/02_ERD/](docs/02_ERD/개념ERD_v.1.png) | 개념ERD_v.1.png · [.drawio](docs/02_ERD/개념ERD_v.1.drawio) | 개념 데이터 모델링 | - |
| 4 | [docs/03_StoryBoard/](docs/03_StoryBoard/와이어프레임_v.1) | 와이어프레임_v.1 (화면 5종) | 핵심 화면 구성 | - |
| 5 | 작성 예정 | 논리·물리 ERD, 테이블 정의서 | 테이블과 제약 조건 | - |

`.drawio` 파일은 [draw.io](https://app.diagrams.net)에서 열어 수정할 수 있습니다.

### 유스케이스 다이어그램
![유스케이스 다이어그램](docs/01_UseCase/UseCase_v.1.png)

### 개념 ERD
![개념 ERD](docs/02_ERD/개념ERD_v.1.png)

### 화면 설계 (와이어프레임)
| 로그인 | 메인 | 매물 등록 | 다이어리 작성 | 다이어리 상세 |
| --- | --- | --- | --- | --- |
| ![](docs/03_StoryBoard/와이어프레임_v.1/01_로그인.png) | ![](docs/03_StoryBoard/와이어프레임_v.1/02_메인대시보드.png) | ![](docs/03_StoryBoard/와이어프레임_v.1/03_매물등록.png) | ![](docs/03_StoryBoard/와이어프레임_v.1/04_임장다이어리작성.png) | ![](docs/03_StoryBoard/와이어프레임_v.1/05_임장다이어리상세.png) |

---

## ▶️ 로컬 실행 (수업 실습 환경)

1. Eclipse에서 **File → Import → General → Existing Projects into Workspace**로 이 저장소 폴더를 가져온다. (Tomcat 11 런타임 이름이 `Apache Tomcat v11.0`이어야 한다)
2. 수업 실습 프로젝트(Mission-WEB-MVC)의 `src/main/webapp/WEB-INF/lib`에 있는 jar 3개(`ojdbc11.jar`, JSTL 2개)를 이 프로젝트의 같은 폴더에 복사한다. (jar는 커밋하지 않음)
3. `src/main/java/db.properties.example`을 같은 폴더에 `db.properties`로 복사하고 비밀번호를 채운다. (`db.properties`는 커밋하지 않음)
4. 같은 폴더에서 `app.properties.example`을 `app.properties`로 복사하고 카카오 앱 키를 채운다. (지도·주소 변환용, 커밋하지 않음. 키가 없으면 좌표 없이 저장되고 지도 대신 안내 문구가 보임)
   카카오 개발자 콘솔 **[앱] > [플랫폼 키] > [JavaScript 키] > [JavaScript SDK 도메인]**에 `http://localhost:8080`을 등록하고 **카카오맵** 사용 설정을 켜야 지도가 열린다. (2025년 12월 콘솔 개편 이후 위치)
5. Oracle에서 `sql/` 폴더의 SQL을 번호 순서대로 실행한다. (`01_member.sql` → `02_property.sql` → `03_diary.sql` → `04_notice.sql`)
6. 프로젝트를 Tomcat에 추가하고 서버를 시작한 뒤 `http://localhost:8080/WEB-JAVA_Project/` 에 접속한다.
7. 관리자 계정이 필요하면 화면에서 가입한 뒤 `sql/01_member.sql` 아래쪽의 UPDATE 문으로 권한을 바꾼다.

비밀번호 해시 단위 테스트: `src/main/java/test/PasswordHasherTest.java` → **Run As → JUnit Test** (DB 필요 없음)

현장 사진은 `app.properties`의 `upload.dir`(비우면 홈 폴더의 `imjang-uploads`)에 저장된다. 웹 공개 폴더 밖이라 주소로 직접 열 수 없고, `/photo.do`에서 소유자를 확인한 뒤 내려준다.

## 🔗 URI 목록

| 기능 | URI | 메서드 | Controller | 화면(JSP) |
| --- | --- | --- | --- | --- |
| 로그인 화면 | `/login.do` | GET | LoginFormController | `/WEB-INF/views/member/loginForm.jsp` |
| 로그인 (F-02) | `/loginProcess.do` | POST | LoginProcessController | 성공: `/main.do`로 이동 · 실패: 로그인 화면 |
| 로그아웃 (F-03) | `/logout.do` | POST | LogoutController | `/login.do`로 이동 |
| 회원가입 화면 | `/signup.do` | GET | SignupFormController | `/WEB-INF/views/member/signupForm.jsp` |
| 회원가입 (F-01) | `/signupProcess.do` | POST | SignupProcessController | 성공: `/login.do`로 이동 · 실패: 가입 화면 |
| 메인 대시보드 | `/main.do` | GET | MainController | `/WEB-INF/views/main.jsp` (로그인 필요) |
| 매물 목록·검색 (F-10, F-11) | `/property/list.do` | GET | PropertyListController | `/WEB-INF/views/property/list.jsp` |
| 매물 등록·수정 화면 | `/property/form.do` (`?id=` 수정) | GET | PropertyFormController | `/WEB-INF/views/property/form.jsp` |
| 매물 저장 (F-09, F-12) | `/property/save.do` | POST | PropertySaveController | 성공: 상세로 이동 · 실패: 입력 화면 |
| 매물 상세 (F-12) | `/property/detail.do?id=` | GET | PropertyDetailController | `/WEB-INF/views/property/detail.jsp` |
| 매물 삭제 (F-12) | `/property/delete.do` | POST | PropertyDeleteController | 목록으로 이동 |
| 다이어리 목록 (F-14) | `/diary/list.do` (`view=timeline/calendar`) | GET | DiaryListController | `/WEB-INF/views/diary/list.jsp` |
| 다이어리 작성·수정 화면 | `/diary/form.do` (`?propertyId=`, `?id=`) | GET | DiaryFormController | `/WEB-INF/views/diary/form.jsp` |
| 다이어리 저장 (F-13, F-16, F-19, F-20) | `/diary/save.do` | POST | DiarySaveController | 성공: 상세로 이동 · 실패: 입력 화면 |
| 다이어리 상세 (F-15) | `/diary/detail.do?id=` | GET | DiaryDetailController | `/WEB-INF/views/diary/detail.jsp` |
| 다이어리 삭제 (F-16) | `/diary/delete.do` | POST | DiaryDeleteController | 목록으로 이동 |
| 사진 첨부 (F-17) | `/diary/photo/upload.do` | POST (multipart) | PhotoUploadController | 상세로 이동 |
| 사진 삭제 | `/diary/photo/delete.do` | POST | PhotoDeleteController | 상세로 이동 |
| 사진 보기 | `/photo.do?id=` | GET | PhotoViewController | 본인 사진만 이미지로 응답 |
| 메인 지도 (F-22) | `/main.do` | GET | MainController | 매물을 방문 상태별 색으로 표시 |
| 매물 비교 (F-26) | `/compare/view.do?ids=1&ids=2` | GET | CompareController | `/WEB-INF/views/compare/view.jsp` |
| 내 정보 (F-06) | `/mypage/view.do` | GET | MyPageController | `/WEB-INF/views/mypage/view.jsp` |
| 공지·가이드 목록 (F-24) | `/notice/list.do` (`category`, `keyword`) | GET | NoticeListController | 로그인 없이 열람 |
| 공지·가이드 상세 (F-24) | `/notice/detail.do?id=` | GET | NoticeDetailController | 조회수 1 증가 |
| 게시글 작성·수정 화면 (F-25) | `/admin/notice/form.do` (`?id=`) | GET | AdminNoticeFormController | 관리자만 |
| 게시글 저장 (F-25) | `/admin/notice/save.do` | POST | AdminNoticeSaveController | 성공: 상세로 이동 · 실패: 입력 화면 |
| 게시글 삭제 (F-25) | `/admin/notice/delete.do` | POST | AdminNoticeDeleteController | 목록으로 이동 |
| 체크리스트 관리 (F-25) | `/admin/checklist.do` | GET | AdminChecklistController | 관리자만 |
| 체크리스트 항목 저장 (F-25) | `/admin/checklist/save.do` | POST | AdminChecklistSaveController | 추가·수정·사용 안 함 |

로그인 상태 표시(F-04)는 `include/header.jsp`, 접근 제어(F-05)는 `filter/AuthFilter.java`가 맡는다. `/property/*`, `/diary/*` 등 회원 전용 경로와 `/admin/*`(관리자 전용)를 서버에서 검사한다.

---

## 📁 디렉토리 구조

```text
WEB-JAVA_Project/
├── docs/
│   ├── 00_SRS/          # 요구사항 및 기능명세서
│   ├── 01_UseCase/      # 유스케이스 다이어그램
│   ├── 02_ERD/          # 데이터베이스 ERD
│   └── 03_StoryBoard/   # 화면 설계 (와이어프레임)
├── guides/
│   └── commit-policy.md # 커밋 컨벤션 가이드
├── sql/                 # 테이블 생성 SQL
├── src/main/java/
│   ├── kr/ac/kopo/imjang/
│   │   ├── common/      # 코드 이름, 설정, 금액 표시, 지오코딩
│   │   ├── framework/   # DispatcherServlet, HandlerMapping (수업 MVC 실습 구조 기반)
│   │   ├── controller/  # 요청별 Controller
│   │   ├── filter/      # 로그인·관리자 접근 제어
│   │   ├── member/      # 회원 vo · dao · service
│   │   ├── property/    # 매물 vo · dao · service
│   │   ├── diary/       # 임장 다이어리·체크리스트·사진 vo · dao · service
│   │   ├── compare/     # 매물 비교
│   │   ├── notice/      # 공지사항·임장 가이드 vo · dao · service
│   │   ├── mypage/      # 내 정보와 임장 요약
│   │   └── util/        # DB 연결, 비밀번호 해시
│   ├── test/            # JUnit 테스트
│   ├── db.properties.example
│   └── app.properties.example
├── src/main/webapp/
│   ├── WEB-INF/views/   # JSP (직접 주소로 열리지 않도록 WEB-INF 아래)
│   ├── WEB-INF/lib/     # jar 넣는 곳 (커밋 안 함)
│   ├── resources/css/   # 공통 스타일
│   └── resources/js/    # 카카오 지도 표시 (map.js)
├── .gitignore
└── README.md
```

---

## 🚦 진행 상태

요구사항·유스케이스·개념 ERD·화면 설계를 마쳤고, 회원 기능부터 구현을 시작했습니다.

* [x] 프로젝트 초기 세팅 및 커밋 정책 수립
* [x] 요구사항 및 기능명세서 작성 (`v.2.1`)
* [x] 유스케이스 다이어그램 작성 (`v.1`)
* [x] 개념 ERD 설계 (`v.1`)
* [x] 화면 설계 (와이어프레임 `v.1`, 모바일 기준 5종)
* [ ] 논리·물리 ERD 및 테이블 정의서 작성, 테이블 생성
* [x] 프로젝트 골격 구성 (수업 MVC 실습 구조 기반)
* [x] 회원 기능(가입/로그인/로그아웃/접근 제어) 구현
* [x] 매물 관리 기능 구현 (등록·목록·검색/필터·상세·수정·삭제)
* [x] 임장 다이어리·체크리스트·사진 기능 구현 (작성·목록·상세·수정·삭제, 평점 자동 계산, 사진 첨부)
* [x] 지도·공지·관리자·매물 비교·내 정보 기능 구현 (필수 기능 21개 구현 완료)
* [ ] 선택 기능 구현
* [ ] 테스트 및 오류 수정
