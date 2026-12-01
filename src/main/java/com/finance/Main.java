package com.finance;

import com.finance.dto.CategorySummaryDto;
import com.finance.dto.MonthlySummaryDto;
import com.finance.exception.InvalidTransactionDataException;
import com.finance.model.Account;
import com.finance.model.CategoryBudget;
import com.finance.model.Transaction;
import com.finance.model.UserReportConfig;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.repository.InMemoryTransactionRepository;
import com.finance.repository.TransactionRepository;
import com.finance.service.TransactionService;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        AccountRepository accountRepository = new InMemoryAccountRepository();
        Account mainAccount = new Account("ACC-1", "Konto główne", new BigDecimal("1500.00"));
        accountRepository.save(mainAccount);

        UserReportConfig reportConfig = new UserReportConfig("Hubert", YearMonth.of(2026, 3), true);
        List<CategoryBudget> budgets = Arrays.asList(
                new CategoryBudget("FOOD", new BigDecimal("400.00")),
                new CategoryBudget("BILLS", new BigDecimal("600.00"))
        );

        List<Transaction> transactions = Arrays.asList(
                new Transaction("T1", "FOOD", new BigDecimal("45.50"), LocalDate.of(2026, 3, 1)),
                new Transaction("T2", "BILLS", new BigDecimal("210.00"), LocalDate.of(2026, 3, 2)),
                new Transaction("T3", "FOOD", new BigDecimal("32.00"), LocalDate.of(2026, 3, 3))
        );

        Path filePath = Paths.get("transactions.txt");
        Path reportPath = Paths.get("summary-report.txt");

        try {
            List<String> lines = transactions.stream()
                    .map(t -> t.getId() + ";" + t.getCategory() + ";" + t.getAmount() + ";" + t.getDate())
                    .collect(Collectors.toList());
            Files.write(filePath, lines, StandardCharsets.UTF_8);

            List<Transaction> loaded = readTransactions(filePath);
            TransactionRepository transactionRepository = new InMemoryTransactionRepository();
            transactionRepository.saveAll(loaded);
            List<Transaction> storedTransactions = transactionRepository.findAll();

            TransactionService service = new TransactionService();
            Map<String, BigDecimal> sums = service.sumByCategory(storedTransactions);
            Map<YearMonth, BigDecimal> monthlySums = service.sumByMonth(storedTransactions);
            List<Transaction> sorted = service.sortByAmountDesc(storedTransactions);

            List<CategorySummaryDto> categoryDtos = sums.entrySet().stream()
                    .map(entry -> new CategorySummaryDto(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());

            List<MonthlySummaryDto> monthlyDtos = monthlySums.entrySet().stream()
                    .map(entry -> new MonthlySummaryDto(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());

            System.out.println("Konto: " + accountRepository.findById("ACC-1").orElse(mainAccount));
            System.out.println("Konfiguracja raportu: " + reportConfig);
            System.out.println("Budżety: " + budgets);
            System.out.println("DTO podsumowań wg kategorii: " + categoryDtos);
            System.out.println("DTO podsumowań miesięcznych: " + monthlyDtos);
            System.out.println("Posortowane malejąco wg kwoty:");
            sorted.forEach(System.out::println);

            List<Transaction> filtered = service.filterByDateAndMinAmount(
                    storedTransactions,
                    LocalDate.of(2026, 3, 1),
                    LocalDate.of(2026, 3, 2),
                    new BigDecimal("50.00")
            );
            System.out.println("Przefiltrowane (2026-03-01..2026-03-02, >= 50.00):");
            filtered.forEach(System.out::println);

            writeSummaryReport(reportPath, sums);
        } catch (IOException e) {
            System.out.println("Błąd operacji na pliku: " + e.getMessage());
        }
    }

    private static List<Transaction> readTransactions(Path filePath) throws IOException {
        List<Transaction> result = new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(";");
            if (parts.length != 4) {
                throw new InvalidTransactionDataException(
                        "Niepoprawna liczba kolumn w wierszu " + (i + 1) + ": " + line
                );
            }

            try {
                BigDecimal amount = new BigDecimal(parts[2].trim());
                LocalDate date = LocalDate.parse(parts[3].trim());
                result.add(new Transaction(parts[0].trim(), parts[1].trim(), amount, date));
            } catch (NumberFormatException | DateTimeParseException e) {
                throw new InvalidTransactionDataException(
                        "Błąd formatu kwoty lub daty w wierszu " + (i + 1) + ": " + line,
                        e
                );
            }
        }
        return result;
    }

    private static void writeSummaryReport(Path reportPath, Map<String, BigDecimal> sums) throws IOException {
        List<String> reportLines = new ArrayList<>();
        reportLines.add("RAPORT PODSUMOWUJĄCY WG KATEGORII");
        sums.forEach((category, amount) -> reportLines.add(category + ": " + amount));
        Files.write(reportPath, reportLines, StandardCharsets.UTF_8);
    }
}