package com.cafeteria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.cafeteria.database.DatabaseConnection;
import com.cafeteria.model.TransactionLog;

public class TransactionLogDAO {

    public List<TransactionLog> getRecentLogs(int limit) throws SQLException {
        List<TransactionLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM Transactions_Log ORDER BY log_id DESC LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapLog(rs));
                }
            }
        }
        return logs;
    }

    public List<TransactionLog> getLogsByOrderId(int orderId) throws SQLException {
        List<TransactionLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM Transactions_Log WHERE order_id = ? ORDER BY log_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapLog(rs));
                }
            }
        }
        return logs;
    }

    private TransactionLog mapLog(ResultSet rs) throws SQLException {
        TransactionLog log = new TransactionLog();
        log.setLogId(rs.getInt("log_id"));
        int orderId = rs.getInt("order_id");
        log.setOrderId(rs.wasNull() ? null : orderId);
        log.setAction(rs.getString("action"));
        log.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            log.setCreatedAt(ts.toLocalDateTime());
        }
        return log;
    }
}
