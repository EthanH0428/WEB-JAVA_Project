package kr.ac.kopo.imjang.diary.vo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import kr.ac.kopo.imjang.common.Codes;

/** IMJ_DIARY 한 행 + 화면용 값 */
public class DiaryVO {

	private long diaryId;
	private long propertyId;
	private long memberId;
	private String visitAt; // yyyy-MM-dd HH:mm
	private String weather;
	private String purpose;
	private boolean companion;
	private String summary;
	private String pros;
	private String cons;
	private String notes;
	private boolean revisit;
	private BigDecimal[] categoryScores = new BigDecimal[5]; // 1~4 사용
	private BigDecimal totalScore;
	private String createdAt;
	private String updatedAt;
	// 화면용
	private String propertyName;
	private Long thumbPhotoId;
	private List<PhotoVO> photos = new ArrayList<>();
	private List<CheckItemVO> items = new ArrayList<>();
	private Map<Long, Integer> scores;

	public long getDiaryId() { return diaryId; }
	public void setDiaryId(long diaryId) { this.diaryId = diaryId; }
	public long getPropertyId() { return propertyId; }
	public void setPropertyId(long propertyId) { this.propertyId = propertyId; }
	public long getMemberId() { return memberId; }
	public void setMemberId(long memberId) { this.memberId = memberId; }
	public String getVisitAt() { return visitAt; }
	public void setVisitAt(String visitAt) { this.visitAt = visitAt; }
	public String getWeather() { return weather; }
	public void setWeather(String weather) { this.weather = weather; }
	public String getPurpose() { return purpose; }
	public void setPurpose(String purpose) { this.purpose = purpose; }
	public boolean isCompanion() { return companion; }
	public void setCompanion(boolean companion) { this.companion = companion; }
	public String getSummary() { return summary; }
	public void setSummary(String summary) { this.summary = summary; }
	public String getPros() { return pros; }
	public void setPros(String pros) { this.pros = pros; }
	public String getCons() { return cons; }
	public void setCons(String cons) { this.cons = cons; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public boolean isRevisit() { return revisit; }
	public void setRevisit(boolean revisit) { this.revisit = revisit; }
	public BigDecimal getCategoryScore(int c) { return categoryScores[c]; }
	public void setCategoryScore(int c, BigDecimal v) { categoryScores[c] = v; }
	public BigDecimal getTotalScore() { return totalScore; }
	public void setTotalScore(BigDecimal totalScore) { this.totalScore = totalScore; }
	public String getCreatedAt() { return createdAt; }
	public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
	public String getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
	public String getPropertyName() { return propertyName; }
	public void setPropertyName(String propertyName) { this.propertyName = propertyName; }
	public Long getThumbPhotoId() { return thumbPhotoId; }
	public void setThumbPhotoId(Long thumbPhotoId) { this.thumbPhotoId = thumbPhotoId; }
	public List<PhotoVO> getPhotos() { return photos; }
	public void setPhotos(List<PhotoVO> photos) { this.photos = photos; }
	public List<CheckItemVO> getItems() { return items; }
	public void setItems(List<CheckItemVO> items) { this.items = items; }
	public Map<Long, Integer> getScores() { return scores; }
	public void setScores(Map<Long, Integer> scores) { this.scores = scores; }

	// ---- 화면 표시용
	public String getPurposeLabel() { return Codes.label(Codes.PURPOSES, purpose); }
	public String getVisitDate() { return visitAt == null ? "" : visitAt.substring(0, 10); }
	public String getTotalText() { return totalScore == null ? "미평가" : totalScore.toPlainString(); }

	public List<CategoryScore> getCategoryList() {
		List<CategoryScore> list = new ArrayList<>();
		for (int c = 1; c <= 4; c++) {
			list.add(new CategoryScore(c, categoryScores[c]));
		}
		return list;
	}
}
