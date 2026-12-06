package kr.ac.kopo.imjang.common;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * app.properties(커밋하지 않음)에서 외부 API 키와 사진 저장 폴더를 읽는다.
 * 파일이 없으면 키는 빈 값, 사진 폴더는 홈 폴더 아래 imjang-uploads를 쓴다.
 */
public final class AppConfig {

	private static final Properties PROPS = load();

	private AppConfig() {
	}

	private static Properties load() {
		Properties p = new Properties();
		try (InputStream in = AppConfig.class.getResourceAsStream("/app.properties")) {
			if (in != null) {
				p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
			}
		} catch (IOException e) {
			System.err.println("[AppConfig] app.properties를 읽지 못했습니다: " + e.getMessage());
		}
		return p;
	}

	private static String get(String key) {
		String v = PROPS.getProperty(key);
		return v == null ? "" : v.trim();
	}

	/** 카카오맵 화면 표시용 JavaScript 키 */
	public static String kakaoJsKey() {
		return get("kakao.js.key");
	}

	/** 주소 → 좌표 변환용 REST API 키 (서버에서만 사용) */
	public static String kakaoRestKey() {
		return get("kakao.rest.key");
	}

	/** 사진 저장 폴더: 웹 공개 폴더 밖 (File-001) */
	public static Path uploadDir() {
		String dir = get("upload.dir");
		if (dir.isEmpty()) {
			return Paths.get(System.getProperty("user.home"), "imjang-uploads");
		}
		return Paths.get(dir);
	}
}
