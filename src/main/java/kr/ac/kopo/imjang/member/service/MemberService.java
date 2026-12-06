package kr.ac.kopo.imjang.member.service;

import java.sql.SQLException;

import kr.ac.kopo.imjang.member.vo.LoginUser;

public interface MemberService {

	/**
	 * 회원가입 (F-01). 입력이 잘못되면 IllegalArgumentException에 화면에 보여줄 메시지를 담아 던진다.
	 */
	void signup(String loginId, String password, String passwordConfirm,
			String nickname, String region, boolean agreed) throws SQLException;

	/** 로그인 (F-02). 아이디·비밀번호가 맞지 않으면 null */
	LoginUser login(String loginId, String password) throws SQLException;
}
