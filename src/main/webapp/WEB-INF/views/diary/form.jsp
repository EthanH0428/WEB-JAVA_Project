<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${form.edit ? '임장 다이어리 수정' : '임장 다이어리 작성'} | 임장 다이어리</title>
<link rel="stylesheet" href="${ctx}/resources/css/common.css">
</head>
<body>
	<jsp:include page="/WEB-INF/views/include/header.jsp" />
	<main class="page narrow">
		<h1>${form.edit ? '임장 다이어리 수정' : '임장 다이어리 작성'}</h1>
		<c:if test="${not empty error}"><p class="msg error" id="serverError"><c:out value="${error}" /></p></c:if>

		<form action="${ctx}/diary/save.do" method="post" class="form grid2" id="diaryForm" novalidate>
			<input type="hidden" name="diaryId" value="<c:out value='${form.diaryId}' />">

			<label class="span2">대상 매물
				<select name="propertyId" required>
					<option value="">매물을 선택하세요</option>
					<c:forEach var="p" items="${properties}">
						<option value="${p.propertyId}" ${form.propertyId eq ('' += p.propertyId) ? 'selected' : ''}><c:out value="${p.name}" /> (<c:out value="${p.region}" />)</option>
					</c:forEach>
				</select>
			</label>
			<label>방문 일시
				<input type="datetime-local" name="visitAt" value="<c:out value='${form.visitAt}' />" required>
			</label>
			<label>날씨 <span class="opt">(선택)</span>
				<input type="text" name="weather" maxlength="20" value="<c:out value='${form.weather}' />" placeholder="예: 맑음">
			</label>

			<fieldset class="span2">
				<legend>방문 목적</legend>
				<div class="chips">
					<c:forEach var="e" items="${applicationScope.purposes}">
						<label class="chip"><input type="radio" name="purpose" value="${e.key}" ${form.purpose == e.key ? 'checked' : ''} required><span>${e.value}</span></label>
					</c:forEach>
				</div>
			</fieldset>
			<label class="check span2"><input type="checkbox" name="companion" value="Y" ${form.companion ? 'checked' : ''}> 동행자와 함께 방문</label>

			<%-- 현장 체크리스트 (F-19) + 실시간 평점 (F-20) --%>
			<section class="span2 checklist" aria-labelledby="clTitle">
				<div class="checklist-head">
					<strong id="clTitle">현장 체크리스트</strong>
					<span>종합 평점 <strong id="totalScore" class="score-big">-</strong> / 5.0</span>
				</div>
				<p class="hint" id="remain"></p>
				<c:forEach var="cat" items="${applicationScope.categories}">
					<div class="cat">
						<div class="cat-head"><span>${cat.key}. ${cat.value}</span><span class="cat-avg" data-cat="${cat.key}">-</span></div>
						<c:forEach var="item" items="${items}">
							<c:if test="${item.category == cat.key}">
								<div class="item" data-item="${item.itemId}" data-cat="${item.category}">
									<span class="item-name"><c:out value="${item.itemName}" /><c:if test="${!item.active}"> <span class="muted">(사용 중지된 항목)</span></c:if></span>
									<span class="scale" role="radiogroup" aria-label="<c:out value='${item.itemName}' /> 점수">
										<c:forEach var="n" begin="1" end="5">
											<label class="dot"><input type="radio" name="score_${item.itemId}" value="${n}" ${form.scores[item.itemId] == n ? 'checked' : ''}><span>${n}</span></label>
										</c:forEach>
									</span>
								</div>
							</c:if>
						</c:forEach>
					</div>
				</c:forEach>
				<p class="hint">1 매우 미흡 · 2 미흡 · 3 보통 · 4 우수 · 5 매우 우수</p>
			</section>

			<label class="span2">한줄 총평
				<input type="text" name="summary" maxlength="100" value="<c:out value='${form.summary}' />" placeholder="예: 채광 좋고 역 가까움, 주차는 빠듯" required>
			</label>
			<label>장점 <span class="opt">(선택)</span>
				<textarea name="pros" rows="3" maxlength="1000"><c:out value="${form.pros}" /></textarea>
			</label>
			<label>단점 <span class="opt">(선택)</span>
				<textarea name="cons" rows="3" maxlength="1000"><c:out value="${form.cons}" /></textarea>
			</label>
			<label class="span2">특이사항 <span class="opt">(선택)</span>
				<textarea name="notes" rows="3" maxlength="2000" placeholder="예: 중개사 - 다음 달 급매 가능성 언급"><c:out value="${form.notes}" /></textarea>
			</label>
			<label class="check span2"><input type="checkbox" name="revisit" value="Y" ${form.revisit ? 'checked' : ''}> 재방문 필요 (새로 작성하면 매물 상태가 '재방문 필요'로 바뀝니다)</label>
			<c:if test="${!form.edit}"><p class="hint span2">현장 사진은 저장한 뒤 상세 화면에서 추가합니다.</p></c:if>

			<div class="span2 actions">
				<a class="btn ghost" href="${ctx}${form.edit ? '/diary/detail.do?id=' += form.diaryId : '/diary/list.do'}">취소</a>
				<button type="submit" class="btn primary">기록 저장</button>
			</div>
		</form>
	</main>
	<script>
		// 평점 실시간 계산 - 서버(ScoreCalculator)와 같은 규칙 (정책 Q-02)
		(function () {
			var form = document.getElementById('diaryForm');
			var items = Array.prototype.slice.call(document.querySelectorAll('.item'));
			function round1(v) { return (Math.round(v * 10 + 1e-9) / 10).toFixed(1); }
			function recalc() {
				var sum = {}, cnt = {}, missing = 0;
				items.forEach(function (el) {
					var c = el.dataset.cat;
					var checked = el.querySelector('input:checked');
					el.classList.toggle('missing', false);
					if (checked) { sum[c] = (sum[c] || 0) + Number(checked.value); cnt[c] = (cnt[c] || 0) + 1; }
					else { missing++; }
				});
				var catSum = 0, catCnt = 0;
				document.querySelectorAll('.cat-avg').forEach(function (el) {
					var c = el.dataset.cat;
					if (cnt[c]) { var avg = sum[c] / cnt[c]; el.textContent = round1(avg); catSum += avg; catCnt++; }
					else { el.textContent = '-'; }
				});
				document.getElementById('totalScore').textContent = catCnt ? round1(catSum / catCnt) : '-';
				document.getElementById('remain').textContent = missing ? '미평가 항목 ' + missing + '개' : '모든 항목을 평가했습니다.';
				return missing;
			}
			form.addEventListener('change', recalc);
			form.addEventListener('submit', function (e) {
				var unscored = items.filter(function (el) { return !el.querySelector('input:checked'); });
				var invalid = form.querySelector(':invalid');
				if (unscored.length || invalid) {
					e.preventDefault();
					unscored.forEach(function (el) { el.classList.add('missing'); });
					if (invalid) { invalid.focus(); invalid.reportValidity && invalid.reportValidity(); }
					else { unscored[0].scrollIntoView({ behavior: 'smooth', block: 'center' });
						alert('평가하지 않은 체크리스트 항목이 ' + unscored.length + '개 있습니다. 표시된 항목을 평가해 주세요.'); }
				}
			});
			recalc();
		})();
	</script>
</body>
</html>
