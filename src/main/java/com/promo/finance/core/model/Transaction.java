package com.promo.finance.core.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Transaction {
    private String id;
    private TransactionType type;
    private String category;
    private double amount;
    private LocalDateTime timestamp;
    private String description;

    public Transaction() {}

    public Transaction(String id, TransactionType type, String category,
                       double amount, LocalDateTime timestamp, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть > 0");
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.category = Objects.requireNonNull(category);
        this.amount = amount;
        this.timestamp = Objects.requireNonNull(timestamp);
        this.description = description == null ? "" : description;
    }

    public String getId() { return id; }
    public TransactionType getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getDescription() { return description; }

    public void setId(String id) { this.id = id; }
    public void setType(TransactionType type) { this.type = type; }
    public void setCategory(String category) { this.category = category; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setDescription(String description) { this.description = description; }
}