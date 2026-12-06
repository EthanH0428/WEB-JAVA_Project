package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.notice.service.NoticeService;
import kr.ac.kopo.imjang.notice.vo.NoticeVO;

/** POST /admin/notice/save.do : 공지·가이드 등록·수정 (F-25) */
public class AdminNoticeSaveController implements Controller {

	private final NoticeService service;

	public AdminNoticeSaveController(NoticeService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		NoticeVO n = new NoticeVO();
		Long id = ParamUtil.id(request.getParameter("noticeId"));
		n.setNoticeId(id == null ? 0 : id);
		n.setCategory(request.getParameter("category"));
		n.setTitle(request.getParameter("title"));
		n.setContent(request.getParameter("content"));
		n.setPinned("Y".equals(request.getParameter("pinned")));
		try {
			long saved = service.save(n, AuthFilter.getLoginUser(request).getMemberId());
			Flash.info(request, id == null ? "게시글을 등록했습니다." : "게시글을 수정했습니다.");
			return "redirect:/notice/detail.do?id=" + saved;
		} catch (IllegalArgumentException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("form", n);
			return "/WEB-INF/views/admin/noticeForm.jsp";
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/notice/list.do";
		}
	}
}
