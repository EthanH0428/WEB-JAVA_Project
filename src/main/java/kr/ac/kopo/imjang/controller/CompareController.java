package kr.ac.kopo.imjang.controller;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.compare.CompareService;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** GET /compare/view.do?ids=1&ids=2 : 매물 비교 (F-26). 선택이 없으면 고르는 화면만 보여 준다. */
public class CompareController implements Controller {

	private final CompareService service;
	private final PropertyService propertyService;

	public CompareController(CompareService service, PropertyService propertyService) {
		this.service = service;
		this.propertyService = propertyService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		List<Long> ids = new ArrayList<>();
		String[] values = request.getParameterValues("ids");
		if (values != null) {
			for (String v : values) {
				Long id = ParamUtil.id(v);
				if (id != null) {
					ids.add(id);
				}
			}
		}
		List<String> selected = new ArrayList<>();
		for (Long id : ids) {
			selected.add(String.valueOf(id));
		}
		request.setAttribute("selected", selected);
		request.setAttribute("properties", propertyService.findAll(memberId, 200));

		if (values != null && ids.size() != 1) {
			try {
				request.setAttribute("items", service.compare(ids, memberId));
			} catch (IllegalArgumentException | NotFoundException e) {
				request.setAttribute("error", e.getMessage());
			}
		} else if (ids.size() == 1) {
			request.setAttribute("info", "함께 비교할 매물을 1~2개 더 선택해 주세요.");
		}
		return "/WEB-INF/views/compare/view.jsp";
	}
}
