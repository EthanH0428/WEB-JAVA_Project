package kr.ac.kopo.imjang.diary.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.dao.CheckItemDAO;
import kr.ac.kopo.imjang.diary.dao.DiaryDAO;
import kr.ac.kopo.imjang.diary.dao.PhotoDAO;
import kr.ac.kopo.imjang.diary.vo.CheckItemVO;
import kr.ac.kopo.imjang.diary.vo.DiaryForm;
import kr.ac.kopo.imjang.diary.vo.DiaryVO;
import kr.ac.kopo.imjang.diary.vo.ScoreCalculator;
import kr.ac.kopo.imjang.property.dao.PropertyDAO;

/** 임장 다이어리 작성·조회·수정·삭제 (F-13 ~ F-16), 체크리스트 평가와 평점 (F-19, F-20) */
public class DiaryService {

	public static final String NOT_FOUND = "삭제되었거나 접근할 수 없는 임장 다이어리입니다.";
	private static final DateTimeFormatter DB_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private final DiaryDAO diaryDao;
	private final CheckItemDAO itemDao;
	private final PhotoDAO photoDao;
	private final PropertyDAO propertyDao;

	public DiaryService() {
		this(new DiaryDAO(), new CheckItemDAO(), new PhotoDAO(), new PropertyDAO());
	}

	public DiaryService(DiaryDAO diaryDao, CheckItemDAO itemDao, PhotoDAO photoDao, PropertyDAO propertyDao) {
		this.diaryDao = diaryDao;
		this.itemDao = itemDao;
		this.photoDao = photoDao;
		this.propertyDao = propertyDao;
	}

	/**
	 * 평가할 항목: 새 다이어리는 사용 중인 기본 템플릿,
	 * 수정할 때는 거기에 이미 점수가 있는 항목(비활성화된 항목 포함)을 더한다.
	 */
	public List<CheckItemVO> itemsFor(Long diaryId) throws SQLException {
		List<CheckItemVO> items = new ArrayList<>(itemDao.findActiveTemplate());
		if (diaryId != null) {
			for (CheckItemVO scored : itemDao.findScoredInDiary(diaryId)) {
				if (items.stream().noneMatch(i -> i.getItemId() == scored.getItemId())) {
					items.add(scored);
				}
			}
			items.sort((a, b) -> a.getCategory() != b.getCategory() ? a.getCategory() - b.getCategory()
					: a.getSortOrder() != b.getSortOrder() ? a.getSortOrder() - b.getSortOrder()
							: Long.compare(a.getItemId(), b.getItemId()));
		}
		return items;
	}

	/** 저장 후 다이어리 번호를 돌려준다. 입력 오류는 IllegalArgumentException */
	public long save(DiaryForm form, List<CheckItemVO> items, long memberId) throws SQLException {
		DiaryVO d = validate(form, items);
		d.setMemberId(memberId);

		if (propertyDao.findById(d.getPropertyId(), memberId) == null) {
			throw new IllegalArgumentException("임장한 매물을 선택해 주세요.");
		}
		DiaryVO existing = null;
		if (form.isEdit()) {
			Long id = ParamUtil.id(form.getDiaryId());
			existing = id == null ? null : diaryDao.findById(id, memberId);
			if (existing == null) {
				throw new NotFoundException(NOT_FOUND);
			}
			d.setDiaryId(id);
		}

		try (Connection conn = diaryDao.open()) {
			conn.setAutoCommit(false);
			try {
				if (existing == null) {
					d.setDiaryId(diaryDao.nextId(conn));
					diaryDao.insert(conn, d);
					// 작성하면 매물 방문 상태를 자동으로 바꾼다 (F-13 처리 4)
					diaryDao.updatePropertyStatus(conn, d.getPropertyId(), memberId, d.isRevisit() ? "REVISIT" : "VISITED");
				} else {
					diaryDao.update(conn, d);
				}
				diaryDao.replaceScores(conn, d.getDiaryId(), d.getScores());
				diaryDao.refreshPropertyScore(conn, d.getPropertyId());
				if (existing != null && existing.getPropertyId() != d.getPropertyId()) {
					diaryDao.refreshPropertyScore(conn, existing.getPropertyId());
				}
				conn.commit();
			} catch (SQLException | RuntimeException e) {
				conn.rollback();
				throw e;
			}
		}
		return d.getDiaryId();
	}

	/** 입력값 검증과 평점 계산 (DB 없이 동작) */
	public DiaryVO validate(DiaryForm f, List<CheckItemVO> items) {
		DiaryVO d = new DiaryVO();
		Long propertyId = ParamUtil.id(f.getPropertyId());
		if (propertyId == null) {
			throw new IllegalArgumentException("임장한 매물을 선택해 주세요.");
		}
		d.setPropertyId(propertyId);

		String visit = ParamUtil.trim(f.getVisitAt());
		if (visit == null) {
			throw new IllegalArgumentException("방문 일시를 입력해 주세요.");
		}
		try {
			LocalDateTime at = LocalDateTime.parse(visit.length() > 16 ? visit.substring(0, 16) : visit);
			if (at.isAfter(LocalDateTime.now().plusYears(1)) || at.getYear() < 2000) {
				throw new IllegalArgumentException("방문 일시를 확인해 주세요.");
			}
			d.setVisitAt(at.format(DB_FMT));
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("방문 일시 형식이 올바르지 않습니다.");
		}

		if (f.getPurpose() == null || !Codes.PURPOSES.containsKey(f.getPurpose())) {
			throw new IllegalArgumentException("방문 목적을 선택해 주세요.");
		}
		d.setPurpose(f.getPurpose());

		String summary = ParamUtil.trim(f.getSummary());
		if (summary == null) {
			throw new IllegalArgumentException("한줄 총평을 입력해 주세요.");
		}
		d.setSummary(limit(summary, 100, "한줄 총평"));
		d.setWeather(limit(ParamUtil.trim(f.getWeather()), 20, "날씨"));
		d.setPros(limit(ParamUtil.trim(f.getPros()), 1000, "장점"));
		d.setCons(limit(ParamUtil.trim(f.getCons()), 1000, "단점"));
		d.setNotes(limit(ParamUtil.trim(f.getNotes()), 2000, "특이사항"));
		d.setCompanion(f.isCompanion());
		d.setRevisit(f.isRevisit());

		// 체크리스트: 화면에 나온 항목은 모두 평가해야 한다 (F-19 예외 처리)
		Map<Long, Integer> scores = new LinkedHashMap<>();
		StringJoiner missing = new StringJoiner(", ");
		for (CheckItemVO item : items) {
			Integer s = f.getScores().get(item.getItemId());
			if (s == null) {
				missing.add(item.getCategoryLabel() + " - " + item.getItemName());
			} else {
				scores.put(item.getItemId(), s);
			}
		}
		if (missing.length() > 0) {
			throw new IllegalArgumentException("평가하지 않은 체크리스트 항목이 있습니다: " + missing);
		}
		d.setScores(scores);

		BigDecimal[] calc = ScoreCalculator.calculate(items, scores);
		d.setTotalScore(calc[0]);
		for (int c = 1; c <= 4; c++) {
			d.setCategoryScore(c, calc[c]);
		}
		return d;
	}

	private static String limit(String v, int max, String label) {
		if (v != null && v.length() > max) {
			throw new IllegalArgumentException(label + "은(는) " + max + "자 이내로 입력해 주세요.");
		}
		return v;
	}

	/** 상세 (F-15): 사진, 평가 항목, 항목별 점수 포함 */
	public DiaryVO detail(long diaryId, long memberId) throws SQLException {
		DiaryVO d = get(diaryId, memberId);
		d.setPhotos(photoDao.findByDiary(diaryId));
		d.setScores(diaryDao.findScores(diaryId));
		d.setItems(itemDao.findScoredInDiary(diaryId));
		return d;
	}

	public DiaryVO get(long diaryId, long memberId) throws SQLException {
		DiaryVO d = diaryDao.findById(diaryId, memberId);
		if (d == null) {
			throw new NotFoundException(NOT_FOUND);
		}
		return d;
	}

	public List<DiaryVO> list(long memberId, String sort) throws SQLException {
		return diaryDao.findByMember(memberId, sort);
	}

	public List<DiaryVO> listByPeriod(long memberId, String start, String end) throws SQLException {
		return diaryDao.findByPeriod(memberId, start, end);
	}

	public List<DiaryVO> listByProperty(long propertyId, long memberId) throws SQLException {
		return diaryDao.findByProperty(propertyId, memberId);
	}

	/** 삭제 (F-16): 점수·사진 기록은 DB에서 함께 지워지고, 사진 파일도 지운 뒤 매물 평점을 다시 계산 */
	public long delete(long diaryId, long memberId) throws SQLException {
		DiaryVO d = get(diaryId, memberId);
		List<String> files = photoDao.storedNamesByDiary(diaryId);
		try (Connection conn = diaryDao.open()) {
			conn.setAutoCommit(false);
			try {
				diaryDao.delete(conn, diaryId, memberId);
				diaryDao.refreshPropertyScore(conn, d.getPropertyId());
				conn.commit();
			} catch (SQLException | RuntimeException e) {
				conn.rollback();
				throw e;
			}
		}
		PhotoStore.deleteQuietly(files);
		return d.getPropertyId();
	}
}
