<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>메인 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
<script src="${ctx}/resources/js/map.js" defer></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>
		<div class="page-head">
			<h1><c:out value="${sessionScope.loginUser.nickname}" />님, 환영합니다</h1>
			<a class="btn primary small" href="${ctx}/property/form.do">+ 매물 등록</a>
		</div>

		<%-- 내 매물 지도 (F-22): 방문 상태별 색 표시, 핀을 누르면 요약과 상세 링크 --%>
		<section class="panel">
			<div class="panel-head">
				<h2>내 임장 지도</h2>
				<span class="legend">
					<c:forEach var="e" items="${applicationScope.visitStatuses}"><span><i class="dot-${e.key}"></i>${e.value}</span></c:forEach>
				</span>
			</div>
			<div id="dashboard-map" class="kmap" data-key="${fn:escapeXml(applicationScope.kakaoJsKey)}"
				data-empty="지도에 표시할 매물이 없습니다. 매물을 등록하면 주소 위치에 표시됩니다.">
				<div class="kmap-canvas"></div>
				<p class="kmap-msg">지도를 불러오는 중입니다…</p>
				<ul class="kmap-data" hidden>
					<c:forEach var="p" items="${properties}">
						<li data-lat="${p.latitude}" data-lng="${p.longitude}" data-name="${fn:escapeXml(p.name)}"
							data-status="${p.visitStatus}" data-status-label="${p.visitStatusLabel}" data-score="${p.scoreText}"
							data-url="${ctx}/property/detail.do?id=${p.propertyId}"></li>
					</c:forEach>
				</ul>
				<p class="kmap-note muted"></p>
			</div>
		</section>

		<section class="panel">
			<div class="panel-head">
				<h2>내 매물 <span class="muted">${properties.size()}건</span></h2>
				<a href="${ctx}/property/list.do">전체 보기 →</a>
			</div>
			<c:choose>
				<c:when test="${empty properties}">
					<p class="empty">등록된 임장 매물이 없습니다. 첫 매물을 등록해 보세요.</p>
				</c:when>
				<c:otherwise>
					<ul class="rows">
						<c:forEach var="p" items="${properties}" end="4">
							<li>
								<a href="${ctx}/property/detail.do?id=${p.propertyId}">
									<strong><c:out value="${p.name}" /></strong>
									<span class="muted"><c:out value="${p.region}" /> · ${p.propertyTypeLabel}</span>
								</a>
								<span>${p.priceText}</span>
								<span class="status ${p.visitStatus}">${p.visitStatusLabel}</span>
							</li>
						</c:forEach>
					</ul>
				</c:otherwise>
			</c:choose>
		</section>
	</main>
</body>
</html>
