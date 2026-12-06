package kr.ac.kopo.imjang.member.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import kr.ac.kopo.imjang.member.dao.MemberDAO;
import kr.ac.kopo.imjang.member.dao.MemberDAOImpl;
import kr.ac.kopo.imjang.member.vo.LoginUser;
import kr.ac.kopo.imjang.member.vo.MemberVO;
import kr.ac.kopo.imjang.util.PasswordHasher;

public class MemberServiceImpl implements MemberService {

	private static final String LOGIN_ID_PATTERN = "[A-Za-z0-9]{4,12}";
	private static final int PASSWORD_MIN = 8;
	private static final int PASSWORD_MAX = 20;
	private static final int NICKNAME_MIN = 2;
	private static final int NICKNAME_MAX = 12;
	private static final int REGION_MAX = 50;

	/** 없는 아이디로 로그인해도 응답 시간이 비슷하도록 비교에 쓰는 값 */
	private static final String DUMMY_HASH = PasswordHasher.hash("dummy-password-for-timing");

	private final MemberDAO memberDao;

	public MemberServiceImpl() {
		this(new MemberDAOImpl());
	}

	public MemberServiceImpl(MemberDAO memberDao) {
		this.memberDao = memberDao;
	}

	@Override
	public void signup(String loginId, String password, String passwordConfirm,
			String nickname, String region, boolean agreed) throws SQLException {

		loginId = trim(loginId);
		nickname = trim(nickname);
		region = trim(region);

		// 1. 개인정보 수집·이용 동의
		if (!agreed) {
			throw new IllegalArgumentException("개인정보 수집 및 이용에 동의해야 가입할 수 있습니다.");
		}
		// 2. 형식·길이·비밀번호 확인
		if (loginId == null || !loginId.matches(LOGIN_ID_PATTERN)) {
			throw new IllegalArgumentException("아이디는 영문과 숫자 4~12자로 입력해 주세요.");
		}
		if (password == null || password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX) {
			throw new IllegalArgumentException("비밀번호는 8~20자로 입력해 주세요.");
		}
		if (!password.equals(passwordConfirm)) {
			throw new IllegalArgumentException("비밀번호와 비밀번호 확인이 일치하지 않습니다.");
		}
		if (nickname == null || nickname.length() < NICKNAME_MIN || nickname.length() > NICKNAME_MAX) {
			throw new IllegalArgumentException("닉네임은 2~12자로 입력해 주세요.");
		}
		if (region != null && region.length() > REGION_MAX) {
			throw new IllegalArgumentException("관심 지역은 50자 이내로 입력해 주세요.");
		}
		// 3. 중복 확인
		if (memberDao.existsByLoginId(loginId)) {
			throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
		}
		if (memberDao.existsByNickname(nickname)) {
			throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
		}
		// 4. 비밀번호를 해시로 바꿔 일반 회원으로 저장
		MemberVO member = new MemberVO();
		member.setLoginId(loginId);
		member.setPasswordHash(PasswordHasher.hash(password));
		member.setNickname(nickname);
		member.setRegion(region);
		member.setRoleCode("USER");
		try {
			memberDao.insert(member);
		} catch (SQLIntegrityConstraintViolationException e) {
			// 중복 확인과 저장 사이에 다른 사람이 같은 값으로 가입한 경우
			throw new IllegalArgumentException("이미 사용 중인 아이디 또는 닉네임입니다.");
		}
	}

	@Override
	public LoginUser login(String loginId, String password) throws SQLException {
		loginId = trim(loginId);
		if (loginId == null || password == null || password.isEmpty()) {
			return null;
		}
		MemberVO member = memberDao.findByLoginId(loginId);
		if (member == null) {
			PasswordHasher.matches(password, DUMMY_HASH);
			return null;
		}
		if (!PasswordHasher.matches(password, member.getPasswordHash())) {
			return null;
		}
		return new LoginUser(member.getMemberId(), member.getLoginId(), member.getNickname(), member.getRoleCode());
	}

	private static String trim(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
