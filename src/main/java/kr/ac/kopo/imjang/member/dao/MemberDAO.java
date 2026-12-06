package kr.ac.kopo.imjang.member.dao;

import java.sql.SQLException;

import kr.ac.kopo.imjang.member.vo.MemberVO;

public interface MemberDAO {

	boolean existsByLoginId(String loginId) throws SQLException;

	boolean existsByNickname(String nickname) throws SQLException;

	void insert(MemberVO member) throws SQLException;

	/** 없으면 null */
	MemberVO findByLoginId(String loginId) throws SQLException;
}
