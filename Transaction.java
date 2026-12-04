package bank;

import java.time.LocalDateTime;

public class Transaction {
    private static int transactionCounter = 1;
    private final int transactionId;
    private final String type;
    private final double amount;
    private final LocalDateTime dateTime;
    private final double balanceAfter;

    public Transaction(String type, double amount, double balanceAfter) {
        this.transactionId = transactionCounter++;
        this.type = type;
        this.amount = amount;
        this.dateTime = LocalDateTime.now();
        this.balanceAfter = balanceAfter;
    }

    public int getTransactionId() { return transactionId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getDateTime() { return dateTime; }
    public double getBalanceAfter() { return balanceAfter; }

    @Override
    public String toString() {
        return dateTime + " | " + type + " | ₹" + amount + " | Balance: ₹" + balanceAfter;
    }
}