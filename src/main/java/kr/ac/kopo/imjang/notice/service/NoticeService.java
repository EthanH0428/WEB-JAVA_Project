package kr.ac.kopo.imjang.notice.service;

import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.notice.dao.NoticeDAO;
import kr.ac.kopo.imjang.notice.vo.NoticeVO;

/** 공지사항·임장 가이드 조회 (F-24)와 관리 (F-25) */
public class NoticeService {

	public static final String NOT_FOUND = "존재하지 않거나 삭제된 게시글입니다.";
	private final NoticeDAO dao;

	public NoticeService() {
		this(new NoticeDAO());
	}

	public NoticeService(NoticeDAO dao) {
		this.dao = dao;
	}

	public List<NoticeVO> search(String category, String keyword) throws SQLException {
		String c = category != null && Codes.NOTICE_CATEGORIES.containsKey(category) ? category : null;
		return dao.search(c, ParamUtil.trim(keyword));
	}

	/** 상세 조회 시 조회수 1 증가 (F-24 처리 2) */
	public NoticeVO read(long noticeId) throws SQLException {
		NoticeVO n = get(noticeId);
		dao.increaseView(noticeId);
		n.setViewCount(n.getViewCount() + 1);
		return n;
	}

	public NoticeVO get(long noticeId) throws SQLException {
		NoticeVO n = dao.findById(noticeId);
		if (n == null) {
			throw new NotFoundException(NOT_FOUND);
		}
		return n;
	}

	/** 등록·수정 (관리자). 입력 오류는 IllegalArgumentException */
	public long save(NoticeVO n, long adminId) throws SQLException {
		validate(n);
		if (n.getNoticeId() > 0) {
			get(n.getNoticeId());
			dao.updateNotice(n);
			return n.getNoticeId();
		}
		n.setMemberId(adminId);
		return dao.insert(n);
	}

	public static void validate(NoticeVO n) {
		if (n.getCategory() == null || !Codes.NOTICE_CATEGORIES.containsKey(n.getCategory())) {
			throw new IllegalArgumentException("분류를 선택해 주세요.");
		}
		n.setTitle(ParamUtil.trim(n.getTitle()));
		n.setContent(ParamUtil.trim(n.getContent()));
		if (n.getTitle() == null) {
			throw new IllegalArgumentException("제목을 입력해 주세요.");
		}
		if (n.getTitle().length() > 100) {
			throw new IllegalArgumentException("제목은 100자 이내로 입력해 주세요.");
		}
		if (n.getContent() == null) {
			throw new IllegalArgumentException("본문을 입력해 주세요.");
		}
		if (n.getContent().length() > 4000) {
			throw new IllegalArgumentException("본문은 4000자 이내로 입력해 주세요.");
		}
	}

	public void delete(long noticeId) throws SQLException {
		get(noticeId);
		dao.delete(noticeId);
	}
}
