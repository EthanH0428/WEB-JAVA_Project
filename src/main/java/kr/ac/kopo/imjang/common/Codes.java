package kr.ac.kopo.imjang.common;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** 화면에 보여줄 코드 이름. DB에는 영문 코드, 화면에는 한글 이름을 쓴다. */
public final class Codes {

	public static final Map<String, String> PROPERTY_TYPES = map(
			"APT", "아파트", "OFFICETEL", "오피스텔", "VILLA", "빌라", "HOUSE", "단독주택", "STORE", "상가");

	public static final Map<String, String> DEAL_TYPES = map(
			"SALE", "매매", "JEONSE", "전세", "MONTHLY", "월세");

	public static final Map<String, String> VISIT_STATUSES = map(
			"PLANNED", "방문 예정", "VISITED", "방문 완료", "REVISIT", "재방문 필요");

	public static final Map<String, String> PURPOSES = map(
			"LOCATION", "입지 탐색", "EXTERIOR", "외관 점검", "INTERIOR", "내부 집보기", "NIGHT", "야간 임장");

	/** 체크리스트 카테고리 (정책 Q-01) */
	public static final Map<String, String> CATEGORIES = map(
			"1", "입지/교통", "2", "주변환경/학군", "3", "단지/외관", "4", "실내/내부");

	public static final Map<String, String> NOTICE_CATEGORIES = map(
			"NOTICE", "공지사항", "GUIDE", "임장 가이드");

	private Codes() {
	}

	public static String label(Map<String, String> codes, String code) {
		if (code == null) {
			return "";
		}
		return codes.getOrDefault(code, code);
	}

	private static Map<String, String> map(String... kv) {
		Map<String, String> m = new LinkedHashMap<>();
		for (int i = 0; i < kv.length; i += 2) {
			m.put(kv[i], kv[i + 1]);
		}
		return Collections.unmodifiableMap(m);
	}
}
