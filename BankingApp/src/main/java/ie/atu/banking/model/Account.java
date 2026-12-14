package ie.atu.banking.model;

import ie.atu.banking.exception.InsufficientFundsException;
import ie.atu.banking.exception.InvalidLoanOperationException;
import ie.atu.banking.validation.Validator;

/*
 * Class which represents a single bank account, which requires the following features: holder name, balance and outstanding loan
 *
 * Refactoring notes: 
 * 
 * No logic changes have been implemented in this class, except in method reapyLoan.
 * However, a notable change is that the methods now throw appropriate exceptions, 
 * thanks to the addition of the Validator class.
 */
public class Account {

    private final String accountHolder;
    private double balance;
    private double loan;

    // Constructor of the class Account, which creates an account with an opening balance and no loan
    public Account(String accountHolder, double initialBalance) {
        this.accountHolder = Validator.requireValidName(accountHolder);
        this.balance = Validator.requireNonNegativeAmount(initialBalance, "Initial balance");
        this.loan = 0;
    }

    // Get method which returns the account holder's name
    public String getAccountHolder() {
        return accountHolder;
    }

    // Get method which returns the current balance
    public double getBalance() {
        return balance;
    }

    // Get method which returns the outstanding loan amount
    public double getLoan() {
        return loan;
    }

    // Method to add an amount of money to the balance, which must be greater than zero
    public void deposit(double amount) {
        Validator.requirePositiveAmount(amount, "Deposit amount");
        balance += amount;
    }

    // Method to take an amount of money out of the balance, which must be greater than zero
    public void withdraw(double amount) {
        Validator.requirePositiveAmount(amount, "Withdrawal amount");
        if (amount > balance) {
            throw new InsufficientFundsException(amount, balance);
        }
        balance -= amount;
    }

    // Method to record a new loan, which must be greater than zero, and credits the money to the balance. The loan adds to any loan already outstanding
    public void addLoan(double amount) {
        Validator.requirePositiveAmount(amount, "Loan amount");
        loan += amount;
        balance += amount;
    }

    /* Method to pay back part or all of the outstanding loan; which must be greater than zero, no more than the loan and no more than the balance.
     * Every check runs before anything changes, so a failed repayment leaves both the loan and the balance untouched.
     */
    public void repayLoan(double amount) {
        Validator.requirePositiveAmount(amount, "Repayment amount");
        if (amount > loan) {
            throw new InvalidLoanOperationException(String.format(
                    "Repayment of %.2f exceeds outstanding loan of %.2f", amount, loan));
        }
        if (amount > balance) {
            throw new InsufficientFundsException(amount, balance);
        }
        loan -= amount;
        balance -= amount;
    }
}
