<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${form.noticeId > 0 ? '게시글 수정' : '게시글 작성'} | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page narrow">
		<h1>${form.noticeId > 0 ? '게시글 수정' : '게시글 작성'}</h1>
		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>
		<form action="${ctx}/admin/notice/save.do" method="post" class="form">
			<c:if test="${form.noticeId > 0}"><input type="hidden" name="noticeId" value="${form.noticeId}"></c:if>
			<fieldset>
				<legend>분류</legend>
				<div class="chips">
					<c:forEach var="e" items="${applicationScope.noticeCategories}">
						<label class="chip"><input type="radio" name="category" value="${e.key}" ${form.category == e.key ? 'checked' : ''} required><span>${e.value}</span></label>
					</c:forEach>
				</div>
			</fieldset>
			<label>제목
				<input type="text" name="title" value="<c:out value='${form.title}' />" maxlength="100" required>
			</label>
			<label>본문
				<textarea name="content" rows="14" maxlength="4000" required><c:out value="${form.content}" /></textarea>
			</label>
			<label class="check"><input type="checkbox" name="pinned" value="Y" ${form.pinned ? 'checked' : ''}> 목록 맨 위에 고정</label>
			<div class="actions">
				<a class="btn ghost" href="${ctx}${form.noticeId > 0 ? '/notice/detail.do?id=' += form.noticeId : '/notice/list.do'}">취소</a>
				<button type="submit" class="btn primary">${form.noticeId > 0 ? '수정 완료' : '등록'}</button>
			</div>
		</form>
	</main>
</body>
</html>
