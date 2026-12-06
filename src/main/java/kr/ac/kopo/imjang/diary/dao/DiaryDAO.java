package kr.ac.kopo.imjang.diary.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import kr.ac.kopo.imjang.diary.vo.DiaryVO;
import kr.ac.kopo.imjang.util.ConnectionFactory;
import kr.ac.kopo.imjang.util.JdbcUtil;

/**
 * IMJ_DIARY, IMJ_DIARY_SCORE 접근.
 * 저장·삭제는 여러 테이블을 함께 바꾸므로 Service가 넘겨준 Connection 하나(트랜잭션)로 처리한다.
 */
public class DiaryDAO {

	private final ConnectionFactory factory = new ConnectionFactory();

	private static final String SELECT = "SELECT d.DIARY_ID, d.PROPERTY_ID, d.MEMBER_ID, "
			+ "TO_CHAR(d.VISIT_AT, 'YYYY-MM-DD HH24:MI') AS VISIT_AT, d.WEATHER, d.PURPOSE, d.COMPANION_YN, "
			+ "d.SUMMARY, d.PROS, d.CONS, d.NOTES, d.REVISIT_YN, d.SCORE_C1, d.SCORE_C2, d.SCORE_C3, d.SCORE_C4, "
			+ "d.TOTAL_SCORE, TO_CHAR(d.CREATED_AT, 'YYYY-MM-DD HH24:MI') AS CREATED_AT, "
			+ "TO_CHAR(d.UPDATED_AT, 'YYYY-MM-DD HH24:MI') AS UPDATED_AT, p.NAME AS PROPERTY_NAME, "
			+ "(SELECT MIN(ph.PHOTO_ID) FROM IMJ_DIARY_PHOTO ph WHERE ph.DIARY_ID = d.DIARY_ID) AS THUMB_PHOTO_ID "
			+ "FROM IMJ_DIARY d JOIN IMJ_PROPERTY p ON p.PROPERTY_ID = d.PROPERTY_ID ";

	public Connection open() throws SQLException {
		return factory.getConnection();
	}

	public long nextId(Connection conn) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement("SELECT SEQ_IMJ_DIARY.NEXTVAL FROM DUAL");
				ResultSet rs = ps.executeQuery()) {
			rs.next();
			return rs.getLong(1);
		}
	}

	public void insert(Connection conn, DiaryVO d) throws SQLException {
		String sql = "INSERT INTO IMJ_DIARY (DIARY_ID, PROPERTY_ID, MEMBER_ID, VISIT_AT, WEATHER, PURPOSE, COMPANION_YN, "
				+ "SUMMARY, PROS, CONS, NOTES, REVISIT_YN, SCORE_C1, SCORE_C2, SCORE_C3, SCORE_C4, TOTAL_SCORE) "
				+ "VALUES (?, ?, ?, TO_DATE(?, 'YYYY-MM-DD HH24:MI'), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, d.getDiaryId());
			ps.setLong(2, d.getPropertyId());
			ps.setLong(3, d.getMemberId());
			bindBody(ps, 4, d);
			ps.executeUpdate();
		}
	}

	public int update(Connection conn, DiaryVO d) throws SQLException {
		String sql = "UPDATE IMJ_DIARY SET VISIT_AT = TO_DATE(?, 'YYYY-MM-DD HH24:MI'), WEATHER = ?, PURPOSE = ?, "
				+ "COMPANION_YN = ?, SUMMARY = ?, PROS = ?, CONS = ?, NOTES = ?, REVISIT_YN = ?, SCORE_C1 = ?, "
				+ "SCORE_C2 = ?, SCORE_C3 = ?, SCORE_C4 = ?, TOTAL_SCORE = ?, PROPERTY_ID = ?, UPDATED_AT = SYSDATE "
				+ "WHERE DIARY_ID = ? AND MEMBER_ID = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			int i = bindBody(ps, 1, d);
			ps.setLong(i++, d.getPropertyId());
			ps.setLong(i++, d.getDiaryId());
			ps.setLong(i++, d.getMemberId());
			return ps.executeUpdate();
		}
	}

	private int bindBody(PreparedStatement ps, int i, DiaryVO d) throws SQLException {
		JdbcUtil.set(ps, i++, d.getVisitAt());
		JdbcUtil.set(ps, i++, d.getWeather());
		JdbcUtil.set(ps, i++, d.getPurpose());
		JdbcUtil.set(ps, i++, d.isCompanion() ? "Y" : "N");
		JdbcUtil.set(ps, i++, d.getSummary());
		JdbcUtil.set(ps, i++, d.getPros());
		JdbcUtil.set(ps, i++, d.getCons());
		JdbcUtil.set(ps, i++, d.getNotes());
		JdbcUtil.set(ps, i++, d.isRevisit() ? "Y" : "N");
		for (int c = 1; c <= 4; c++) {
			JdbcUtil.set(ps, i++, d.getCategoryScore(c));
		}
		JdbcUtil.set(ps, i++, d.getTotalScore());
		return i;
	}

	/** 항목별 점수를 모두 지우고 새로 넣는다 */
	public void replaceScores(Connection conn, long diaryId, Map<Long, Integer> scores) throws SQLException {
		try (PreparedStatement del = conn.prepareStatement("DELETE FROM IMJ_DIARY_SCORE WHERE DIARY_ID = ?")) {
			del.setLong(1, diaryId);
			del.executeUpdate();
		}
		try (PreparedStatement ins = conn.prepareStatement(
				"INSERT INTO IMJ_DIARY_SCORE (DIARY_ID, ITEM_ID, SCORE) VALUES (?, ?, ?)")) {
			for (Map.Entry<Long, Integer> e : scores.entrySet()) {
				ins.setLong(1, diaryId);
				ins.setLong(2, e.getKey());
				ins.setInt(3, e.getValue());
				ins.addBatch();
			}
			ins.executeBatch();
		}
	}

	/** 매물 종합 평점 = 그 매물 다이어리 종합 평점의 평균, 다이어리가 없으면 NULL (F-16 처리 3, F-20 처리 3) */
	public void refreshPropertyScore(Connection conn, long propertyId) throws SQLException {
		String sql = "UPDATE IMJ_PROPERTY SET AVG_SCORE = "
				+ "(SELECT ROUND(AVG(TOTAL_SCORE), 1) FROM IMJ_DIARY WHERE PROPERTY_ID = ?) WHERE PROPERTY_ID = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, propertyId);
			ps.setLong(2, propertyId);
			ps.executeUpdate();
		}
	}

	/** 다이어리 작성 후 매물 방문 상태 자동 변경 (F-13 처리 4) */
	public void updatePropertyStatus(Connection conn, long propertyId, long memberId, String status) throws SQLException {
		String sql = "UPDATE IMJ_PROPERTY SET VISIT_STATUS = ? WHERE PROPERTY_ID = ? AND MEMBER_ID = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, status);
			ps.setLong(2, propertyId);
			ps.setLong(3, memberId);
			ps.executeUpdate();
		}
	}

	public int delete(Connection conn, long diaryId, long memberId) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement("DELETE FROM IMJ_DIARY WHERE DIARY_ID = ? AND MEMBER_ID = ?")) {
			ps.setLong(1, diaryId);
			ps.setLong(2, memberId);
			return ps.executeUpdate();
		}
	}

	/** 본인 다이어리가 아니면 null */
	public DiaryVO findById(long diaryId, long memberId) throws SQLException {
		List<DiaryVO> l = list(SELECT + "WHERE d.DIARY_ID = ? AND d.MEMBER_ID = ?", diaryId, memberId);
		return l.isEmpty() ? null : l.get(0);
	}

	public Map<Long, Integer> findScores(long diaryId) throws SQLException {
		Map<Long, Integer> scores = new LinkedHashMap<>();
		try (Connection conn = factory.getConnection();
				PreparedStatement ps = conn.prepareStatement("SELECT ITEM_ID, SCORE FROM IMJ_DIARY_SCORE WHERE DIARY_ID = ?")) {
			ps.setLong(1, diaryId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					scores.put(rs.getLong(1), rs.getInt(2));
				}
			}
		}
		return scores;
	}

	/** 목록 (F-14): sort = visit(방문 일자순) | score(종합 평점순) */
	public List<DiaryVO> findByMember(long memberId, String sort) throws SQLException {
		String order = "score".equals(sort)
				? "ORDER BY d.TOTAL_SCORE DESC NULLS LAST, d.VISIT_AT DESC"
				: "ORDER BY d.VISIT_AT DESC, d.DIARY_ID DESC";
		return list(SELECT + "WHERE d.MEMBER_ID = ? " + order, memberId);
	}

	/** 캘린더 보기: [start, end) 기간의 방문 기록 */
	public List<DiaryVO> findByPeriod(long memberId, String start, String end) throws SQLException {
		return list(SELECT + "WHERE d.MEMBER_ID = ? AND d.VISIT_AT >= TO_DATE(?, 'YYYY-MM-DD') "
				+ "AND d.VISIT_AT < TO_DATE(?, 'YYYY-MM-DD') ORDER BY d.VISIT_AT", memberId, start, end);
	}

	/** 매물 비교용 (F-26): 그 매물 다이어리들의 카테고리별·종합 평균, [0]=종합, [1..4]=카테고리 */
	public java.math.BigDecimal[] averageScores(long propertyId, long memberId) throws SQLException {
		String sql = "SELECT ROUND(AVG(TOTAL_SCORE), 1), ROUND(AVG(SCORE_C1), 1), ROUND(AVG(SCORE_C2), 1), "
				+ "ROUND(AVG(SCORE_C3), 1), ROUND(AVG(SCORE_C4), 1) FROM IMJ_DIARY WHERE PROPERTY_ID = ? AND MEMBER_ID = ?";
		java.math.BigDecimal[] r = new java.math.BigDecimal[5];
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, propertyId);
			ps.setLong(2, memberId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					for (int i = 0; i < 5; i++) {
						r[i] = rs.getBigDecimal(i + 1);
					}
				}
			}
		}
		return r;
	}

	/** 매물 상세의 회차별 임장 이력 (F-12) */
	public List<DiaryVO> findByProperty(long propertyId, long memberId) throws SQLException {
		return list(SELECT + "WHERE d.PROPERTY_ID = ? AND d.MEMBER_ID = ? ORDER BY d.VISIT_AT DESC", propertyId, memberId);
	}

	private List<DiaryVO> list(String sql, Object... params) throws SQLException {
		List<DiaryVO> result = new ArrayList<>();
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				JdbcUtil.set(ps, i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					result.add(map(rs));
				}
			}
		}
		return result;
	}

	private DiaryVO map(ResultSet rs) throws SQLException {
		DiaryVO d = new DiaryVO();
		d.setDiaryId(rs.getLong("DIARY_ID"));
		d.setPropertyId(rs.getLong("PROPERTY_ID"));
		d.setMemberId(rs.getLong("MEMBER_ID"));
		d.setVisitAt(rs.getString("VISIT_AT"));
		d.setWeather(rs.getString("WEATHER"));
		d.setPurpose(rs.getString("PURPOSE"));
		d.setCompanion("Y".equals(rs.getString("COMPANION_YN")));
		d.setSummary(rs.getString("SUMMARY"));
		d.setPros(rs.getString("PROS"));
		d.setCons(rs.getString("CONS"));
		d.setNotes(rs.getString("NOTES"));
		d.setRevisit("Y".equals(rs.getString("REVISIT_YN")));
		for (int c = 1; c <= 4; c++) {
			d.setCategoryScore(c, rs.getBigDecimal("SCORE_C" + c));
		}
		d.setTotalScore(rs.getBigDecimal("TOTAL_SCORE"));
		d.setCreatedAt(rs.getString("CREATED_AT"));
		d.setUpdatedAt(rs.getString("UPDATED_AT"));
		d.setPropertyName(rs.getString("PROPERTY_NAME"));
		d.setThumbPhotoId(JdbcUtil.getLong(rs, "THUMB_PHOTO_ID"));
		return d;
	}
}
