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
		<h1><c:out value="${sessionScope.loginUser.nickname}" />님, 환영합니다</h1>
		<div class="placeholder map">지도 영역 (F-22, 다음 단계에서 구현)</div>
		<div class="placeholder">내 매물 목록 (F-09 ~ F-12, 다음 단계에서 구현)</div>
	</main>
</body>
</html>
