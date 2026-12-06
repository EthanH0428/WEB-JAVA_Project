<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>회원가입 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body class="auth">
	<main class="auth-box">
		<h1>회원가입</h1>
		<p class="sub">임장 기록을 시작하려면 계정을 만들어 주세요.</p>

		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>

		<%-- 화면 검증은 입력을 돕는 용도이고, 최종 검증은 서버(MemberServiceImpl)에서 한다 --%>
		<form action="${ctx}/signupProcess.do" method="post" class="form">
			<label>아이디
				<input type="text" name="loginId" value="<c:out value='${loginId}' />"
					placeholder="영문/숫자 4~12자" pattern="[A-Za-z0-9]{4,12}" required>
			</label>
			<label>비밀번호
				<input type="password" name="password" placeholder="8~20자" minlength="8" maxlength="20" required>
			</label>
			<label>비밀번호 확인
				<input type="password" name="passwordConfirm" placeholder="비밀번호 다시 입력" required>
			</label>
			<label>닉네임
				<input type="text" name="nickname" value="<c:out value='${nickname}' />"
					placeholder="2~12자" minlength="2" maxlength="12" required>
			</label>
			<label>관심 지역 <span class="opt">(선택)</span>
				<input type="text" name="region" value="<c:out value='${region}' />" placeholder="예: 서울 송파구" maxlength="50">
			</label>
			<label class="check">
				<input type="checkbox" name="agree" value="Y" <c:if test="${agreed}">checked</c:if> required>
				개인정보 수집 및 이용에 동의합니다 (필수)
			</label>
			<button type="submit" class="btn primary">가입하기</button>
		</form>
		<p class="foot">이미 계정이 있나요? <a href="${ctx}/login.do"><b>로그인</b></a></p>
	</main>
</body>
</html>
