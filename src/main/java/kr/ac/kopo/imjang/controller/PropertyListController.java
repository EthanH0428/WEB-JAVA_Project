package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;
import kr.ac.kopo.imjang.property.vo.PropertySearch;

/** GET /property/list.do : 매물 목록·검색·필터 (F-10, F-11) */
public class PropertyListController implements Controller {

	private final PropertyService service;

	public PropertyListController(PropertyService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		PropertySearch search = PropertySearch.from(request, memberId);
		request.setAttribute("search", search);
		request.setAttribute("result", service.search(search));
		return "/WEB-INF/views/property/list.jsp";
	}
}
