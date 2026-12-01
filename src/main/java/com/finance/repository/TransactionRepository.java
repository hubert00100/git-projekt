package com.finance.repository;

import com.finance.model.Transaction;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository {
    void saveAll(List<Transaction> transactions);

    List<Transaction> findAll();

    List<Transaction> findByDateRange(LocalDate from, LocalDate to);
}