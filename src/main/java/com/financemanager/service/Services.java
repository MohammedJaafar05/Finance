package com.financemanager.service;

import com.financemanager.dao.AccountDao;
import com.financemanager.dao.SqliteAccountDao;
import com.financemanager.dao.SqliteBudgetDao;
import com.financemanager.dao.SqliteCategoryDao;
import com.financemanager.dao.SqliteTransactionDao;
import com.financemanager.dao.TransactionDao;
import java.sql.Connection;

/** All services in one object, so controllers need a single constructor parameter. */
public record Services(AccountService accounts, CategoryService categories, TransactionService transactions,
                       BudgetService budgets, ReportService reports) {

    /** The one place where DAO implementations are chosen and wired into the services. */
    public static Services create(Connection connection) {
        AccountDao accountDao = new SqliteAccountDao(connection);
        TransactionDao transactionDao = new SqliteTransactionDao(connection);
        return new Services(
                new AccountService(accountDao),
                new CategoryService(new SqliteCategoryDao(connection)),
                new TransactionService(transactionDao),
                new BudgetService(new SqliteBudgetDao(connection), transactionDao),
                new ReportService(accountDao, transactionDao));
    }
}
