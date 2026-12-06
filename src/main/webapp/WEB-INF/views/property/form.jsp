<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${form.edit ? '매물 수정' : '매물 등록'} | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page narrow">
		<h1>${form.edit ? '매물 수정' : '매물 등록'}</h1>
		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>

		<form action="${ctx}/property/save.do" method="post" class="form grid2">
			<input type="hidden" name="propertyId" value="<c:out value='${form.propertyId}' />">

			<label class="span2">매물명(단지명)
				<input type="text" name="name" value="<c:out value='${form.name}' />" maxlength="50" placeholder="예: 래미안 OO 101동" required>
			</label>

			<fieldset class="span2">
				<legend>매물 유형</legend>
				<div class="chips">
					<c:forEach var="e" items="${applicationScope.propertyTypes}">
						<label class="chip"><input type="radio" name="propertyType" value="${e.key}" ${form.propertyType == e.key ? 'checked' : ''} required><span>${e.value}</span></label>
					</c:forEach>
				</div>
			</fieldset>

			<fieldset class="span2">
				<legend>거래 유형</legend>
				<div class="chips">
					<c:forEach var="e" items="${applicationScope.dealTypes}">
						<label class="chip"><input type="radio" name="dealType" value="${e.key}" ${form.dealType == e.key ? 'checked' : ''} required><span>${e.value}</span></label>
					</c:forEach>
				</div>
			</fieldset>

			<label class="span2">주소
				<span class="with-btn">
					<input type="text" id="address" name="address" value="<c:out value='${form.address}' />" maxlength="200" placeholder="도로명 또는 지번 주소" required>
					<button type="button" class="btn ghost small" id="addressSearch">주소 검색</button>
				</span>
				<span class="hint">저장할 때 지도에 표시할 위치(위도·경도)로 자동 변환됩니다.</span>
			</label>

			<label><span id="priceLabel">매매가</span> (만원)
				<input type="number" name="price" min="0" value="<c:out value='${form.price}' />" placeholder="예: 95000" required>
			</label>
			<label>월세 (만원)
				<input type="number" id="monthlyRent" name="monthlyRent" min="0" value="<c:out value='${form.monthlyRent}' />" placeholder="월세일 때만">
			</label>

			<label>전용면적 (㎡) <span class="opt">(선택)</span>
				<input type="number" name="area" min="0" step="0.01" value="<c:out value='${form.area}' />" placeholder="예: 84.97">
			</label>
			<label>준공연도 <span class="opt">(선택)</span>
				<input type="number" name="builtYear" min="1900" value="<c:out value='${form.builtYear}' />" placeholder="예: 2015">
			</label>
			<label>해당 층 <span class="opt">(선택)</span>
				<input type="number" name="floorNo" value="<c:out value='${form.floorNo}' />" placeholder="예: 12">
			</label>
			<label>총 층 <span class="opt">(선택)</span>
				<input type="number" name="totalFloor" min="1" value="<c:out value='${form.totalFloor}' />" placeholder="예: 25">
			</label>
			<label class="span2">중개사 연락처 <span class="opt">(선택)</span>
				<input type="tel" name="agentPhone" value="<c:out value='${form.agentPhone}' />" placeholder="010-0000-0000">
			</label>

			<fieldset class="span2">
				<legend>방문 상태</legend>
				<div class="chips">
					<c:forEach var="e" items="${applicationScope.visitStatuses}">
						<label class="chip"><input type="radio" name="visitStatus" value="${e.key}" ${form.visitStatus == e.key ? 'checked' : ''} required><span>${e.value}</span></label>
					</c:forEach>
				</div>
			</fieldset>

			<div class="span2 actions">
				<a class="btn ghost" href="${ctx}${form.edit ? '/property/detail.do?id=' += form.propertyId : '/property/list.do'}">취소</a>
				<button type="submit" class="btn primary">매물 저장</button>
			</div>
		</form>
	</main>

	<script src="https://t1.kakaocdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js"></script>
	<script>
		// 주소 검색: 카카오(다음) 우편번호 서비스
		document.getElementById('addressSearch').addEventListener('click', function () {
			if (typeof daum === 'undefined') {
				alert('주소 검색을 불러오지 못했습니다. 주소를 직접 입력해 주세요.');
				return;
			}
			new daum.Postcode({
				oncomplete: function (data) {
					document.getElementById('address').value = data.roadAddress || data.jibunAddress;
				}
			}).open();
		});

		// 매매·전세일 때 월세 입력란 비활성화 (F-09 비고)
		function syncDealType() {
			var checked = document.querySelector('input[name=dealType]:checked');
			var deal = checked ? checked.value : 'SALE';
			var rent = document.getElementById('monthlyRent');
			rent.disabled = deal !== 'MONTHLY';
			rent.required = deal === 'MONTHLY';
			if (rent.disabled) rent.value = '';
			document.getElementById('priceLabel').textContent = deal === 'SALE' ? '매매가' : '보증금';
		}
		document.querySelectorAll('input[name=dealType]').forEach(function (r) { r.addEventListener('change', syncDealType); });
		syncDealType();
	</script>
</body>
</html>
