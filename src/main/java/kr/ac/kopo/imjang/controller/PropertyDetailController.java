package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** GET /property/detail.do?id= : 매물 상세 (F-12) */
public class PropertyDetailController implements Controller {

	private final PropertyService service;
	private final DiaryService diaryService;

	public PropertyDetailController(PropertyService service, DiaryService diaryService) {
		this.service = service;
		this.diaryService = diaryService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long id = ParamUtil.id(request.getParameter("id"));
		try {
			if (id == null) {
				throw new NotFoundException(PropertyService.NOT_FOUND);
			}
			request.setAttribute("property", service.get(id, memberId));
			request.setAttribute("diaries", diaryService.listByProperty(id, memberId));
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/property/list.do";
		}
		return "/WEB-INF/views/property/detail.jsp";
	}
}
