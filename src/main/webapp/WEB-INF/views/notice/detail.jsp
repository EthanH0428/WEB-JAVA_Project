<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${fn:escapeXml(notice.title)} | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page narrow">
		<p class="muted"><a href="${ctx}/notice/list.do?category=${notice.category}">← ${notice.categoryLabel} 목록</a></p>
		<article class="panel notice-view">
			<span class="tag">${notice.pinned ? '📌 ' : ''}${notice.categoryLabel}</span>
			<h1><c:out value="${notice.title}" /></h1>
			<p class="muted"><c:out value="${notice.authorName}" /> · ${notice.createdAt}${empty notice.updatedAt ? '' : ' (수정 ' += notice.updatedAt += ')'} · 조회 ${notice.viewCount}</p>
			<div class="notice-body"><c:out value="${notice.content}" /></div>
		</article>
		<c:if test="${sessionScope.loginUser.admin}">
			<div class="actions">
				<a class="btn small" href="${ctx}/admin/notice/form.do?id=${notice.noticeId}">수정</a>
				<form class="inline" action="${ctx}/admin/notice/delete.do" method="post" onsubmit="return confirm('이 게시글을 삭제하시겠습니까?');">
					<input type="hidden" name="noticeId" value="${notice.noticeId}">
					<button type="submit" class="btn danger small">삭제</button>
				</form>
			</div>
		</c:if>
	</main>
</body>
</html>
