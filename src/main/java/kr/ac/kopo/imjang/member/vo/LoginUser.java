package kr.ac.kopo.imjang.member.vo;

import java.io.Serializable;

/**
 * 세션에 저장하는 로그인 사용자 정보 (세션 이름: "loginUser").
 * 비밀번호 해시는 세션에 넣지 않는다.
 */
public class LoginUser implements Serializable {

	private static final long serialVersionUID = 1L;

	private final long memberId;
	private final String loginId;
	private final String nickname;
	private final String roleCode;

	public LoginUser(long memberId, String loginId, String nickname, String roleCode) {
		this.memberId = memberId;
		this.loginId = loginId;
		this.nickname = nickname;
		this.roleCode = roleCode;
	}

	public long getMemberId() { return memberId; }
	public String getLoginId() { return loginId; }
	public String getNickname() { return nickname; }
	public String getRoleCode() { return roleCode; }

	/** JSP에서 ${loginUser.admin} 으로 사용 */
	public boolean isAdmin() {
		return "ADMIN".equals(roleCode);
	}
}
