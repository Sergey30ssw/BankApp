package bankapp.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String id;
    private String accountNumber;
    private LocalDateTime dateTime;
    private double amount;
    private String description;
    private String type;
    private String status;

    public Transaction(String id, String accountNumber, LocalDateTime dateTime,
                       double amount, String description, String type, String status) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.dateTime = dateTime;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.status = status;
    }

    // Getters
    public String getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public LocalDateTime getDateTime() { return dateTime; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getStatus() { return status; }

    public String toShortString() {
        return String.format("%s | %s | %10.2f | %s",
                dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                type, amount, description);
    }

    @Override
    public String toString() {
        return String.format("ID: %s\nСчет: %s\nДата: %s\nСумма: %.2f\nТип: %s\nОписание: %s\nСтатус: %s",
                id, accountNumber,
                dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")),
                amount, type, description, status);
    }
}