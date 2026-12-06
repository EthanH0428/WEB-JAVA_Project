package kr.ac.kopo.imjang.member.vo;

/** IMJ_MEMBER 테이블 한 행 */
public class MemberVO {

	private long memberId;
	private String loginId;
	private String passwordHash;
	private String nickname;
	private String region;
	private String roleCode;
	private String createdAt;

	public long getMemberId() { return memberId; }
	public void setMemberId(long memberId) { this.memberId = memberId; }
	public String getLoginId() { return loginId; }
	public void setLoginId(String loginId) { this.loginId = loginId; }
	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
	public String getNickname() { return nickname; }
	public void setNickname(String nickname) { this.nickname = nickname; }
	public String getRegion() { return region; }
	public void setRegion(String region) { this.region = region; }
	public String getRoleCode() { return roleCode; }
	public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
	public String getCreatedAt() { return createdAt; }
	public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
