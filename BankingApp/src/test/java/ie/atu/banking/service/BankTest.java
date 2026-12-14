package ie.atu.banking.service;

import ie.atu.banking.exception.AccountNotFoundException;
import ie.atu.banking.exception.DuplicateAccountException;
import ie.atu.banking.exception.InsufficientBankFundsException;
import ie.atu.banking.exception.InsufficientFundsException;
import ie.atu.banking.exception.InvalidLoanOperationException;
import ie.atu.banking.model.Account;
import ie.atu.banking.repository.AccountRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
 * Tests for Bank: 
 * 
 * A set of tests is created to prove the efficiency of opening accounts, deposits, withdrawals and loans.
 *
 * Every test starts with a fresh bank holding Alice (1000) and Bob (500), so the bank holds 1500 in cash and has no loans.
 * After every test, bankIsStillConsistent() checks that the operation, whether it succeeded or was rejected, 
 * did not create or lose any money.
 */
@DisplayName("Bank")
public class BankTest {

    private static final double DELTA = 0.0001;

    private static Locale originalLocale; // Default locale of the machine

    private static int consistencyChecks; // Number of times the consistency check ran

    private AccountRepository repository;
    private Bank bank;

    /*
     * Exception messages format amounts with String.format, which uses the default
     * locale (in Spain, 500.00 becomes "500,00"). Fixing the locale once for the whole class
     * makes the message checks give the same result on any machine.
     */
    @BeforeAll
    static void fixLocaleAndResetCounter() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.UK);
        consistencyChecks = 0;
    }

    // A new bank with two accounts is created: Alice (1000) and Bob (500)
    @BeforeEach
    void createBank() {
        repository = new AccountRepository();
        bank = new Bank(repository);
        bank.addAccount("Alice", 1000);
        bank.addAccount("Bob", 500);
    }

    /*
     * The key rule is the conservation of money: the money in all accounts must equal the cash the bank holds 
     * plus the money it has lent out. If any operation added or lost money by mistake, this check fails.
     */
    @AfterEach
    void bankIsStillConsistent() {
        double sumOfBalances = 0;
        double sumOfLoans = 0;
        for (Account account : repository.findAll()) {
            assertTrue(account.getBalance() >= 0,
                    "Balance of " + account.getAccountHolder() + " must never be negative");
            assertTrue(account.getLoan() >= 0,
                    "Loan of " + account.getAccountHolder() + " must never be negative");
            sumOfBalances += account.getBalance();
            sumOfLoans += account.getLoan();
        }

        double balances = sumOfBalances;
        double loans = sumOfLoans;
        assertAll("Bank invariants",
                () -> assertTrue(bank.getTotalDeposits() >= -DELTA,
                        "The bank's cash must never be negative"),
                () -> assertEquals(loans, bank.getTotalLoans(), DELTA,
                        "getTotalLoans() must equal the sum of every account's loan"),
                () -> assertEquals(bank.getTotalDeposits() + loans, balances, DELTA,
                        "Money in accounts must equal cash held plus money lent out"),
                () -> assertTrue(bank.getAvailableFundsForLoans() >= 0,
                        "Funds available for loans must never be negative"));
        consistencyChecks++;
    }

    // Confirms the consistency check really ran after the tests, then restores the locale
    @AfterAll
    static void restoreLocale() {
        assertTrue(consistencyChecks > 0, "The consistency check should have run after each test");
        Locale.setDefault(originalLocale);
    }

    /*
     * Method to leave the bank with no cash, although Alice and Bob still have money in their accounts:
     * Carla opens an empty account, borrows all 1500 the bank holds and withdraws it.
     */
    private void drainBankCash() {
        bank.addAccount("Carla", 0);
        bank.approveLoan("Carla", 1500);
        bank.withdraw("Carla", 1500);
    }

    /*
     * Tests implemented for OPENING ACOUNTS
     */

    @Test
    @DisplayName("Opening an account stores it and adds the deposit to the bank")
    void addAccountStoresAccountAndDeposit() {
        bank.addAccount("Carla", 250);

        assertAll(
                () -> assertEquals(3, repository.findAll().size()),
                () -> assertEquals(250, bank.getBalance("Carla"), DELTA),
                () -> assertEquals(0, bank.getLoan("Carla"), DELTA),
                () -> assertEquals(1750, bank.getTotalDeposits(), DELTA));
    }

    @Test
    @DisplayName("An account can be opened with a zero deposit")
    void addAccountWithZeroDeposit() {
        bank.addAccount("Carla", 0);

        assertEquals(0, bank.getBalance("Carla"), DELTA);
        assertEquals(1500, bank.getTotalDeposits(), DELTA);
    }

    @ParameterizedTest(name = "duplicate [{0}]")
    @ValueSource(strings = {"Alice", "  Alice  ", "Bob"})
    @DisplayName("A holder cannot open a second account")
    void duplicateAccountIsRejected(String holder) {
        DuplicateAccountException e = assertThrows(DuplicateAccountException.class,
                () -> bank.addAccount(holder, 5000));

        assertEquals(holder.trim(), e.getAccountHolder());
        assertEquals(2, repository.findAll().size());
        assertEquals(1500, bank.getTotalDeposits(), DELTA);
    }

    @ParameterizedTest(name = "invalid name [{0}]")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    @DisplayName("An account cannot be opened with an invalid name")
    void addAccountWithInvalidNameIsRejected(String name) {
        assertThrows(IllegalArgumentException.class, () -> bank.addAccount(name, 100));
        assertEquals(2, repository.findAll().size());
    }

    @ParameterizedTest(name = "initial deposit {0}")
    @ValueSource(doubles = {-0.01, -100, Double.NaN, Double.POSITIVE_INFINITY})
    @DisplayName("An account cannot be opened with an invalid deposit")
    void addAccountWithInvalidDepositIsRejected(double deposit) {
        assertThrows(IllegalArgumentException.class, () -> bank.addAccount("Carla", deposit));

        assertThrows(AccountNotFoundException.class, () -> bank.getBalance("Carla"),
                "The account must not have been created");
        assertEquals(1500, bank.getTotalDeposits(), DELTA);
    }

    /*
     * Tests implemented for DEPOSITS
     */

    @ParameterizedTest(name = "{0} deposits {1} -> balance {2}, bank {3}")
    @CsvSource({
            "Alice, 200,    1200,    1700",
            "Alice, 0.01,   1000.01, 1500.01",
            "Bob,   500,    1000,    2000",
            "Bob,   1234.5, 1734.5,  2734.5"
    })
    @DisplayName("A deposit increases the holder's balance and the bank's cash")
    void depositIncreasesBalanceAndBankCash(String holder, double amount,
                                            double expectedBalance, double expectedBankCash) {
        bank.deposit(holder, amount);

        assertEquals(expectedBalance, bank.getBalance(holder), DELTA);
        assertEquals(expectedBankCash, bank.getTotalDeposits(), DELTA);
    }

    /*
     * Tests implemented for WITHDRAWALS
     */

    @ParameterizedTest(name = "{0} withdraws {1} -> balance {2}, bank {3}")
    @CsvSource({
            "Alice, 300,  700,    1200",
            "Alice, 1000, 0,      500",
            "Bob,   0.01, 499.99, 1499.99",
            "Bob,   500,  0,      1000"
    })
    @DisplayName("A withdrawal decreases the holder's balance and the bank's cash")
    void withdrawDecreasesBalanceAndBankCash(String holder, double amount,
                                             double expectedBalance, double expectedBankCash) {
        bank.withdraw(holder, amount);

        assertEquals(expectedBalance, bank.getBalance(holder), DELTA);
        assertEquals(expectedBankCash, bank.getTotalDeposits(), DELTA);
    }

    @Test
    @DisplayName("Withdrawing more than the balance is rejected")
    void withdrawMoreThanBalanceFails() {
        InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
                () -> bank.withdraw("Bob", 10_000));

        assertEquals("Insufficient funds: requested 10000.00 but only 500.00 available",
                e.getMessage());
        assertEquals(500, bank.getBalance("Bob"), DELTA);
    }

    @Test
    @DisplayName("A withdrawal is rejected when the bank itself has no cash left")
    void withdrawWithoutBankCashFails() {
        drainBankCash();

        InsufficientBankFundsException e = assertThrows(InsufficientBankFundsException.class,
                () -> bank.withdraw("Alice", 100));

        assertAll(
                () -> assertEquals(100, e.getRequested(), DELTA),
                () -> assertEquals(0, e.getAvailable(), DELTA),
                () -> assertEquals(1000, bank.getBalance("Alice"), DELTA));
    }

    /*
     * Tests implemented for APPROVING LOANS
     */

    @Test
    @DisplayName("An approved loan is recorded and credited to the balance")
    void approvedLoanIsCreditedToBalance() {
        bank.approveLoan("Alice", 400);

        assertAll(
                () -> assertEquals(400, bank.getLoan("Alice"), DELTA),
                () -> assertEquals(1400, bank.getBalance("Alice"), DELTA),
                () -> assertEquals(1500, bank.getTotalDeposits(), DELTA,
                        "Approving a loan does not move cash out of the bank"),
                () -> assertEquals(400, bank.getTotalLoans(), DELTA),
                () -> assertEquals(1100, bank.getAvailableFundsForLoans(), DELTA));
    }

    @Test
    @DisplayName("Several loans to the same holder add up")
    void loansAccumulate() {
        bank.approveLoan("Alice", 400);
        bank.approveLoan("Alice", 300);

        assertEquals(700, bank.getLoan("Alice"), DELTA);
        assertEquals(1700, bank.getBalance("Alice"), DELTA);
    }

    @Test
    @DisplayName("Total loans add up the loans of every holder")
    void totalLoansCoversAllHolders() {
        bank.approveLoan("Alice", 400);
        bank.approveLoan("Bob", 250);

        assertEquals(650, bank.getTotalLoans(), DELTA);
        assertEquals(850, bank.getAvailableFundsForLoans(), DELTA);
    }

    @ParameterizedTest(name = "lend {0} -> still available {1}")
    @CsvSource({
            "0.01, 1499.99",
            "500,  1000",
            "1499, 1",
            "1500, 0"
    })
    @DisplayName("Each loan reduces what the bank can still lend")
    void loanReducesAvailableFunds(double loan, double expectedAvailable) {
        bank.approveLoan("Bob", loan);

        assertEquals(expectedAvailable, bank.getAvailableFundsForLoans(), DELTA);
    }

    @Test
    @DisplayName("A loan above the lending limit is rejected")
    void loanAboveLimitIsRejected() {
        bank.approveLoan("Alice", 1000);       // 500 left to lend

        InsufficientBankFundsException e = assertThrows(InsufficientBankFundsException.class,
                () -> bank.approveLoan("Bob", 500.01));

        assertAll(
                () -> assertEquals(500.01, e.getRequested(), DELTA),
                () -> assertEquals(500, e.getAvailable(), DELTA),
                () -> assertEquals("Bank cannot cover 500.01: only 500.00 available in reserves",
                        e.getMessage()),
                () -> assertEquals(0, bank.getLoan("Bob"), DELTA),
                () -> assertEquals(500, bank.getBalance("Bob"), DELTA));
    }

    @Test
    @DisplayName("No loan is possible once the bank's cash is below the loans already granted")
    void availableFundsNeverGoNegative() {
        drainBankCash();                        // cash 0, loans 1500

        assertEquals(0, bank.getAvailableFundsForLoans(), DELTA);
        assertThrows(InsufficientBankFundsException.class, () -> bank.approveLoan("Alice", 1));
    }

    @ParameterizedTest(name = "loan of {0}")
    @ValueSource(doubles = {0, -100, Double.NaN, Double.POSITIVE_INFINITY})
    @DisplayName("An invalid loan amount is rejected")
    void invalidLoanAmountIsRejected(double amount) {
        assertThrows(IllegalArgumentException.class, () -> bank.approveLoan("Alice", amount));
        assertEquals(0, bank.getLoan("Alice"), DELTA);
    }

    @Test
    @DisplayName("A loan for a holder that does not exist is rejected")
    void loanForUnknownHolderIsRejected() {
        assertThrows(AccountNotFoundException.class, () -> bank.approveLoan("Zoe", 100));
        assertEquals(0, bank.getTotalLoans(), DELTA);
    }

    /*
     * Tests implemented for REPAYING LOANS
     */

    @ParameterizedTest(name = "repay {0} of 400 -> loan {1}, balance {2}")
    @CsvSource({
            "0.01, 399.99, 1399.99",
            "150,  250,    1250",
            "400,  0,      1000"
    })
    @DisplayName("A repayment reduces the loan and is taken from the balance")
    void repaymentReducesLoanAndBalance(double amount, double expectedLoan, double expectedBalance) {
        bank.approveLoan("Alice", 400);

        bank.repayLoan("Alice", amount);

        assertAll(
                () -> assertEquals(expectedLoan, bank.getLoan("Alice"), DELTA),
                () -> assertEquals(expectedBalance, bank.getBalance("Alice"), DELTA),
                () -> assertEquals(1500, bank.getTotalDeposits(), DELTA,
                        "Repaying does not move cash into or out of the bank"));
    }

    @Test
    @DisplayName("Repaying a loan frees up funds for new loans")
    void repaymentRestoresAvailableFunds() {
        bank.approveLoan("Alice", 1500);
        bank.repayLoan("Alice", 600);

        assertEquals(600, bank.getAvailableFundsForLoans(), DELTA);
    }

    @Test
    @DisplayName("Repaying more than is owed is rejected")
    void repayMoreThanLoanIsRejected() {
        bank.approveLoan("Alice", 200);

        InvalidLoanOperationException e = assertThrows(InvalidLoanOperationException.class,
                () -> bank.repayLoan("Alice", 300));

        assertEquals("Repayment of 300.00 exceeds outstanding loan of 200.00", e.getMessage());
        assertEquals(200, bank.getLoan("Alice"), DELTA);
    }

    @Test
    @DisplayName("Repaying when there is no loan is rejected")
    void repayWithoutLoanIsRejected() {
        assertThrows(InvalidLoanOperationException.class, () -> bank.repayLoan("Bob", 50));
    }

    @Test
    @DisplayName("Repaying without enough money in the account is rejected")
    void repayWithoutEnoughBalanceIsRejected() {
        bank.approveLoan("Bob", 1000);          // balance 1500
        bank.withdraw("Bob", 1400);             // balance 100, loan 1000

        InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
                () -> bank.repayLoan("Bob", 500));

        assertAll(
                () -> assertEquals(500, e.getRequested(), DELTA),
                () -> assertEquals(100, e.getAvailable(), DELTA),
                () -> assertEquals(1000, bank.getLoan("Bob"), DELTA),
                () -> assertEquals(100, bank.getBalance("Bob"), DELTA));
    }

    @ParameterizedTest(name = "repay {0}")
    @ValueSource(doubles = {0, -10, Double.NaN})
    @DisplayName("An invalid repayment amount is rejected")
    void invalidRepaymentIsRejected(double amount) {
        bank.approveLoan("Alice", 100);

        assertThrows(IllegalArgumentException.class, () -> bank.repayLoan("Alice", amount));
        assertEquals(100, bank.getLoan("Alice"), DELTA);
    }

    @Test
    @DisplayName("Repaying or checking the loan of an unknown holder is rejected")
    void unknownHolderIsRejected() {
        assertThrows(AccountNotFoundException.class, () -> bank.repayLoan("Zoe", 10));
        assertThrows(AccountNotFoundException.class, () -> bank.getLoan("Zoe"));
    }

    /*
     * Tests implemented for performance
     */

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("10000 deposits and withdrawals complete in under 2 seconds")
    void manyTransactionsAreFast() {
        for (int i = 0; i < 10000; i++) {
            bank.deposit("Alice", 10);
            bank.withdraw("Alice", 10);
        }

        assertEquals(1000, bank.getBalance("Alice"), DELTA);
        assertEquals(1500, bank.getTotalDeposits(), DELTA);
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Summing the loans of 1000 accounts is fast")
    void totalLoansIsFastWithManyAccounts() {
        for (int i = 0; i < 1000; i++) {
            bank.addAccount("Holder" + i, 0);
            bank.approveLoan("Holder" + i, 1);
        }

        assertEquals(1000, bank.getTotalLoans(), DELTA);
        assertEquals(500, bank.getAvailableFundsForLoans(), DELTA);
    }
}
