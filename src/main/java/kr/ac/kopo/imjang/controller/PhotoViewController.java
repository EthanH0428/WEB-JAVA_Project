package kr.ac.kopo.imjang.controller;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.service.PhotoService;
import kr.ac.kopo.imjang.diary.service.PhotoStore;
import kr.ac.kopo.imjang.diary.vo.PhotoVO;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** GET /photo.do?id= : 본인 사진만 내려준다 (File-001, Sec-002) */
public class PhotoViewController implements Controller {

	private final PhotoService service;

	public PhotoViewController(PhotoService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		Long id = ParamUtil.id(request.getParameter("id"));
		PhotoVO photo = id == null ? null : service.findOwned(id, memberId);
		Path file = photo == null ? null : PhotoStore.path(photo.getStoredName());
		if (file == null || !Files.exists(file)) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return null;
		}
		String name = photo.getStoredName();
		response.setContentType(name.endsWith(".png") ? "image/png" : name.endsWith(".webp") ? "image/webp" : "image/jpeg");
		response.setHeader("Cache-Control", "private, max-age=86400");
		response.setHeader("X-Content-Type-Options", "nosniff");
		try (OutputStream out = response.getOutputStream()) {
			Files.copy(file, out);
		}
		return null;
	}
}
