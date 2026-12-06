<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="p" value="${property}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><c:out value="${p.name}" /> | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
<script src="${ctx}/resources/js/map.js" defer></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head">
			<div>
				<h1><c:out value="${p.name}" /> <span class="status ${p.visitStatus}">${p.visitStatusLabel}</span></h1>
				<p class="muted"><c:out value="${p.address}" /></p>
			</div>
			<div class="head-actions">
				<a class="btn ghost small" href="${ctx}/compare/view.do?ids=${p.propertyId}">다른 매물과 비교</a>
				<a class="btn ghost small" href="${ctx}/property/form.do?id=${p.propertyId}">수정</a>
				<form class="inline" action="${ctx}/property/delete.do" method="post"
					onsubmit="return confirm('이 매물을 삭제하면 연결된 임장 다이어리와 사진도 모두 삭제되며 되돌릴 수 없습니다. 삭제하시겠습니까?');">
					<input type="hidden" name="id" value="${p.propertyId}">
					<button type="submit" class="btn danger small">삭제</button>
				</form>
			</div>
		</div>

		<div class="two-col">
			<section class="panel">
				<h2>매물 정보</h2>
				<dl class="spec">
					<dt>매물 유형</dt><dd>${p.propertyTypeLabel}</dd>
					<dt>거래·가격</dt><dd>${p.priceText}</dd>
					<dt>전용면적</dt><dd>${empty p.area ? '-' : p.area.stripTrailingZeros().toPlainString() += '㎡'}</dd>
					<dt>층</dt><dd>${empty p.floorNo ? '-' : p.floorNo}${empty p.totalFloor ? '' : ' / ' += p.totalFloor}${empty p.floorNo && empty p.totalFloor ? '' : '층'}</dd>
					<dt>준공연도</dt><dd>${empty p.builtYear ? '-' : p.builtYear}</dd>
					<dt>중개사 연락처</dt><dd><c:out value="${empty p.agentPhone ? '-' : p.agentPhone}" /></dd>
					<dt>종합 평점</dt><dd>${empty p.scoreText ? '평점 미등록' : '★ ' += p.scoreText += ' / 5.0'}</dd>
					<dt>등록일</dt><dd>${p.createdAt}${empty p.updatedAt ? '' : ' (수정 ' += p.updatedAt += ')'}</dd>
				</dl>
			</section>
			<section class="panel">
				<h2>위치</h2>
				<div id="property-map" class="kmap small" data-key="${fn:escapeXml(applicationScope.kakaoJsKey)}"
					data-empty="좌표 정보가 없어 지도에 표시되지 않습니다. 주소를 확인해 주세요.">
					<div class="kmap-canvas"></div>
					<p class="kmap-msg">지도를 불러오는 중입니다…</p>
					<ul class="kmap-data" hidden>
						<li data-lat="${p.latitude}" data-lng="${p.longitude}" data-name="${fn:escapeXml(p.name)}"
							data-status="${p.visitStatus}" data-status-label="${p.visitStatusLabel}"></li>
					</ul>
				</div>
				<p class="muted small-text"><c:out value="${p.address}" /><br>
					<c:choose>
						<c:when test="${p.hasLocation}">위도 ${p.latitude} · 경도 ${p.longitude}</c:when>
						<c:otherwise>좌표 없음 · 카카오 키를 넣은 뒤 [수정] → [저장]하면 좌표를 다시 구합니다.</c:otherwise>
					</c:choose>
				</p>
			</section>
		</div>

		<%-- 회차별 임장 이력 (F-12, F-13 1:N) --%>
		<section class="panel" id="diaries">
			<div class="panel-head">
				<h2>임장 기록 <span class="muted">${diaries.size()}회</span></h2>
				<a class="btn primary small" href="${ctx}/diary/form.do?propertyId=${p.propertyId}">이 매물 임장 다이어리 작성</a>
			</div>
			<c:choose>
				<c:when test="${empty diaries}"><p class="empty">아직 임장 기록이 없습니다.</p></c:when>
				<c:otherwise>
					<ul class="rows">
						<c:forEach var="dd" items="${diaries}" varStatus="st">
							<li>
								<a href="${ctx}/diary/detail.do?id=${dd.diaryId}">
									<strong>${diaries.size() - st.index}차 · ${dd.visitDate} ${dd.purposeLabel}</strong>
									<span class="muted"><c:out value="${dd.summary}" /></span>
								</a>
								<span class="score-chip">★ ${dd.totalText}</span>
							</li>
						</c:forEach>
					</ul>
				</c:otherwise>
			</c:choose>
		</section>

		<p><a href="${ctx}/property/list.do">← 매물 목록</a></p>
	</main>
</body>
</html>
