package bank;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Bank bank = new Bank();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Bank Account Management System ===");
            System.out.println("1. Register Customer");
            System.out.println("2. Open Account");
            System.out.println("3. Close Account");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer");
            System.out.println("7. Balance Enquiry");
            System.out.println("8. View Customer Accounts");
            System.out.println("9. Update Customer Info");
            System.out.println("10. Search Account");
            System.out.println("11. List Accounts by Type");
            System.out.println("12. Apply Interest");
            System.out.println("13. Mini Statement");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            String input = scanner.nextLine().trim();
            int choice;
            try { choice = Integer.parseInt(input); } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1 -> registerCustomer();
                case 2 -> openAccount();
                case 3 -> closeAccount();
                case 4 -> deposit();
                case 5 -> withdraw();
                case 6 -> transfer();
                case 7 -> balanceEnquiry();
                case 8 -> viewCustomerAccounts();
                case 9 -> updateCustomerInfo();
                case 10 -> searchAccount();
                case 11 -> listAccountsByType();
                case 12 -> applyInterest();
                case 13 -> miniStatement();
                case 0 -> { System.out.println("Exiting..."); return; }
                default -> System.out.println("Unknown option.");
            }
        }
    }

    private static void registerCustomer() {
        System.out.print("Full name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Address: ");
        String address = scanner.nextLine().trim();
        System.out.print("Phone (10 digits): ");
        String phone = scanner.nextLine().trim();
        if (!phone.matches("\\d{10}")) { System.out.println("Phone must be exactly 10 digits."); return; }
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Date of birth (YYYY-MM-DD): ");
        String dobStr = scanner.nextLine().trim();
        LocalDate dob;
        try { dob = LocalDate.parse(dobStr, DateTimeFormatter.ISO_LOCAL_DATE); } catch (Exception e) {
            System.out.println("Invalid date format."); return;
        }
        try {
            Customer c = bank.registerCustomer(name, address, phone, email, dob);
            System.out.println("Customer registered. ID: " + c.getCustomerId());
        } catch (InvalidAmountException e) { System.out.println(e.getMessage()); }
    }

    private static void openAccount() {
        System.out.print("Customer ID: ");
        int id;
        try { id = Integer.parseInt(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid customer ID."); return;
        }
        Customer c = bank.findCustomer(id);
        if (c == null) { System.out.println("Customer not found."); return; }
        System.out.print("Account type (Savings/Current/Fixed Deposit): ");
        String type = scanner.nextLine().trim();
        System.out.print("Opening deposit: ");
        double deposit;
        try { deposit = Double.parseDouble(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid amount."); return;
        }
        System.out.print("Opening date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date;
        try { date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE); } catch (Exception e) {
            System.out.println("Invalid date format."); return;
        }
        int term = 0;
        if (type.trim().toLowerCase().startsWith("fixed")) {
            System.out.print("Term (months): ");
            try { term = Integer.parseInt(scanner.nextLine().trim()); } catch (NumberFormatException e) { System.out.println("Invalid term."); return; }
        }
        try {
            Account acct = bank.openAccount(id, type, deposit, term, date);
            System.out.println("Account opened. Number: " + acct.getAccountNumber());
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void closeAccount() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        try { bank.closeAccount(number); System.out.println("Account closed.");
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void deposit() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        System.out.print("Amount: ");
        double amount;
        try { amount = Double.parseDouble(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid amount."); return;
        }
        try { bank.deposit(number, amount); System.out.println("Deposited. New balance: ₹" + bank.getBalance(number)); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void withdraw() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        System.out.print("Amount: ");
        double amount;
        try { amount = Double.parseDouble(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid amount."); return;
        }
        try { bank.withdraw(number, amount); System.out.println("Withdrawn. New balance: ₹" + bank.getBalance(number)); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void transfer() {
        System.out.print("From account: ");
        String fromNum = scanner.nextLine().trim();
        System.out.print("To account: ");
        String toNum = scanner.nextLine().trim();
        System.out.print("Amount: ");
        double amount;
        try { amount = Double.parseDouble(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid amount."); return;
        }
        try { bank.transfer(fromNum, toNum, amount); System.out.println("Transferred successfully."); }
        catch (Exception e) { System.out.println("Transfer failed: " + e.getMessage()); }
    }

    private static void balanceEnquiry() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        try { Account acct = bank.findAccount(number); if (acct != null) acct.displayInfo(); else System.out.println("Account not found."); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void viewCustomerAccounts() {
        System.out.print("Customer ID: ");
        int id;
        try { id = Integer.parseInt(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid customer ID."); return;
        }
        List<Account> accs = bank.getCustomerAccounts(id);
        if (accs.isEmpty()) { System.out.println("No accounts found."); return; }
        for (Account a : accs) a.displayInfo();
    }

    private static void updateCustomerInfo() {
        System.out.print("Customer ID: ");
        int id;
        try { id = Integer.parseInt(scanner.nextLine().trim()); } catch (NumberFormatException e) {
            System.out.println("Invalid customer ID."); return;
        }
        System.out.print("Field (address/phone/email): ");
        String field = scanner.nextLine().trim();
        System.out.print("New value: ");
        String value = scanner.nextLine().trim();
        try { bank.updateCustomer(id, field, value); System.out.println("Updated."); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void searchAccount() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        try { Account acct = bank.findAccount(number); if (acct != null) acct.displayInfo(); else System.out.println("Account not found."); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void listAccountsByType() {
        System.out.print("Type (Savings/Current/Fixed Deposit): ");
        String type = scanner.nextLine().trim();
        List<Account> accs = bank.getAccountsByType(type);
        if (accs.isEmpty()) { System.out.println("No accounts found."); return; }
        for (Account a : accs) a.displayInfo();
    }

    private static void applyInterest() {
        bank.applyInterest();
        System.out.println("Interest applied.");
    }

    private static void miniStatement() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        try { Account acct = bank.findAccount(number); if (acct != null) acct.showMiniStatement(); else System.out.println("Account not found."); }
        catch (Exception e) { System.out.println(e.getMessage()); }
    }
}