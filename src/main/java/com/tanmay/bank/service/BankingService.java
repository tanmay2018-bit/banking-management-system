package com.tanmay.bank.service;

import com.tanmay.bank.dao.*;
import com.tanmay.bank.model.Account;
import com.tanmay.bank.model.Customer;
import com.tanmay.bank.util.Database;
import com.tanmay.bank.util.PasswordUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class BankingService {
    private final CustomerDao customerDao = new CustomerDao();
    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public String register(String name, String email, char[] password) throws SQLException {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Enter your full name.");
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
            throw new IllegalArgumentException("Enter a valid email address.");
        if (password == null || password.length < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long customerId;
                String sql = "INSERT INTO customers(full_name,email,password_hash,password_salt) VALUES(?,?,?,?)";
                try (var ps = c.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, name.trim());
                    ps.setString(2, email.trim().toLowerCase());
                    ps.setString(3, hash);
                    ps.setString(4, salt);
                    ps.executeUpdate();
                    try (var rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Could not create customer.");
                        customerId = rs.getLong(1);
                    }
                }
                String accountNumber = accountDao.createForCustomer(c, customerId);
                c.commit();
                return accountNumber;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public Customer login(String email, char[] password) throws SQLException {
        CustomerDao.LoginData data = customerDao.findLogin(email.trim().toLowerCase());
        if (data == null || !PasswordUtil.verify(password, data.salt(), data.hash()))
            throw new IllegalArgumentException("Invalid email or password.");
        return data.customer();
    }

    public Account getAccount(long customerId) throws SQLException {
        Account account = accountDao.findByCustomerId(customerId);
        if (account == null) throw new IllegalStateException("Bank account not found.");
        return account;
    }

    public void deposit(long customerId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        runAccountTransaction(customerId, amount, "DEPOSIT", "Cash deposit", true);
    }

    public void withdraw(long customerId, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        runAccountTransaction(customerId, amount, "WITHDRAWAL", "Cash withdrawal", false);
    }

    private void runAccountTransaction(long customerId, BigDecimal amount, String type,
                                       String description, boolean deposit) throws SQLException {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                Account account = accountDao.findByCustomerId(c, customerId);
                if (account == null) throw new IllegalStateException("Account not found.");
                BigDecimal newBalance = deposit ? account.getBalance().add(amount)
                        : account.getBalance().subtract(amount);
                if (newBalance.signum() < 0) throw new IllegalArgumentException("Insufficient balance.");
                accountDao.updateBalance(c, account.getId(), newBalance);
                transactionDao.add(c, account.getId(), type, amount, description);
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void transfer(long customerId, String targetNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                Account source = accountDao.findByCustomerId(c, customerId);
                Account target = accountDao.findByAccountNumber(c, targetNumber.trim(), true);
                if (source == null || target == null) throw new IllegalArgumentException("Account not found.");
                if (source.getId() == target.getId()) throw new IllegalArgumentException("Cannot transfer to your own account.");
                // Lock and re-read source to avoid spending a stale balance.
                source = accountDao.findByAccountNumber(c, source.getAccountNumber(), true);
                if (source.getBalance().compareTo(amount) < 0)
                    throw new IllegalArgumentException("Insufficient balance.");
                accountDao.updateBalance(c, source.getId(), source.getBalance().subtract(amount));
                accountDao.updateBalance(c, target.getId(), target.getBalance().add(amount));
                transactionDao.add(c, source.getId(), "TRANSFER_OUT", amount, "Transfer to " + targetNumber.trim());
                transactionDao.add(c, target.getId(), "TRANSFER_IN", amount, "Transfer from " + source.getAccountNumber());
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.scale() > 2 || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Enter an amount greater than zero with up to 2 decimal places.");
        if (amount.precision() > 15) throw new IllegalArgumentException("Amount is too large.");
    }

    public java.util.List<com.tanmay.bank.model.TransactionRecord> getTransactions(long customerId)
            throws SQLException {
        return transactionDao.findByAccount(getAccount(customerId).getId());
    }
}
