package kr.ac.kopo.imjang.diary.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import kr.ac.kopo.imjang.common.AppConfig;

/**
 * 사진 파일 저장소 (File-001). 웹 공개 폴더 밖에 UUID 이름으로 저장해
 * 주소를 알아도 직접 열 수 없고, 반드시 소유자 확인(/photo.do)을 거치게 한다.
 */
public final class PhotoStore {

	private static final String NAME_PATTERN = "[0-9a-f\\-]{36}\\.(jpg|png|webp)";

	private PhotoStore() {
	}

	public static String save(byte[] data, String ext) throws IOException {
		Path dir = AppConfig.uploadDir();
		Files.createDirectories(dir);
		String name = UUID.randomUUID() + "." + ext;
		Files.write(dir.resolve(name), data);
		return name;
	}

	/** 저장 이름 형식이 맞을 때만 경로를 돌려준다 (경로 조작 방지) */
	public static Path path(String storedName) {
		if (storedName == null || !storedName.matches(NAME_PATTERN)) {
			throw new IllegalArgumentException("잘못된 파일 이름입니다.");
		}
		return AppConfig.uploadDir().resolve(storedName);
	}

	/** DB 삭제 뒤 파일을 지운다. 파일이 이미 없어도 넘어간다. */
	public static void deleteQuietly(List<String> storedNames) {
		for (String name : storedNames) {
			try {
				Files.deleteIfExists(path(name));
			} catch (IOException | IllegalArgumentException e) {
				System.err.println("[PhotoStore] 파일 삭제 실패: " + name + " - " + e.getMessage());
			}
		}
	}
}
