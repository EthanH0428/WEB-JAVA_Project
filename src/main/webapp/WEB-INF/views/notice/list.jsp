<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>공지사항·임장 가이드 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head">
			<h1>공지사항·임장 가이드</h1>
			<c:if test="${sessionScope.loginUser.admin}">
				<a class="btn primary small" href="${ctx}/admin/notice/form.do${empty category ? '' : '?category=' += category}">+ 글쓰기</a>
			</c:if>
		</div>
		<div class="list-head">
			<span class="toggle">
				<a href="${ctx}/notice/list.do" class="${empty category ? 'on' : ''}">전체</a>
				<c:forEach var="e" items="${applicationScope.noticeCategories}">
					<a href="${ctx}/notice/list.do?category=${e.key}" class="${category == e.key ? 'on' : ''}">${e.value}</a>
				</c:forEach>
			</span>
			<form class="search-inline" action="${ctx}/notice/list.do" method="get">
				<c:if test="${not empty category}"><input type="hidden" name="category" value="${category}"></c:if>
				<input type="search" name="keyword" value="<c:out value='${keyword}' />" placeholder="제목·내용 검색" aria-label="검색어">
				<button type="submit" class="btn small">검색</button>
			</form>
		</div>
		<c:choose>
			<c:when test="${empty notices}">
				<p class="empty">${empty keyword ? '등록된 게시글이 없습니다.' : '검색 결과가 없습니다.'}</p>
			</c:when>
			<c:otherwise>
				<div class="table-wrap">
					<table class="table notice">
						<thead><tr><th>분류</th><th>제목</th><th>작성자</th><th>작성일</th><th>조회</th></tr></thead>
						<tbody>
							<c:forEach var="n" items="${notices}">
								<tr class="${n.pinned ? 'pinned' : ''}">
									<td><span class="tag">${n.pinned ? '📌 ' : ''}${n.categoryLabel}</span></td>
									<td><a href="${ctx}/notice/detail.do?id=${n.noticeId}"><c:out value="${n.title}" /></a></td>
									<td><c:out value="${n.authorName}" /></td>
									<td>${n.createdAt}</td>
									<td>${n.viewCount}</td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</c:otherwise>
		</c:choose>
	</main>
</body>
</html>
