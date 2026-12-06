package kr.ac.kopo.imjang.diary.vo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

/** 임장 다이어리 작성·수정 화면의 입력값. 오류 시 점수까지 그대로 다시 채운다 (F-13 예외 처리) */
public class DiaryForm {

	private String diaryId;
	private String propertyId;
	private String visitAt; // datetime-local 형식 yyyy-MM-ddTHH:mm
	private String weather;
	private String purpose;
	private boolean companion;
	private String summary;
	private String pros;
	private String cons;
	private String notes;
	private boolean revisit;
	private Map<Long, Integer> scores = new HashMap<>();

	/** 항목별 점수 파라미터 이름: score_{itemId} */
	public static DiaryForm from(HttpServletRequest r, List<CheckItemVO> items) {
		DiaryForm f = new DiaryForm();
		f.diaryId = r.getParameter("diaryId");
		f.propertyId = r.getParameter("propertyId");
		f.visitAt = r.getParameter("visitAt");
		f.weather = r.getParameter("weather");
		f.purpose = r.getParameter("purpose");
		f.companion = r.getParameter("companion") != null;
		f.summary = r.getParameter("summary");
		f.pros = r.getParameter("pros");
		f.cons = r.getParameter("cons");
		f.notes = r.getParameter("notes");
		f.revisit = r.getParameter("revisit") != null;
		for (CheckItemVO item : items) {
			String v = r.getParameter("score_" + item.getItemId());
			if (v != null && v.matches("[1-5]")) {
				f.scores.put(item.getItemId(), Integer.valueOf(v));
			}
		}
		return f;
	}

	/** 수정 화면: 저장된 다이어리를 폼에 채운다 */
	public static DiaryForm of(DiaryVO d) {
		DiaryForm f = new DiaryForm();
		f.diaryId = String.valueOf(d.getDiaryId());
		f.propertyId = String.valueOf(d.getPropertyId());
		f.visitAt = d.getVisitAt() == null ? null : d.getVisitAt().replace(' ', 'T');
		f.weather = d.getWeather();
		f.purpose = d.getPurpose();
		f.companion = d.isCompanion();
		f.summary = d.getSummary();
		f.pros = d.getPros();
		f.cons = d.getCons();
		f.notes = d.getNotes();
		f.revisit = d.isRevisit();
		if (d.getScores() != null) {
			f.scores.putAll(d.getScores());
		}
		return f;
	}

	public boolean isEdit() {
		return diaryId != null && !diaryId.isBlank();
	}

	public String getDiaryId() { return diaryId; }
	public void setDiaryId(String diaryId) { this.diaryId = diaryId; }
	public String getPropertyId() { return propertyId; }
	public void setPropertyId(String propertyId) { this.propertyId = propertyId; }
	public String getVisitAt() { return visitAt; }
	public void setVisitAt(String visitAt) { this.visitAt = visitAt; }
	public String getWeather() { return weather; }
	public String getPurpose() { return purpose; }
	public void setPurpose(String purpose) { this.purpose = purpose; }
	public boolean isCompanion() { return companion; }
	public String getSummary() { return summary; }
	public String getPros() { return pros; }
	public String getCons() { return cons; }
	public String getNotes() { return notes; }
	public boolean isRevisit() { return revisit; }
	public Map<Long, Integer> getScores() { return scores; }
}
