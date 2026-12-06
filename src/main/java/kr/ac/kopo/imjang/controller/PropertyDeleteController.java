package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** POST /property/delete.do : 매물 삭제 (F-12). 확인 창은 화면에서 띄운다. */
public class PropertyDeleteController implements Controller {

	private final PropertyService service;

	public PropertyDeleteController(PropertyService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long id = ParamUtil.id(request.getParameter("id"));
		try {
			if (id == null) {
				throw new NotFoundException(PropertyService.NOT_FOUND);
			}
			service.delete(id, memberId);
			Flash.info(request, "매물과 연결된 임장 기록을 삭제했습니다.");
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
		}
		return "redirect:/property/list.do";
	}
}
