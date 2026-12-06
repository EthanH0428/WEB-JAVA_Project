<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>내 정보 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head"><h1>내 정보</h1></div>
		<div class="two-col">
			<section class="panel">
				<h2>계정 정보</h2>
				<dl class="spec">
					<dt>아이디</dt><dd><c:out value="${my.loginId}" /></dd>
					<dt>닉네임</dt><dd><c:out value="${my.nickname}" /></dd>
					<dt>관심 지역</dt><dd><c:out value="${empty my.region ? '-' : my.region}" /></dd>
					<dt>가입일</dt><dd>${my.joinedAt}</dd>
					<dt>권한</dt><dd>${sessionScope.loginUser.admin ? '관리자' : '일반 회원'}</dd>
				</dl>
			</section>
			<section class="panel">
				<h2>임장 요약</h2>
				<div class="stats">
					<a class="stat" href="${ctx}/property/list.do"><strong>${my.propertyCount}</strong><span>등록 매물</span></a>
					<a class="stat" href="${ctx}/diary/list.do"><strong>${my.diaryCount}</strong><span>임장 다이어리</span></a>
				</div>
				<ul class="rows">
					<c:forEach var="e" items="${my.statusCounts}">
						<li><span>${e.key}</span><strong>${e.value}건</strong></li>
					</c:forEach>
				</ul>
			</section>
		</div>
		<section class="panel">
			<h2>지역별 방문 횟수</h2>
			<c:choose>
				<c:when test="${empty my.regionVisits}">
					<p class="empty">아직 임장 기록이 없습니다. 매물을 등록하고 첫 임장 다이어리를 작성해 보세요.</p>
				</c:when>
				<c:otherwise>
					<c:set var="maxVisit" value="${my.regionVisits.values().iterator().next()}" />
					<ul class="bars">
						<c:forEach var="e" items="${my.regionVisits}">
							<li class="bar-row">
								<span><c:out value="${e.key}" /></span>
								<span class="bar"><span style="width:${e.value * 100 / maxVisit}%"></span></span>
								<strong>${e.value}회</strong>
							</li>
						</c:forEach>
					</ul>
				</c:otherwise>
			</c:choose>
		</section>
	</main>
</body>
</html>
