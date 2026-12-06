package kr.ac.kopo.imjang.property.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.property.vo.PropertySearch;
import kr.ac.kopo.imjang.property.vo.PropertyVO;
import kr.ac.kopo.imjang.util.ConnectionFactory;
import kr.ac.kopo.imjang.util.JdbcUtil;

/** IMJ_PROPERTY 접근. 모든 조회·수정·삭제는 MEMBER_ID 조건으로 본인 매물만 다룬다 (Sec-002). */
public class PropertyDAO {

	private final ConnectionFactory factory = new ConnectionFactory();

	/** 목록·상세 공통 SELECT. 대표 사진·최근 방문일·다이어리 수는 다이어리 테이블에서 가져온다. */
	static final String SELECT = "SELECT p.PROPERTY_ID, p.MEMBER_ID, p.NAME, p.PROPERTY_TYPE, p.DEAL_TYPE, p.ADDRESS, p.REGION, "
			+ "p.LATITUDE, p.LONGITUDE, p.PRICE, p.MONTHLY_RENT, p.AREA, p.FLOOR_NO, p.TOTAL_FLOOR, p.BUILT_YEAR, "
			+ "p.AGENT_PHONE, p.VISIT_STATUS, p.AVG_SCORE, "
			+ "TO_CHAR(p.CREATED_AT, 'YYYY-MM-DD') AS CREATED_AT, TO_CHAR(p.UPDATED_AT, 'YYYY-MM-DD HH24:MI') AS UPDATED_AT, "
			+ PropertyExtra.COLUMNS
			+ " FROM IMJ_PROPERTY p ";

	public long nextId() throws SQLException {
		try (Connection conn = factory.getConnection();
				PreparedStatement ps = conn.prepareStatement("SELECT SEQ_IMJ_PROPERTY.NEXTVAL FROM DUAL");
				ResultSet rs = ps.executeQuery()) {
			rs.next();
			return rs.getLong(1);
		}
	}

	public void insert(PropertyVO p) throws SQLException {
		String sql = "INSERT INTO IMJ_PROPERTY (PROPERTY_ID, MEMBER_ID, NAME, PROPERTY_TYPE, DEAL_TYPE, ADDRESS, REGION, "
				+ "LATITUDE, LONGITUDE, PRICE, MONTHLY_RENT, AREA, FLOOR_NO, TOTAL_FLOOR, BUILT_YEAR, AGENT_PHONE, VISIT_STATUS) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			int i = 1;
			ps.setLong(i++, p.getPropertyId());
			ps.setLong(i++, p.getMemberId());
			i = bindBody(ps, i, p);
			ps.executeUpdate();
		}
	}

	public int update(PropertyVO p) throws SQLException {
		String sql = "UPDATE IMJ_PROPERTY SET NAME = ?, PROPERTY_TYPE = ?, DEAL_TYPE = ?, ADDRESS = ?, REGION = ?, "
				+ "LATITUDE = ?, LONGITUDE = ?, PRICE = ?, MONTHLY_RENT = ?, AREA = ?, FLOOR_NO = ?, TOTAL_FLOOR = ?, "
				+ "BUILT_YEAR = ?, AGENT_PHONE = ?, VISIT_STATUS = ?, UPDATED_AT = SYSDATE "
				+ "WHERE PROPERTY_ID = ? AND MEMBER_ID = ?";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			int i = bindBody(ps, 1, p);
			ps.setLong(i++, p.getPropertyId());
			ps.setLong(i++, p.getMemberId());
			return ps.executeUpdate();
		}
	}

	private int bindBody(PreparedStatement ps, int i, PropertyVO p) throws SQLException {
		JdbcUtil.set(ps, i++, p.getName());
		JdbcUtil.set(ps, i++, p.getPropertyType());
		JdbcUtil.set(ps, i++, p.getDealType());
		JdbcUtil.set(ps, i++, p.getAddress());
		JdbcUtil.set(ps, i++, p.getRegion());
		JdbcUtil.set(ps, i++, p.getLatitude());
		JdbcUtil.set(ps, i++, p.getLongitude());
		JdbcUtil.set(ps, i++, p.getPrice());
		JdbcUtil.set(ps, i++, p.getMonthlyRent());
		JdbcUtil.set(ps, i++, p.getArea());
		JdbcUtil.set(ps, i++, p.getFloorNo());
		JdbcUtil.set(ps, i++, p.getTotalFloor());
		JdbcUtil.set(ps, i++, p.getBuiltYear());
		JdbcUtil.set(ps, i++, p.getAgentPhone());
		JdbcUtil.set(ps, i++, p.getVisitStatus());
		return i;
	}

	/** 본인 매물이 아니거나 없으면 null */
	public PropertyVO findById(long propertyId, long memberId) throws SQLException {
		String sql = SELECT + "WHERE p.PROPERTY_ID = ? AND p.MEMBER_ID = ?";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, propertyId);
			ps.setLong(2, memberId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}

	public int count(PropertySearch s) throws SQLException {
		List<Object> params = new ArrayList<>();
		String sql = "SELECT COUNT(*) FROM IMJ_PROPERTY p " + where(s, params);
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			bind(ps, params);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		}
	}

	public List<PropertyVO> search(PropertySearch s) throws SQLException {
		List<Object> params = new ArrayList<>();
		String sql = SELECT + where(s, params) + orderBy(s.getSort())
				+ " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
		params.add((s.getPage() - 1) * PropertySearch.PAGE_SIZE);
		params.add(PropertySearch.PAGE_SIZE);
		return list(sql, params);
	}

	/** 메인 대시보드·지도·비교 선택용: 본인 매물 전체 (최신순, 최대 limit개) */
	public List<PropertyVO> findAll(long memberId, int limit) throws SQLException {
		String sql = SELECT + "WHERE p.MEMBER_ID = ? ORDER BY p.CREATED_AT DESC, p.PROPERTY_ID DESC FETCH FIRST ? ROWS ONLY";
		List<Object> params = new ArrayList<>();
		params.add(memberId);
		params.add(limit);
		return list(sql, params);
	}

	public int delete(long propertyId, long memberId) throws SQLException {
		String sql = "DELETE FROM IMJ_PROPERTY WHERE PROPERTY_ID = ? AND MEMBER_ID = ?";
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, propertyId);
			ps.setLong(2, memberId);
			return ps.executeUpdate();
		}
	}

	private String where(PropertySearch s, List<Object> params) {
		StringBuilder w = new StringBuilder("WHERE p.MEMBER_ID = ? ");
		params.add(s.getMemberId());
		if (s.getKeyword() != null) {
			String like = ParamUtil.like(s.getKeyword());
			w.append("AND (p.NAME LIKE ? ESCAPE '\\' OR p.ADDRESS LIKE ? ESCAPE '\\'")
					.append(PropertyExtra.KEYWORD_MEMO).append(") ");
			params.add(like);
			params.add(like);
			for (int i = 0; i < PropertyExtra.KEYWORD_MEMO_PARAMS; i++) {
				params.add(like);
			}
		}
		if (s.getRegion() != null) {
			w.append("AND p.ADDRESS LIKE ? ESCAPE '\\' ");
			params.add(ParamUtil.like(s.getRegion()));
		}
		if (s.getPropertyType() != null) {
			w.append("AND p.PROPERTY_TYPE = ? ");
			params.add(s.getPropertyType());
		}
		if (s.getDealType() != null) {
			w.append("AND p.DEAL_TYPE = ? ");
			params.add(s.getDealType());
		}
		if (s.getVisitStatus() != null) {
			w.append("AND p.VISIT_STATUS = ? ");
			params.add(s.getVisitStatus());
		}
		if (s.getMinPrice() != null) {
			w.append("AND p.PRICE >= ? ");
			params.add(s.getMinPrice());
		}
		if (s.getMaxPrice() != null) {
			w.append("AND p.PRICE <= ? ");
			params.add(s.getMaxPrice());
		}
		return w.toString();
	}

	/** 정렬 기준은 정해진 값만 SQL로 바꾼다 (사용자 입력을 SQL에 넣지 않음) */
	private String orderBy(String sort) {
		switch (sort) {
		case "visit":
			return "ORDER BY LAST_VISIT_AT DESC NULLS LAST, p.PROPERTY_ID DESC";
		case "score":
			return "ORDER BY p.AVG_SCORE DESC NULLS LAST, p.PROPERTY_ID DESC";
		case "priceAsc":
			return "ORDER BY p.PRICE ASC, p.PROPERTY_ID DESC";
		case "priceDesc":
			return "ORDER BY p.PRICE DESC, p.PROPERTY_ID DESC";
		default:
			return "ORDER BY p.CREATED_AT DESC, p.PROPERTY_ID DESC";
		}
	}

	private List<PropertyVO> list(String sql, List<Object> params) throws SQLException {
		List<PropertyVO> result = new ArrayList<>();
		try (Connection conn = factory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			bind(ps, params);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					result.add(map(rs));
				}
			}
		}
		return result;
	}

	private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
		for (int i = 0; i < params.size(); i++) {
			JdbcUtil.set(ps, i + 1, params.get(i));
		}
	}

	static PropertyVO map(ResultSet rs) throws SQLException {
		PropertyVO p = new PropertyVO();
		p.setPropertyId(rs.getLong("PROPERTY_ID"));
		p.setMemberId(rs.getLong("MEMBER_ID"));
		p.setName(rs.getString("NAME"));
		p.setPropertyType(rs.getString("PROPERTY_TYPE"));
		p.setDealType(rs.getString("DEAL_TYPE"));
		p.setAddress(rs.getString("ADDRESS"));
		p.setRegion(rs.getString("REGION"));
		p.setLatitude(rs.getBigDecimal("LATITUDE"));
		p.setLongitude(rs.getBigDecimal("LONGITUDE"));
		p.setPrice(JdbcUtil.getLong(rs, "PRICE"));
		p.setMonthlyRent(JdbcUtil.getLong(rs, "MONTHLY_RENT"));
		p.setArea(rs.getBigDecimal("AREA"));
		p.setFloorNo(JdbcUtil.getInt(rs, "FLOOR_NO"));
		p.setTotalFloor(JdbcUtil.getInt(rs, "TOTAL_FLOOR"));
		p.setBuiltYear(JdbcUtil.getInt(rs, "BUILT_YEAR"));
		p.setAgentPhone(rs.getString("AGENT_PHONE"));
		p.setVisitStatus(rs.getString("VISIT_STATUS"));
		p.setAvgScore(rs.getBigDecimal("AVG_SCORE"));
		p.setCreatedAt(rs.getString("CREATED_AT"));
		p.setUpdatedAt(rs.getString("UPDATED_AT"));
		p.setThumbPhotoId(JdbcUtil.getLong(rs, "THUMB_PHOTO_ID"));
		p.setLastVisitAt(rs.getString("LAST_VISIT_AT"));
		p.setDiaryCount(rs.getInt("DIARY_COUNT"));
		return p;
	}
}
