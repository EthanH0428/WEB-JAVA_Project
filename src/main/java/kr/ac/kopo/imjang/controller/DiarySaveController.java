package kr.ac.kopo.imjang.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.diary.vo.CheckItemVO;
import kr.ac.kopo.imjang.diary.vo.DiaryForm;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** POST /diary/save.do : 다이어리 작성·수정 (F-13, F-16) */
public class DiarySaveController implements Controller {

	private final DiaryService diaryService;
	private final PropertyService propertyService;

	public DiarySaveController(DiaryService diaryService, PropertyService propertyService) {
		this.diaryService = diaryService;
		this.propertyService = propertyService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long diaryId = ParamUtil.id(request.getParameter("diaryId"));
		List<CheckItemVO> items = diaryService.itemsFor(diaryId);
		DiaryForm form = DiaryForm.from(request, items);
		long id;
		try {
			id = diaryService.save(form, items, memberId);
		} catch (IllegalArgumentException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("form", form);
			request.setAttribute("properties", propertyService.findAll(memberId, 500));
			request.setAttribute("items", items);
			return "/WEB-INF/views/diary/form.jsp";
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/diary/list.do";
		}
		Flash.info(request, form.isEdit() ? "임장 다이어리를 수정했습니다."
				: "임장 다이어리를 저장했습니다. 아래에서 현장 사진을 추가할 수 있습니다.");
		return "redirect:/diary/detail.do?id=" + id;
	}
}
