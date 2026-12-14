package ie.atu.banking.exception;

/*
 * Exception thrown when trying to open an account for a holder who already has one.
 */
public class DuplicateAccountException extends BankingException {

    private final String accountHolder;

    public DuplicateAccountException(String accountHolder) {
        super("An account already exists for account holder '" + accountHolder + "'");
        this.accountHolder = accountHolder;
    }

    // Get method to return the name that is already registered
    public String getAccountHolder() {
        return accountHolder;
    }
}
