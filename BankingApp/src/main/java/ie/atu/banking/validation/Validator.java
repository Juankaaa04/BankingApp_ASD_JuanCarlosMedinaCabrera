package ie.atu.banking.validation;

/*
 * Class responsible for centralized input validation.
 *
 * Invalid input is a programming/usage error rather than a business-rule
 * violation, so it is reported with the standard IllegalArgumentException.
 */
public final class Validator {

    private Validator() {
        throw new AssertionError("Validator is a utility class");
    }

    // Method to ensure that a monetary amount is a finite number strictly greater than zero
    public static double requirePositiveAmount(double amount, String fieldName) {
        requireFinite(amount, fieldName);
        if (amount <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero, got " + amount);
        }
        return amount;
    }

    // Method to ensure that a monetary amount is a finite number greater than or equal to zero
    public static double requireNonNegativeAmount(double amount, String fieldName) {
        requireFinite(amount, fieldName);
        if (amount < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative, got " + amount);
        }
        return amount;
    }

    // Method to ensure that an account holder name is present and not blank
    public static String requireValidName(String accountHolder) {
        if (accountHolder == null || accountHolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name cannot be null or blank");
        }
        return accountHolder.trim();
    }

    // Method to rejects NaN and infinite values, which would otherwise corrupt every balance
    private static void requireFinite(double amount, String fieldName) {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException(fieldName + " must be a finite number, got " + amount);
        }
    }
}
