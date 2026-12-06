package kr.ac.kopo.imjang.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * 비밀번호 단방향 암호화 (명세서 Sec-001).
 * JDK 내장 PBKDF2-HMAC-SHA256을 쓰므로 추가 라이브러리가 필요 없다.
 * 저장 형식: pbkdf2_sha256$반복횟수$솔트(Base64)$해시(Base64)
 */
public final class PasswordHasher {

	private static final String PREFIX = "pbkdf2_sha256";
	private static final int ITERATIONS = 600_000;
	private static final int SALT_BYTES = 16;
	private static final int HASH_BITS = 256;
	private static final SecureRandom RANDOM = new SecureRandom();

	private PasswordHasher() {
	}

	public static String hash(String password) {
		byte[] salt = new byte[SALT_BYTES];
		RANDOM.nextBytes(salt);
		byte[] hash = derive(password, salt, ITERATIONS);
		Base64.Encoder b64 = Base64.getEncoder();
		return PREFIX + "$" + ITERATIONS + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
	}

	public static boolean matches(String password, String stored) {
		if (password == null || stored == null) {
			return false;
		}
		String[] parts = stored.split("\\$");
		if (parts.length != 4 || !PREFIX.equals(parts[0])) {
			return false;
		}
		try {
			int iterations = Integer.parseInt(parts[1]);
			byte[] salt = Base64.getDecoder().decode(parts[2]);
			byte[] expected = Base64.getDecoder().decode(parts[3]);
			byte[] actual = derive(password, salt, iterations);
			return MessageDigest.isEqual(expected, actual); // 비교 시간이 일정한 비교
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	private static byte[] derive(String password, byte[] salt, int iterations) {
		PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_BITS);
		try {
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("비밀번호 암호화에 실패했습니다.", e);
		} finally {
			spec.clearPassword();
		}
	}
}
