package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 요청 하나를 처리하는 컨트롤러.
 * 반환값: 이동할 JSP 경로, "redirect:/경로"(리다이렉트), null(직접 응답한 경우)
 */
public interface Controller {

	String handleRequest(HttpServletRequest request, HttpServletResponse response)
			throws Exception;
}
