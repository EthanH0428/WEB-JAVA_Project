package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** POST /diary/delete.do : 다이어리 삭제 (F-16). 확인 창은 화면에서 띄운다. */
public class DiaryDeleteController implements Controller {

	private final DiaryService service;

	public DiaryDeleteController(DiaryService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long id = ParamUtil.id(request.getParameter("id"));
		try {
			if (id == null) {
				throw new NotFoundException(DiaryService.NOT_FOUND);
			}
			service.delete(id, memberId);
			Flash.info(request, "임장 다이어리와 첨부 사진을 삭제했습니다.");
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
		}
		return "redirect:/diary/list.do";
	}
}
