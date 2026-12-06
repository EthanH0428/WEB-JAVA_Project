package kr.ac.kopo.imjang.mypage;

import java.util.LinkedHashMap;
import java.util.Map;

/** 내 정보와 임장 요약 통계 (F-06) */
public class MyPageVO {

	private String loginId;
	private String nickname;
	private String region;
	private String joinedAt;
	private int propertyCount;
	private int diaryCount;
	private final Map<String, Integer> regionVisits = new LinkedHashMap<>();
	private final Map<String, Integer> statusCounts = new LinkedHashMap<>();

	public String getLoginId() { return loginId; }
	public void setLoginId(String loginId) { this.loginId = loginId; }
	public String getNickname() { return nickname; }
	public void setNickname(String nickname) { this.nickname = nickname; }
	public String getRegion() { return region; }
	public void setRegion(String region) { this.region = region; }
	public String getJoinedAt() { return joinedAt; }
	public void setJoinedAt(String joinedAt) { this.joinedAt = joinedAt; }
	public int getPropertyCount() { return propertyCount; }
	public void setPropertyCount(int propertyCount) { this.propertyCount = propertyCount; }
	public int getDiaryCount() { return diaryCount; }
	public void setDiaryCount(int diaryCount) { this.diaryCount = diaryCount; }
	/** 지역(시/구)별 방문 횟수 */
	public Map<String, Integer> getRegionVisits() { return regionVisits; }
	/** 방문 상태별 매물 수 */
	public Map<String, Integer> getStatusCounts() { return statusCounts; }
}
