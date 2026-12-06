package kr.ac.kopo.imjang.compare;

import java.math.BigDecimal;
import java.math.RoundingMode;

import kr.ac.kopo.imjang.property.vo.PropertyVO;

/** 비교 표의 한 열: 매물 + 다이어리 평균 점수 ([0]=종합, [1..4]=카테고리) */
public class CompareItem {

	private final PropertyVO property;
	private final BigDecimal[] scores;
	private final boolean[] best = new boolean[5];

	public CompareItem(PropertyVO property, BigDecimal[] scores) {
		this.property = property;
		this.scores = scores;
	}

	public PropertyVO getProperty() { return property; }
	public BigDecimal[] getScores() { return scores; }
	/** 행별 최고 점수 여부. JSP: ${it.best[0]} */
	public boolean[] getBest() { return best; }

	/** 행별 표시 문구. 점수가 없으면 "평점 미등록" */
	public String[] getScoreTexts() {
		String[] t = new String[5];
		for (int i = 0; i < 5; i++) {
			t[i] = scores[i] == null ? "평점 미등록" : scores[i].setScale(1, RoundingMode.HALF_UP).toPlainString();
		}
		return t;
	}

	/** 막대 길이(%) */
	public int[] getPercents() {
		int[] p = new int[5];
		for (int i = 0; i < 5; i++) {
			p[i] = scores[i] == null ? 0 : scores[i].multiply(BigDecimal.valueOf(20)).intValue();
		}
		return p;
	}
}
