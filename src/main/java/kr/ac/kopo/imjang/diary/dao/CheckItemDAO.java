package kr.ac.kopo.imjang.diary.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import kr.ac.kopo.imjang.diary.vo.CheckItemVO;
import kr.ac.kopo.imjang.util.ConnectionFactory;
import kr.ac.kopo.imjang.util.JdbcUtil;

/** IMJ_CHECK_ITEM 접근 */
public class CheckItemDAO {

	private final ConnectionFactory factory = new ConnectionFactory();
	private static final String SELECT = "SELECT ITEM_ID, MEMBER_ID, CATEGORY, ITEM_NAME, SORT_ORDER, USE_YN FROM IMJ_CHECK_ITEM ";
	private static final String ORDER = " ORDER BY CATEGORY, SORT_ORDER, ITEM_ID";

	/** 다이어리 작성에 쓰는 기본 템플릿 중 사용 중인 항목 (F-19) */
	public List<CheckItemVO> findActiveTemplate() throws SQLException {
		return list(SELECT + "WHERE MEMBER_ID IS NULL AND USE_YN = 'Y'" + ORDER);
	}

	/** 다이어리에 이미 점수가 매겨진 항목 (비활성화된 항목도 포함해 과거 점수 보존) */
	public List<CheckItemVO> findScoredInDiary(long diaryId) throws SQLException {
		return list(SELECT + "WHERE ITEM_ID IN (SELECT ITEM_ID FROM IMJ_DIARY_SCORE WHERE DIARY_ID = ?)" + ORDER, diaryId);
	}

	/** 관리자: 기본 템플릿 전체 (비활성 포함) */
	public List<CheckItemVO> findAllTemplate() throws SQLException {
		return list(SELECT + "WHERE MEMBER_ID IS NULL" + ORDER);
	}

	public CheckItemVO findTemplate(long itemId) throws SQLException {
		List<CheckItemVO> l = list(SELECT + "WHERE ITEM_ID = ? AND MEMBER_ID IS NULL", itemId);
		return l.isEmpty() ? null : l.get(0);
	}

	public void insertTemplate(CheckItemVO item) throws SQLException {
		String sql = "INSERT INTO IMJ_CHECK_ITEM (ITEM_ID, CATEGORY, ITEM_NAME, SORT_ORDER, USE_YN) "
				+ "VALUES (SEQ_IMJ_CHECK_ITEM.NEXTVAL, ?, ?, ?, ?)";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, item.getCategory());
			ps.setString(2, item.getItemName());
			ps.setInt(3, item.getSortOrder());
			ps.setString(4, item.getUseYn());
			ps.executeUpdate();
		}
	}

	public int updateTemplate(CheckItemVO item) throws SQLException {
		String sql = "UPDATE IMJ_CHECK_ITEM SET CATEGORY = ?, ITEM_NAME = ?, SORT_ORDER = ?, USE_YN = ? "
				+ "WHERE ITEM_ID = ? AND MEMBER_ID IS NULL";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, item.getCategory());
			ps.setString(2, item.getItemName());
			ps.setInt(3, item.getSortOrder());
			ps.setString(4, item.getUseYn());
			ps.setLong(5, item.getItemId());
			return ps.executeUpdate();
		}
	}

	private List<CheckItemVO> list(String sql, Object... params) throws SQLException {
		List<CheckItemVO> result = new ArrayList<>();
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				JdbcUtil.set(ps, i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					CheckItemVO item = new CheckItemVO();
					item.setItemId(rs.getLong("ITEM_ID"));
					item.setMemberId(JdbcUtil.getLong(rs, "MEMBER_ID"));
					item.setCategory(rs.getInt("CATEGORY"));
					item.setItemName(rs.getString("ITEM_NAME"));
					item.setSortOrder(rs.getInt("SORT_ORDER"));
					item.setUseYn(rs.getString("USE_YN"));
					result.add(item);
				}
			}
		}
		return result;
	}
}
