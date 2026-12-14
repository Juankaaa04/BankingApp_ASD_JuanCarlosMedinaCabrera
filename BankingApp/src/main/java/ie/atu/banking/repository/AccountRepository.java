package ie.atu.banking.repository;

import ie.atu.banking.model.Account;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/*
 * Class which keeps accounts in memory in an array list, in the order they were created.
 *
 * Refactoring notes: 
 * 
 * This class only deals with storing and finding accounts. The repository also
 * refuses to store two accounts for the same holder, so duplicates are impossible even
 * if a caller forgets to check first.
 */
public class AccountRepository {

    private final List<Account> accounts = new ArrayList<>();

    // Method to store a new account at the end of the list, which does not yet exist
    public void save(Account account) {
        if (exists(account.getAccountHolder())) {
            throw new IllegalStateException(
                    "Account already stored for account holder '" + account.getAccountHolder() + "'");
        }
        accounts.add(account);
    }

    // Method to walk the list until it finds the holder
    public Account findByHolder(String accountHolder) {
        for (Account account : accounts) {
            if (account.getAccountHolder().equals(accountHolder)) {
                return account;
            }
        }
        return null;
    }

    // Method to check whether an account exists
    public boolean exists(String accountHolder) {
        return findByHolder(accountHolder) != null;
    }

    // Method to return a read-only view of the accounts, in the order they were opened
    public Collection<Account> findAll() {
        return Collections.unmodifiableList(accounts);
    }

    // Method to return the number of stored accounts
    public int count() {
        return accounts.size();
    }
}
