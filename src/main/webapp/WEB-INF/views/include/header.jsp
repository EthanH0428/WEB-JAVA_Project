<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- 공통 상단: 로그인 상태 표시 (F-04), 메뉴, 한 번만 보이는 안내 문구 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="path" value="${requestScope['jakarta.servlet.forward.servlet_path']}" />
<header class="topbar">
	<a class="brand" href="${ctx}/main.do">임장 다이어리</a>
	<nav class="topnav">
		<c:choose>
			<c:when test="${empty sessionScope.loginUser}">
				<a href="${ctx}/notice/list.do">공지·가이드</a>
				<a href="${ctx}/login.do">로그인</a>
				<a href="${ctx}/signup.do">회원가입</a>
			</c:when>
			<c:otherwise>
				<a class="who" href="${ctx}/mypage/view.do" title="내 정보"><c:out value="${sessionScope.loginUser.nickname}" /> 님</a>
				<c:if test="${sessionScope.loginUser.admin}">
					<span class="badge">관리자</span>
				</c:if>
				<form class="inline" action="${ctx}/logout.do" method="post"
					onsubmit="return confirm('로그아웃하시겠습니까?');">
					<button type="submit" class="linkbtn">로그아웃</button>
				</form>
			</c:otherwise>
		</c:choose>
	</nav>
</header>
<c:if test="${not empty sessionScope.loginUser}">
	<nav class="menu" aria-label="주 메뉴">
		<a href="${ctx}/main.do" class="${path == '/main.do' ? 'on' : ''}">홈</a>
		<a href="${ctx}/property/list.do" class="${fn:startsWith(path, '/property/') ? 'on' : ''}">매물</a>
		<a href="${ctx}/diary/list.do" class="${fn:startsWith(path, '/diary/') ? 'on' : ''}">임장 다이어리</a>
		<a href="${ctx}/compare/view.do" class="${fn:startsWith(path, '/compare/') ? 'on' : ''}">매물 비교</a>
		<a href="${ctx}/notice/list.do" class="${fn:startsWith(path, '/notice/') ? 'on' : ''}">공지·가이드</a>
		<a href="${ctx}/mypage/view.do" class="${fn:startsWith(path, '/mypage/') ? 'on' : ''}">내 정보</a>
		<c:if test="${sessionScope.loginUser.admin}">
			<a href="${ctx}/admin/checklist.do" class="${path == '/admin/checklist.do' ? 'on' : ''}">체크리스트 관리</a>
		</c:if>
	</nav>
</c:if>
<c:if test="${not empty sessionScope.flashInfo}">
	<p class="msg info flash"><c:out value="${sessionScope.flashInfo}" /></p>
	<c:remove var="flashInfo" scope="session" />
</c:if>
<c:if test="${not empty sessionScope.flashError}">
	<p class="msg error flash"><c:out value="${sessionScope.flashError}" /></p>
	<c:remove var="flashError" scope="session" />
</c:if>
