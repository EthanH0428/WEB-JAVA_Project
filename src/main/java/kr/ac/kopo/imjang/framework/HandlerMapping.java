package kr.ac.kopo.imjang.framework;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import kr.ac.kopo.imjang.controller.Controller;
import kr.ac.kopo.imjang.controller.AdminChecklistController;
import kr.ac.kopo.imjang.controller.AdminChecklistSaveController;
import kr.ac.kopo.imjang.controller.AdminNoticeDeleteController;
import kr.ac.kopo.imjang.controller.AdminNoticeFormController;
import kr.ac.kopo.imjang.controller.AdminNoticeSaveController;
import kr.ac.kopo.imjang.controller.CompareController;
import kr.ac.kopo.imjang.controller.MyPageController;
import kr.ac.kopo.imjang.controller.NoticeDetailController;
import kr.ac.kopo.imjang.controller.NoticeListController;
import kr.ac.kopo.imjang.controller.DiaryDeleteController;
import kr.ac.kopo.imjang.controller.DiaryDetailController;
import kr.ac.kopo.imjang.controller.DiaryFormController;
import kr.ac.kopo.imjang.controller.DiaryListController;
import kr.ac.kopo.imjang.controller.DiarySaveController;
import kr.ac.kopo.imjang.controller.LoginFormController;
import kr.ac.kopo.imjang.controller.LoginProcessController;
import kr.ac.kopo.imjang.controller.LogoutController;
import kr.ac.kopo.imjang.controller.MainController;
import kr.ac.kopo.imjang.controller.PhotoDeleteController;
import kr.ac.kopo.imjang.controller.PhotoUploadController;
import kr.ac.kopo.imjang.controller.PhotoViewController;
import kr.ac.kopo.imjang.controller.PropertyDeleteController;
import kr.ac.kopo.imjang.controller.PropertyDetailController;
import kr.ac.kopo.imjang.controller.PropertyFormController;
import kr.ac.kopo.imjang.controller.PropertyListController;
import kr.ac.kopo.imjang.controller.PropertySaveController;
import kr.ac.kopo.imjang.controller.SignupFormController;
import kr.ac.kopo.imjang.controller.SignupProcessController;
import kr.ac.kopo.imjang.compare.CompareService;
import kr.ac.kopo.imjang.diary.service.ChecklistAdminService;
import kr.ac.kopo.imjang.diary.service.DiaryService;
import kr.ac.kopo.imjang.diary.service.PhotoService;
import kr.ac.kopo.imjang.member.service.MemberService;
import kr.ac.kopo.imjang.member.service.MemberServiceImpl;
import kr.ac.kopo.imjang.mypage.MyPageDAO;
import kr.ac.kopo.imjang.notice.service.NoticeService;
import kr.ac.kopo.imjang.property.service.PropertyService;

/** URI와 Controller 연결. 전체 목록은 README의 "URI 목록" 참고 */
public class HandlerMapping {

	private final Map<String, Controller> mappings = new HashMap<>();
	private final Set<String> postOnly = new HashSet<>();

	public HandlerMapping() {
		MemberService memberService = new MemberServiceImpl();

		// 회원 (F-01 ~ F-03)
		mappings.put("/login.do", new LoginFormController());
		post("/loginProcess.do", new LoginProcessController(memberService));
		post("/logout.do", new LogoutController());
		mappings.put("/signup.do", new SignupFormController());
		post("/signupProcess.do", new SignupProcessController(memberService));

		PropertyService propertyService = new PropertyService();
		DiaryService diaryService = new DiaryService();
		PhotoService photoService = new PhotoService();

		// 메인 대시보드 (로그인 필요)
		mappings.put("/main.do", new MainController(propertyService));

		// 매물 (F-09 ~ F-12)
		mappings.put("/property/list.do", new PropertyListController(propertyService));
		mappings.put("/property/form.do", new PropertyFormController(propertyService));
		post("/property/save.do", new PropertySaveController(propertyService));
		mappings.put("/property/detail.do", new PropertyDetailController(propertyService, diaryService));
		post("/property/delete.do", new PropertyDeleteController(propertyService));

		// 임장 다이어리·체크리스트 (F-13 ~ F-16, F-19, F-20)
		mappings.put("/diary/list.do", new DiaryListController(diaryService));
		mappings.put("/diary/form.do", new DiaryFormController(diaryService, propertyService));
		post("/diary/save.do", new DiarySaveController(diaryService, propertyService));
		mappings.put("/diary/detail.do", new DiaryDetailController(diaryService));
		post("/diary/delete.do", new DiaryDeleteController(diaryService));

		// 현장 사진 (F-17)
		post("/diary/photo/upload.do", new PhotoUploadController(photoService));
		post("/diary/photo/delete.do", new PhotoDeleteController(photoService));
		mappings.put("/photo.do", new PhotoViewController(photoService));

		// 매물 비교 (F-26), 내 정보 (F-06)
		mappings.put("/compare/view.do", new CompareController(new CompareService(propertyService), propertyService));
		mappings.put("/mypage/view.do", new MyPageController(new MyPageDAO()));

		// 공지사항·임장 가이드 (F-24, 로그인 없이 열람)
		NoticeService noticeService = new NoticeService();
		mappings.put("/notice/list.do", new NoticeListController(noticeService));
		mappings.put("/notice/detail.do", new NoticeDetailController(noticeService));

		// 관리자 (F-25, AuthFilter가 관리자 권한 확인)
		mappings.put("/admin/notice/form.do", new AdminNoticeFormController(noticeService));
		post("/admin/notice/save.do", new AdminNoticeSaveController(noticeService));
		post("/admin/notice/delete.do", new AdminNoticeDeleteController(noticeService));
		ChecklistAdminService checklistService = new ChecklistAdminService();
		mappings.put("/admin/checklist.do", new AdminChecklistController(checklistService));
		post("/admin/checklist/save.do", new AdminChecklistSaveController(checklistService));
	}

	private void post(String uri, Controller controller) {
		mappings.put(uri, controller);
		postOnly.add(uri);
	}

	public Controller getController(String uri) {
		return mappings.get(uri);
	}

	public boolean isPostOnly(String uri) {
		return postOnly.contains(uri);
	}
}
