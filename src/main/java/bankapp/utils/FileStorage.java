package bankapp.utils;

import bankapp.models.Account;
import bankapp.models.Transaction;
import bankapp.models.User;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class FileStorage {
    private static final String USERS_FILE = "users.txt";
    private static final String ACCOUNTS_FILE = "accounts.txt";
    private static final String TRANSACTIONS_FILE = "transactions.txt";
    private static final String DATA_DIR = "bankdata";

    private static final DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
    private static final DecimalFormat decimalFormat = new DecimalFormat("#0.00", symbols);
    private static final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    static {
        try {
            initializeFiles();
        } catch (IOException e) {
            System.err.println("Ошибка инициализации файлов: " + e.getMessage());
        }
    }

    private static void initializeFiles() throws IOException {
        createDataDirectory();
        copyResourceIfNotExists(USERS_FILE);
        copyResourceIfNotExists(ACCOUNTS_FILE);
        copyResourceIfNotExists(TRANSACTIONS_FILE);
    }

    private static void createDataDirectory() throws IOException {
        Path dataPath = Paths.get(DATA_DIR);
        if (!Files.exists(dataPath)) {
            Files.createDirectories(dataPath);
        }
    }

    private static void copyResourceIfNotExists(String filename) throws IOException {
        Path targetPath = Paths.get(DATA_DIR, filename);
        if (!Files.exists(targetPath)) {
            try (InputStream is = FileStorage.class.getClassLoader().getResourceAsStream(filename)) {
                if (is != null) {
                    Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.createFile(targetPath);
                }
            }
        }
    }

    public List<User> loadUsers() {
        Path filePath = Paths.get(DATA_DIR, USERS_FILE);
        try {
            return Files.lines(filePath, StandardCharsets.UTF_8)
                    .map(line -> {
                        String[] parts = line.split("\\|");
                        return new User(
                                parts[0].trim(),
                                parts[1].trim(),
                                parts[2].trim(),
                                parts[3].trim(),
                                parts.length > 4 ? parts[4].trim() : "USER"
                        );
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Ошибка загрузки пользователей: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void updateUser(User user) {
        List<User> users = loadUsers();
        users.removeIf(u -> u.getUsername().equals(user.getUsername()));
        users.add(user);
        saveUsers(users);
    }

    private void saveUsers(List<User> users) {
        Path filePath = Paths.get(DATA_DIR, USERS_FILE);
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath.toFile()), StandardCharsets.UTF_8))) {
            for (User user : users) {
                writer.printf("%s | %s | %s | %s | %s%n",
                        user.getUsername(),
                        user.getPassword(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getRole());
            }
        } catch (IOException e) {
            System.err.println("Ошибка сохранения пользователей: " + e.getMessage());
        }
    }

    public Account loadAccount(String username) {
        return loadAllAccounts().stream()
                .filter(acc -> acc.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    public List<Account> loadAllAccounts() {
        Path filePath = Paths.get(DATA_DIR, ACCOUNTS_FILE);
        try {
            return Files.lines(filePath, StandardCharsets.UTF_8)
                    .map(line -> {
                        String[] parts = line.split("\\|");
                        try {
                            return new Account(
                                    parts[0].trim(),
                                    parts[1].trim(),
                                    decimalFormat.parse(parts[2].trim()).doubleValue(),
                                    parts[3].trim()
                            );
                        } catch (Exception e) {
                            System.err.println("Ошибка парсинга счета: " + line);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Ошибка загрузки счетов: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void updateAccount(Account account) {
        List<Account> accounts = loadAllAccounts();
        accounts.removeIf(acc -> acc.getAccountNumber().equals(account.getAccountNumber()));
        accounts.add(account);
        saveAccounts(accounts);
    }

    private void saveAccounts(List<Account> accounts) {
        Path filePath = Paths.get(DATA_DIR, ACCOUNTS_FILE);
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath.toFile()), StandardCharsets.UTF_8))) {
            for (Account acc : accounts) {
                writer.printf("%s | %s | %s | %s%n",
                        acc.getAccountNumber(),
                        acc.getAccountType(),
                        decimalFormat.format(acc.getBalance()),
                        acc.getUsername());
            }
        } catch (IOException e) {
            System.err.println("Ошибка сохранения счетов: " + e.getMessage());
        }
    }

    public List<Transaction> loadTransactions(String accountNumber) {
        return loadAllTransactions().stream()
                .filter(t -> t.getAccountNumber().equals(accountNumber))
                .sorted((t1, t2) -> t2.getDateTime().compareTo(t1.getDateTime()))
                .collect(Collectors.toList());
    }

    public List<Transaction> loadAllTransactions() {
        Path filePath = Paths.get(DATA_DIR, TRANSACTIONS_FILE);
        try {
            return Files.lines(filePath, StandardCharsets.UTF_8)
                    .map(line -> {
                        String[] parts = line.split("\\|");
                        try {
                            return new Transaction(
                                    parts[0].trim(),
                                    parts[1].trim(),
                                    LocalDateTime.parse(parts[2].trim(), dateFormatter),
                                    decimalFormat.parse(parts[3].trim()).doubleValue(),
                                    parts[4].trim(),
                                    parts[5].trim(),
                                    parts[6].trim()
                            );
                        } catch (Exception e) {
                            System.err.println("Ошибка парсинга транзакции: " + line);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            System.err.println("Ошибка загрузки транзакций: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void saveTransaction(Transaction transaction) {
        Path filePath = Paths.get(DATA_DIR, TRANSACTIONS_FILE);
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(filePath.toFile(), true), StandardCharsets.UTF_8))) {
            writer.printf("%s | %s | %s | %s | %s | %s | %s%n",
                    transaction.getId(),
                    transaction.getAccountNumber(),
                    transaction.getDateTime().format(dateFormatter),
                    decimalFormat.format(transaction.getAmount()),
                    transaction.getDescription(),
                    transaction.getType(),
                    transaction.getStatus());
        } catch (IOException e) {
            System.err.println("Ошибка сохранения транзакции: " + e.getMessage());
        }
    }

    public void resetAllData() {
        try {
            Files.deleteIfExists(Paths.get(DATA_DIR, USERS_FILE));
            Files.deleteIfExists(Paths.get(DATA_DIR, ACCOUNTS_FILE));
            Files.deleteIfExists(Paths.get(DATA_DIR, TRANSACTIONS_FILE));
            initializeFiles();
            System.out.println("Все данные сброшены к начальному состоянию");
        } catch (IOException e) {
            System.err.println("Ошибка при сбросе данных: " + e.getMessage());
        }
    }
}