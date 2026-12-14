package ie.atu.banking.service;

import ie.atu.banking.exception.AccountNotFoundException;
import ie.atu.banking.exception.DuplicateAccountException;
import ie.atu.banking.exception.InsufficientBankFundsException;
import ie.atu.banking.model.Account;
import ie.atu.banking.repository.AccountRepository;
import ie.atu.banking.validation.Validator;

import java.util.Objects;

/*
 * Class which represents the bank's business logic.
 *
 * Refactoring notes:
 * 
 * Firstly, the repository is injected through the constructor (dependency injection),
 * so each test can start from a fresh, empty repository.
 * 
 * Secondly, operations throw specific exceptions and every input is validated in the same way.
 * 
 * Finally, the loan model. An approved loan is credited to the holder's balance; the holder can then
 * withdraw it like any other money.
 * 
 * A repayment is debited from the holder's balance, so the holder needs enough money in the account to make it.
 * 
 * Bank funds: the cash the bank physically holds. Only money that enters or leaves the bank changes it: 
 * deposits increase it and withdrawals decrease it. Approving or repaying a loan only moves money between
 * the bank and an account it manages, so the cash in the bank does not change.
 *
 * Lending limit: the total of all outstanding loans can never exceed the bank's
 * funds. Without this limit the bank could approve loans without end, because a loan no
 * longer takes cash out of the bank when it is approved.
 */
public class Bank {

    private final AccountRepository repository;
    private double totalDeposits;

    // Constructor of the class Bank, which creates a bank with an empty in-memory repository
    public Bank() {
        this(new AccountRepository());
    }

    // Constructor of the class Bank, which creates a bank that uses the given repository
    public Bank(AccountRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository cannot be null");
        this.totalDeposits = 0;
    }

    // Method to open a new account with an initial deposit, which must be equal or more than zero. The name of the new holder can not be null or blank and must be unique
    public void addAccount(String accountHolder, double initialDeposit) {
        String name = Validator.requireValidName(accountHolder);
        if (repository.exists(name)) {
            throw new DuplicateAccountException(name);
        }
        Account account = new Account(name, initialDeposit);
        repository.save(account);
        totalDeposits += initialDeposit;
    }

    // Method to deposit an amount of money, which must be greater than zero, into an account
    public void deposit(String accountHolder, double amount) {
        Account account = getAccount(accountHolder);
        account.deposit(amount);
        totalDeposits += amount;
    }

    // Method to withdraw an amount of money, which must be greater than zero, from an account.
    public void withdraw(String accountHolder, double amount) {
        Account account = getAccount(accountHolder);
        Validator.requirePositiveAmount(amount, "Withdrawal amount");
        // Only check the bank once we know the holder can cover it,
        // so the holder's own shortfall is always reported first.
        if (amount <= account.getBalance()) {
            requireBankFunds(amount);
        }
        account.withdraw(amount);
        totalDeposits -= amount;
    }

    /* Method to approve a loan, which must be greater than zero, and credits the money to the holder's balance.
     *
     * IMPORTANT CHANGE: The cash in the bank does not change. It means that the money stays
     * in the bank, now in the holder's account. It leaves the bank only if the holder withdraws it.
     * 
     */
    public void approveLoan(String accountHolder, double loanAmount) {
        Account account = getAccount(accountHolder);
        Validator.requirePositiveAmount(loanAmount, "Loan amount");
        double available = getAvailableFundsForLoans();
        if (loanAmount > available) {
            throw new InsufficientBankFundsException(loanAmount, available);
        }
        account.addLoan(loanAmount);
    }

    /*
     * Method to repay part or all of a loan, debiting the money from the holder's balance. The repayment amount must be greater than zero, no more than the loan and no more than the holder's balance)
     *
     * IMPORTANT CHANGE: The cash in the bank does not change. It means that the money was already in the bank,
     * it just stops belonging to the holder's account.
     * 
     */
    public void repayLoan(String accountHolder, double amount) {
        Account account = getAccount(accountHolder);
        account.repayLoan(amount);
    }

    // Get method to return the cash the bank currently holds
    public double getTotalDeposits() {
        return totalDeposits;
    }

    // Get method to return the total amount currently lent out by the bank
    public double getTotalLoans() {
        double total = 0;
        for (Account account : repository.findAll()) {
            total += account.getLoan();
        }
        return total;
    }

    // Get method to return the largest loan the bank can approve right now
    public double getAvailableFundsForLoans() {
        return Math.max(0, totalDeposits - getTotalLoans());
    }

    // Get method to return the current balance
    public double getBalance(String accountHolder) {
        return getAccount(accountHolder).getBalance();
    }

    // Get method to return the outstanding loan
    public double getLoan(String accountHolder) {
        return getAccount(accountHolder).getLoan();
    }

    // Method to find an account
    private Account getAccount(String accountHolder) {
        String name = Validator.requireValidName(accountHolder);
        Account account = repository.findByHolder(name);
        if (account == null) {
            throw new AccountNotFoundException(name);
        }
        return account;
    }

    // Method to makes sure that the bank holds at least a certain amount of capital
    private void requireBankFunds(double amount) {
        if (amount > totalDeposits) {
            throw new InsufficientBankFundsException(amount, totalDeposits);
        }
    }
}
