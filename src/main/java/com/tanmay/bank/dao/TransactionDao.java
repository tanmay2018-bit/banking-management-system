package com.tanmay.bank.dao;

import com.tanmay.bank.model.TransactionRecord;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDao {
    public void add(Connection c, long accountId, String type, BigDecimal amount, String description)
            throws SQLException {
        String sql = "INSERT INTO transactions(account_id,transaction_type,amount,description) VALUES(?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    public List<TransactionRecord> findByAccount(long accountId) throws SQLException {
        List<TransactionRecord> records = new ArrayList<>();
        String sql = "SELECT transaction_type,amount,description,created_at FROM transactions "
                + "WHERE account_id=? ORDER BY created_at DESC LIMIT 100";
        try (Connection c = com.tanmay.bank.util.Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("created_at");
                    records.add(new TransactionRecord(rs.getString("transaction_type"),
                            rs.getBigDecimal("amount"), rs.getString("description"),
                            timestamp.toLocalDateTime()));
                }
            }
        }
        return records;
    }
}
