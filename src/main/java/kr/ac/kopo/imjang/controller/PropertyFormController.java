package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;
import kr.ac.kopo.imjang.property.vo.PropertyForm;

/** GET /property/form.do : 매물 등록 화면, ?id= 이 있으면 수정 화면 */
public class PropertyFormController implements Controller {

	private final PropertyService service;

	public PropertyFormController(PropertyService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long id = ParamUtil.id(request.getParameter("id"));
		PropertyForm form;
		if (id != null) {
			try {
				form = PropertyForm.of(service.get(id, memberId));
			} catch (NotFoundException e) {
				Flash.error(request, e.getMessage());
				return "redirect:/property/list.do";
			}
		} else {
			form = new PropertyForm();
			form.setPropertyType("APT");
			form.setDealType("SALE");
			form.setVisitStatus("PLANNED");
		}
		request.setAttribute("form", form);
		return "/WEB-INF/views/property/form.jsp";
	}
}
