package ie.atu.banking.exception;

/*
 * Exception thrown when a loan-related rule is broken. For example, repaying more than is owed
 * or closing an account that still has an outstanding loan.
 */
public class InvalidLoanOperationException extends BankingException {

    public InvalidLoanOperationException(String message) {
        super(message);
    }
}
