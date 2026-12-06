package kr.ac.kopo.imjang.diary.vo;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** 임장 다이어리 캘린더 보기 (F-14): 한 달을 주 단위 칸으로 나누고 날짜별 다이어리를 넣는다 */
public class CalendarMonth {

	public static class Day {
		private final int day; // 0이면 빈 칸
		private final boolean today;
		private final List<DiaryVO> diaries = new ArrayList<>();

		Day(int day, boolean today) {
			this.day = day;
			this.today = today;
		}

		public int getDay() { return day; }
		public boolean isToday() { return today; }
		public List<DiaryVO> getDiaries() { return diaries; }
	}

	private final YearMonth month;
	private final List<List<Day>> weeks = new ArrayList<>();

	public CalendarMonth(YearMonth month, List<DiaryVO> diaries) {
		this.month = month;
		LocalDate today = LocalDate.now();
		int offset = month.atDay(1).getDayOfWeek().getValue() % 7; // 일요일 시작
		List<Day> cells = new ArrayList<>();
		for (int i = 0; i < offset; i++) {
			cells.add(new Day(0, false));
		}
		for (int d = 1; d <= month.lengthOfMonth(); d++) {
			cells.add(new Day(d, month.atDay(d).equals(today)));
		}
		while (cells.size() % 7 != 0) {
			cells.add(new Day(0, false));
		}
		for (DiaryVO diary : diaries) {
			int day = Integer.parseInt(diary.getVisitDate().substring(8, 10));
			cells.get(offset + day - 1).diaries.add(diary);
		}
		for (int i = 0; i < cells.size(); i += 7) {
			weeks.add(cells.subList(i, i + 7));
		}
	}

	public List<List<Day>> getWeeks() { return weeks; }
	public String getTitle() { return month.getYear() + "년 " + month.getMonthValue() + "월"; }
	public String getPrev() { return month.minusMonths(1).toString(); }
	public String getNext() { return month.plusMonths(1).toString(); }
	public String getStart() { return month.atDay(1).toString(); }
	public String getEnd() { return month.plusMonths(1).atDay(1).toString(); }
}
