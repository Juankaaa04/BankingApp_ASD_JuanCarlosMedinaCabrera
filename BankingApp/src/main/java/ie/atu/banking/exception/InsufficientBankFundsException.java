package ie.atu.banking.exception;

/*
 * Exception thrown when the bank's own available funds cannot cover an operation
 */
public class InsufficientBankFundsException extends BankingException {

    private final double requested; // the amount the operation needs
    private final double available; // the funds the bank currently has

    public InsufficientBankFundsException(double requested, double available) {
        super(String.format("Bank cannot cover %.2f: only %.2f available in reserves",
                requested, available));
        this.requested = requested;
        this.available = available;
    }

    // Get method to return the amount the operation needed
    public double getRequested() {
        return requested;
    }

    // Get method to return the funds the bank had available
    public double getAvailable() {
        return available;
    }
}
