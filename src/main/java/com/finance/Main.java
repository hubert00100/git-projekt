package com.finance;

import com.finance.model.Transaction;
import com.finance.service.TransactionService;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        // przykładowa lista transakcji do zapisu, odczytu i analizy
        List<Transaction> transactions = Arrays.asList(
                new Transaction("T1", "FOOD", new BigDecimal("45.50"), LocalDate.of(2026, 3, 1)),
                new Transaction("T2", "BILLS", new BigDecimal("210.00"), LocalDate.of(2026, 3, 2)),
                new Transaction("T3", "FOOD", new BigDecimal("32.00"), LocalDate.of(2026, 3, 3))
        );

        // ścieżka pliku tekstowego z transakcjami
        Path filePath = Paths.get("transactions.txt");

        try {
            // zamiana transakcji na linie tekstowe i zapis do pliku
            List<String> lines = transactions.stream()
                    .map(t -> t.getId() + ";" + t.getCategory() + ";" + t.getAmount() + ";" + t.getDate())
                    .collect(Collectors.toList());
            Files.write(filePath, lines, StandardCharsets.UTF_8);

            // odczyt linii z pliku i odtworzenie obiektów Transaction
            List<Transaction> loaded = Files.lines(filePath, StandardCharsets.UTF_8)
                    .map(line -> line.split(";"))
                    .map(parts -> new Transaction(
                            parts[0],
                            parts[1],
                            new BigDecimal(parts[2]),
                            LocalDate.parse(parts[3])
                    ))
                    .collect(Collectors.toList());

            // analiza odczytanych transakcji przez serwis
            TransactionService service = new TransactionService();
            Map<String, BigDecimal> sums = service.sumByCategory(loaded);
            List<Transaction> sorted = service.sortByAmountDesc(loaded);

            // podgląd wyników analizy w konsoli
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
        } catch (IOException e) {
            // obsługa błędu wejścia-wyjścia podczas pracy z plikiem
            System.out.println("Błąd operacji na pliku: " + e.getMessage());
        }
    }
}