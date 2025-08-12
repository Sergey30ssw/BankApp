package bankapp.services;

import bankapp.models.Transaction;
import bankapp.utils.FileStorage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatisticsService {
    private final FileStorage fileStorage;

    public StatisticsService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    public Map<String, Double> getStatsByPeriod(String accountNumber, LocalDate start, LocalDate end) {
        List<Transaction> transactions = fileStorage.loadTransactions(accountNumber).stream()
                .filter(t -> !t.getDateTime().toLocalDate().isBefore(start))
                .filter(t -> !t.getDateTime().toLocalDate().isAfter(end))
                .collect(Collectors.toList());

        double income = transactions.stream()
                .filter(t -> t.getAmount() > 0)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double expenses = transactions.stream()
                .filter(t -> t.getAmount() < 0)
                .mapToDouble(t -> -t.getAmount())
                .sum();

        return Map.of(
                "income", income,
                "expenses", expenses,
                "transactions", (double) transactions.size()
        );
    }
}