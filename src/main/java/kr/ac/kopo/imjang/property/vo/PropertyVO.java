package kr.ac.kopo.imjang.property.vo;

import java.math.BigDecimal;

import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.common.Money;

/** IMJ_PROPERTY 한 행 + 목록 화면용 값 */
public class PropertyVO {

	private long propertyId;
	private long memberId;
	private String name;
	private String propertyType;
	private String dealType;
	private String address;
	private String region;
	private BigDecimal latitude;
	private BigDecimal longitude;
	private Long price;
	private Long monthlyRent;
	private BigDecimal area;
	private Integer floorNo;
	private Integer totalFloor;
	private Integer builtYear;
	private String agentPhone;
	private String visitStatus;
	private BigDecimal avgScore;
	private String createdAt;
	private String updatedAt;
	// 목록·지도 화면용 (다이어리 기능에서 채움)
	private Long thumbPhotoId;
	private String lastVisitAt;
	private int diaryCount;

	public long getPropertyId() { return propertyId; }
	public void setPropertyId(long propertyId) { this.propertyId = propertyId; }
	public long getMemberId() { return memberId; }
	public void setMemberId(long memberId) { this.memberId = memberId; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getPropertyType() { return propertyType; }
	public void setPropertyType(String propertyType) { this.propertyType = propertyType; }
	public String getDealType() { return dealType; }
	public void setDealType(String dealType) { this.dealType = dealType; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public String getRegion() { return region; }
	public void setRegion(String region) { this.region = region; }
	public BigDecimal getLatitude() { return latitude; }
	public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
	public BigDecimal getLongitude() { return longitude; }
	public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
	public Long getPrice() { return price; }
	public void setPrice(Long price) { this.price = price; }
	public Long getMonthlyRent() { return monthlyRent; }
	public void setMonthlyRent(Long monthlyRent) { this.monthlyRent = monthlyRent; }
	public BigDecimal getArea() { return area; }
	public void setArea(BigDecimal area) { this.area = area; }
	public Integer getFloorNo() { return floorNo; }
	public void setFloorNo(Integer floorNo) { this.floorNo = floorNo; }
	public Integer getTotalFloor() { return totalFloor; }
	public void setTotalFloor(Integer totalFloor) { this.totalFloor = totalFloor; }
	public Integer getBuiltYear() { return builtYear; }
	public void setBuiltYear(Integer builtYear) { this.builtYear = builtYear; }
	public String getAgentPhone() { return agentPhone; }
	public void setAgentPhone(String agentPhone) { this.agentPhone = agentPhone; }
	public String getVisitStatus() { return visitStatus; }
	public void setVisitStatus(String visitStatus) { this.visitStatus = visitStatus; }
	public BigDecimal getAvgScore() { return avgScore; }
	public void setAvgScore(BigDecimal avgScore) { this.avgScore = avgScore; }
	public String getCreatedAt() { return createdAt; }
	public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
	public String getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
	public Long getThumbPhotoId() { return thumbPhotoId; }
	public void setThumbPhotoId(Long thumbPhotoId) { this.thumbPhotoId = thumbPhotoId; }
	public String getLastVisitAt() { return lastVisitAt; }
	public void setLastVisitAt(String lastVisitAt) { this.lastVisitAt = lastVisitAt; }
	public int getDiaryCount() { return diaryCount; }
	public void setDiaryCount(int diaryCount) { this.diaryCount = diaryCount; }

	// ---- 화면 표시용
	public String getPropertyTypeLabel() { return Codes.label(Codes.PROPERTY_TYPES, propertyType); }
	public String getDealTypeLabel() { return Codes.label(Codes.DEAL_TYPES, dealType); }
	public String getVisitStatusLabel() { return Codes.label(Codes.VISIT_STATUSES, visitStatus); }

	/** 예: 매매 9억 5,000만 / 월세 1,000만/80만 */
	public String getPriceText() {
		if ("MONTHLY".equals(dealType)) {
			return getDealTypeLabel() + " " + Money.manwon(price) + "/" + Money.manwon(monthlyRent);
		}
		return getDealTypeLabel() + " " + Money.manwon(price);
	}

	public boolean isHasLocation() {
		return latitude != null && longitude != null;
	}

	/** 소수 첫째 자리 평점, 없으면 null */
	public String getScoreText() {
		return avgScore == null ? null : avgScore.setScale(1, java.math.RoundingMode.HALF_UP).toPlainString();
	}
}
