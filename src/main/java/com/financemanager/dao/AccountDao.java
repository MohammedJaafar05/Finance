package com.financemanager.dao;

import com.financemanager.model.Account;
import com.financemanager.model.AccountBalance;
import java.util.List;

public interface AccountDao {

    List<Account> findAll();

    List<AccountBalance> findAllWithBalances();

    /** Returns a copy with the generated id. */
    Account insert(Account account);

    void update(Account account);

    void delete(long id);

    boolean hasTransactions(long id);
}
