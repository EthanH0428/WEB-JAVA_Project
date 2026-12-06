package kr.ac.kopo.imjang.diary.vo;

import kr.ac.kopo.imjang.common.Codes;

/** 체크리스트 점검 항목. memberId가 null이면 관리자 기본 템플릿 */
public class CheckItemVO {

	private long itemId;
	private Long memberId;
	private int category;
	private String itemName;
	private int sortOrder;
	private String useYn;

	public long getItemId() { return itemId; }
	public void setItemId(long itemId) { this.itemId = itemId; }
	public Long getMemberId() { return memberId; }
	public void setMemberId(Long memberId) { this.memberId = memberId; }
	public int getCategory() { return category; }
	public void setCategory(int category) { this.category = category; }
	public String getItemName() { return itemName; }
	public void setItemName(String itemName) { this.itemName = itemName; }
	public int getSortOrder() { return sortOrder; }
	public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
	public String getUseYn() { return useYn; }
	public void setUseYn(String useYn) { this.useYn = useYn; }

	public String getCategoryLabel() { return Codes.label(Codes.CATEGORIES, String.valueOf(category)); }
	public boolean isActive() { return "Y".equals(useYn); }
}
