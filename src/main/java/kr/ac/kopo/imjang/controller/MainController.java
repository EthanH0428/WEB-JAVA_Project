package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET /main.do : 메인 대시보드 (로그인 필요). 지도·매물 목록은 다음 단계에서 구현 */
public class MainController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (request.getParameter("denied") != null) {
			request.setAttribute("error", "접근 권한이 없습니다.");
		}
		return "/WEB-INF/views/main.jsp";
	}
}
