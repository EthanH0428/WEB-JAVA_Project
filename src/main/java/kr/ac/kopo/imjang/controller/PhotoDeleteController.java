package kr.ac.kopo.imjang.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.PhotoService;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** POST /diary/photo/delete.do : 사진 삭제 (F-16 사진 변경) */
public class PhotoDeleteController implements Controller {

	private final PhotoService service;

	public PhotoDeleteController(PhotoService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long photoId = ParamUtil.id(request.getParameter("photoId"));
		try {
			if (photoId == null) {
				throw new NotFoundException("존재하지 않거나 접근할 수 없는 사진입니다.");
			}
			long diaryId = service.delete(photoId, memberId);
			Flash.info(request, "사진을 삭제했습니다.");
			return "redirect:/diary/detail.do?id=" + diaryId + "#photos";
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/diary/list.do";
		}
	}
}
