package kr.ac.kopo.imjang.common;

import java.util.List;

/** 목록 한 페이지와 전체 건수 */
public class PageResult<T> {

	private final List<T> items;
	private final int total;
	private final int page;
	private final int size;

	public PageResult(List<T> items, int total, int page, int size) {
		this.items = items;
		this.total = total;
		this.page = page;
		this.size = size;
	}

	public List<T> getItems() { return items; }
	public int getTotal() { return total; }
	public int getPage() { return page; }
	public int getSize() { return size; }

	public int getTotalPages() {
		return Math.max(1, (total + size - 1) / size);
	}
}
