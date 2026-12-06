package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.member.service.MemberService;

/** POST /signupProcess.do : 회원가입 (F-01) */
public class SignupProcessController implements Controller {

	private final MemberService memberService;

	public SignupProcessController(MemberService memberService) {
		this.memberService = memberService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String loginId = request.getParameter("loginId");
		String password = request.getParameter("password");
		String passwordConfirm = request.getParameter("passwordConfirm");
		String nickname = request.getParameter("nickname");
		String region = request.getParameter("region");
		boolean agreed = request.getParameter("agree") != null;

		try {
			memberService.signup(loginId, password, passwordConfirm, nickname, region, agreed);
		} catch (IllegalArgumentException e) {
			// 오류 메시지를 보여주고 비밀번호를 뺀 입력값은 유지한다
			request.setAttribute("error", e.getMessage());
			request.setAttribute("loginId", loginId);
			request.setAttribute("nickname", nickname);
			request.setAttribute("region", region);
			request.setAttribute("agreed", agreed);
			return "/WEB-INF/views/member/signupForm.jsp";
		}
		// 새로고침으로 다시 가입되지 않도록 리다이렉트
		return "redirect:/login.do?joined=1";
	}
}
