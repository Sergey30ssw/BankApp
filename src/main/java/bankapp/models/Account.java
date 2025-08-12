package bankapp.models;

public class Account {
    private String accountNumber;
    private String accountType;
    private double balance;
    private String username;

    public Account(String accountNumber, String accountType, double balance, String username) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.username = username;
    }

    // Геттеры
    public String getAccountNumber() { return accountNumber; }
    public String getAccountType() { return accountType; }
    public double getBalance() { return balance; }
    public String getUsername() { return username; }

    // Сеттеры
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return String.format("Номер: %s, Тип: %s, Баланс: %.2f",
                accountNumber, accountType, balance);
    }
}