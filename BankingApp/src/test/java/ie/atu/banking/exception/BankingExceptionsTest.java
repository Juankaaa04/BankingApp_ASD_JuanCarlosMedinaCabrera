package ie.atu.banking.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
 * Tests for the set of exceptions: 
 * Every business exception carries the data that describes the failure and can be caught through the BankingException
 */
@DisplayName("Banking exceptions")
public class BankingExceptionsTest {

    private static final double DELTA = 0.0001;

    @Test
    @DisplayName("BankingException is abstract, so only specific errors can be thrown")
    void baseClassIsAbstract() {
        assertTrue(Modifier.isAbstract(BankingException.class.getModifiers()));
    }

    @Test
    @DisplayName("A specific exception can be caught as a BankingException")
    void specificExceptionCanBeCaughtThroughBaseClass() {
        BankingException caught = assertThrows(BankingException.class, () -> {
            throw new AccountNotFoundException("Zoe");
        });

        assertInstanceOf(AccountNotFoundException.class, caught);
    }

    @Test
    @DisplayName("AccountNotFoundException keeps the holder that was not found")
    void accountNotFoundKeepsHolder() {
        assertEquals("Zoe", new AccountNotFoundException("Zoe").getAccountHolder());
    }

    @Test
    @DisplayName("DuplicateAccountException keeps the holder that already exists")
    void duplicateAccountKeepsHolder() {
        assertEquals("Alice", new DuplicateAccountException("Alice").getAccountHolder());
    }

    @Test
    @DisplayName("InsufficientFundsException keeps the requested and available amounts")
    void insufficientFundsKeepsAmounts() {
        InsufficientFundsException e = new InsufficientFundsException(150, 99.5);

        assertEquals(150, e.getRequested(), DELTA);
        assertEquals(99.5, e.getAvailable(), DELTA);
    }

    @Test
    @DisplayName("InsufficientBankFundsException keeps the requested and available amounts")
    void insufficientBankFundsKeepsAmounts() {
        InsufficientBankFundsException e = new InsufficientBankFundsException(2000, 1500);

        assertEquals(2000, e.getRequested(), DELTA);
        assertEquals(1500, e.getAvailable(), DELTA);
    }
}
