package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.member.service.MemberService;
import kr.ac.kopo.imjang.member.vo.LoginUser;

/** POST /loginProcess.do : 로그인 (F-02) */
public class LoginProcessController implements Controller {

	private final MemberService memberService;

	public LoginProcessController(MemberService memberService) {
		this.memberService = memberService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String loginId = request.getParameter("loginId");
		String password = request.getParameter("password");

		if (loginId == null || loginId.isBlank() || password == null || password.isEmpty()) {
			request.setAttribute("error", "아이디와 비밀번호를 입력해 주세요.");
			request.setAttribute("loginId", loginId);
			return "/WEB-INF/views/member/loginForm.jsp";
		}

		LoginUser user = memberService.login(loginId, password);
		if (user == null) {
			request.setAttribute("error", "아이디 또는 비밀번호가 일치하지 않습니다.");
			request.setAttribute("loginId", loginId);
			return "/WEB-INF/views/member/loginForm.jsp";
		}

		request.getSession(); // 세션이 없으면 만든 뒤
		request.changeSessionId(); // 로그인 전 세션 ID를 재사용하지 않도록 바꾼다
		request.getSession().setAttribute(AuthFilter.SESSION_KEY, user);
		return "redirect:/main.do";
	}
}
