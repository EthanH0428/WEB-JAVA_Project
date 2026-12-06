package kr.ac.kopo.imjang.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import kr.ac.kopo.imjang.member.vo.LoginUser;

/**
 * 접근 제어 (F-05, Sec-002, Sec-003).
 * - 회원 전용 경로: 로그인하지 않았으면 로그인 화면으로 보낸다.
 * - /admin/* : 관리자가 아니면 메인으로 보내고 권한 없음을 알린다.
 * 화면에서 버튼을 숨기는 것과 별개로 서버에서 항상 검사한다.
 */
@WebFilter(urlPatterns = { "/main.do", "/photo.do", "/property/*", "/diary/*", "/map/*", "/compare/*", "/mypage/*", "/admin/*" })
public class AuthFilter implements Filter {

	public static final String SESSION_KEY = "loginUser";

	public static LoginUser getLoginUser(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session == null ? null : (LoginUser) session.getAttribute(SESSION_KEY);
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;
		String context = request.getContextPath();

		LoginUser user = getLoginUser(request);
		if (user == null) {
			response.sendRedirect(context + "/login.do?required=1");
			return;
		}

		String path = request.getRequestURI().substring(context.length());
		if (path.startsWith("/admin/") && !user.isAdmin()) {
			response.sendRedirect(context + "/main.do?denied=1");
			return;
		}

		// 로그아웃 후 뒤로가기로 회원 화면이 보이지 않도록 캐시하지 않는다
		response.setHeader("Cache-Control", "no-store");
		chain.doFilter(req, res);
	}
}
