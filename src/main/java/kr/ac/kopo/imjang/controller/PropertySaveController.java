package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;
import kr.ac.kopo.imjang.property.vo.PropertyForm;

/** POST /property/save.do : 매물 등록·수정 (F-09, F-12) */
public class PropertySaveController implements Controller {

	private final PropertyService service;

	public PropertySaveController(PropertyService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		PropertyForm form = PropertyForm.from(request);
		long id;
		try {
			id = service.save(form, memberId);
		} catch (IllegalArgumentException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("form", form);
			return "/WEB-INF/views/property/form.jsp";
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/property/list.do";
		}
		Flash.info(request, form.isEdit() ? "매물 정보를 수정했습니다." : "매물을 등록했습니다.");
		return "redirect:/property/detail.do?id=" + id;
	}
}
