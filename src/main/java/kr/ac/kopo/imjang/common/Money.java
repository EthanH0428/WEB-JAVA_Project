package kr.ac.kopo.imjang.common;

import java.text.NumberFormat;
import java.util.Locale;

/** 만원 단위 금액을 "9억 5,000만" 형태로 표시 */
public final class Money {

	private Money() {
	}

	public static String manwon(Long value) {
		if (value == null) {
			return "-";
		}
		long v = value;
		NumberFormat nf = NumberFormat.getInstance(Locale.KOREA);
		long eok = v / 10000;
		long rest = v % 10000;
		if (eok > 0 && rest > 0) {
			return eok + "억 " + nf.format(rest) + "만";
		}
		if (eok > 0) {
			return eok + "억";
		}
		return nf.format(rest) + "만";
	}
}
