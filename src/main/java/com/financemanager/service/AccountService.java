package com.financemanager.service;

import com.financemanager.dao.AccountDao;
import com.financemanager.model.Account;
import com.financemanager.model.AccountBalance;
import java.util.List;

public class AccountService {

    private final AccountDao accountDao;

    public AccountService(AccountDao accountDao) {
        this.accountDao = accountDao;
    }

    public List<Account> findAll() {
        return accountDao.findAll();
    }

    public List<AccountBalance> findAllWithBalances() {
        return accountDao.findAllWithBalances();
    }

    /** Inserts the account if its id is 0, otherwise updates it. */
    public Account save(Account account) {
        String name = Validator.name(account.name());
        Validator.amount(account.initialBalance());
        boolean duplicate = accountDao.findAll().stream()
                .anyMatch(other -> other.id() != account.id() && other.name().equalsIgnoreCase(name));
        if (duplicate) {
            throw new ValidationException("An account named \"" + name + "\" already exists.");
        }
        Account valid = new Account(account.id(), name, account.initialBalance());
        if (valid.id() == 0) {
            return accountDao.insert(valid);
        }
        accountDao.update(valid);
        return valid;
    }

    public void delete(Account account) {
        if (accountDao.hasTransactions(account.id())) {
            throw new ValidationException("\"" + account.name()
                    + "\" has transactions. Delete them or move them to another account first.");
        }
        accountDao.delete(account.id());
    }
}
