package kr.ac.kopo.imjang.controller;

import java.io.InputStream;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import kr.ac.kopo.imjang.common.Flash;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.PhotoService;
import kr.ac.kopo.imjang.filter.AuthFilter;

/**
 * POST /diary/photo/upload.do (multipart) : 현장 사진 1장 + 메모 첨부 (F-17).
 * 한 번에 1장씩 올려 요청 크기와 파트 수를 작게 유지한다.
 */
public class PhotoUploadController implements Controller {

	private final PhotoService service;

	public PhotoUploadController(PhotoService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long diaryId;
		try {
			diaryId = ParamUtil.id(request.getParameter("diaryId"));
			Part part = request.getPart("photo");
			if (diaryId == null) {
				throw new NotFoundException("존재하지 않거나 접근할 수 없는 임장 다이어리입니다.");
			}
			if (part == null || part.getSize() == 0) {
				throw new IllegalArgumentException("첨부할 사진을 선택해 주세요.");
			}
			if (part.getSize() > PhotoService.MAX_BYTES) {
				throw new IllegalArgumentException("사진은 1장당 10MB 이하만 올릴 수 있습니다.");
			}
			byte[] data;
			try (InputStream in = part.getInputStream()) {
				data = in.readAllBytes();
			}
			service.upload(diaryId, memberId, part.getSubmittedFileName(), data, request.getParameter("caption"));
			Flash.info(request, "사진을 첨부했습니다.");
		} catch (IllegalStateException e) {
			// 서버 업로드 한도(@MultipartConfig) 초과
			Flash.error(request, "사진은 1장당 10MB 이하만 올릴 수 있습니다.");
			return "redirect:/diary/list.do";
		} catch (IllegalArgumentException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/diary/detail.do?id=" + request.getParameter("diaryId") + "#photos";
		} catch (NotFoundException e) {
			Flash.error(request, e.getMessage());
			return "redirect:/diary/list.do";
		}
		return "redirect:/diary/detail.do?id=" + diaryId + "#photos";
	}
}
