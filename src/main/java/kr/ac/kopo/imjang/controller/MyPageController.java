package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.mypage.MyPageDAO;

/** GET /mypage/view.do : 내 정보와 임장 요약 (F-06) */
public class MyPageController implements Controller {

	private final MyPageDAO dao;

	public MyPageController(MyPageDAO dao) {
		this.dao = dao;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("my", dao.load(AuthFilter.getLoginUser(request).getMemberId()));
		return "/WEB-INF/views/mypage/view.jsp";
	}
}
