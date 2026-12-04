package bank;

import java.time.LocalDate;

public class CurrentAccount extends Account {
    private static final double MIN_OPENING = 5000;
    private static final double OVERDRAFT_LIMIT = 20000;

    public CurrentAccount(Customer customer, double openingDeposit, LocalDate openingDate) {
        super(customer, openingDeposit, openingDate);
    }

    @Override
    protected void checkWithdrawal(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Withdrawal amount must be greater than 0.");
        if (getBalance() - amount < -OVERDRAFT_LIMIT) {
            throw new InsufficientFundsException("Exceeds overdraft limit of ₹" + OVERDRAFT_LIMIT + ".");
        }
    }

    @Override
    public double calculateInterest() { return 0; }

    @Override
    public String getType() { return "Current"; }

    public static double getMinimumOpeningDeposit() { return MIN_OPENING; }
}