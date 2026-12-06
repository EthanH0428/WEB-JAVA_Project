package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** GET /main.do : 메인 대시보드 (로그인 필요, 정책 Q-05) */
public class MainController implements Controller {

	private final PropertyService propertyService;

	public MainController(PropertyService propertyService) {
		this.propertyService = propertyService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (request.getParameter("denied") != null) {
			request.setAttribute("error", "접근 권한이 없습니다.");
		}
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		request.setAttribute("properties", propertyService.findAll(memberId, 200));
		return "/WEB-INF/views/main.jsp";
	}
}
