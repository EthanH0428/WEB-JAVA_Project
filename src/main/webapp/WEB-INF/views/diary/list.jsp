<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>임장 다이어리 | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head">
			<h1>임장 다이어리</h1>
			<a class="btn primary small" href="${ctx}/diary/form.do">+ 다이어리 작성</a>
		</div>
		<div class="list-head">
			<span class="toggle">
				<a href="${ctx}/diary/list.do?view=timeline&amp;sort=${sort}" class="${view == 'timeline' ? 'on' : ''}">타임라인</a>
				<a href="${ctx}/diary/list.do?view=calendar" class="${view == 'calendar' ? 'on' : ''}">캘린더</a>
			</span>
			<c:if test="${view == 'timeline'}">
				<span class="toggle">
					<a href="${ctx}/diary/list.do?view=timeline&amp;sort=visit" class="${sort == 'visit' ? 'on' : ''}">방문 일자순</a>
					<a href="${ctx}/diary/list.do?view=timeline&amp;sort=score" class="${sort == 'score' ? 'on' : ''}">종합 평점순</a>
				</span>
			</c:if>
		</div>

		<c:choose>
			<c:when test="${view == 'calendar'}">
				<div class="cal-head">
					<a href="${ctx}/diary/list.do?view=calendar&amp;month=${calendar.prev}" aria-label="이전 달">‹</a>
					<strong>${calendar.title}</strong>
					<a href="${ctx}/diary/list.do?view=calendar&amp;month=${calendar.next}" aria-label="다음 달">›</a>
				</div>
				<div class="table-wrap">
					<table class="calendar">
						<thead><tr><th>일</th><th>월</th><th>화</th><th>수</th><th>목</th><th>금</th><th>토</th></tr></thead>
						<tbody>
							<c:forEach var="week" items="${calendar.weeks}">
								<tr>
									<c:forEach var="day" items="${week}">
										<td class="${day.today ? 'today' : ''}">
											<c:if test="${day.day > 0}">
												<span class="day">${day.day}</span>
												<c:forEach var="dd" items="${day.diaries}">
													<a href="${ctx}/diary/detail.do?id=${dd.diaryId}" class="cal-item"><c:out value="${dd.propertyName}" /> ${dd.totalText}</a>
												</c:forEach>
											</c:if>
										</td>
									</c:forEach>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</c:when>
			<c:when test="${empty diaries}">
				<div class="empty-box">
					<p>작성한 임장 다이어리가 없습니다.</p>
					<a class="btn primary small" href="${ctx}/diary/form.do">다이어리 작성하기</a>
				</div>
			</c:when>
			<c:otherwise>
				<ul class="timeline">
					<c:forEach var="dd" items="${diaries}">
						<li>
							<a href="${ctx}/diary/detail.do?id=${dd.diaryId}">
								<c:choose>
									<c:when test="${not empty dd.thumbPhotoId}"><img src="${ctx}/photo.do?id=${dd.thumbPhotoId}" alt="" class="thumb"></c:when>
									<c:otherwise><span class="thumb none" aria-hidden="true">사진 없음</span></c:otherwise>
								</c:choose>
								<span class="pcard-body">
									<span class="pcard-top"><strong><c:out value="${dd.propertyName}" /></strong><span class="score-chip">★ ${dd.totalText}</span></span>
									<span class="muted">${dd.visitDate} · ${dd.purposeLabel}</span>
									<span><c:out value="${dd.summary}" /></span>
								</span>
							</a>
						</li>
					</c:forEach>
				</ul>
			</c:otherwise>
		</c:choose>
	</main>
</body>
</html>
