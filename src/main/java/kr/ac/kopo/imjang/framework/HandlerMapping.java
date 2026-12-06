package kr.ac.kopo.imjang.framework;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import kr.ac.kopo.imjang.controller.Controller;
import kr.ac.kopo.imjang.controller.LoginFormController;
import kr.ac.kopo.imjang.controller.LoginProcessController;
import kr.ac.kopo.imjang.controller.LogoutController;
import kr.ac.kopo.imjang.controller.MainController;
import kr.ac.kopo.imjang.controller.SignupFormController;
import kr.ac.kopo.imjang.controller.SignupProcessController;
import kr.ac.kopo.imjang.member.service.MemberService;
import kr.ac.kopo.imjang.member.service.MemberServiceImpl;

/** URI와 Controller 연결. 전체 목록은 README의 "URI 목록" 참고 */
public class HandlerMapping {

	private final Map<String, Controller> mappings = new HashMap<>();
	private final Set<String> postOnly = new HashSet<>();

	public HandlerMapping() {
		MemberService memberService = new MemberServiceImpl();

		// 회원 (F-01 ~ F-03)
		mappings.put("/login.do", new LoginFormController());
		post("/loginProcess.do", new LoginProcessController(memberService));
		post("/logout.do", new LogoutController());
		mappings.put("/signup.do", new SignupFormController());
		post("/signupProcess.do", new SignupProcessController(memberService));

		// 메인 대시보드 (로그인 필요)
		mappings.put("/main.do", new MainController());
	}

	private void post(String uri, Controller controller) {
		mappings.put(uri, controller);
		postOnly.add(uri);
	}

	public Controller getController(String uri) {
		return mappings.get(uri);
	}

	public boolean isPostOnly(String uri) {
		return postOnly.contains(uri);
	}
}
