package bank;

import java.time.LocalDate;

public class FixedDepositAccount extends Account implements InterestBearing {
    private static final double MIN_OPENING = 10000;
    private static final double INTEREST_RATE = 0.07;
    private final int termMonths;
    private final LocalDate maturityDate;

    public FixedDepositAccount(Customer customer, double openingDeposit, LocalDate openingDate, int termMonths) {
        super(customer, openingDeposit, openingDate);
        this.termMonths = termMonths;
        this.maturityDate = openingDate.plusMonths(termMonths);
    }

    @Override
    public void deposit(double amount) throws InvalidAmountException {
        throw new InvalidAmountException("Fixed Deposit accepts only the opening deposit.");
    }

    @Override
    protected void checkWithdrawal(double amount) throws InsufficientFundsException {
        throw new InsufficientFundsException("Account is locked. Withdrawal not allowed before maturity.");
    }

    @Override
    public double calculateInterest() {
        if (LocalDate.now().isBefore(maturityDate)) return 0;
        return getBalance() * INTEREST_RATE * termMonths / 12.0;
    }

    @Override
    public String getType() { return "Fixed Deposit"; }

    public static double getMinimumOpeningDeposit() { return MIN_OPENING; }

    public LocalDate getMaturityDate() { return maturityDate; }
}