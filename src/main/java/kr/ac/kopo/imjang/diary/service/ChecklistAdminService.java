package kr.ac.kopo.imjang.diary.service;

import java.sql.SQLException;
import java.util.List;

import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.dao.CheckItemDAO;
import kr.ac.kopo.imjang.diary.vo.CheckItemVO;

/**
 * 기본 체크리스트 템플릿 관리 (F-25 처리 3).
 * 항목은 삭제하지 않고 사용 중지(USE_YN='N')만 해서, 이미 작성된 다이어리 점수를 보존한다.
 */
public class ChecklistAdminService {

	private final CheckItemDAO dao;

	public ChecklistAdminService() {
		this(new CheckItemDAO());
	}

	public ChecklistAdminService(CheckItemDAO dao) {
		this.dao = dao;
	}

	public List<CheckItemVO> findAll() throws SQLException {
		return dao.findAllTemplate();
	}

	public void save(String itemId, String category, String itemName, String sortOrder, String useYn) throws SQLException {
		CheckItemVO item = validate(itemId, category, itemName, sortOrder, useYn);
		if (item.getItemId() > 0) {
			if (dao.findTemplate(item.getItemId()) == null) {
				throw new IllegalArgumentException("존재하지 않는 항목입니다.");
			}
			dao.updateTemplate(item);
		} else {
			dao.insertTemplate(item);
		}
	}

	static CheckItemVO validate(String itemId, String category, String itemName, String sortOrder, String useYn) {
		CheckItemVO item = new CheckItemVO();
		Long id = ParamUtil.id(itemId);
		item.setItemId(id == null ? 0 : id);
		Integer cat = ParamUtil.toInt(category, "카테고리");
		if (cat == null || cat < 1 || cat > 4) {
			throw new IllegalArgumentException("카테고리를 선택해 주세요.");
		}
		item.setCategory(cat);
		String name = ParamUtil.trim(itemName);
		if (name == null) {
			throw new IllegalArgumentException("점검 항목 이름을 입력해 주세요.");
		}
		if (name.length() > 50) {
			throw new IllegalArgumentException("점검 항목 이름은 50자 이내로 입력해 주세요.");
		}
		item.setItemName(name);
		Integer sort = ParamUtil.toInt(sortOrder, "정렬 순서");
		item.setSortOrder(sort == null ? 0 : Math.max(0, Math.min(sort, 999)));
		item.setUseYn("N".equals(useYn) ? "N" : "Y");
		return item;
	}
}
