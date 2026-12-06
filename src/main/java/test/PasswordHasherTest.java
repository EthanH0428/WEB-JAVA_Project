package test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import kr.ac.kopo.imjang.util.PasswordHasher;

/** Eclipse에서 Run As > JUnit Test 로 실행 (DB 필요 없음) */
public class PasswordHasherTest {

	@Test
	public void 같은_비밀번호는_일치한다() {
		String stored = PasswordHasher.hash("imjang1234!");
		assertTrue(PasswordHasher.matches("imjang1234!", stored));
	}

	@Test
	public void 다른_비밀번호는_불일치한다() {
		String stored = PasswordHasher.hash("imjang1234!");
		assertFalse(PasswordHasher.matches("wrong-password", stored));
	}

	@Test
	public void 원문이_저장되지_않고_매번_다른_솔트를_쓴다() {
		String a = PasswordHasher.hash("imjang1234!");
		String b = PasswordHasher.hash("imjang1234!");
		assertFalse(a.contains("imjang1234!"));
		assertNotEquals(a, b);
	}
}
