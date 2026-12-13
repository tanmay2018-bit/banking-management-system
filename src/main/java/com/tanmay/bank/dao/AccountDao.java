package com.tanmay.bank.dao;

import com.tanmay.bank.model.Account;
import com.tanmay.bank.util.Database;
import java.math.BigDecimal;
import java.sql.*;
import java.util.UUID;

public class AccountDao {
    public String createForCustomer(Connection c, long customerId) throws SQLException {
        String accountNumber = String.valueOf(Math.abs(UUID.randomUUID().getMostSignificantBits()))
                .replace("-", "");
        accountNumber = accountNumber.substring(0, Math.min(12, accountNumber.length()));
        String sql = "INSERT INTO accounts(account_number,customer_id,balance) VALUES(?,?,0.00)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setLong(2, customerId);
            ps.executeUpdate();
        }
        return accountNumber;
    }

    public Account findByCustomerId(long customerId) throws SQLException {
        String sql = "SELECT id,account_number,customer_id,balance FROM accounts WHERE customer_id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Account findByAccountNumber(Connection c, String number, boolean lock) throws SQLException {
        String sql = "SELECT id,account_number,customer_id,balance FROM accounts WHERE account_number=?"
                + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Account findByCustomerId(Connection c, long customerId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id,account_number,customer_id,balance FROM accounts WHERE customer_id=?")) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public void updateBalance(Connection c, long accountId, BigDecimal balance) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE accounts SET balance=? WHERE id=?")) {
            ps.setBigDecimal(1, balance);
            ps.setLong(2, accountId);
            ps.executeUpdate();
        }
    }

    private Account map(ResultSet rs) throws SQLException {
        return new Account(rs.getLong("id"), rs.getString("account_number"),
                rs.getLong("customer_id"), rs.getBigDecimal("balance"));
    }
}
