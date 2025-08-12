package bankapp.services;

import bankapp.auth.AuthenticationService;
import bankapp.models.Account;
import bankapp.models.Transaction;
import bankapp.models.User;
import bankapp.utils.FileStorage;

import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.UUID;

public class AccountService {
    private final FileStorage fileStorage;
    private final Scanner scanner = new Scanner(System.in);

    public AccountService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    public Account getCurrentAccount(User user) {
        return fileStorage.loadAccount(user.getUsername());
    }

    public void showAccountInfo(User user) {
        Account account = getCurrentAccount(user);
        if (account != null) {
            System.out.println("\n=== Информация о счете ===");
            System.out.println(account);
        } else {
            System.out.println("Счет не найден!");
        }
    }

    public void deposit(User user) {
        Account account = getCurrentAccount(user);
        if (account == null) {
            System.out.println("Счет не найден!");
            return;
        }

        System.out.print("Введите сумму для пополнения: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Сумма должна быть положительной!");
            return;
        }

        account.setBalance(account.getBalance() + amount);
        fileStorage.updateAccount(account);

        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                account.getAccountNumber(),
                LocalDateTime.now(),
                amount,
                "Пополнение счета",
                "DEPOSIT",
                "COMPLETED");
        fileStorage.saveTransaction(transaction);

        System.out.printf("Счет успешно пополнен на %.2f. Новый баланс: %.2f\n",
                amount, account.getBalance());
    }

    public void transfer(Account senderAccount, AuthenticationService authService) {
        System.out.print("Введите логин получателя: ");
        String recipientUsername = scanner.nextLine();
        System.out.print("Введите сумму перевода: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();

        if (amount <= 0) {
            System.out.println("Сумма должна быть положительной!");
            return;
        }

        if (senderAccount.getBalance() < amount) {
            System.out.println("Недостаточно средств на счете!");
            return;
        }

        User recipient = authService.findUserByUsername(recipientUsername);
        if (recipient == null) {
            System.out.println("Получатель не найден!");
            return;
        }

        Account recipientAccount = fileStorage.loadAccount(recipientUsername);
        if (recipientAccount == null) {
            System.out.println("Счет получателя не найден!");
            return;
        }

        // Выполнение перевода
        senderAccount.setBalance(senderAccount.getBalance() - amount);
        recipientAccount.setBalance(recipientAccount.getBalance() + amount);

        fileStorage.updateAccount(senderAccount);
        fileStorage.updateAccount(recipientAccount);

        String transactionId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        Transaction senderTransaction = new Transaction(
                transactionId,
                senderAccount.getAccountNumber(),
                now,
                amount,
                "Перевод пользователю " + recipientUsername,
                "TRANSFER_OUT",
                "COMPLETED");
        fileStorage.saveTransaction(senderTransaction);

        Transaction recipientTransaction = new Transaction(
                transactionId,
                recipientAccount.getAccountNumber(),
                now,
                amount,
                "Перевод от пользователя " + senderAccount.getUsername(),
                "TRANSFER_IN",
                "COMPLETED");
        fileStorage.saveTransaction(recipientTransaction);

        System.out.printf("Перевод успешно выполнен. Новый баланс: %.2f\n",
                senderAccount.getBalance());
    }
}