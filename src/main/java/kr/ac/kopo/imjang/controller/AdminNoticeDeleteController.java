package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.notice.service.NoticeService;

/** POST /admin/notice/delete.do : 게시글 삭제 (F-25) */
public class AdminNoticeDeleteController implements Controller {

	private final NoticeService service;

	public AdminNoticeDeleteController(NoticeService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Long id = ParamUtil.id(request.getParameter("noticeId"));
		try {
			if (id == null) {
				throw new NotFoundException(NoticeService.NOT_FOUND);
			}
			service.delete(id);
			Flash.info(request, "게시글을 삭제했습니다.");
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
		}
		return "redirect:/notice/list.do";
	}
}
