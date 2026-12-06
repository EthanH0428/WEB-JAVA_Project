<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="d" value="${diary}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>임장 다이어리 - <c:out value="${d.propertyName}" /> | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page">
		<div class="page-head">
			<div>
				<h1><a href="${ctx}/property/detail.do?id=${d.propertyId}" class="plain"><c:out value="${d.propertyName}" /></a></h1>
				<p class="tags">
					<span class="tag">${d.visitAt}</span>
					<span class="tag">${d.purposeLabel}</span>
					<c:if test="${not empty d.weather}"><span class="tag"><c:out value="${d.weather}" /></span></c:if>
					<c:if test="${d.companion}"><span class="tag">동행</span></c:if>
					<c:if test="${d.revisit}"><span class="status REVISIT">재방문 필요</span></c:if>
				</p>
			</div>
			<div class="head-actions">
				<a class="btn ghost small" href="${ctx}/diary/form.do?id=${d.diaryId}">수정</a>
				<form class="inline" action="${ctx}/diary/delete.do" method="post"
					onsubmit="return confirm('이 임장 다이어리와 체크리스트 점수, 첨부 사진이 모두 삭제되며 되돌릴 수 없습니다. 삭제하시겠습니까?');">
					<input type="hidden" name="id" value="${d.diaryId}">
					<button type="submit" class="btn danger small">삭제</button>
				</form>
			</div>
		</div>

		<%-- 평가 점수 (F-15, F-20) --%>
		<section class="panel score-panel">
			<div class="score-total">
				<span class="muted">종합 평점</span>
				<strong>${d.totalText}</strong>
				<span class="muted">/ 5.0</span>
			</div>
			<div class="bars" role="img" aria-label="카테고리별 평점">
				<c:forEach var="cs" items="${d.categoryList}">
					<div class="bar-row">
						<span>${cs.label}</span>
						<span class="bar"><span style="width:${cs.percent}%"></span></span>
						<strong>${cs.text}</strong>
					</div>
				</c:forEach>
			</div>
		</section>
		<details class="panel">
			<summary>항목별 점수 보기</summary>
			<table class="table">
				<thead><tr><th>카테고리</th><th>점검 항목</th><th>점수</th></tr></thead>
				<tbody>
					<c:forEach var="item" items="${d.items}">
						<tr><td>${item.categoryLabel}</td><td><c:out value="${item.itemName}" /></td><td>${d.scores[item.itemId]} / 5</td></tr>
					</c:forEach>
				</tbody>
			</table>
		</details>

		<%-- 현장 사진 (F-17) --%>
		<section class="panel" id="photos">
			<div class="panel-head"><h2>현장 사진 <span class="muted">${d.photos.size()} / ${maxPhotos}장</span></h2></div>
			<c:choose>
				<c:when test="${empty d.photos}"><p class="empty">첨부한 사진이 없습니다.</p></c:when>
				<c:otherwise>
					<ul class="gallery">
						<c:forEach var="ph" items="${d.photos}" varStatus="st">
							<li>
								<button type="button" class="photo-btn" data-src="${ctx}/photo.do?id=${ph.photoId}" data-caption="<c:out value='${ph.caption}' />">
									<img src="${ctx}/photo.do?id=${ph.photoId}" alt="<c:out value='${ph.caption}' default='현장 사진' />" loading="lazy">
								</button>
								<span class="caption"><c:if test="${st.first}"><span class="tag">대표</span> </c:if><c:out value="${ph.caption}" /></span>
								<form class="inline" action="${ctx}/diary/photo/delete.do" method="post" onsubmit="return confirm('이 사진을 삭제하시겠습니까?');">
									<input type="hidden" name="photoId" value="${ph.photoId}">
									<button type="submit" class="linkbtn small-text">삭제</button>
								</form>
							</li>
						</c:forEach>
					</ul>
				</c:otherwise>
			</c:choose>
			<c:if test="${d.photos.size() < maxPhotos}">
				<form class="upload" action="${ctx}/diary/photo/upload.do" method="post" enctype="multipart/form-data" id="uploadForm">
					<input type="hidden" name="diaryId" value="${d.diaryId}">
					<label>사진 선택 (JPG·PNG·WEBP, 10MB 이하)
						<input type="file" name="photo" id="photoInput" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" required>
					</label>
					<label>사진 메모 <span class="opt">(선택)</span>
						<input type="text" name="caption" maxlength="100" placeholder="예: 거실 채광">
					</label>
					<img id="preview" alt="선택한 사진 미리보기" hidden>
					<button type="submit" class="btn primary small">사진 추가</button>
				</form>
			</c:if>
		</section>

		<section class="panel">
			<h2>한줄 총평</h2>
			<p><c:out value="${d.summary}" /></p>
			<dl class="memo">
				<c:if test="${not empty d.pros}"><dt class="good">장점</dt><dd><c:out value="${d.pros}" /></dd></c:if>
				<c:if test="${not empty d.cons}"><dt class="bad">단점</dt><dd><c:out value="${d.cons}" /></dd></c:if>
				<c:if test="${not empty d.notes}"><dt>특이사항</dt><dd><c:out value="${d.notes}" /></dd></c:if>
			</dl>
			<p class="muted">작성 ${d.createdAt}${empty d.updatedAt ? '' : ' · 수정 ' += d.updatedAt}</p>
		</section>
		<p><a href="${ctx}/diary/list.do">← 다이어리 목록</a></p>
	</main>

	<dialog id="viewer" aria-label="사진 크게 보기">
		<img id="viewerImg" alt="">
		<p id="viewerCaption"></p>
		<form method="dialog"><button class="btn ghost small">닫기</button></form>
	</dialog>
	<script>
		// 사진 클릭 시 원본 비율로 크게 보기 (F-15 비고)
		var viewer = document.getElementById('viewer');
		document.querySelectorAll('.photo-btn').forEach(function (b) {
			b.addEventListener('click', function () {
				document.getElementById('viewerImg').src = b.dataset.src;
				document.getElementById('viewerImg').alt = b.dataset.caption || '현장 사진';
				document.getElementById('viewerCaption').textContent = b.dataset.caption || '';
				viewer.showModal();
			});
		});
		// 업로드 전 형식·용량 확인과 미리보기 (F-17 처리 1, 2)
		var input = document.getElementById('photoInput');
		if (input) {
			input.addEventListener('change', function () {
				var f = input.files[0], prev = document.getElementById('preview');
				if (!f) { prev.hidden = true; return; }
				if (!/\.(jpe?g|png|webp)$/i.test(f.name)) { alert('JPG, JPEG, PNG, WEBP 이미지만 첨부할 수 있습니다.'); input.value = ''; prev.hidden = true; return; }
				if (f.size > 10 * 1024 * 1024) { alert('사진은 1장당 10MB 이하만 올릴 수 있습니다.'); input.value = ''; prev.hidden = true; return; }
				prev.src = URL.createObjectURL(f); prev.hidden = false;
			});
		}
	</script>
</body>
</html>
