package bankapp;

import bankapp.auth.AuthenticationService;
import bankapp.models.User;
import bankapp.models.Account;
import bankapp.services.*;
import bankapp.utils.FileStorage;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static AuthenticationService authService;
    private static AccountService accountService;
    private static TransactionService transactionService;
    private static CurrencyService currencyService;
    private static StatisticsService statisticsService;
    private static User currentUser;

    public static void main(String[] args) {
        initializeServices();
        authService.registerAdmin();
        showWelcomeScreen();
    }

    private static void initializeServices() {
        FileStorage fileStorage = new FileStorage();
        authService = new AuthenticationService(fileStorage);
        accountService = new AccountService(fileStorage);
        transactionService = new TransactionService(fileStorage);
        currencyService = new CurrencyService();
        statisticsService = new StatisticsService(fileStorage);
    }

    private static void showWelcomeScreen() {
        while (true) {
            System.out.println("\n=== Добро пожаловать в банковское приложение ===");
            System.out.println("1. Войти");
            System.out.println("2. Выход");
            System.out.print("Выберите опцию: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1 -> login();
                case 2 -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void login() {
        System.out.print("Введите логин: ");
        String username = scanner.nextLine();
        System.out.print("Введите пароль: ");
        String password = scanner.nextLine();

        currentUser = authService.authenticate(username, password);
        if (currentUser != null) {
            if (currentUser.isAdmin()) {
                showAdminMenu();
            } else {
                showUserMenu();
            }
        } else {
            System.out.println("Неверный логин или пароль.");
        }
    }

    private static void showAdminMenu() {
        while (true) {
            System.out.println("\n=== Меню администратора ===");
            System.out.println("1. Просмотр всех пользователей");
            System.out.println("2. Получить курсы валют");
            System.out.println("3. Вернуться в главное меню");
            System.out.print("Выберите опцию: ");

            switch (scanner.nextInt()) {
                case 1 -> authService.showAllUsers();
                case 2 -> System.out.println(currencyService.getExchangeRates());
                case 3 -> { return; }
                default -> System.out.println("Неверный выбор.");
            }
            scanner.nextLine();
        }
    }

    private static void showUserMenu() {
        Account account = accountService.getCurrentAccount(currentUser);
        while (true) {
            System.out.println("\n=== Главное меню ===");
            System.out.println("1. Просмотр информации о счете");
            System.out.println("2. История транзакций");
            System.out.println("3. Пополнение счета");
            System.out.println("4. Перевод средств");
            System.out.println("5. Изменить пароль");
            System.out.println("6. Статистика операций");
            System.out.println("7. Выход");
            System.out.print("Выберите опцию: ");

            switch (scanner.nextInt()) {
                case 1 -> accountService.showAccountInfo(currentUser);
                case 2 -> transactionService.showTransactionHistory(account);
                case 3 -> accountService.deposit(currentUser);
                case 4 -> accountService.transfer(account, authService);
                case 5 -> authService.changePassword(currentUser);
                case 6 -> showStatistics(account);
                case 7 -> { return; }
                default -> System.out.println("Неверный выбор.");
            }
            scanner.nextLine();
        }
    }

    private static void showStatistics(Account account) {
        System.out.print("Введите начальную дату (ГГГГ-ММ-ДД): ");
        LocalDate start = LocalDate.parse(scanner.next());
        System.out.print("Введите конечную дату (ГГГГ-ММ-ДД): ");
        LocalDate end = LocalDate.parse(scanner.next());

        var stats = statisticsService.getStatsByPeriod(account.getAccountNumber(), start, end);
        System.out.printf("\n=== Статистика за %s - %s ===\n", start, end);
        System.out.printf("Доходы: %.2f\n", stats.get("income"));
        System.out.printf("Расходы: %.2f\n", stats.get("expenses"));
        System.out.printf("Всего операций: %.0f\n", stats.get("transactions"));
    }
}