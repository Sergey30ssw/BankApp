package bankapp.services;

import bankapp.models.Account;
import bankapp.models.Transaction;
import bankapp.utils.FileStorage;

import java.util.List;
import java.util.Scanner;

public class TransactionService {
    private final FileStorage fileStorage;
    private final Scanner scanner = new Scanner(System.in);

    public TransactionService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    public void showTransactionHistory(Account account) {
        List<Transaction> transactions = fileStorage.loadTransactions(account.getAccountNumber());
        if (transactions.isEmpty()) {
            System.out.println("История транзакций пуста.");
            return;
        }

        System.out.println("\n=== Последние 10 транзакций ===");
        int count = Math.min(transactions.size(), 10);
        for (int i = 0; i < count; i++) {
            System.out.printf("%d. %s\n", i + 1, transactions.get(i).toShortString());
        }

        System.out.print("\nВведите номер транзакции для деталей (0 для выхода): ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice > 0 && choice <= count) {
            System.out.println("\n=== Детали транзакции ===");
            System.out.println(transactions.get(choice - 1));
        }
    }
}