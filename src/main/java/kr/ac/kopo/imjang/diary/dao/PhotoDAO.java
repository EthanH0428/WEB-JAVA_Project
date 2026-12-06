package kr.ac.kopo.imjang.diary.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import kr.ac.kopo.imjang.diary.vo.PhotoVO;
import kr.ac.kopo.imjang.util.ConnectionFactory;

/** IMJ_DIARY_PHOTO 접근. 사진 소유자는 다이어리의 MEMBER_ID로 확인한다. */
public class PhotoDAO {

	private final ConnectionFactory factory = new ConnectionFactory();
	private static final String SELECT = "SELECT ph.PHOTO_ID, ph.DIARY_ID, ph.ORIGINAL_NAME, ph.STORED_NAME, ph.CAPTION, ph.SORT_ORDER "
			+ "FROM IMJ_DIARY_PHOTO ph ";

	public void insert(PhotoVO p) throws SQLException {
		String sql = "INSERT INTO IMJ_DIARY_PHOTO (PHOTO_ID, DIARY_ID, ORIGINAL_NAME, STORED_NAME, CAPTION, SORT_ORDER) "
				+ "VALUES (SEQ_IMJ_DIARY_PHOTO.NEXTVAL, ?, ?, ?, ?, "
				+ "(SELECT NVL(MAX(SORT_ORDER), 0) + 1 FROM IMJ_DIARY_PHOTO WHERE DIARY_ID = ?))";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, p.getDiaryId());
			ps.setString(2, p.getOriginalName());
			ps.setString(3, p.getStoredName());
			ps.setString(4, p.getCaption());
			ps.setLong(5, p.getDiaryId());
			ps.executeUpdate();
		}
	}

	public int countByDiary(long diaryId) throws SQLException {
		try (Connection conn = factory.getConnection();
				PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM IMJ_DIARY_PHOTO WHERE DIARY_ID = ?")) {
			ps.setLong(1, diaryId);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		}
	}

	public List<PhotoVO> findByDiary(long diaryId) throws SQLException {
		return list(SELECT + "WHERE ph.DIARY_ID = ? ORDER BY ph.SORT_ORDER, ph.PHOTO_ID", diaryId);
	}

	/** 본인 다이어리의 사진이 아니면 null */
	public PhotoVO findOwned(long photoId, long memberId) throws SQLException {
		List<PhotoVO> l = list(SELECT + "JOIN IMJ_DIARY d ON d.DIARY_ID = ph.DIARY_ID WHERE ph.PHOTO_ID = ? AND d.MEMBER_ID = ?",
				photoId, memberId);
		return l.isEmpty() ? null : l.get(0);
	}

	public void delete(long photoId) throws SQLException {
		try (Connection conn = factory.getConnection();
				PreparedStatement ps = conn.prepareStatement("DELETE FROM IMJ_DIARY_PHOTO WHERE PHOTO_ID = ?")) {
			ps.setLong(1, photoId);
			ps.executeUpdate();
		}
	}

	/** 다이어리 삭제 전에 지울 파일 이름 */
	public List<String> storedNamesByDiary(long diaryId) throws SQLException {
		return names("SELECT STORED_NAME FROM IMJ_DIARY_PHOTO WHERE DIARY_ID = ?", diaryId);
	}

	/** 매물 삭제 전에 지울 파일 이름 */
	public List<String> storedNamesByProperty(long propertyId) throws SQLException {
		return names("SELECT ph.STORED_NAME FROM IMJ_DIARY_PHOTO ph JOIN IMJ_DIARY d ON d.DIARY_ID = ph.DIARY_ID "
				+ "WHERE d.PROPERTY_ID = ?", propertyId);
	}

	private List<String> names(String sql, long id) throws SQLException {
		List<String> result = new ArrayList<>();
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					result.add(rs.getString(1));
				}
			}
		}
		return result;
	}

	private List<PhotoVO> list(String sql, long... params) throws SQLException {
		List<PhotoVO> result = new ArrayList<>();
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) {
				ps.setLong(i + 1, params[i]);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					PhotoVO p = new PhotoVO();
					p.setPhotoId(rs.getLong("PHOTO_ID"));
					p.setDiaryId(rs.getLong("DIARY_ID"));
					p.setOriginalName(rs.getString("ORIGINAL_NAME"));
					p.setStoredName(rs.getString("STORED_NAME"));
					p.setCaption(rs.getString("CAPTION"));
					p.setSortOrder(rs.getInt("SORT_ORDER"));
					result.add(p);
				}
			}
		}
		return result;
	}
}
