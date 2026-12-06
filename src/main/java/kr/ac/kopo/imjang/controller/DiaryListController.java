package kr.ac.kopo.imjang.controller;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.diary.vo.CalendarMonth;
import kr.ac.kopo.imjang.filter.AuthFilter;

/** GET /diary/list.do : 임장 다이어리 목록 (F-14) - 타임라인형 / 캘린더형 */
public class DiaryListController implements Controller {

	private final DiaryService service;

	public DiaryListController(DiaryService service) {
		this.service = service;
	}

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		long memberId = AuthFilter.getLoginUser(request).getMemberId();
		String view = "calendar".equals(request.getParameter("view")) ? "calendar" : "timeline";
		String sort = "score".equals(request.getParameter("sort")) ? "score" : "visit";
		request.setAttribute("view", view);
		request.setAttribute("sort", sort);
		if ("calendar".equals(view)) {
			YearMonth month;
			try {
				String m = request.getParameter("month");
				month = m == null ? YearMonth.now() : YearMonth.parse(m);
			} catch (DateTimeParseException e) {
				month = YearMonth.now();
			}
			CalendarMonth cal = new CalendarMonth(month, java.util.List.of());
			cal = new CalendarMonth(month, service.listByPeriod(memberId, cal.getStart(), cal.getEnd()));
			request.setAttribute("calendar", cal);
		} else {
			request.setAttribute("diaries", service.list(memberId, sort));
		}
		return "/WEB-INF/views/diary/list.jsp";
	}
}
