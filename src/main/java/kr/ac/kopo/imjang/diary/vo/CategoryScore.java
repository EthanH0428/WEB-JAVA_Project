package kr.ac.kopo.imjang.diary.vo;

import java.math.BigDecimal;

import kr.ac.kopo.imjang.common.Codes;

/** 카테고리 하나의 평균 점수 (차트·비교표용) */
public class CategoryScore {

	private final int category;
	private final BigDecimal score;

	public CategoryScore(int category, BigDecimal score) {
		this.category = category;
		this.score = score;
	}

	public int getCategory() { return category; }
	public BigDecimal getScore() { return score; }
	public String getLabel() { return Codes.label(Codes.CATEGORIES, String.valueOf(category)); }

	/** 막대 길이(%) : 5점 만점 기준 */
	public int getPercent() {
		return score == null ? 0 : score.multiply(BigDecimal.valueOf(20)).intValue();
	}

	public String getText() {
		return score == null ? "미평가" : score.toPlainString();
	}
}
