<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>매물 비교 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head"><h1>매물 비교</h1></div>
		<c:if test="${not empty error}"><p class="msg error"><c:out value="${error}" /></p></c:if>
		<c:if test="${not empty info}"><p class="msg info"><c:out value="${info}" /></p></c:if>

		<c:choose>
			<c:when test="${fn:length(properties) < 2}">
				<div class="empty-box">
					<p>비교하려면 매물이 2개 이상 있어야 합니다.</p>
					<a class="btn primary small" href="${ctx}/property/form.do">+ 매물 등록</a>
				</div>
			</c:when>
			<c:otherwise>
				<%-- 비교할 매물 고르기 (2~3개) --%>
				<form class="panel" action="${ctx}/compare/view.do" method="get" id="pickForm">
					<div class="panel-head">
						<h2>비교할 매물 선택 <span class="muted">2~3개</span></h2>
						<button type="submit" class="btn primary small">비교하기</button>
					</div>
					<div class="chips pick">
						<c:forEach var="p" items="${properties}">
							<label class="chip">
								<input type="checkbox" name="ids" value="${p.propertyId}" ${selected.contains('' += p.propertyId) ? 'checked' : ''}>
								<span><c:out value="${p.name}" /> <small class="muted">${empty p.scoreText ? '평점 미등록' : '★ ' += p.scoreText}</small></span>
							</label>
						</c:forEach>
					</div>
					<p class="hint" id="pickHint">최대 3개까지 선택할 수 있습니다.</p>
				</form>
			</c:otherwise>
		</c:choose>

		<c:if test="${not empty items}">
			<section class="panel">
				<h2>비교 결과</h2>
				<p class="hint">점수는 각 매물의 임장 다이어리 평균입니다. 가장 높은 점수에 ★ 표시를 했습니다.</p>
				<div class="table-wrap">
					<table class="table compare">
						<thead>
							<tr>
								<th scope="col">항목</th>
								<c:forEach var="it" items="${items}">
									<th scope="col"><a href="${ctx}/property/detail.do?id=${it.property.propertyId}"><c:out value="${it.property.name}" /></a></th>
								</c:forEach>
							</tr>
						</thead>
						<tbody>
							<tr><th scope="row">지역</th><c:forEach var="it" items="${items}"><td><c:out value="${empty it.property.region ? '-' : it.property.region}" /></td></c:forEach></tr>
							<tr><th scope="row">유형·가격</th><c:forEach var="it" items="${items}"><td>${it.property.propertyTypeLabel} · ${it.property.priceText}</td></c:forEach></tr>
							<tr><th scope="row">전용면적</th><c:forEach var="it" items="${items}"><td>${empty it.property.area ? '-' : it.property.area.stripTrailingZeros().toPlainString() += '㎡'}</td></c:forEach></tr>
							<tr><th scope="row">임장 횟수</th><c:forEach var="it" items="${items}"><td>${it.property.diaryCount}회 <span class="status ${it.property.visitStatus}">${it.property.visitStatusLabel}</span></td></c:forEach></tr>
							<tr class="total">
								<th scope="row">종합 평점</th>
								<c:forEach var="it" items="${items}">
									<td class="${it.best[0] ? 'best' : ''}">${it.best[0] ? '★ ' : ''}${it.scoreTexts[0]}</td>
								</c:forEach>
							</tr>
							<c:forEach var="cat" items="${applicationScope.categories}">
								<c:set var="i" value="${cat.key + 0}" />
								<tr>
									<th scope="row">${cat.value}</th>
									<c:forEach var="it" items="${items}">
										<td class="${it.best[i] ? 'best' : ''}">
											<span class="bar"><span style="width:${it.percents[i]}%"></span></span>
											${it.best[i] ? '★ ' : ''}${it.scoreTexts[i]}
										</td>
									</c:forEach>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</section>
		</c:if>
	</main>
	<script>
	(function () {
		var form = document.getElementById('pickForm');
		if (!form) { return; }
		var boxes = form.querySelectorAll('input[name=ids]');
		var hint = document.getElementById('pickHint');
		function update() {
			var n = form.querySelectorAll('input[name=ids]:checked').length;
			boxes.forEach(function (b) { b.disabled = !b.checked && n >= 3; });
			hint.textContent = n + '개 선택 · 최대 3개까지 선택할 수 있습니다.';
		}
		boxes.forEach(function (b) { b.addEventListener('change', update); });
		form.addEventListener('submit', function (e) {
			if (form.querySelectorAll('input[name=ids]:checked').length < 2) {
				e.preventDefault();
				hint.textContent = '비교할 매물을 2개 이상 선택해 주세요.';
				hint.classList.add('error');
			}
		});
		update();
	})();
	</script>
</body>
</html>
