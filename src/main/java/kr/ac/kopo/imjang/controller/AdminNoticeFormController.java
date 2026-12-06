package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.notice.service.NoticeService;
import kr.ac.kopo.imjang.notice.vo.NoticeVO;

/** GET /admin/notice/form.do (?id=) : 공지·가이드 작성·수정 화면 (F-25, 관리자만) */
public class AdminNoticeFormController implements Controller {

	private final NoticeService service;

	public AdminNoticeFormController(NoticeService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Long id = ParamUtil.id(request.getParameter("id"));
		NoticeVO form;
		if (id == null) {
			form = new NoticeVO();
			form.setCategory("GUIDE".equals(request.getParameter("category")) ? "GUIDE" : "NOTICE");
		} else {
			try {
				form = service.get(id);
			} catch (NotFoundException e) {
				Flash.error(request, e.getMessage());
				return "redirect:/notice/list.do";
			}
		}
		request.setAttribute("form", form);
		return "/WEB-INF/views/admin/noticeForm.jsp";
	}
}
