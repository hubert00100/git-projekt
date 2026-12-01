package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {
    private String id;
    private String category;
    private BigDecimal amount;
    private LocalDate date;

    public Transaction(String id, String category, BigDecimal amount, LocalDate date) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return id + " | " + category + " | " + amount + " | " + date;
    }

}