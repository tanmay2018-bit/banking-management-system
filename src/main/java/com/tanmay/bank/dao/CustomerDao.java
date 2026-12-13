package com.tanmay.bank.dao;

import com.tanmay.bank.model.Customer;
import com.tanmay.bank.util.Database;
import java.sql.*;

public class CustomerDao {
    public long create(String name, String email, String hash, String salt) throws SQLException {
        String sql = "INSERT INTO customers(full_name,email,password_hash,password_salt) VALUES(?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.setString(4, salt);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Customer could not be created.");
    }

    public LoginData findLogin(String email) throws SQLException {
        String sql = "SELECT id,full_name,email,password_hash,password_salt FROM customers WHERE email=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new LoginData(new Customer(rs.getLong("id"), rs.getString("full_name"),
                            rs.getString("email")), rs.getString("password_hash"), rs.getString("password_salt"));
                }
            }
        }
        return null;
    }

    public record LoginData(Customer customer, String hash, String salt) {}
}
