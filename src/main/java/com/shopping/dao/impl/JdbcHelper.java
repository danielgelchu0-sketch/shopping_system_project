package com.shopping.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Shared package-private helpers for JDBC DAO implementations.
 */
final class JdbcHelper {

    private JdbcHelper() {
    }

    static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }

    static Timestamp toTimestamp(LocalDateTime dt) {
        return dt != null ? Timestamp.valueOf(dt) : null;
    }

    /**
     * Generates the next zero-padded readable code (e.g., C003, P013, O003, PAY003).
     * Table and column arguments must always be hardcoded constants inside DAOs.
     */
    static String nextCode(Connection conn, String table, String column, String prefix, int digits)
        throws SQLException {
        String sql = "SELECT " + column + " FROM " + table + " WHERE " + column + " LIKE ?";
        int max = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String val = rs.getString(1);
                    if (val != null && val.length() > prefix.length()) {
                        try {
                            int num = Integer.parseInt(val.substring(prefix.length()));
                            if (num > max) {
                                max = num;
                            }
                        } catch (NumberFormatException ignored) {
                            // Ignore non-numeric suffixes
                        }
                    }
                }
            }
        }
        return prefix + String.format("%0" + digits + "d", max + 1);
    }

    static int extractGeneratedKey(PreparedStatement ps, String entityLabel) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("No generated ID returned for " + entityLabel);
    }
}
