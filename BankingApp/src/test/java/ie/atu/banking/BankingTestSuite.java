package ie.atu.banking;

import ie.atu.banking.exception.BankingExceptionsTest;
import ie.atu.banking.model.AccountTest;
import ie.atu.banking.repository.AccountRepositoryTest;
import ie.atu.banking.service.BankTest;
import ie.atu.banking.validation.ValidatorTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Banking application - full test suite")
@SelectClasses({
        ValidatorTest.class,
        AccountTest.class,
        BankingExceptionsTest.class,
        AccountRepositoryTest.class,
        BankTest.class
})

public class BankingTestSuite {
}
