package kr.ac.kopo.imjang.mypage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.util.ConnectionFactory;

/** 내 정보 화면용 조회 (F-06). 기록이 없으면 0으로 표시한다. */
public class MyPageDAO {

	private final ConnectionFactory factory = new ConnectionFactory();

	public MyPageVO load(long memberId) throws SQLException {
		MyPageVO v = new MyPageVO();
		try (Connection conn = factory.getConnection()) {
			try (PreparedStatement ps = conn.prepareStatement(
					"SELECT LOGIN_ID, NICKNAME, REGION, TO_CHAR(CREATED_AT, 'YYYY-MM-DD') AS JOINED_AT FROM IMJ_MEMBER WHERE MEMBER_ID = ?")) {
				ps.setLong(1, memberId);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						v.setLoginId(rs.getString("LOGIN_ID"));
						v.setNickname(rs.getString("NICKNAME"));
						v.setRegion(rs.getString("REGION"));
						v.setJoinedAt(rs.getString("JOINED_AT"));
					}
				}
			}
			try (PreparedStatement ps = conn.prepareStatement(
					"SELECT (SELECT COUNT(*) FROM IMJ_PROPERTY WHERE MEMBER_ID = ?), "
							+ "(SELECT COUNT(*) FROM IMJ_DIARY WHERE MEMBER_ID = ?) FROM DUAL")) {
				ps.setLong(1, memberId);
				ps.setLong(2, memberId);
				try (ResultSet rs = ps.executeQuery()) {
					rs.next();
					v.setPropertyCount(rs.getInt(1));
					v.setDiaryCount(rs.getInt(2));
				}
			}
			// 지역별 방문 횟수: 매물 주소의 시/구 기준 (F-06 비고)
			try (PreparedStatement ps = conn.prepareStatement(
					"SELECT NVL(p.REGION, '지역 미상') AS REGION, COUNT(*) AS CNT FROM IMJ_DIARY d "
							+ "JOIN IMJ_PROPERTY p ON p.PROPERTY_ID = d.PROPERTY_ID WHERE d.MEMBER_ID = ? "
							+ "GROUP BY NVL(p.REGION, '지역 미상') ORDER BY CNT DESC, REGION")) {
				ps.setLong(1, memberId);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						v.getRegionVisits().put(rs.getString("REGION"), rs.getInt("CNT"));
					}
				}
			}
			for (String status : Codes.VISIT_STATUSES.keySet()) {
				v.getStatusCounts().put(Codes.VISIT_STATUSES.get(status), 0);
			}
			try (PreparedStatement ps = conn.prepareStatement(
					"SELECT VISIT_STATUS, COUNT(*) FROM IMJ_PROPERTY WHERE MEMBER_ID = ? GROUP BY VISIT_STATUS")) {
				ps.setLong(1, memberId);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						v.getStatusCounts().put(Codes.label(Codes.VISIT_STATUSES, rs.getString(1)), rs.getInt(2));
					}
				}
			}
		}
		return v;
	}
}
