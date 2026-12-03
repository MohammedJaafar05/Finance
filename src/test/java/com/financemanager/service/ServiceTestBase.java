package com.financemanager.service;

import com.financemanager.dao.DatabaseManager;
import com.financemanager.model.Account;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Transaction;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/** Real services and DAOs on a fresh in-memory database for every test, so the SQL is tested too. */
abstract class ServiceTestBase {

    private DatabaseManager database;
    AccountService accounts;
    CategoryService categories;
    TransactionService transactions;
    BudgetService budgets;
    ReportService reports;

    @BeforeEach
    void openDatabase() throws SQLException {
        database = DatabaseManager.openInMemory();
        Services services = Services.create(database.getConnection());
        accounts = services.accounts();
        categories = services.categories();
        transactions = services.transactions();
        budgets = services.budgets();
        reports = services.reports();
    }

    @AfterEach
    void closeDatabase() throws SQLException {
        database.close();
    }

    static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    Account account(String name, String initialBalance) {
        return accounts.save(new Account(0, name, money(initialBalance)));
    }

    /** One of the existing categories. */
    Category category(String name, CategoryType type) {
        return categories.findAll().stream()
                .filter(c -> c.name().equals(name) && c.type() == type)
                .findFirst().orElseThrow();
    }

    Category food() {
        return category("Food", CategoryType.EXPENSE);
    }

    Category salary() {
        return category("Salary", CategoryType.INCOME);
    }

    Transaction add(Account account, Category category, String amount, String date) {
        return transactions.save(new Transaction(0, account, category, money(amount), LocalDate.parse(date), ""));
    }
}
