/*
 * 카카오 지도 표시 (F-22)
 * - 지도 영역: <div class="kmap" data-key="JavaScript 키"> 와 그 안의 <ul class="kmap-data"><li data-*>
 * - li 속성: data-lat, data-lng, data-name, data-status(PLANNED/VISITED/REVISIT), data-status-label,
 *            data-score, data-url
 * - 키가 없거나 SDK를 불러오지 못하면 지도 대신 안내 문구를 보여 주고, 목록은 그대로 둔다.
 */
(function () {
	var COLORS = { PLANNED: '#8A8F9C', VISITED: '#2F6FED', REVISIT: '#E8833A' };

	function fail(box, message) {
		box.classList.add('kmap-fail');
		var p = box.querySelector('.kmap-msg');
		if (p) { p.textContent = message; }
	}

	function points(box) {
		var list = [];
		box.querySelectorAll('.kmap-data li').forEach(function (li) {
			var lat = parseFloat(li.dataset.lat), lng = parseFloat(li.dataset.lng);
			if (!isNaN(lat) && !isNaN(lng)) {
				list.push({ lat: lat, lng: lng, li: li });
			}
		});
		return list;
	}

	function text(tag, cls, value) {
		var el = document.createElement(tag);
		if (cls) { el.className = cls; }
		el.textContent = value;
		return el;
	}

	function draw(box) {
		var kakao = window.kakao;
		var list = points(box);
		var canvas = box.querySelector('.kmap-canvas');
		if (list.length === 0) {
			fail(box, box.dataset.empty || '지도에 표시할 매물이 없습니다.');
			return;
		}
		box.classList.add("kmap-ok");
		var map = new kakao.maps.Map(canvas, { center: new kakao.maps.LatLng(list[0].lat, list[0].lng), level: 5 });
		map.addControl(new kakao.maps.ZoomControl(), kakao.maps.ControlPosition.RIGHT);
		var bounds = new kakao.maps.LatLngBounds();
		var opened = null;

		list.forEach(function (pt) {
			var d = pt.li.dataset;
			var pos = new kakao.maps.LatLng(pt.lat, pt.lng);
			bounds.extend(pos);

			var pin = document.createElement('button');
			pin.type = 'button';
			pin.className = 'kmap-pin';
			pin.style.background = COLORS[d.status] || COLORS.PLANNED;
			pin.title = d.name;
			pin.setAttribute('aria-label', d.name + ' (' + (d.statusLabel || '') + ')');
			new kakao.maps.CustomOverlay({ map: map, position: pos, content: pin, yAnchor: 1, zIndex: 1 });

			if (!d.url) { return; }
			// 인포윈도우: 매물명, 상태, 평점, 상세 링크 (textContent로 넣어 스크립트 실행을 막는다)
			var card = document.createElement('div');
			card.className = 'kmap-card';
			card.appendChild(text('strong', '', d.name));
			card.appendChild(text('span', 'status ' + d.status, d.statusLabel || ''));
			card.appendChild(text('span', 'muted', d.score ? '★ ' + d.score : '평점 미등록'));
			var a = text('a', '', '상세 보기 →');
			a.href = d.url;
			card.appendChild(a);
			var info = new kakao.maps.CustomOverlay({ position: pos, content: card, yAnchor: 1.45, zIndex: 3 });
			pin.addEventListener('click', function () {
				if (opened) { opened.setMap(null); }
				if (opened === info) { opened = null; return; }
				info.setMap(map);
				opened = info;
			});
		});
		if (list.length > 1) { map.setBounds(bounds); }

		var missing = box.querySelectorAll('.kmap-data li').length - list.length;
		var note = box.querySelector('.kmap-note');
		if (note && missing > 0) {
			note.textContent = '좌표가 없는 매물 ' + missing + '건은 지도에 표시되지 않습니다.';
		}
	}

	document.addEventListener('DOMContentLoaded', function () {
		var boxes = document.querySelectorAll('.kmap');
		if (boxes.length === 0) { return; }
		var key = boxes[0].dataset.key;
		if (!key) {
			boxes.forEach(function (b) { fail(b, '지도 키가 설정되지 않아 지도를 표시할 수 없습니다. 아래 목록을 이용해 주세요.'); });
			return;
		}
		var s = document.createElement('script');
		s.src = 'https://dapi.kakao.com/v2/maps/sdk.js?autoload=false&appkey=' + encodeURIComponent(key);
		s.onload = function () {
			window.kakao.maps.load(function () {
				boxes.forEach(function (b) {
					try { draw(b); } catch (e) { fail(b, '지도를 불러오지 못했습니다. 아래 목록을 이용해 주세요.'); }
				});
			});
		};
		s.onerror = function () {
			// 카카오가 이 주소(도메인)를 허용하지 않으면 SDK 요청이 401로 거절된다
			console.error('[map] 카카오 지도 SDK를 불러오지 못했습니다. 카카오 콘솔 [앱] > [플랫폼 키] > [JavaScript 키] > [JavaScript SDK 도메인]에 ' + location.origin + ' 이 등록돼 있는지, 카카오맵 사용 설정이 켜져 있는지 확인하세요.');
			boxes.forEach(function (b) { fail(b, '지도를 불러오지 못했습니다. 카카오 개발자 콘솔의 JavaScript SDK 도메인에 ' + location.origin + ' 이 등록돼 있는지 확인해 주세요.'); });
		};
		document.head.appendChild(s);
	});
})();
