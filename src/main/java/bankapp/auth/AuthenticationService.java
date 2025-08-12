package bankapp.auth;

import bankapp.models.User;
import bankapp.utils.FileStorage;
import bankapp.utils.PasswordHasher;

import java.util.List;
import java.util.Scanner;

public class AuthenticationService {
    private final FileStorage fileStorage;
    private final Scanner scanner = new Scanner(System.in);

    public AuthenticationService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    public User authenticate(String username, String password) {
        try {
            List<User> users = fileStorage.loadUsers();
            String hashedPassword = PasswordHasher.hashPassword(password);

            // Отладочный вывод
            System.out.println("\n=== DEBUG: Authentication Attempt ===");
            System.out.println("Input username: " + username);
            System.out.println("Input password hash: " + hashedPassword);
            System.out.println("Registered users:");
            users.forEach(u -> System.out.printf(
                    "- %s (hash: %s, role: %s)\n",
                    u.getUsername(),
                    u.getPassword(),
                    u.getRole()
            ));

            User authenticatedUser = users.stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                    .filter(u -> u.getPassword().equals(hashedPassword))
                    .findFirst()
                    .orElse(null);

            if (authenticatedUser == null) {
                System.out.println("DEBUG: No matching user found or password incorrect");
            } else {
                System.out.println("DEBUG: Authentication successful for: " + authenticatedUser);
            }

            return authenticatedUser;
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            return null;
        }
    }

    public void changePassword(User user) {
        try {
            System.out.print("\nВведите текущий пароль: ");
            String currentPassword = scanner.nextLine();

            if (!PasswordHasher.hashPassword(currentPassword).equals(user.getPassword())) {
                System.out.println("Ошибка: Неверный текущий пароль");
                return;
            }

            System.out.print("Введите новый пароль: ");
            String newPassword = scanner.nextLine();

            if (newPassword.length() < 4) {
                System.out.println("Ошибка: Пароль должен содержать минимум 4 символа");
                return;
            }

            System.out.print("Подтвердите новый пароль: ");
            String confirmPassword = scanner.nextLine();

            if (!newPassword.equals(confirmPassword)) {
                System.out.println("Ошибка: Пароли не совпадают");
                return;
            }

            user.setPassword(PasswordHasher.hashPassword(newPassword));
            fileStorage.updateUser(user);
            System.out.println("Пароль успешно изменен!");
        } catch (Exception e) {
            System.err.println("Password change error: " + e.getMessage());
        }
    }

    public User findUserByUsername(String username) {
        try {
            return fileStorage.loadUsers().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            System.err.println("Find user error: " + e.getMessage());
            return null;
        }
    }

    public void showAllUsers() {
        try {
            List<User> users = fileStorage.loadUsers();
            if (users.isEmpty()) {
                System.out.println("\nНет зарегистрированных пользователей");
                return;
            }

            System.out.println("\n=== Список пользователей ===");
            System.out.printf("%-15s %-20s %-10s %-25s\n",
                    "Логин", "ФИО", "Роль", "Email");
            users.forEach(user -> {
                System.out.printf("%-15s %-20s %-10s %-25s\n",
                        user.getUsername(),
                        user.getFullName(),
                        user.getRole(),
                        user.getEmail());
            });
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    public void registerAdmin() {
        try {
            boolean adminExists = fileStorage.loadUsers().stream()
                    .anyMatch(User::isAdmin);

            if (!adminExists) {
                User admin = new User(
                        "admin",
                        PasswordHasher.hashPassword("admin123"),
                        "Администратор",
                        "admin@bank.com",
                        "ADMIN"
                );
                fileStorage.updateUser(admin);
                System.out.println("\nСоздан администратор по умолчанию:");
                System.out.println("Логин: admin");
                System.out.println("Пароль: admin123");
                System.out.println("Обязательно смените пароль после первого входа!");
            }
        } catch (Exception e) {
            System.err.println("Admin registration error: " + e.getMessage());
        }
    }
}