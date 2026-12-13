package com.tanmay.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionRecord {
    private final String type;
    private final BigDecimal amount;
    private final String description;
    private final LocalDateTime createdAt;

    public TransactionRecord(String type, BigDecimal amount, String description, LocalDateTime createdAt) {
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
