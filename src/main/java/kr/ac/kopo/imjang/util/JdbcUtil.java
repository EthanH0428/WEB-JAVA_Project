package kr.ac.kopo.imjang.util;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** null을 허용하는 값 바인딩·조회 도우미 */
public final class JdbcUtil {

	private JdbcUtil() {
	}

	public static void set(PreparedStatement ps, int idx, Object value) throws SQLException {
		if (value == null) {
			ps.setNull(idx, Types.VARCHAR); // Oracle은 타입 없이 NULL을 받는다
		} else if (value instanceof String s) {
			ps.setString(idx, s);
		} else if (value instanceof Long l) {
			ps.setLong(idx, l);
		} else if (value instanceof Integer i) {
			ps.setInt(idx, i);
		} else if (value instanceof BigDecimal d) {
			ps.setBigDecimal(idx, d);
		} else if (value instanceof java.sql.Timestamp t) {
			ps.setTimestamp(idx, t);
		} else {
			ps.setObject(idx, value);
		}
	}

	public static Long getLong(ResultSet rs, String col) throws SQLException {
		long v = rs.getLong(col);
		return rs.wasNull() ? null : v;
	}

	public static Integer getInt(ResultSet rs, String col) throws SQLException {
		int v = rs.getInt(col);
		return rs.wasNull() ? null : v;
	}
}
