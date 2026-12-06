<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>체크리스트 관리 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head"><h1>기본 체크리스트 관리</h1></div>
		<p class="hint">새 임장 다이어리에 나오는 점검 항목입니다. 이미 작성된 다이어리 점수를 지키기 위해 항목은 지우지 않고 '사용 안 함'으로 바꿉니다.</p>

		<section class="panel">
			<h2>항목 추가</h2>
			<form action="${ctx}/admin/checklist/save.do" method="post" class="form row-form">
				<select name="category" aria-label="카테고리" required>
					<c:forEach var="e" items="${applicationScope.categories}"><option value="${e.key}">${e.value}</option></c:forEach>
				</select>
				<input type="text" name="itemName" maxlength="50" placeholder="점검 항목 (예: 엘리베이터 상태)" aria-label="점검 항목" required>
				<input type="number" name="sortOrder" min="0" max="999" placeholder="순서" aria-label="정렬 순서">
				<input type="hidden" name="useYn" value="Y">
				<button type="submit" class="btn primary small">추가</button>
			</form>
		</section>

		<c:forEach var="cat" items="${applicationScope.categories}">
			<section class="panel">
				<h2>${cat.value}</h2>
				<c:set var="count" value="0" />
				<c:forEach var="item" items="${items}">
					<c:if test="${('' += item.category) == cat.key}">
						<c:set var="count" value="${count + 1}" />
						<form action="${ctx}/admin/checklist/save.do" method="post" class="form row-form ${item.active ? '' : 'off'}">
							<input type="hidden" name="itemId" value="${item.itemId}">
							<select name="category" aria-label="카테고리">
								<c:forEach var="e" items="${applicationScope.categories}"><option value="${e.key}" ${e.key == cat.key ? 'selected' : ''}>${e.value}</option></c:forEach>
							</select>
							<input type="text" name="itemName" value="<c:out value='${item.itemName}' />" maxlength="50" aria-label="점검 항목" required>
							<input type="number" name="sortOrder" value="${item.sortOrder}" min="0" max="999" aria-label="정렬 순서">
							<select name="useYn" aria-label="사용 여부">
								<option value="Y" ${item.active ? 'selected' : ''}>사용</option>
								<option value="N" ${item.active ? '' : 'selected'}>사용 안 함</option>
							</select>
							<button type="submit" class="btn small">저장</button>
						</form>
					</c:if>
				</c:forEach>
				<c:if test="${count == 0}"><p class="empty">항목이 없습니다.</p></c:if>
			</section>
		</c:forEach>
	</main>
</body>
</html>
