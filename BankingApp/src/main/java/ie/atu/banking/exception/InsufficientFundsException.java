package ie.atu.banking.exception;

/*
 * Exception thrown when an account holder tries to withdraw more than their balance
 */
public class InsufficientFundsException extends BankingException {

    private final double requested; // the amount the holder asked to withdraw
    private final double available; // the balance actually available in the account

    public InsufficientFundsException(double requested, double available) {
        super(String.format("Insufficient funds: requested %.2f but only %.2f available",
                requested, available));
        this.requested = requested;
        this.available = available;
    }

    // Get method to return the amount the holder asked to withdraw
    public double getRequested() {
        return requested;
    }

    // Get method to return the balance that was available
    public double getAvailable() {
        return available;
    }
}
