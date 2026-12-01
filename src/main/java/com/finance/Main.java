package com.finance;

import com.finance.exception.InvalidTransactionDataException;
import com.finance.model.Account;
import com.finance.model.CategoryBudget;
import com.finance.model.Transaction;
import com.finance.service.TransactionService;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        // przykładowe konto i budżety kategorii
        Account mainAccount = new Account("ACC-1", "Konto główne", new BigDecimal("1500.00"));
        List<CategoryBudget> budgets = Arrays.asList(
                new CategoryBudget("FOOD", new BigDecimal("400.00")),
                new CategoryBudget("BILLS", new BigDecimal("600.00"))
        );

        // przykładowa lista transakcji do zapisu, odczytu i analizy
        List<Transaction> transactions = Arrays.asList(
                new Transaction("T1", "FOOD", new BigDecimal("45.50"), LocalDate.of(2026, 3, 1)),
                new Transaction("T2", "BILLS", new BigDecimal("210.00"), LocalDate.of(2026, 3, 2)),
                new Transaction("T3", "FOOD", new BigDecimal("32.00"), LocalDate.of(2026, 3, 3))
        );

        // ścieżki plików wejściowego i raportu podsumowującego
        Path filePath = Paths.get("transactions.txt");
        Path reportPath = Paths.get("summary-report.txt");

        try {
            // zamiana transakcji na linie tekstowe i zapis do pliku
            List<String> lines = transactions.stream()
                    .map(t -> t.getId() + ";" + t.getCategory() + ";" + t.getAmount() + ";" + t.getDate())
                    .collect(Collectors.toList());
            Files.write(filePath, lines, StandardCharsets.UTF_8);

            // bezpieczny odczyt linii z pliku z własnym wyjątkiem domenowym
            List<Transaction> loaded = readTransactions(filePath);

            // analiza odczytanych transakcji przez serwis
            TransactionService service = new TransactionService();
            Map<String, BigDecimal> sums = service.sumByCategory(loaded);
            List<Transaction> sorted = service.sortByAmountDesc(loaded);

            // podgląd wyników analizy w konsoli
            System.out.println("Konto: " + mainAccount);
            System.out.println("Budżety: " + budgets);
            System.out.println("Sumy wg kategorii: " + sums);
            System.out.println("Posortowane malejąco wg kwoty:");
            sorted.forEach(System.out::println);

            // filtrowanie transakcji w zakresie dat i od minimalnej kwoty
            List<Transaction> filtered = service.filterByDateAndMinAmount(
                    loaded,
                    LocalDate.of(2026, 3, 1),
                    LocalDate.of(2026, 3, 2),
                    new BigDecimal("50.00")
            );
            System.out.println("Przefiltrowane (2026-03-01..2026-03-02, >= 50.00):");
            filtered.forEach(System.out::println);

            // zapis raportu podsumowującego do pliku tekstowego
            writeSummaryReport(reportPath, sums);
        } catch (IOException e) {
            // obsługa błędu wejścia-wyjścia podczas pracy z plikiem
            System.out.println("Błąd operacji na pliku: " + e.getMessage());
        }
    }

    // parsuje linie z pliku i rzuca InvalidTransactionDataException przy błędnym wpisie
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

    // zapisuje podsumowanie kategorii do pliku tekstowego
    private static void writeSummaryReport(Path reportPath, Map<String, BigDecimal> sums) throws IOException {
        List<String> reportLines = new ArrayList<>();
        reportLines.add("RAPORT PODSUMOWUJĄCY WG KATEGORII");
        sums.forEach((category, amount) -> reportLines.add(category + ": " + amount));
        Files.write(reportPath, reportLines, StandardCharsets.UTF_8);
    }
}