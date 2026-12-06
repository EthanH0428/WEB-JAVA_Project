<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="base" value="${ctx}/property/list.do?${search.query}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>내 매물 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head">
			<h1>내 매물</h1>
			<a class="btn primary small" href="${ctx}/property/form.do">+ 매물 등록</a>
		</div>

		<%-- 검색·필터 (F-11): 조건은 AND로 결합 --%>
		<form class="filters" action="${ctx}/property/list.do" method="get">
			<input type="hidden" name="view" value="${search.view}">
			<label class="grow">검색어
				<input type="search" name="keyword" value="<c:out value='${search.keyword}' />" placeholder="매물명·주소·임장 메모">
			</label>
			<label>지역
				<input type="text" name="region" value="<c:out value='${search.region}' />" placeholder="예: 송파구">
			</label>
			<label>매물 유형
				<select name="propertyType">
					<option value="">전체</option>
					<c:forEach var="e" items="${applicationScope.propertyTypes}">
						<option value="${e.key}" ${search.propertyType == e.key ? 'selected' : ''}>${e.value}</option>
					</c:forEach>
				</select>
			</label>
			<label>거래 유형
				<select name="dealType">
					<option value="">전체</option>
					<c:forEach var="e" items="${applicationScope.dealTypes}">
						<option value="${e.key}" ${search.dealType == e.key ? 'selected' : ''}>${e.value}</option>
					</c:forEach>
				</select>
			</label>
			<label>방문 상태
				<select name="visitStatus">
					<option value="">전체</option>
					<c:forEach var="e" items="${applicationScope.visitStatuses}">
						<option value="${e.key}" ${search.visitStatus == e.key ? 'selected' : ''}>${e.value}</option>
					</c:forEach>
				</select>
			</label>
			<label>가격(만원)
				<span class="range">
					<input type="number" name="minPrice" min="0" value="${search.minPrice}" placeholder="최소" aria-label="최소 가격">
					~
					<input type="number" name="maxPrice" min="0" value="${search.maxPrice}" placeholder="최대" aria-label="최대 가격">
				</span>
			</label>
			<label>정렬
				<select name="sort">
					<option value="latest" ${search.sort == 'latest' ? 'selected' : ''}>최신 등록순</option>
					<option value="visit" ${search.sort == 'visit' ? 'selected' : ''}>최신 방문일순</option>
					<option value="score" ${search.sort == 'score' ? 'selected' : ''}>종합 평점순</option>
					<option value="priceAsc" ${search.sort == 'priceAsc' ? 'selected' : ''}>가격 낮은순</option>
					<option value="priceDesc" ${search.sort == 'priceDesc' ? 'selected' : ''}>가격 높은순</option>
				</select>
			</label>
			<div class="filter-actions">
				<button type="submit" class="btn primary small">검색</button>
				<a class="btn ghost small" href="${ctx}/property/list.do?view=${search.view}">초기화</a>
			</div>
		</form>

		<div class="list-head">
			<span>총 <strong>${result.total}</strong>건</span>
			<span class="toggle">
				<a href="<c:out value='${base}' />&amp;view=card" class="${search.view == 'card' ? 'on' : ''}">카드형</a>
				<a href="<c:out value='${base}' />&amp;view=list" class="${search.view == 'list' ? 'on' : ''}">리스트형</a>
			</span>
		</div>

		<c:choose>
			<c:when test="${result.total == 0 && !search.filtered}">
				<div class="empty-box">
					<p>등록된 임장 매물이 없습니다.</p>
					<a class="btn primary small" href="${ctx}/property/form.do">매물 등록하기</a>
				</div>
			</c:when>
			<c:when test="${result.total == 0}">
				<div class="empty-box">
					<p>검색 조건에 해당하는 매물이 없습니다.</p>
					<a class="btn ghost small" href="${ctx}/property/list.do?view=${search.view}">필터 초기화</a>
				</div>
			</c:when>
			<c:when test="${search.view == 'list'}">
				<div class="table-wrap">
					<table class="table">
						<thead><tr><th>매물명</th><th>지역</th><th>유형</th><th>거래·가격</th><th>방문 상태</th><th>종합 평점</th></tr></thead>
						<tbody>
							<c:forEach var="p" items="${result.items}">
								<tr>
									<td><a href="${ctx}/property/detail.do?id=${p.propertyId}"><c:out value="${p.name}" /></a></td>
									<td><c:out value="${p.region}" /></td>
									<td>${p.propertyTypeLabel}</td>
									<td>${p.priceText}</td>
									<td><span class="status ${p.visitStatus}">${p.visitStatusLabel}</span></td>
									<td>${empty p.scoreText ? '평점 미등록' : p.scoreText}</td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</c:when>
			<c:otherwise>
				<ul class="cards">
					<c:forEach var="p" items="${result.items}">
						<li class="pcard">
							<a href="${ctx}/property/detail.do?id=${p.propertyId}">
								<c:choose>
									<c:when test="${not empty p.thumbPhotoId}">
										<img src="${ctx}/photo.do?id=${p.thumbPhotoId}" alt="<c:out value='${p.name}' /> 대표 사진" class="thumb">
									</c:when>
									<c:otherwise><span class="thumb none" aria-hidden="true">사진 없음</span></c:otherwise>
								</c:choose>
								<span class="pcard-body">
									<span class="pcard-top"><strong><c:out value="${p.name}" /></strong>
										<span class="status ${p.visitStatus}">${p.visitStatusLabel}</span></span>
									<span class="muted"><c:out value="${p.region}" /> · ${p.propertyTypeLabel}</span>
									<span>${p.priceText} · ${empty p.scoreText ? '평점 미등록' : '★ ' += p.scoreText}</span>
								</span>
							</a>
						</li>
					</c:forEach>
				</ul>
			</c:otherwise>
		</c:choose>

		<c:if test="${result.totalPages > 1}">
			<nav class="pager" aria-label="페이지">
				<c:forEach var="n" begin="1" end="${result.totalPages}">
					<a href="<c:out value='${base}' />&amp;view=${search.view}&amp;page=${n}" class="${n == result.page ? 'on' : ''}">${n}</a>
				</c:forEach>
			</nav>
		</c:if>
	</main>
</body>
</html>
