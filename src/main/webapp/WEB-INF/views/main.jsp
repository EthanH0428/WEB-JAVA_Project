<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>메인 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>
		<div class="page-head">
			<h1><c:out value="${sessionScope.loginUser.nickname}" />님, 환영합니다</h1>
			<a class="btn primary small" href="${ctx}/property/form.do">+ 매물 등록</a>
		</div>

		<section id="dashboard-map" class="placeholder map">지도 영역 (F-22)</section>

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
