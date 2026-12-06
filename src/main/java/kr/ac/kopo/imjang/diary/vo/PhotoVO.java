package kr.ac.kopo.imjang.diary.vo;

/** 현장 사진 (파일은 저장 폴더에, DB에는 이름만) */
public class PhotoVO {

	private long photoId;
	private long diaryId;
	private String originalName;
	private String storedName;
	private String caption;
	private int sortOrder;

	public long getPhotoId() { return photoId; }
	public void setPhotoId(long photoId) { this.photoId = photoId; }
	public long getDiaryId() { return diaryId; }
	public void setDiaryId(long diaryId) { this.diaryId = diaryId; }
	public String getOriginalName() { return originalName; }
	public void setOriginalName(String originalName) { this.originalName = originalName; }
	public String getStoredName() { return storedName; }
	public void setStoredName(String storedName) { this.storedName = storedName; }
	public String getCaption() { return caption; }
	public void setCaption(String caption) { this.caption = caption; }
	public int getSortOrder() { return sortOrder; }
	public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
