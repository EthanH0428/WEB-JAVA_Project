package kr.ac.kopo.imjang.diary.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * 평점 계산 (F-20, 정책 Q-02)
 * - 카테고리 평균 = 해당 카테고리에서 평가한 항목 점수의 평균
 * - 종합 평점 = 평가한 카테고리 평균들의 평균
 * - 소수 둘째 자리에서 반올림해 첫째 자리까지. 평가한 항목이 없으면 null(미평가)
 * 화면의 실시간 계산(diary/form.jsp)도 같은 규칙을 쓴다.
 */
public final class ScoreCalculator {

	private ScoreCalculator() {
	}

	/** @return [0]=종합, [1..4]=카테고리 1~4 평균 (없으면 null) */
	public static BigDecimal[] calculate(List<CheckItemVO> items, Map<Long, Integer> scores) {
		double[] sum = new double[5];
		int[] cnt = new int[5];
		for (CheckItemVO item : items) {
			Integer s = scores.get(item.getItemId());
			if (s != null) {
				sum[item.getCategory()] += s;
				cnt[item.getCategory()]++;
			}
		}
		BigDecimal[] result = new BigDecimal[5];
		double catSum = 0;
		int catCnt = 0;
		for (int c = 1; c <= 4; c++) {
			if (cnt[c] > 0) {
				double avg = sum[c] / cnt[c];
				result[c] = round(avg);
				catSum += avg;
				catCnt++;
			}
		}
		result[0] = catCnt == 0 ? null : round(catSum / catCnt);
		return result;
	}

	static BigDecimal round(double v) {
		return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP);
	}
}
