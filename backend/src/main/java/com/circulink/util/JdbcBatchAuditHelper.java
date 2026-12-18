package com.circulink.util;

import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Demonstrates raw JDBC Connection, PreparedStatement, ResultSet, Batch Processing,
 * AutoCommit toggle, Commit, and Rollback using the application's DataSource.
 */
@Component
public class JdbcBatchAuditHelper {

    private final DataSource dataSource;

    public JdbcBatchAuditHelper(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int insertAuditBatch(List<AuditRecord> records) throws SQLException {
        if (records == null || records.isEmpty()) {
            return 0;
        }
        String sql = "INSERT INTO audit_logs (user_id, action, entity_type, entity_id, description, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        boolean originalAutoCommit = true;
        try {
            conn = dataSource.getConnection();
            originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (AuditRecord rec : records) {
                    if (rec.userId() != null) {
                        ps.setLong(1, rec.userId());
                    } else {
                        ps.setNull(1, java.sql.Types.BIGINT);
                    }
                    ps.setString(2, rec.action());
                    ps.setString(3, rec.entityType());
                    if (rec.entityId() != null) {
                        ps.setLong(4, rec.entityId());
                    } else {
                        ps.setNull(4, java.sql.Types.BIGINT);
                    }
                    ps.setString(5, rec.description());
                    ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
                    ps.addBatch();
                }
                int[] counts = ps.executeBatch();
                conn.commit();
                return counts.length;
            }
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public long countAuditLogsViaJdbc() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM audit_logs";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong("total") : 0L;
        }
    }

    public record AuditRecord(Long userId, String action, String entityType, Long entityId, String description) {
    }
}
