package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.notice.service.NoticeService;

/** GET /notice/detail.do?id= : 게시글 상세, 조회수 증가 (F-24) */
public class NoticeDetailController implements Controller {

	private final NoticeService service;

	public NoticeDetailController(NoticeService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		Long id = ParamUtil.id(request.getParameter("id"));
		try {
			if (id == null) {
				throw new NotFoundException(NoticeService.NOT_FOUND);
			}
			request.setAttribute("notice", service.read(id));
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/notice/list.do";
		}
		return "/WEB-INF/views/notice/detail.jsp";
	}
}
