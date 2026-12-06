package kr.ac.kopo.imjang.notice.vo;

import kr.ac.kopo.imjang.common.Codes;

/** 공지사항·임장 가이드 게시글 */
public class NoticeVO {

	private long noticeId;
	private Long memberId;
	private String authorName;
	private String category;
	private String title;
	private String content;
	private boolean pinned;
	private int viewCount;
	private String createdAt;
	private String updatedAt;

	public long getNoticeId() { return noticeId; }
	public void setNoticeId(long noticeId) { this.noticeId = noticeId; }
	public Long getMemberId() { return memberId; }
	public void setMemberId(Long memberId) { this.memberId = memberId; }
	public String getAuthorName() { return authorName == null ? "운영자" : authorName; }
	public void setAuthorName(String authorName) { this.authorName = authorName; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getContent() { return content; }
	public void setContent(String content) { this.content = content; }
	public boolean isPinned() { return pinned; }
	public void setPinned(boolean pinned) { this.pinned = pinned; }
	public int getViewCount() { return viewCount; }
	public void setViewCount(int viewCount) { this.viewCount = viewCount; }
	public String getCreatedAt() { return createdAt; }
	public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
	public String getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

	public String getCategoryLabel() { return Codes.label(Codes.NOTICE_CATEGORIES, category); }
}
