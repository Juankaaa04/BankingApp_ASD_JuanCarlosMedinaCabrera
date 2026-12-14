package ie.atu.banking.model;

import ie.atu.banking.exception.InsufficientFundsException;
import ie.atu.banking.exception.InvalidLoanOperationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/*
 * Unit tests for Account on its own:
 * Every test creates its own account, so no test depends on another.
 */
@DisplayName("Account")
public class AccountTest {

    private static final double DELTA = 0.0001;
    private static final double OPENING_BALANCE = 100.0;

    // Method to create an account for Alice with an opening balance of 100 and no loan.
    private Account createAccount() {
        return new Account("Alice", OPENING_BALANCE);
    }

    /* 
     * Construction
     */
    @Test
    @DisplayName("A new account stores the holder and opening balance and has no loan")
    void newAccountHasHolderBalanceAndNoLoan() {
        Account account = createAccount();

        assertAll(
                () -> assertEquals("Alice", account.getAccountHolder()),
                () -> assertEquals(OPENING_BALANCE, account.getBalance(), DELTA),
                () -> assertEquals(0.0, account.getLoan(), DELTA));
    }

    @Test
    @DisplayName("Surrounding spaces are removed from the holder name")
    void holderNameIsTrimmed() {
        assertEquals("Bob", new Account("  Bob  ", 0).getAccountHolder());
    }

    @Test
    @DisplayName("An account can be opened with a zero balance")
    void zeroOpeningBalanceIsAllowed() {
        assertEquals(0.0, new Account("Bob", 0).getBalance(), DELTA);
    }

    /*
     * Withdrawals
     */
    @Test
    @DisplayName("Withdrawing more than the balance throws InsufficientFundsException")
    void withdrawMoreThanBalanceFails() {
        Account account = createAccount();

        InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(100.01));

        // The expected message is built with String.format, like the real one,
        // so the test passes whatever decimal separator the machine uses.
        String expectedMessage = String.format(
                "Insufficient funds: requested %.2f but only %.2f available", 100.01, OPENING_BALANCE);
        assertAll(
                () -> assertEquals(100.01, e.getRequested(), DELTA),
                () -> assertEquals(OPENING_BALANCE, e.getAvailable(), DELTA),
                () -> assertEquals(expectedMessage, e.getMessage()),
                () -> assertEquals(OPENING_BALANCE, account.getBalance(), DELTA));
    }

    /*
     * Loans
     */
    @Test
    @DisplayName("A loan is recorded as debt and credited to the balance")
    void addLoanIncreasesLoanAndBalance() {
        Account account = createAccount();

        account.addLoan(400);

        assertAll(
                () -> assertEquals(400, account.getLoan(), DELTA),
                () -> assertEquals(500, account.getBalance(), DELTA));
    }

    @Test
    @DisplayName("Several loans add up")
    void loansAccumulate() {
        Account account = createAccount();

        account.addLoan(400);
        account.addLoan(300);

        assertEquals(700, account.getLoan(), DELTA);
        assertEquals(800, account.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Repaying more than is owed throws InvalidLoanOperationException")
    void repayMoreThanLoanFails() {
        Account account = createAccount();
        account.addLoan(50);

        InvalidLoanOperationException e = assertThrows(InvalidLoanOperationException.class,
                () -> account.repayLoan(60));

        String expectedMessage = String.format(
                "Repayment of %.2f exceeds outstanding loan of %.2f", 60.0, 50.0);
        assertEquals(expectedMessage, e.getMessage());
        assertEquals(50, account.getLoan(), DELTA);
        assertEquals(150, account.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Repaying without enough balance throws InsufficientFundsException")
    void repayWithoutEnoughBalanceFails() {
        Account account = createAccount();
        account.addLoan(500);      // balance 600
        account.withdraw(550);     // balance 50, loan still 500

        assertThrows(InsufficientFundsException.class, () -> account.repayLoan(100));
        assertEquals(500, account.getLoan(), DELTA);
        assertEquals(50, account.getBalance(), DELTA);
    }

    @Test
    @DisplayName("Repaying more than the loan is reported before a low balance")
    void repayMoreThanLoanIsCheckedBeforeBalance() {
        Account account = createAccount();
        account.addLoan(500);
        account.withdraw(550);     // balance 50, loan 500

        assertThrows(InvalidLoanOperationException.class, () -> account.repayLoan(1000));
    }

    @Test
    @DisplayName("Repaying when there is no loan is rejected")
    void repayWithoutLoanFails() {
        Account account = createAccount();

        assertThrows(InvalidLoanOperationException.class, () -> account.repayLoan(10));
    }
}
