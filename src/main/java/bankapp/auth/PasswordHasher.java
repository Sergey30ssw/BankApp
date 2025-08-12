package bankapp.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Класс для безопасного хеширования и проверки паролей
 * с использованием SHA-256 и "соли"
 */
public class PasswordHasher {
    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16; // 128 бит
    private static final String DELIMITER = ":";

    /**
     * Генерирует хеш пароля с солью
     * @param password Пароль в чистом виде
     * @return Строка в формате "соль:хеш"
     */
    public static String hashWithSalt(String password) {
        try {
            // Генерируем случайную соль
            byte[] salt = generateSalt();

            // Хешируем пароль с солью
            byte[] hash = hashPassword(password, salt);

            // Кодируем в строку Base64
            String saltBase64 = Base64.getEncoder().encodeToString(salt);
            String hashBase64 = Base64.getEncoder().encodeToString(hash);

            return saltBase64 + DELIMITER + hashBase64;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing algorithm not available", e);
        }
    }

    /**
     * Проверяет соответствие пароля хешу
     * @param password Пароль для проверки
     * @param storedHash Сохраненный хеш (соль:хеш)
     * @return true если пароль верный
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(DELIMITER);
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid hash format");
            }

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] originalHash = Base64.getDecoder().decode(parts[1]);
            byte[] testHash = hashPassword(password, salt);

            return MessageDigest.isEqual(originalHash, testHash);
        } catch (Exception e) {
            throw new RuntimeException("Password verification failed", e);
        }
    }

    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    private static byte[] hashPassword(String password, byte[] salt)
            throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
        digest.update(salt);
        return digest.digest(password.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Тестовая функция для проверки работы
     */
    public static void main(String[] args) {
        String password = "admin123";

        // Генерация хеша
        String hash = hashWithSalt(password);
        System.out.println("Generated hash: " + hash);

        // Проверка пароля
        boolean isValid = verifyPassword(password, hash);
        System.out.println("Password check: " + isValid);

        // Неверный пароль
        boolean isWrong = verifyPassword("wrong", hash);
        System.out.println("Wrong password check: " + isWrong);
    }
}