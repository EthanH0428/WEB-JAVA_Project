package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** GET /login.do : 로그인 화면 */
public class LoginFormController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (AuthFilter.getLoginUser(request) != null) {
			return "redirect:/main.do";
		}
		if (request.getParameter("joined") != null) {
			request.setAttribute("info", "회원가입이 완료되었습니다. 로그인해 주세요.");
		} else if (request.getParameter("required") != null) {
			request.setAttribute("info", "로그인이 필요한 서비스입니다.");
		} else if (request.getParameter("logout") != null) {
			request.setAttribute("info", "로그아웃되었습니다.");
		}
		return "/WEB-INF/views/member/loginForm.jsp";
	}
}
