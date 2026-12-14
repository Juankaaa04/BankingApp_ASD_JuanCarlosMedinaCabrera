package ie.atu.banking.repository;

import ie.atu.banking.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
 * Tests for AccountRepository: 
 * A set of tests is created to prove the efficiency of storing, finding and listing accounts,
 * including the protection against duplicates and against outside changes.
 * Every test creates its own repository, so no test depends on another.
 */
@DisplayName("AccountRepository")
public class AccountRepositoryTest {

    private static final List<String> HOLDERS = List.of("Alice", "Bob", "Carla");

    // Method to create a repository holding Alice, Bob and Carla, in that order
    private AccountRepository createRepository() {
        AccountRepository repository = new AccountRepository();
        for (String holder : HOLDERS) {
            repository.save(new Account(holder, 100));
        }
        return repository;
    }

    /*
     * Tests for methods save and findByHolder
     */

    @Test
    @DisplayName("A saved account can be found by its holder")
    void savedAccountCanBeFound() {
        AccountRepository repository = createRepository();
        Account dave = new Account("Dave", 50);

        repository.save(dave);

        assertSame(dave, repository.findByHolder("Dave"));
        assertEquals(4, repository.count());
    }

    @Test
    @DisplayName("Looking up a holder that does not exist returns null")
    void unknownHolderReturnsNull() {
        assertNull(createRepository().findByHolder("Zoe"));
    }

    @Test
    @DisplayName("Saving a second account for the same holder is rejected")
    void duplicateHolderIsRejected() {
        AccountRepository repository = createRepository();

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> repository.save(new Account("Alice", 999)));

        assertEquals("Account already stored for account holder 'Alice'", e.getMessage());
        assertEquals(3, repository.count());
        assertEquals(100, repository.findByHolder("Alice").getBalance(), 0.0001,
                "The original account must not be replaced");
    }

    /*
     * Tests for methods findAll and count
     */

    @Test
    @DisplayName("findAll() returns the accounts in the order they were opened")
    void findAllKeepsInsertionOrder() {
        assertEquals(HOLDERS, holdersOf(createRepository().findAll()));
    }

    @Test
    @DisplayName("findAll() cannot be used to change the stored accounts")
    void findAllIsReadOnly() {
        AccountRepository repository = createRepository();
        Collection<Account> all = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> all.add(new Account("Eve", 1)));
        assertThrows(UnsupportedOperationException.class, all::clear);
        assertEquals(3, repository.count());
    }

    @Test
    @DisplayName("findAll() is a live view that reflects later changes")
    void findAllIsALiveView() {
        AccountRepository repository = createRepository();
        Collection<Account> all = repository.findAll();

        repository.save(new Account("Dave", 1));

        assertEquals(4, all.size());
    }

    @Test
    @DisplayName("A new repository is empty")
    void newRepositoryIsEmpty() {
        AccountRepository empty = new AccountRepository();

        assertEquals(0, empty.count());
        assertTrue(empty.findAll().isEmpty());
        assertNull(empty.findByHolder("Alice"));
    }

    @Test
    @DisplayName("The repository can store and find 5,000 accounts")
    void handlesManyAccounts() {
        AccountRepository large = new AccountRepository();
        for (int i = 0; i < 5_000; i++) {
            large.save(new Account("Holder" + i, i));
        }

        assertEquals(5_000, large.count());
        assertNotNull(large.findByHolder("Holder4999"));
        assertNotNull(large.findByHolder("Holder0"));
    }

    // Method to extract the holder names, in order, so lists can be compared easily
    private static List<String> holdersOf(Collection<Account> accounts) {
        List<String> names = new ArrayList<>();
        for (Account account : accounts) {
            names.add(account.getAccountHolder());
        }
        return names;
    }
}
