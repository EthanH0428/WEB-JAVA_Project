package kr.ac.kopo.imjang.common;

import jakarta.servlet.http.HttpServletRequest;

/** 리다이렉트 뒤 다음 화면에 한 번만 보여줄 안내 문구 (header.jsp에서 출력 후 삭제) */
public final class Flash {

	private Flash() {
	}

	public static void info(HttpServletRequest request, String message) {
		request.getSession().setAttribute("flashInfo", message);
	}

	public static void error(HttpServletRequest request, String message) {
		request.getSession().setAttribute("flashError", message);
	}
}
