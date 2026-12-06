-- =====================================================================
-- 부동산 임장 기록 다이어리 : 회원 테이블 (명세서 Data-001, Sec-001)
-- 수업 실습(hr 계정)의 T_MEMBER와 이름이 겹치지 않게 IMJ_ 접두어를 쓴다.
-- =====================================================================

-- 다시 만들 때만 주석을 풀고 실행
-- DROP TABLE IMJ_MEMBER;
-- DROP SEQUENCE SEQ_IMJ_MEMBER;

CREATE TABLE IMJ_MEMBER (
    MEMBER_ID      NUMBER(10)          PRIMARY KEY,
    LOGIN_ID       VARCHAR2(12 CHAR)   NOT NULL,
    PASSWORD_HASH  VARCHAR2(255 CHAR)  NOT NULL,
    NICKNAME       VARCHAR2(12 CHAR)   NOT NULL,
    REGION         VARCHAR2(50 CHAR),
    ROLE_CODE      VARCHAR2(10 CHAR)   DEFAULT 'USER' NOT NULL,
    CREATED_AT     DATE                DEFAULT SYSDATE NOT NULL,
    CONSTRAINT UK_IMJ_MEMBER_LOGIN_ID UNIQUE (LOGIN_ID),
    CONSTRAINT UK_IMJ_MEMBER_NICKNAME UNIQUE (NICKNAME),
    CONSTRAINT CK_IMJ_MEMBER_ROLE CHECK (ROLE_CODE IN ('USER', 'ADMIN'))
);

CREATE SEQUENCE SEQ_IMJ_MEMBER NOCACHE;

-- 관리자 지정: 화면에서 회원가입한 뒤 그 아이디를 관리자로 바꾼다.
-- UPDATE IMJ_MEMBER SET ROLE_CODE = 'ADMIN' WHERE LOGIN_ID = '가입한아이디';
-- COMMIT;

-- 확인
-- SELECT MEMBER_ID, LOGIN_ID, NICKNAME, REGION, ROLE_CODE, CREATED_AT FROM IMJ_MEMBER;
