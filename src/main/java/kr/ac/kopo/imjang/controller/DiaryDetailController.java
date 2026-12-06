package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.diary.service.PhotoService;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** GET /diary/detail.do?id= : 다이어리 상세 (F-15) */
public class DiaryDetailController implements Controller {

	private final DiaryService service;

	public DiaryDetailController(DiaryService service) {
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
			request.setAttribute("diary", service.detail(id, memberId));
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/diary/list.do";
		}
		request.setAttribute("maxPhotos", PhotoService.MAX_PHOTOS);
		return "/WEB-INF/views/diary/detail.jsp";
	}
}
