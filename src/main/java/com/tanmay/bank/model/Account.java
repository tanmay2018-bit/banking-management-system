package com.tanmay.bank.model;

import java.math.BigDecimal;

public class Account {
    private final long id;
    private final String accountNumber;
    private final long customerId;
    private final BigDecimal balance;

    public Account(long id, String accountNumber, long customerId, BigDecimal balance) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
    }

    public long getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public long getCustomerId() { return customerId; }
    public BigDecimal getBalance() { return balance; }
}
