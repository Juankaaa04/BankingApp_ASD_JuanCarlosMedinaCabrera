package ie.atu.banking.exception;

/*
 * Base class for every business-rule violation raised by the banking application.
 *
 * The original program signalled failures by returning false or null, which hid the reason for the failure from the caller. 
 * Every failure is now reported with a dedicated exception type.
 *
 * It is unchecked so that the public API stays readable; each method documents the
 * exceptions it may throw.
 */
public abstract class BankingException extends RuntimeException {

    protected BankingException(String message) {
        super(message);
    }
}
