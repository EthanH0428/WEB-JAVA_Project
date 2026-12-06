package kr.ac.kopo.imjang.common;

/** 없거나 본인 것이 아닌 데이터에 접근했을 때 (F-12, F-15 예외 처리) */
public class NotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public NotFoundException(String message) {
		super(message);
	}
}
