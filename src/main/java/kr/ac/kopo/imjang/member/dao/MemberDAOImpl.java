package kr.ac.kopo.imjang.member.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import kr.ac.kopo.imjang.member.vo.MemberVO;
import kr.ac.kopo.imjang.util.ConnectionFactory;

/** IMJ_MEMBER 테이블 접근. 입력값은 모두 PreparedStatement 파라미터로 넣는다(Sec-004). */
public class MemberDAOImpl implements MemberDAO {

	private final ConnectionFactory factory = new ConnectionFactory();

	@Override
	public boolean existsByLoginId(String loginId) throws SQLException {
		return exists("SELECT 1 FROM IMJ_MEMBER WHERE LOGIN_ID = ?", loginId);
	}

	@Override
	public boolean existsByNickname(String nickname) throws SQLException {
		return exists("SELECT 1 FROM IMJ_MEMBER WHERE NICKNAME = ?", nickname);
	}

	private boolean exists(String sql, String value) throws SQLException {
		try (Connection conn = factory.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, value);
			try (ResultSet rs = pstmt.executeQuery()) {
				return rs.next();
			}
		}
	}

	@Override
	public void insert(MemberVO member) throws SQLException {
		String sql = "INSERT INTO IMJ_MEMBER (MEMBER_ID, LOGIN_ID, PASSWORD_HASH, NICKNAME, REGION, ROLE_CODE) "
				+ "VALUES (SEQ_IMJ_MEMBER.NEXTVAL, ?, ?, ?, ?, ?)";
		try (Connection conn = factory.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, member.getLoginId());
			pstmt.setString(2, member.getPasswordHash());
			pstmt.setString(3, member.getNickname());
			if (member.getRegion() == null) {
				pstmt.setNull(4, Types.VARCHAR);
			} else {
				pstmt.setString(4, member.getRegion());
			}
			pstmt.setString(5, member.getRoleCode());
			pstmt.executeUpdate();
		}
	}

	@Override
	public MemberVO findByLoginId(String loginId) throws SQLException {
		String sql = "SELECT MEMBER_ID, LOGIN_ID, PASSWORD_HASH, NICKNAME, REGION, ROLE_CODE, "
				+ "TO_CHAR(CREATED_AT, 'YYYY-MM-DD') AS CREATED_AT "
				+ "FROM IMJ_MEMBER WHERE LOGIN_ID = ?";
		try (Connection conn = factory.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, loginId);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (!rs.next()) {
					return null;
				}
				MemberVO member = new MemberVO();
				member.setMemberId(rs.getLong("MEMBER_ID"));
				member.setLoginId(rs.getString("LOGIN_ID"));
				member.setPasswordHash(rs.getString("PASSWORD_HASH"));
				member.setNickname(rs.getString("NICKNAME"));
				member.setRegion(rs.getString("REGION"));
				member.setRoleCode(rs.getString("ROLE_CODE"));
				member.setCreatedAt(rs.getString("CREATED_AT"));
				return member;
			}
		}
	}
}
