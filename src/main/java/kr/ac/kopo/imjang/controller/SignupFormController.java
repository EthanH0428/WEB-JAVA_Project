package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** GET /signup.do : 회원가입 화면 */
public class SignupFormController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (AuthFilter.getLoginUser(request) != null) {
			return "redirect:/main.do";
		}
		return "/WEB-INF/views/member/signupForm.jsp";
	}
}
