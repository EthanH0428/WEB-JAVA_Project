-- =====================================================================
-- 공지사항·임장 가이드 게시판 (명세서 Data-004, F-24, F-25)
-- 03_diary.sql 다음에 실행
-- =====================================================================
SET DEFINE OFF

-- DROP TABLE IMJ_NOTICE;
-- DROP SEQUENCE SEQ_IMJ_NOTICE;

CREATE TABLE IMJ_NOTICE (
    NOTICE_ID   NUMBER(10)           PRIMARY KEY,
    MEMBER_ID   NUMBER(10),
    CATEGORY    VARCHAR2(10 CHAR)    NOT NULL,
    TITLE       VARCHAR2(100 CHAR)   NOT NULL,
    CONTENT     VARCHAR2(4000 CHAR)  NOT NULL,
    PINNED_YN   CHAR(1)              DEFAULT 'N' NOT NULL,
    VIEW_COUNT  NUMBER(10)           DEFAULT 0 NOT NULL,
    CREATED_AT  DATE                 DEFAULT SYSDATE NOT NULL,
    UPDATED_AT  DATE,
    CONSTRAINT FK_IMJ_NOTICE_MEMBER FOREIGN KEY (MEMBER_ID)
        REFERENCES IMJ_MEMBER (MEMBER_ID) ON DELETE SET NULL,
    CONSTRAINT CK_IMJ_NOTICE_CATEGORY CHECK (CATEGORY IN ('NOTICE', 'GUIDE')),
    CONSTRAINT CK_IMJ_NOTICE_PINNED CHECK (PINNED_YN IN ('Y', 'N'))
);
CREATE SEQUENCE SEQ_IMJ_NOTICE NOCACHE;

-- 첫 게시글 (작성자 없음 = 운영자)
INSERT INTO IMJ_NOTICE (NOTICE_ID, CATEGORY, TITLE, CONTENT, PINNED_YN)
VALUES (SEQ_IMJ_NOTICE.NEXTVAL, 'NOTICE', '임장 다이어리 서비스를 시작합니다',
'관심 단지를 방문할 때 남긴 메모, 사진, 체크리스트 점수를 매물별로 모아 관리할 수 있습니다.' || CHR(10) ||
'매물을 등록한 뒤 방문할 때마다 임장 다이어리를 작성해 보세요. 체크리스트 점수로 종합 평점이 자동 계산됩니다.', 'Y');

INSERT INTO IMJ_NOTICE (NOTICE_ID, CATEGORY, TITLE, CONTENT)
VALUES (SEQ_IMJ_NOTICE.NEXTVAL, 'GUIDE', '처음 임장 가기 전 확인할 5가지',
'1. 낮과 밤에 한 번씩 방문해 소음과 조명, 유동 인구를 비교합니다.' || CHR(10) ||
'2. 역이나 정류장까지 실제로 걸어 보고 시간을 기록합니다.' || CHR(10) ||
'3. 단지 안 주차장과 분리수거장 관리 상태를 확인합니다.' || CHR(10) ||
'4. 집 안에서는 창을 열어 채광과 향, 수압과 배수, 벽지와 천장의 누수 흔적을 봅니다.' || CHR(10) ||
'5. 현장 사진에 짧은 메모를 붙여 두면 나중에 여러 매물을 비교하기 쉽습니다.');
COMMIT;
