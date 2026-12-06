package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.diary.service.ChecklistAdminService;

/** POST /admin/checklist/save.do : 템플릿 항목 추가·수정·사용 여부 변경 (F-25) */
public class AdminChecklistSaveController implements Controller {

	private final ChecklistAdminService service;

	public AdminChecklistSaveController(ChecklistAdminService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String itemId = request.getParameter("itemId");
		try {
			service.save(itemId, request.getParameter("category"), request.getParameter("itemName"),
					request.getParameter("sortOrder"), request.getParameter("useYn"));
			Flash.info(request, itemId == null || itemId.isBlank() ? "점검 항목을 추가했습니다." : "점검 항목을 저장했습니다.");
		} catch (IllegalArgumentException e) {
			Flash.error(request, e.getMessage());
		}
		return "redirect:/admin/checklist.do";
	}
}
