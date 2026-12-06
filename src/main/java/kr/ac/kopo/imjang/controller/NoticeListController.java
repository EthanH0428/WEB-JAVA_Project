package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.notice.service.NoticeService;

/** GET /notice/list.do?category=&keyword= : 공지사항·임장 가이드 목록 (F-24, 로그인 없이 열람) */
public class NoticeListController implements Controller {

	private final NoticeService service;

	public NoticeListController(NoticeService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String category = request.getParameter("category");
		if (category != null && !Codes.NOTICE_CATEGORIES.containsKey(category)) {
			category = null;
		}
		String keyword = request.getParameter("keyword");
		request.setAttribute("category", category);
		request.setAttribute("keyword", keyword);
		request.setAttribute("notices", service.search(category, keyword));
		return "/WEB-INF/views/notice/list.jsp";
	}
}
