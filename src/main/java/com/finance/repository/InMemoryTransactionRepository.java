package com.finance.repository;

import com.finance.model.Transaction;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> storage = new ArrayList<>();

    @Override
    public void saveAll(List<Transaction> transactions) {
        storage.clear();
        storage.addAll(transactions);
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(storage);
    }

    @Override
    public List<Transaction> findByDateRange(LocalDate from, LocalDate to) {
        return storage.stream()
                .filter(t -> !t.getDate().isBefore(from) && !t.getDate().isAfter(to))
                .collect(Collectors.toList());
    }
}