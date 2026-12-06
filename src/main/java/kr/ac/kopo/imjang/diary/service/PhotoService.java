package kr.ac.kopo.imjang.diary.service;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.dao.DiaryDAO;
import kr.ac.kopo.imjang.diary.dao.PhotoDAO;
import kr.ac.kopo.imjang.diary.vo.PhotoVO;

/** 현장 사진 첨부·삭제 (F-17, File-002) */
public class PhotoService {

	public static final int MAX_PHOTOS = 10;
	public static final long MAX_BYTES = 10L * 1024 * 1024;

	private final PhotoDAO photoDao;
	private final DiaryDAO diaryDao;

	public PhotoService() {
		this(new PhotoDAO(), new DiaryDAO());
	}

	public PhotoService(PhotoDAO photoDao, DiaryDAO diaryDao) {
		this.photoDao = photoDao;
		this.diaryDao = diaryDao;
	}

	/** 사진 한 장을 검증해 저장한다. 입력 오류는 IllegalArgumentException */
	public void upload(long diaryId, long memberId, String fileName, byte[] data, String caption)
			throws SQLException, IOException {
		if (diaryDao.findById(diaryId, memberId) == null) {
			throw new NotFoundException(DiaryService.NOT_FOUND);
		}
		if (data == null || data.length == 0) {
			throw new IllegalArgumentException("첨부할 사진을 선택해 주세요.");
		}
		if (data.length > MAX_BYTES) {
			throw new IllegalArgumentException("사진은 1장당 10MB 이하만 올릴 수 있습니다.");
		}
		String ext = imageType(fileName, data);
		if (photoDao.countByDiary(diaryId) >= MAX_PHOTOS) {
			throw new IllegalArgumentException("사진은 다이어리 1건당 최대 " + MAX_PHOTOS + "장까지 첨부할 수 있습니다.");
		}
		String cap = ParamUtil.trim(caption);
		if (cap != null && cap.length() > 100) {
			throw new IllegalArgumentException("사진 메모는 100자 이내로 입력해 주세요.");
		}
		String stored = PhotoStore.save(data, ext);
		PhotoVO p = new PhotoVO();
		p.setDiaryId(diaryId);
		p.setOriginalName(fileName == null ? "photo" : fileName.length() > 255 ? fileName.substring(0, 255) : fileName);
		p.setStoredName(stored);
		p.setCaption(cap);
		try {
			photoDao.insert(p);
		} catch (SQLException e) {
			PhotoStore.deleteQuietly(List.of(stored)); // DB 저장 실패 시 파일도 지운다
			throw e;
		}
	}

	/**
	 * 확장자와 파일 앞부분(매직 바이트)을 함께 확인해 이미지 종류를 정한다.
	 * 확장자만 바꾼 다른 파일은 거부한다.
	 */
	static String imageType(String fileName, byte[] d) {
		String name = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
		boolean extOk = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".webp");
		if (extOk) {
			if (d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
				return "jpg";
			}
			if (d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') {
				return "png";
			}
			if (d.length > 12 && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
					&& d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P') {
				return "webp";
			}
		}
		throw new IllegalArgumentException("JPG, JPEG, PNG, WEBP 이미지만 첨부할 수 있습니다.");
	}

	/** @return 사진이 속한 다이어리 번호 */
	public long delete(long photoId, long memberId) throws SQLException {
		PhotoVO p = photoDao.findOwned(photoId, memberId);
		if (p == null) {
			throw new NotFoundException("존재하지 않거나 접근할 수 없는 사진입니다.");
		}
		photoDao.delete(photoId);
		PhotoStore.deleteQuietly(List.of(p.getStoredName()));
		return p.getDiaryId();
	}

	/** 본인 사진만, 없으면 null */
	public PhotoVO findOwned(long photoId, long memberId) throws SQLException {
		return photoDao.findOwned(photoId, memberId);
	}
}
