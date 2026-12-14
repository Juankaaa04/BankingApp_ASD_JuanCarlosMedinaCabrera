package ie.atu.banking.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
 * Tests for Validator:
 * The class is stateless (only static methods), so it needs no
 * set-up. Parameterised tests feed it the boundary values for each rule.
 */
@DisplayName("Validator")
public class ValidatorTest {

    private static final double DELTA = 0.0001;

    /*
     * Test for method requirePositiveAmount
     */

    @ParameterizedTest(name = "{0} is a valid positive amount")
    @ValueSource(doubles = {0.01, 1, 250.75, 1_000_000_000})
    @DisplayName("Positive amounts are accepted and returned unchanged")
    void positiveAmountIsAccepted(double amount) {
        assertEquals(amount, Validator.requirePositiveAmount(amount, "Amount"), DELTA);
    }

    @ParameterizedTest(name = "{0} is rejected")
    @ValueSource(doubles = {0, -0.01, -1, Double.NaN,
            Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    @DisplayName("Zero, negative and non-finite amounts are rejected")
    void nonPositiveAmountIsRejected(double amount) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validator.requirePositiveAmount(amount, "Deposit amount"));

        assertTrue(e.getMessage().startsWith("Deposit amount"),
                "The message must name the field that was invalid");
    }

    /*
     * Test for method requireNonNegativeAmount
     */

    @ParameterizedTest(name = "{0} is a valid non-negative amount")
    @ValueSource(doubles = {0, 0.01, 500})
    @DisplayName("Zero and positive amounts are accepted")
    void nonNegativeAmountIsAccepted(double amount) {
        assertEquals(amount, Validator.requireNonNegativeAmount(amount, "Initial balance"), DELTA);
    }

    @ParameterizedTest(name = "{0} is rejected")
    @ValueSource(doubles = {-0.01, -100, Double.NaN, Double.POSITIVE_INFINITY})
    @DisplayName("Negative and non-finite amounts are rejected")
    void negativeAmountIsRejected(double amount) {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.requireNonNegativeAmount(amount, "Initial balance"));
    }

    /*
     * Test for method requireValidName
     */

    @ParameterizedTest(name = "[{0}] -> [{1}]")
    @CsvSource({
            "Alice,       Alice",
            "'  Alice  ', Alice",
            "'Mary Ann',  Mary Ann"
    })
    @DisplayName("Valid names are returned without surrounding spaces")
    void validNameIsTrimmed(String input, String expected) {
        assertEquals(expected, Validator.requireValidName(input));
    }

    @ParameterizedTest(name = "invalid name [{0}]")
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "   \n  "})
    @DisplayName("Null, empty and blank names are rejected")
    void invalidNameIsRejected(String name) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validator.requireValidName(name));

        assertEquals("Account holder name cannot be null or blank", e.getMessage());
    }
}
