package com.financemanager.dao;

import com.financemanager.model.Category;
import com.financemanager.model.MonthlyTotal;
import com.financemanager.model.Transaction;
import com.financemanager.model.TransactionFilter;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface TransactionDao {

    /** Newest first. */
    List<Transaction> find(TransactionFilter filter);

    /** Returns a copy with the generated id. */
    Transaction insert(Transaction transaction);

    void update(Transaction transaction);

    void delete(long id);

    /** Expense categories with spending in the month, largest first. */
    Map<Category, BigDecimal> spendingByCategory(YearMonth month);

    /** Only months that have transactions, oldest first. Both ends are inclusive. */
    List<MonthlyTotal> monthlyTotals(YearMonth from, YearMonth to);
}
