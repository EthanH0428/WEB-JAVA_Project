package kr.ac.kopo.imjang.compare;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import kr.ac.kopo.imjang.diary.dao.DiaryDAO;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** 매물 비교 (F-26): 본인 매물 2~3개의 카테고리별 평균 점수를 나란히 보여 준다. */
public class CompareService {

	public static final int MIN = 2;
	public static final int MAX = 3;

	/** 점수 조회 부분만 바꿔 끼울 수 있게 분리 (테스트용) */
	public interface ScoreSource {
		BigDecimal[] averageScores(long propertyId, long memberId) throws SQLException;
	}

	private final PropertyService propertyService;
	private final ScoreSource scores;

	public CompareService(PropertyService propertyService) {
		this(propertyService, new DiaryDAO()::averageScores);
	}

	public CompareService(PropertyService propertyService, ScoreSource scores) {
		this.propertyService = propertyService;
		this.scores = scores;
	}

	/** 중복을 없애고 순서를 유지한 id 목록. 개수가 맞지 않으면 IllegalArgumentException */
	public static List<Long> normalize(List<Long> ids) {
		Set<Long> set = new LinkedHashSet<>(ids);
		if (set.size() < MIN) {
			throw new IllegalArgumentException("비교할 매물을 2개 이상 선택해 주세요.");
		}
		if (set.size() > MAX) {
			throw new IllegalArgumentException("매물은 최대 3개까지 비교할 수 있습니다.");
		}
		return new ArrayList<>(set);
	}

	public List<CompareItem> compare(List<Long> ids, long memberId) throws SQLException {
		List<CompareItem> items = new ArrayList<>();
		for (Long id : normalize(ids)) {
			// 다른 회원의 매물이면 NotFoundException (소유권 검사)
			items.add(new CompareItem(propertyService.get(id, memberId), scores.averageScores(id, memberId)));
		}
		markBest(items);
		return items;
	}

	/** 행마다 가장 높은 점수를 표시. 점수가 있는 매물이 2개 이상일 때만, 동점이면 모두 표시 */
	static void markBest(List<CompareItem> items) {
		for (int row = 0; row < 5; row++) {
			BigDecimal max = null;
			int scored = 0;
			for (CompareItem it : items) {
				BigDecimal v = it.getScores()[row];
				if (v != null) {
					scored++;
					if (max == null || v.compareTo(max) > 0) {
						max = v;
					}
				}
			}
			if (scored < 2) {
				continue;
			}
			for (CompareItem it : items) {
				BigDecimal v = it.getScores()[row];
				it.getBest()[row] = v != null && v.compareTo(max) == 0;
			}
		}
	}
}
