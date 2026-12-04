package bank;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Bank {
    private final List<Customer> customers = new ArrayList<>();
    private final Map<String, Account> accounts = new HashMap<>();

    public Customer registerCustomer(String fullName, String address, String phoneNumber, String email, LocalDate dateOfBirth) throws InvalidAmountException {
        if (fullName == null || fullName.trim().isEmpty()) throw new InvalidAmountException("Name cannot be empty.");
        if (phoneNumber == null || !phoneNumber.matches("\\d{10}")) throw new InvalidAmountException("Phone must be exactly 10 digits.");
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < 18) throw new InvalidAmountException("Customer must be at least 18 years old.");
        Customer customer = new Customer(fullName, address, phoneNumber, email, dateOfBirth);
        customers.add(customer);
        return customer;
    }

    public Customer findCustomer(int customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) return customer;
        }
        return null;
    }

    public Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public Account openAccount(int customerId, String type, double openingDeposit, int termMonths, LocalDate openingDate) throws AccountNotFoundException, InvalidAmountException {
        Customer customer = findCustomer(customerId);
        if (customer == null) throw new AccountNotFoundException("Customer not found.");
        Account account;
        switch (type.trim().toLowerCase()) {
            case "savings":
                if (openingDeposit < SavingsAccount.getMinimumOpeningDeposit()) throw new InvalidAmountException("Minimum opening deposit for Savings is ₹1000.");
                account = new SavingsAccount(customer, openingDeposit, openingDate);
                break;
            case "current":
                if (openingDeposit < CurrentAccount.getMinimumOpeningDeposit()) throw new InvalidAmountException("Minimum opening deposit for Current is ₹5000.");
                account = new CurrentAccount(customer, openingDeposit, openingDate);
                break;
            case "fixed deposit":
            case "fixeddeposit":
            case "fd":
                if (openingDeposit < FixedDepositAccount.getMinimumOpeningDeposit()) throw new InvalidAmountException("Minimum opening deposit for Fixed Deposit is ₹10000.");
                if (termMonths <= 0) throw new InvalidAmountException("Term must be a positive number of months.");
                account = new FixedDepositAccount(customer, openingDeposit, openingDate, termMonths);
                break;
            default:
                throw new InvalidAmountException("Invalid account type.");
        }
        accounts.put(account.getAccountNumber(), account);
        return account;
    }

    public void closeAccount(String accountNumber) throws AccountNotFoundException {
        Account account = findAccount(accountNumber);
        if (account == null) throw new AccountNotFoundException("Account not found.");
        account.setStatus("Closed");
    }

    public void deposit(String accountNumber, double amount) throws AccountNotFoundException, InsufficientFundsException, InvalidAmountException {
        Account account = findAccount(accountNumber);
        if (account == null) throw new AccountNotFoundException("Account not found.");
        ensureActive(account);
        account.deposit(amount);
    }

    public void withdraw(String accountNumber, double amount) throws AccountNotFoundException, InsufficientFundsException, InvalidAmountException {
        Account account = findAccount(accountNumber);
        if (account == null) throw new AccountNotFoundException("Account not found.");
        ensureActive(account);
        account.withdraw(amount);
    }

    public void transfer(String fromNumber, String toNumber, double amount) throws AccountNotFoundException, InsufficientFundsException, InvalidAmountException {
        Account from = findAccount(fromNumber);
        Account to = findAccount(toNumber);
        if (from == null || to == null) throw new AccountNotFoundException("Account not found.");
        ensureActive(from);
        ensureActive(to);
        if (amount <= 0) throw new InvalidAmountException("Amount must be greater than 0.");
        from.transferOut(amount);
        to.transferIn(amount);
    }

    public double getBalance(String accountNumber) throws AccountNotFoundException {
        Account account = findAccount(accountNumber);
        if (account == null) throw new AccountNotFoundException("Account not found.");
        return account.getBalance();
    }

    public void applyInterest() {
        for (Account account : accounts.values()) {
            if (account instanceof InterestBearing) {
                double interest = ((InterestBearing) account).calculateInterest();
                if (interest > 0) account.addInterest(interest);
            }
        }
    }

    public List<Account> getAccountsByType(String type) {
        List<Account> result = new ArrayList<>();
        for (Account account : accounts.values()) {
            if (account.getType().equalsIgnoreCase(type.trim())) result.add(account);
        }
        return result;
    }

    public List<Account> getCustomerAccounts(int customerId) {
        List<Account> result = new ArrayList<>();
        for (Account account : accounts.values()) {
            if (account.getCustomer().getCustomerId() == customerId) result.add(account);
        }
        return result;
    }

    public void updateCustomer(int customerId, String field, String value) throws AccountNotFoundException, InvalidAmountException {
        Customer customer = findCustomer(customerId);
        if (customer == null) throw new AccountNotFoundException("Customer not found.");
        switch (field.trim().toLowerCase()) {
            case "address":
                customer.setAddress(value);
                break;
            case "phone":
                if (!value.matches("\\d{10}")) throw new InvalidAmountException("Phone must be exactly 10 digits.");
                customer.setPhoneNumber(value);
                break;
            case "email":
                customer.setEmail(value);
                break;
            default:
                throw new InvalidAmountException("Invalid field. Use address, phone or email.");
        }
    }

    private void ensureActive(Account account) throws InsufficientFundsException {
        if ("Closed".equals(account.getStatus())) throw new InsufficientFundsException("Account is closed.");
    }

    public List<Customer> getCustomers() { return customers; }

    public List<Account> getAllAccounts() { return new ArrayList<>(accounts.values()); }
}