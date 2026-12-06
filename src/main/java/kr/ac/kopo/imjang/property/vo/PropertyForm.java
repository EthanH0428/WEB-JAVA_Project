package kr.ac.kopo.imjang.property.vo;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 매물 등록·수정 화면의 입력값 (문자열 그대로).
 * 오류가 나면 이 값을 그대로 화면에 다시 채운다 (F-09 예외 처리).
 */
public class PropertyForm {

	private String propertyId;
	private String name;
	private String propertyType;
	private String dealType;
	private String address;
	private String price;
	private String monthlyRent;
	private String area;
	private String floorNo;
	private String totalFloor;
	private String builtYear;
	private String agentPhone;
	private String visitStatus;

	public static PropertyForm from(HttpServletRequest r) {
		PropertyForm f = new PropertyForm();
		f.propertyId = r.getParameter("propertyId");
		f.name = r.getParameter("name");
		f.propertyType = r.getParameter("propertyType");
		f.dealType = r.getParameter("dealType");
		f.address = r.getParameter("address");
		f.price = r.getParameter("price");
		f.monthlyRent = r.getParameter("monthlyRent");
		f.area = r.getParameter("area");
		f.floorNo = r.getParameter("floorNo");
		f.totalFloor = r.getParameter("totalFloor");
		f.builtYear = r.getParameter("builtYear");
		f.agentPhone = r.getParameter("agentPhone");
		f.visitStatus = r.getParameter("visitStatus");
		return f;
	}

	/** 수정 화면: 저장된 값을 폼에 채운다 */
	public static PropertyForm of(PropertyVO p) {
		PropertyForm f = new PropertyForm();
		f.propertyId = String.valueOf(p.getPropertyId());
		f.name = p.getName();
		f.propertyType = p.getPropertyType();
		f.dealType = p.getDealType();
		f.address = p.getAddress();
		f.price = str(p.getPrice());
		f.monthlyRent = str(p.getMonthlyRent());
		f.area = p.getArea() == null ? null : p.getArea().stripTrailingZeros().toPlainString();
		f.floorNo = str(p.getFloorNo());
		f.totalFloor = str(p.getTotalFloor());
		f.builtYear = str(p.getBuiltYear());
		f.agentPhone = p.getAgentPhone();
		f.visitStatus = p.getVisitStatus();
		return f;
	}

	private static String str(Object o) {
		return o == null ? null : String.valueOf(o);
	}

	public String getPropertyId() { return propertyId; }
	public void setPropertyId(String v) { propertyId = v; }
	public String getName() { return name; }
	public void setName(String v) { name = v; }
	public String getPropertyType() { return propertyType; }
	public void setPropertyType(String v) { propertyType = v; }
	public String getDealType() { return dealType; }
	public void setDealType(String v) { dealType = v; }
	public String getAddress() { return address; }
	public void setAddress(String v) { address = v; }
	public String getPrice() { return price; }
	public void setPrice(String v) { price = v; }
	public String getMonthlyRent() { return monthlyRent; }
	public void setMonthlyRent(String v) { monthlyRent = v; }
	public String getArea() { return area; }
	public void setArea(String v) { area = v; }
	public String getFloorNo() { return floorNo; }
	public void setFloorNo(String v) { floorNo = v; }
	public String getTotalFloor() { return totalFloor; }
	public void setTotalFloor(String v) { totalFloor = v; }
	public String getBuiltYear() { return builtYear; }
	public void setBuiltYear(String v) { builtYear = v; }
	public String getAgentPhone() { return agentPhone; }
	public void setAgentPhone(String v) { agentPhone = v; }
	public String getVisitStatus() { return visitStatus; }
	public void setVisitStatus(String v) { visitStatus = v; }

	public boolean isEdit() {
		return propertyId != null && !propertyId.isBlank();
	}
}
