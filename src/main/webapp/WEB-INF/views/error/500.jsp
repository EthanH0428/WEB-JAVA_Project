<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html lang="ko">
<head><meta charset="UTF-8"><title>오류</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css"></head>
<body class="auth"><main class="auth-box">
	<h1>요청을 처리하지 못했습니다</h1>
	<p class="sub">잠시 후 다시 시도해 주세요. 자세한 원인은 서버 콘솔 로그에서 확인합니다.</p>
	<a class="btn primary" href="${pageContext.request.contextPath}/main.do">메인으로</a>
</main></body>
</html>
