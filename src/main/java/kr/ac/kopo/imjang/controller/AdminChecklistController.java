package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.diary.service.ChecklistAdminService;

/** GET /admin/checklist.do : 기본 체크리스트 템플릿 관리 화면 (F-25) */
public class AdminChecklistController implements Controller {

	private final ChecklistAdminService service;

	public AdminChecklistController(ChecklistAdminService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		request.setAttribute("items", service.findAll());
		return "/WEB-INF/views/admin/checklist.jsp";
	}
}
