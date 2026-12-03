package com.financemanager.service;

import com.financemanager.dao.BudgetDao;
import com.financemanager.dao.TransactionDao;
import com.financemanager.model.Budget;
import com.financemanager.model.BudgetStatus;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class BudgetService {

    private final BudgetDao budgetDao;
    private final TransactionDao transactionDao;

    public BudgetService(BudgetDao budgetDao, TransactionDao transactionDao) {
        this.budgetDao = budgetDao;
        this.transactionDao = transactionDao;
    }

    public List<BudgetStatus> findStatuses(YearMonth month) {
        Map<Category, BigDecimal> spending = transactionDao.spendingByCategory(month);
        return budgetDao.findByMonth(month).stream()
                .map(budget -> new BudgetStatus(budget, spending.getOrDefault(budget.category(), BigDecimal.ZERO)))
                .toList();
    }

    /** Creates the budget, or changes its amount if that category and month already has one. */
    public void save(Category category, YearMonth month, BigDecimal amount) {
        Validator.required(category, "Please choose a category.");
        Validator.required(month, "Please choose a month.");
        if (category.type() != CategoryType.EXPENSE) {
            throw new ValidationException("Budgets can only be set for expense categories.");
        }
        Validator.positiveAmount(amount);
        budgetDao.save(category, month, amount);
    }

    public void delete(Budget budget) {
        budgetDao.delete(budget.id());
    }
}
