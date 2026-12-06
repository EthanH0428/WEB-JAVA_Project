package kr.ac.kopo.imjang.notice.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.notice.vo.NoticeVO;
import kr.ac.kopo.imjang.util.ConnectionFactory;
import kr.ac.kopo.imjang.util.JdbcUtil;

/** IMJ_NOTICE 접근 */
public class NoticeDAO {

	private final ConnectionFactory factory = new ConnectionFactory();
	private static final String SELECT = "SELECT n.NOTICE_ID, n.MEMBER_ID, m.NICKNAME AS AUTHOR_NAME, n.CATEGORY, n.TITLE, n.CONTENT, "
			+ "n.PINNED_YN, n.VIEW_COUNT, TO_CHAR(n.CREATED_AT, 'YYYY-MM-DD') AS CREATED_AT, "
			+ "TO_CHAR(n.UPDATED_AT, 'YYYY-MM-DD HH24:MI') AS UPDATED_AT "
			+ "FROM IMJ_NOTICE n LEFT JOIN IMJ_MEMBER m ON m.MEMBER_ID = n.MEMBER_ID ";

	/** 목록 (F-24): 고정 글 먼저, 그다음 최신순 */
	public List<NoticeVO> search(String category, String keyword) throws SQLException {
		StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1 ");
		List<Object> params = new ArrayList<>();
		if (category != null) {
			sql.append("AND n.CATEGORY = ? ");
			params.add(category);
		}
		if (keyword != null) {
			sql.append("AND (n.TITLE LIKE ? ESCAPE '\\' OR n.CONTENT LIKE ? ESCAPE '\\') ");
			params.add(ParamUtil.like(keyword));
			params.add(ParamUtil.like(keyword));
		}
		sql.append("ORDER BY CASE n.PINNED_YN WHEN 'Y' THEN 0 ELSE 1 END, n.CREATED_AT DESC, n.NOTICE_ID DESC FETCH FIRST 200 ROWS ONLY");
		return list(sql.toString(), params.toArray());
	}

	public NoticeVO findById(long noticeId) throws SQLException {
		List<NoticeVO> l = list(SELECT + "WHERE n.NOTICE_ID = ?", noticeId);
		return l.isEmpty() ? null : l.get(0);
	}

	public void increaseView(long noticeId) throws SQLException {
		update("UPDATE IMJ_NOTICE SET VIEW_COUNT = VIEW_COUNT + 1 WHERE NOTICE_ID = ?", noticeId);
	}

	public long insert(NoticeVO n) throws SQLException {
		long id;
		try (Connection conn = factory.getConnection();
				PreparedStatement ps = conn.prepareStatement("SELECT SEQ_IMJ_NOTICE.NEXTVAL FROM DUAL");
				ResultSet rs = ps.executeQuery()) {
			rs.next();
			id = rs.getLong(1);
		}
		update("INSERT INTO IMJ_NOTICE (NOTICE_ID, MEMBER_ID, CATEGORY, TITLE, CONTENT, PINNED_YN) VALUES (?, ?, ?, ?, ?, ?)",
				id, n.getMemberId(), n.getCategory(), n.getTitle(), n.getContent(), n.isPinned() ? "Y" : "N");
		return id;
	}

	public int updateNotice(NoticeVO n) throws SQLException {
		return update("UPDATE IMJ_NOTICE SET CATEGORY = ?, TITLE = ?, CONTENT = ?, PINNED_YN = ?, UPDATED_AT = SYSDATE "
				+ "WHERE NOTICE_ID = ?", n.getCategory(), n.getTitle(), n.getContent(), n.isPinned() ? "Y" : "N", n.getNoticeId());
	}

	public int delete(long noticeId) throws SQLException {
		return update("DELETE FROM IMJ_NOTICE WHERE NOTICE_ID = ?", noticeId);
	}

	private int update(String sql, Object... params) throws SQLException {
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				JdbcUtil.set(ps, i + 1, params[i]);
			}
			return ps.executeUpdate();
		}
	}

	private List<NoticeVO> list(String sql, Object... params) throws SQLException {
		List<NoticeVO> result = new ArrayList<>();
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				JdbcUtil.set(ps, i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					NoticeVO n = new NoticeVO();
					n.setNoticeId(rs.getLong("NOTICE_ID"));
					n.setMemberId(JdbcUtil.getLong(rs, "MEMBER_ID"));
					n.setAuthorName(rs.getString("AUTHOR_NAME"));
					n.setCategory(rs.getString("CATEGORY"));
					n.setTitle(rs.getString("TITLE"));
					n.setContent(rs.getString("CONTENT"));
					n.setPinned("Y".equals(rs.getString("PINNED_YN")));
					n.setViewCount(rs.getInt("VIEW_COUNT"));
					n.setCreatedAt(rs.getString("CREATED_AT"));
					n.setUpdatedAt(rs.getString("UPDATED_AT"));
					result.add(n);
				}
			}
		}
		return result;
	}
}
