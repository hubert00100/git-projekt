package com.finance;

import com.finance.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        // przykładowa lista transakcji
        List<Transaction> transactions = Arrays.asList(
                new Transaction("T1", "FOOD", new BigDecimal("45.50"), LocalDate.of(2026, 3, 1)),
                new Transaction("T2", "BILLS", new BigDecimal("210.00"), LocalDate.of(2026, 3, 2)),
                new Transaction("T3", "FOOD", new BigDecimal("32.00"), LocalDate.of(2026, 3, 3))
        );

        // filtrowanie transakcji z kategorii FOOD i mapowanie na kwoty
        List<BigDecimal> foodAmounts = transactions.stream()
                .filter(t -> "FOOD".equals(t.getCategory()))
                .map(Transaction::getAmount)
                .collect(Collectors.toList());

        // zliczanie liczby transakcji w każdej kategorii
        Map<String, Long> countByCategory = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCategory, Collectors.counting()));

        System.out.println("Kwoty FOOD: " + foodAmounts);
        System.out.println("Liczba wg kategorii: " + countByCategory);
    }
}