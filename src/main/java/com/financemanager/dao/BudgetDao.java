package com.financemanager.dao;

import com.financemanager.model.Budget;
import com.financemanager.model.Category;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public interface BudgetDao {

    List<Budget> findByMonth(YearMonth month);

    /** Creates the budget, or changes its amount if that category and month already has one. */
    void save(Category category, YearMonth month, BigDecimal amount);

    void delete(long id);
}
