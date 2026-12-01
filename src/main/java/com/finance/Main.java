package com.finance;

import com.finance.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // przykładowa lista transakcji
        List<Transaction> transactions = Arrays.asList(
                new Transaction("T1", "FOOD", new BigDecimal("45.50"), LocalDate.of(2026, 3, 1)),
                new Transaction("T2", "BILLS", new BigDecimal("210.00"), LocalDate.of(2026, 3, 2))
        );

        transactions.forEach(System.out::println);
    }
}