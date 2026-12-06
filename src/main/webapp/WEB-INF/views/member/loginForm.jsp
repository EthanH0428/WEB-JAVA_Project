<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>로그인 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body class="auth">
	<main class="auth-box">
		<div class="logo" aria-hidden="true">
			<svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 11l9-7 9 7"/><path d="M5 10v10h14V10"/><path d="M10 20v-5h4v5"/></svg>
		</div>
		<h1>임장 다이어리</h1>
		<p class="sub">흩어진 현장 기록을 한곳에,<br>체크리스트 점수로 객관적으로 비교</p>

		<c:if test="${not empty info}"><p class="msg info"><c:out value="${info}" /></p></c:if>
		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>

		<form action="${ctx}/loginProcess.do" method="post" class="form">
			<label>아이디
				<input type="text" name="loginId" value="<c:out value='${loginId}' />" placeholder="영문/숫자 4~12자" required autofocus>
			</label>
			<label>비밀번호
				<input type="password" name="password" placeholder="비밀번호" required>
			</label>
			<button type="submit" class="btn primary">로그인</button>
		</form>
		<p class="foot">처음이신가요? <a href="${ctx}/signup.do"><b>회원가입</b></a></p>
	</main>
</body>
</html>
