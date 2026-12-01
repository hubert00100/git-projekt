package com.finance.service;

import com.finance.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransactionService {

    // sumuje kwoty transakcji w podziale na kategorie
    public Map<String, BigDecimal> sumByCategory(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    // zwraca transakcje posortowane malejąco według kwoty
    public List<Transaction> sortByAmountDesc(List<Transaction> transactions) {
        return transactions.stream()
                .sorted(Comparator.comparing(Transaction::getAmount).reversed())
                .collect(Collectors.toList());
    }
    // filtruje transakcje w podanym zakresie dat oraz od minimalnej kwoty
    public List<Transaction> filterByDateAndMinAmount(
            List<Transaction> transactions,
            LocalDate from,
            LocalDate to,
            BigDecimal minAmount
    ) {
        return transactions.stream()
                .filter(t -> !t.getDate().isBefore(from) && !t.getDate().isAfter(to))
                .filter(t -> t.getAmount().compareTo(minAmount) >= 0)
                .collect(Collectors.toList());
    }
    // sumuje kwoty transakcji w podziale na miesiące
    public Map<YearMonth, BigDecimal> sumByMonth(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getDate()),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }
}