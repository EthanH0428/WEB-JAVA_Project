package kr.ac.kopo.imjang.property.dao;

/**
 * 매물 목록에 붙는 다이어리 정보 (대표 사진, 최근 방문일, 다이어리 수)와
 * 검색어로 다이어리 메모까지 찾는 조건.
 */
final class PropertyExtra {

	private PropertyExtra() {
	}

	static final String COLUMNS = "CAST(NULL AS NUMBER) AS THUMB_PHOTO_ID, "
			+ "CAST(NULL AS VARCHAR2(10)) AS LAST_VISIT_AT, 0 AS DIARY_COUNT";

	static final String KEYWORD_MEMO = "";
	static final int KEYWORD_MEMO_PARAMS = 0;
}
