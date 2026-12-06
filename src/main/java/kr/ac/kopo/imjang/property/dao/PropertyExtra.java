package kr.ac.kopo.imjang.property.dao;

/**
 * 매물 목록에 붙는 다이어리 정보 (대표 사진, 최근 방문일, 다이어리 수)와
 * 검색어로 다이어리 메모까지 찾는 조건.
 */
final class PropertyExtra {

	private PropertyExtra() {
	}

	/** 대표 사진: 이 매물 다이어리에 처음 올린 사진 (F-10) */
	static final String COLUMNS = "(SELECT MIN(ph.PHOTO_ID) FROM IMJ_DIARY_PHOTO ph JOIN IMJ_DIARY d ON d.DIARY_ID = ph.DIARY_ID "
			+ "WHERE d.PROPERTY_ID = p.PROPERTY_ID) AS THUMB_PHOTO_ID, "
			+ "(SELECT TO_CHAR(MAX(d.VISIT_AT), 'YYYY-MM-DD') FROM IMJ_DIARY d WHERE d.PROPERTY_ID = p.PROPERTY_ID) AS LAST_VISIT_AT, "
			+ "(SELECT COUNT(*) FROM IMJ_DIARY d WHERE d.PROPERTY_ID = p.PROPERTY_ID) AS DIARY_COUNT";

	/** 검색어로 다이어리 총평·장단점·특이사항까지 찾는다 (F-11) */
	static final String KEYWORD_MEMO = " OR EXISTS (SELECT 1 FROM IMJ_DIARY d WHERE d.PROPERTY_ID = p.PROPERTY_ID AND "
			+ "(d.SUMMARY LIKE ? ESCAPE '\\' OR d.PROS LIKE ? ESCAPE '\\' OR d.CONS LIKE ? ESCAPE '\\' "
			+ "OR d.NOTES LIKE ? ESCAPE '\\'))";
	static final int KEYWORD_MEMO_PARAMS = 4;
}
