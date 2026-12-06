package kr.ac.kopo.imjang.property.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;

import kr.ac.kopo.imjang.common.Codes;
import kr.ac.kopo.imjang.common.KakaoGeocoder;
import kr.ac.kopo.imjang.common.NotFoundException;
import kr.ac.kopo.imjang.common.PageResult;
import kr.ac.kopo.imjang.common.ParamUtil;
import kr.ac.kopo.imjang.diary.dao.PhotoDAO;
import kr.ac.kopo.imjang.diary.service.PhotoStore;
import kr.ac.kopo.imjang.property.dao.PropertyDAO;
import kr.ac.kopo.imjang.property.vo.PropertyForm;
import kr.ac.kopo.imjang.property.vo.PropertySearch;
import kr.ac.kopo.imjang.property.vo.PropertyVO;

/** 매물 등록·조회·검색·수정·삭제 (F-09 ~ F-12) */
public class PropertyService {

	public static final String NOT_FOUND = "존재하지 않거나 접근할 수 없는 매물입니다.";

	private final PropertyDAO dao;
	private final Geocoder geocoder;
	private PhotoDAO photoDao; // 매물 삭제 시 사진 파일 정리용 (시험에서는 null)

	/** 주소 → 좌표 변환기 (시험할 때 바꿔 끼울 수 있게 분리) */
	public interface Geocoder {
		boolean enabled();

		BigDecimal[] geocode(String address) throws IOException;
	}

	public PropertyService() {
		this(new PropertyDAO(), new Geocoder() {
			public boolean enabled() { return KakaoGeocoder.enabled(); }
			public BigDecimal[] geocode(String a) throws IOException { return KakaoGeocoder.geocode(a); }
		});
		this.photoDao = new PhotoDAO();
	}

	public PropertyService(PropertyDAO dao, Geocoder geocoder) {
		this.dao = dao;
		this.geocoder = geocoder;
	}

	/** 등록 또는 수정 후 매물 번호를 돌려준다. 입력 오류는 IllegalArgumentException */
	public long save(PropertyForm form, long memberId) throws SQLException {
		PropertyVO p = validate(form);
		p.setMemberId(memberId);

		PropertyVO existing = null;
		if (form.isEdit()) {
			Long id = ParamUtil.id(form.getPropertyId());
			existing = id == null ? null : dao.findById(id, memberId);
			if (existing == null) {
				throw new NotFoundException(NOT_FOUND);
			}
			p.setPropertyId(id);
		}

		// 주소가 그대로이고 좌표도 있으면 다시 구하지 않는다 (새 주소, 바뀐 주소, 좌표가 없던 매물은 다시 구함)
		if (existing != null && existing.getAddress().equals(p.getAddress()) && existing.isHasLocation()) {
			p.setLatitude(existing.getLatitude());
			p.setLongitude(existing.getLongitude());
		} else if (geocoder.enabled()) {
			BigDecimal[] latLng;
			try {
				latLng = geocoder.geocode(p.getAddress());
			} catch (IOException e) {
				System.err.println("[PropertyService] 주소 변환 실패: " + e.getMessage());
				throw new IllegalArgumentException("주소 위치 변환 서비스에 연결하지 못했습니다. 잠시 후 다시 시도해 주세요.");
			}
			if (latLng == null) {
				throw new IllegalArgumentException("입력한 주소의 위치를 찾지 못했습니다. [주소 검색] 버튼으로 주소를 다시 입력해 주세요.");
			}
			p.setLatitude(latLng[0]);
			p.setLongitude(latLng[1]);
		}

		if (existing == null) {
			p.setPropertyId(dao.nextId());
			dao.insert(p);
		} else {
			dao.update(p);
		}
		return p.getPropertyId();
	}

	PropertyVO validate(PropertyForm f) {
		PropertyVO p = new PropertyVO();

		String name = ParamUtil.trim(f.getName());
		if (name == null) {
			throw new IllegalArgumentException("매물명(단지명)을 입력해 주세요.");
		}
		if (name.length() > 50) {
			throw new IllegalArgumentException("매물명은 50자 이내로 입력해 주세요.");
		}
		p.setName(name);

		p.setPropertyType(requireCode(f.getPropertyType(), Codes.PROPERTY_TYPES.keySet(), "매물 유형을 선택해 주세요."));
		p.setDealType(requireCode(f.getDealType(), Codes.DEAL_TYPES.keySet(), "거래 유형을 선택해 주세요."));
		p.setVisitStatus(requireCode(f.getVisitStatus(), Codes.VISIT_STATUSES.keySet(), "방문 상태를 선택해 주세요."));

		String address = ParamUtil.trim(f.getAddress());
		if (address == null) {
			throw new IllegalArgumentException("주소를 입력해 주세요.");
		}
		if (address.length() > 200) {
			throw new IllegalArgumentException("주소는 200자 이내로 입력해 주세요.");
		}
		p.setAddress(address);
		p.setRegion(regionOf(address));

		boolean sale = "SALE".equals(p.getDealType());
		String priceLabel = sale ? "매매가" : "보증금";
		Long price = ParamUtil.toLong(f.getPrice(), priceLabel);
		if (price == null) {
			throw new IllegalArgumentException(priceLabel + " 값을 입력해 주세요.");
		}
		range(price, 0, 9_999_999_999L, priceLabel);
		p.setPrice(price);

		if ("MONTHLY".equals(p.getDealType())) {
			Long rent = ParamUtil.toLong(f.getMonthlyRent(), "월세");
			if (rent == null) {
				throw new IllegalArgumentException("월세 금액을 입력해 주세요.");
			}
			range(rent, 0, 9_999_999L, "월세");
			p.setMonthlyRent(rent);
		}

		BigDecimal area = ParamUtil.toDecimal(f.getArea(), "전용면적");
		if (area != null && (area.signum() <= 0 || area.compareTo(new BigDecimal("99999")) > 0 || area.scale() > 2)) {
			throw new IllegalArgumentException("전용면적은 0보다 큰 숫자로, 소수 둘째 자리까지 입력해 주세요.");
		}
		p.setArea(area);

		Integer floor = ParamUtil.toInt(f.getFloorNo(), "해당 층");
		Integer total = ParamUtil.toInt(f.getTotalFloor(), "총 층");
		if (floor != null) {
			range(floor, -10, 200, "해당 층");
		}
		if (total != null) {
			range(total, 1, 200, "총 층");
		}
		if (floor != null && total != null && floor > total) {
			throw new IllegalArgumentException("해당 층이 총 층보다 클 수 없습니다.");
		}
		p.setFloorNo(floor);
		p.setTotalFloor(total);

		Integer year = ParamUtil.toInt(f.getBuiltYear(), "준공연도");
		if (year != null) {
			range(year, 1900, Year.now().getValue() + 5, "준공연도");
		}
		p.setBuiltYear(year);

		String phone = ParamUtil.trim(f.getAgentPhone());
		if (phone != null && !phone.matches("[0-9\\-]{8,20}")) {
			throw new IllegalArgumentException("중개사 연락처는 숫자와 - 로 입력해 주세요.");
		}
		p.setAgentPhone(phone);
		return p;
	}

	private static String requireCode(String value, java.util.Set<String> allowed, String message) {
		if (value == null || !allowed.contains(value)) {
			throw new IllegalArgumentException(message);
		}
		return value;
	}

	private static void range(long v, long min, long max, String label) {
		if (v < min || v > max) {
			throw new IllegalArgumentException(label + " 값을 확인해 주세요. (" + min + " ~ " + max + ")");
		}
	}

	/** 주소 앞 두 단어를 지역으로 쓴다. 예: "서울 송파구 올림픽로 300" → "서울 송파구" */
	static String regionOf(String address) {
		String[] parts = address.trim().split("\\s+");
		if (parts.length >= 2) {
			return parts[0] + " " + parts[1];
		}
		return parts[0];
	}

	/** 본인 매물, 없으면 NotFoundException */
	public PropertyVO get(long propertyId, long memberId) throws SQLException {
		PropertyVO p = dao.findById(propertyId, memberId);
		if (p == null) {
			throw new NotFoundException(NOT_FOUND);
		}
		return p;
	}

	public PageResult<PropertyVO> search(PropertySearch s) throws SQLException {
		int total = dao.count(s);
		int pages = Math.max(1, (total + PropertySearch.PAGE_SIZE - 1) / PropertySearch.PAGE_SIZE);
		if (s.getPage() > pages) {
			s.setPage(pages);
		}
		return new PageResult<>(dao.search(s), total, s.getPage(), PropertySearch.PAGE_SIZE);
	}

	public List<PropertyVO> findAll(long memberId, int limit) throws SQLException {
		return dao.findAll(memberId, limit);
	}

	/** 삭제 (F-12): 다이어리·점수·사진 기록은 DB에서 함께 지워지고, 사진 파일도 지운다 */
	public void delete(long propertyId, long memberId) throws SQLException {
		get(propertyId, memberId); // 본인 매물인지 먼저 확인
		List<String> files = photoDao == null ? List.of() : photoDao.storedNamesByProperty(propertyId);
		dao.delete(propertyId, memberId);
		PhotoStore.deleteQuietly(files);
	}
}
