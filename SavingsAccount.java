package bank;

import java.time.LocalDate;
import java.time.YearMonth;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double MIN_OPENING = 1000;
    private static final double MIN_BALANCE = 1000;
    private static final double INTEREST_RATE = 0.04;
    private static final int MAX_WITHDRAWALS_PER_MONTH = 3;
    private int withdrawalsThisMonth;
    private YearMonth currentMonth;

    public SavingsAccount(Customer customer, double openingDeposit, LocalDate openingDate) {
        super(customer, openingDeposit, openingDate);
        this.currentMonth = YearMonth.now();
        this.withdrawalsThisMonth = 0;
    }

    @Override
    protected void checkWithdrawal(double amount) throws InsufficientFundsException, InvalidAmountException {
        if (amount <= 0) throw new InvalidAmountException("Withdrawal amount must be greater than 0.");
        YearMonth now = YearMonth.now();
        if (!now.equals(currentMonth)) {
            currentMonth = now;
            withdrawalsThisMonth = 0;
        }
        if (withdrawalsThisMonth >= MAX_WITHDRAWALS_PER_MONTH) {
            throw new InsufficientFundsException("Withdrawal limit of 3 per month reached.");
        }
        if (getBalance() - amount < MIN_BALANCE) {
            throw new InsufficientFundsException("Balance would fall below minimum balance of ₹" + MIN_BALANCE + ".");
        }
        withdrawalsThisMonth++;
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public String getType() { return "Savings"; }

    public static double getMinimumOpeningDeposit() { return MIN_OPENING; }
}