package kr.ac.kopo.imjang.framework;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.controller.Controller;

/**
 * 모든 *.do 요청을 받아 HandlerMapping에 등록된 Controller로 넘긴다.
 * (수업 MVC 실습 구조 기반: 404·405 처리와 UTF-8 설정 추가)
 */
@WebServlet("*.do")
// 현장 사진 업로드 (F-17): 1장당 10MB, 요청 1건에 사진 1장
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024, maxRequestSize = 11 * 1024 * 1024)
public class DispatcherServlet extends HttpServlet {

	private HandlerMapping mappings;

	@Override
	public void init() throws ServletException {
		mappings = new HandlerMapping();
	}

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String context = request.getContextPath();
		String uri = request.getRequestURI().substring(context.length());

		Controller control = mappings.getController(uri);
		if (control == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		// 등록·수정·삭제처럼 상태를 바꾸는 요청은 POST만 허용
		if (mappings.isPostOnly(uri) && !"POST".equals(request.getMethod())) {
			response.setHeader("Allow", "POST");
			response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
			return;
		}

		String callPage;
		try {
			callPage = control.handleRequest(request, response);
		} catch (Exception e) {
			throw new ServletException(e);
		}

		if (callPage == null) {
			return;
		}
		if (callPage.startsWith("redirect:")) {
			callPage = callPage.substring("redirect:".length());
			response.sendRedirect(context + callPage);
		} else {
			request.getRequestDispatcher(callPage).forward(request, response);
		}
	}
}
