package kr.ac.kopo.imjang.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Oracle 접속 정보를 db.properties에서 읽어 Connection을 만든다.
 * db.properties는 비밀번호가 들어 있어 Git에 올리지 않는다(.gitignore).
 * 처음 실행할 때 db.properties.example을 복사해 db.properties를 만든다.
 */
public class ConnectionFactory {

	private static final String CONFIG = "/db.properties";

	public Connection getConnection() throws SQLException {
		Properties props = new Properties();
		try (InputStream in = ConnectionFactory.class.getResourceAsStream(CONFIG)) {
			if (in == null) {
				throw new SQLException(
						"src/main/java/db.properties 파일이 없습니다. db.properties.example을 복사해 만드세요.");
			}
			props.load(in);
		} catch (IOException e) {
			throw new SQLException("db.properties를 읽지 못했습니다.", e);
		}

		try {
			Class.forName("oracle.jdbc.OracleDriver");
		} catch (ClassNotFoundException e) {
			throw new SQLException("ojdbc11.jar가 WEB-INF/lib에 없습니다.", e);
		}

		return DriverManager.getConnection(
				props.getProperty("db.url"),
				props.getProperty("db.user"),
				props.getProperty("db.password"));
	}
}
