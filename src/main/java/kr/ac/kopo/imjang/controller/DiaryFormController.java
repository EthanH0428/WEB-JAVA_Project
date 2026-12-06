package kr.ac.kopo.imjang.controller;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.diary.vo.DiaryForm;
import kr.ac.kopo.imjang.diary.vo.DiaryVO;
import kr.ac.kopo.imjang.filter.AuthFilter;
import kr.ac.kopo.imjang.property.service.PropertyService;
import kr.ac.kopo.imjang.property.vo.PropertyVO;

/** GET /diary/form.do : 작성 화면 (?propertyId= 로 매물 미리 선택), ?id= 이 있으면 수정 화면 */
public class DiaryFormController implements Controller {

	private final DiaryService diaryService;
	private final PropertyService propertyService;

	public DiaryFormController(DiaryService diaryService, PropertyService propertyService) {
		this.diaryService = diaryService;
		this.propertyService = propertyService;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		List<PropertyVO> properties = propertyService.findAll(memberId, 500);
		if (properties.isEmpty()) {
			Flash.error(request, "임장 다이어리를 쓰려면 먼저 매물을 등록해 주세요.");
			return "redirect:/property/form.do";
		}
		Long id = ParamUtil.id(request.getParameter("id"));
		DiaryForm form;
		if (id != null) {
			try {
				form = DiaryForm.of(diaryService.detail(id, memberId));
			} catch (NotFoundException e) {
				Flash.error(request, e.getMessage());
				return "redirect:/diary/list.do";
			}
		} else {
			DiaryVO blank = new DiaryVO();
			blank.setVisitAt(LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).toString().replace('T', ' '));
			form = DiaryForm.of(blank);
			form.setDiaryId(null);
			form.setPropertyId(request.getParameter("propertyId"));
		}
		request.setAttribute("form", form);
		request.setAttribute("properties", properties);
		request.setAttribute("items", diaryService.itemsFor(id));
		return "/WEB-INF/views/diary/form.jsp";
	}
}
