package kr.ac.kopo.imjang.common;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 주소 → 위도·경도 변환 (F-09 처리 2). 카카오 로컬 API를 서버에서 호출한다.
 * REST API 키는 app.properties에만 두고 화면으로 보내지 않는다.
 */
public final class KakaoGeocoder {

	private static final String URL = "https://dapi.kakao.com/v2/local/search/address.json?query=";
	private static final Pattern X = Pattern.compile("\"x\"\\s*:\\s*\"([0-9.\\-]+)\"");
	private static final Pattern Y = Pattern.compile("\"y\"\\s*:\\s*\"([0-9.\\-]+)\"");
	private static final HttpClient CLIENT = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(5)).build();

	private KakaoGeocoder() {
	}

	/** REST 키가 설정되어 있는지 */
	public static boolean enabled() {
		return !AppConfig.kakaoRestKey().isEmpty();
	}

	/**
	 * @return {위도, 경도}, 주소를 찾지 못하면 null
	 * @throws IOException 카카오 서버에 연결하지 못했거나 키가 거부된 경우
	 */
	public static BigDecimal[] geocode(String address) throws IOException {
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(URL + URLEncoder.encode(address, StandardCharsets.UTF_8)))
				.timeout(Duration.ofSeconds(5))
				.header("Authorization", "KakaoAK " + AppConfig.kakaoRestKey())
				.GET().build();
		HttpResponse<String> res;
		try {
			res = CLIENT.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("주소 변환이 중단되었습니다.", e);
		}
		if (res.statusCode() != 200) {
			throw new IOException("카카오 로컬 API 응답 코드 " + res.statusCode() + ": " + res.body());
		}
		return parse(res.body());
	}

	/** 응답 JSON에서 첫 번째 결과의 x(경도), y(위도)를 꺼낸다 */
	static BigDecimal[] parse(String json) {
		int docs = json.indexOf("\"documents\"");
		if (docs < 0) {
			return null;
		}
		String body = json.substring(docs);
		Matcher mx = X.matcher(body);
		Matcher my = Y.matcher(body);
		if (!mx.find() || !my.find()) {
			return null;
		}
		return new BigDecimal[] { new BigDecimal(my.group(1)), new BigDecimal(mx.group(1)) };
	}
}
