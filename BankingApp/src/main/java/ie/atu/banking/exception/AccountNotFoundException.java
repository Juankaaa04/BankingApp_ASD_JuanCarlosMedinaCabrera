package ie.atu.banking.exception;

/*
 * Exception thrown when an operation refers to an account holder that does not exist.
 */
public class AccountNotFoundException extends BankingException {

    private final String accountHolder;

    public AccountNotFoundException(String accountHolder) {
        super("No account found for account holder '" + accountHolder + "'");
        this.accountHolder = accountHolder;
    }

    // Get method to return the name that could not be found
    public String getAccountHolder() {
        return accountHolder;
    }
}
