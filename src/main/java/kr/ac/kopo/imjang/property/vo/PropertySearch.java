package kr.ac.kopo.imjang.property.vo;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.common.ParamUtil;

/** 매물 목록 검색·필터·정렬 조건 (F-10, F-11). 여러 조건은 AND로 결합한다. */
public class PropertySearch {

	public static final int PAGE_SIZE = 12;
	private static final Set<String> SORTS = Set.of("latest", "visit", "score", "priceAsc", "priceDesc");

	private long memberId;
	private String keyword;
	private String region;
	private String propertyType;
	private String dealType;
	private String visitStatus;
	private Long minPrice;
	private Long maxPrice;
	private String sort = "latest";
	private String view = "card";
	private int page = 1;

	public static PropertySearch from(HttpServletRequest r, long memberId) {
		PropertySearch s = new PropertySearch();
		s.memberId = memberId;
		s.keyword = ParamUtil.trim(r.getParameter("keyword"));
		s.region = ParamUtil.trim(r.getParameter("region"));
		s.propertyType = code(r.getParameter("propertyType"), Codes.PROPERTY_TYPES.keySet());
		s.dealType = code(r.getParameter("dealType"), Codes.DEAL_TYPES.keySet());
		s.visitStatus = code(r.getParameter("visitStatus"), Codes.VISIT_STATUSES.keySet());
		s.minPrice = safeLong(r.getParameter("minPrice"));
		s.maxPrice = safeLong(r.getParameter("maxPrice"));
		String sort = r.getParameter("sort");
		s.sort = sort != null && SORTS.contains(sort) ? sort : "latest";
		s.view = "list".equals(r.getParameter("view")) ? "list" : "card";
		s.page = ParamUtil.page(r.getParameter("page"));
		return s;
	}

	private static String code(String v, Set<String> allowed) {
		return v != null && allowed.contains(v) ? v : null;
	}

	private static Long safeLong(String v) {
		try {
			return ParamUtil.toLong(v, "가격");
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/** 검색 조건이 하나라도 있는지 (빈 결과 안내 문구 구분용) */
	public boolean isFiltered() {
		return keyword != null || region != null || propertyType != null || dealType != null
				|| visitStatus != null || minPrice != null || maxPrice != null;
	}

	/** 페이지 번호와 보기 방식을 뺀 조건 쿼리스트링 (페이지 이동·보기 전환 링크용) */
	public String getQuery() {
		StringBuilder sb = new StringBuilder();
		add(sb, "keyword", keyword);
		add(sb, "region", region);
		add(sb, "propertyType", propertyType);
		add(sb, "dealType", dealType);
		add(sb, "visitStatus", visitStatus);
		add(sb, "minPrice", minPrice == null ? null : String.valueOf(minPrice));
		add(sb, "maxPrice", maxPrice == null ? null : String.valueOf(maxPrice));
		add(sb, "sort", sort);
		return sb.toString();
	}

	private static void add(StringBuilder sb, String k, String v) {
		if (v == null) {
			return;
		}
		if (sb.length() > 0) {
			sb.append('&');
		}
		sb.append(k).append('=').append(URLEncoder.encode(v, StandardCharsets.UTF_8));
	}

	public long getMemberId() { return memberId; }
	public String getKeyword() { return keyword; }
	public String getRegion() { return region; }
	public String getPropertyType() { return propertyType; }
	public String getDealType() { return dealType; }
	public String getVisitStatus() { return visitStatus; }
	public Long getMinPrice() { return minPrice; }
	public Long getMaxPrice() { return maxPrice; }
	public String getSort() { return sort; }
	public String getView() { return view; }
	public int getPage() { return page; }
	public void setPage(int page) { this.page = page; }
}
