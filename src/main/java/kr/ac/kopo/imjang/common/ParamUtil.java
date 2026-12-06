package kr.ac.kopo.imjang.common;

import java.math.BigDecimal;

/** 요청 파라미터 변환·검증 도우미. 잘못된 값은 화면에 보여줄 메시지로 IllegalArgumentException을 던진다. */
public final class ParamUtil {

	private ParamUtil() {
	}

	/** 앞뒤 공백 제거, 빈 문자열은 null */
	public static String trim(String value) {
		if (value == null) {
			return null;
		}
		String t = value.trim();
		return t.isEmpty() ? null : t;
	}

	public static Long toLong(String value, String label) {
		String v = trim(value);
		if (v == null) {
			return null;
		}
		try {
			return Long.valueOf(v.replace(",", ""));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(label + " 칸에는 숫자만 입력해 주세요.");
		}
	}

	public static Integer toInt(String value, String label) {
		Long v = toLong(value, label);
		if (v == null) {
			return null;
		}
		if (v > Integer.MAX_VALUE || v < Integer.MIN_VALUE) {
			throw new IllegalArgumentException(label + " 값이 너무 큽니다.");
		}
		return v.intValue();
	}

	public static BigDecimal toDecimal(String value, String label) {
		String v = trim(value);
		if (v == null) {
			return null;
		}
		try {
			return new BigDecimal(v.replace(",", ""));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(label + " 칸에는 숫자만 입력해 주세요.");
		}
	}

	/** 화면에서 넘어온 id. 숫자가 아니면 null */
	public static Long id(String value) {
		try {
			return value == null ? null : Long.valueOf(value.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public static int page(String value) {
		try {
			int p = Integer.parseInt(value);
			return Math.max(p, 1);
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	/** LIKE 검색어: %, _ 를 글자 그대로 찾도록 이스케이프 (SQL에서 ESCAPE '\' 사용) */
	public static String like(String keyword) {
		String k = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
		return "%" + k + "%";
	}
}
