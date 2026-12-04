package bank;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private static int accountCounter = 100000;
    private final String accountNumber;
    private final Customer customer;
    private double balance;
    private final LocalDate openingDate;
    private String status;
    private final List<Transaction> transactions;

    public Account(Customer customer, double openingDeposit, LocalDate openingDate) {
        this.accountNumber = "ACC" + (accountCounter++);
        this.customer = customer;
        this.balance = openingDeposit;
        this.openingDate = openingDate;
        this.status = "Active";
        this.transactions = new ArrayList<>();
        this.transactions.add(new Transaction("Deposit", openingDeposit, openingDeposit));
    }

    public String getAccountNumber() { return accountNumber; }
    public Customer getCustomer() { return customer; }
    public double getBalance() { return balance; }
    public LocalDate getOpeningDate() { return openingDate; }
    public String getStatus() { return status; }
    public List<Transaction> getTransactions() { return transactions; }
    public void setStatus(String status) { this.status = status; }

    protected final void commit(double newBalance, String type, double amount) {
        this.balance = newBalance;
        transactions.add(new Transaction(type, amount, newBalance));
    }

    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Deposit amount must be greater than 0.");
        commit(balance + amount, "Deposit", amount);
    }

    public void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        checkWithdrawal(amount);
        commit(balance - amount, "Withdraw", amount);
    }

    public void transferOut(double amount) throws InsufficientFundsException, InvalidAmountException {
        checkWithdrawal(amount);
        commit(balance - amount, "Transfer Out", amount);
    }

    public void transferIn(double amount) throws InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Amount must be greater than 0.");
        commit(balance + amount, "Transfer In", amount);
    }

    public void addInterest(double amount) {
        commit(balance + amount, "Interest", amount);
    }

    protected abstract void checkWithdrawal(double amount) throws InsufficientFundsException, InvalidAmountException;

    public abstract double calculateInterest();

    public abstract String getType();

    public void displayInfo() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Type: " + getType());
        System.out.println("Holder: " + customer.getFullName());
        System.out.println("Balance: ₹" + balance);
        System.out.println("Opening Date: " + openingDate);
        System.out.println("Status: " + status);
    }

    public void showMiniStatement() {
        System.out.println("Mini Statement - " + accountNumber);
        int shown = 0;
        for (int i = transactions.size() - 1; i >= 0 && shown < 5; i--) {
            System.out.println(transactions.get(i));
            shown++;
        }
        if (transactions.isEmpty()) System.out.println("No transactions.");
    }
}