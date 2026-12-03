package com.financemanager.service;

import com.financemanager.dao.AccountDao;
import com.financemanager.dao.TransactionDao;
import com.financemanager.model.AccountBalance;
import com.financemanager.model.Category;
import com.financemanager.model.MonthlyTotal;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Read-only figures for the dashboard. */
public class ReportService {

    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    public ReportService(AccountDao accountDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    public BigDecimal totalBalance() {
        return accountDao.findAllWithBalances().stream()
                .map(AccountBalance::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<Category, BigDecimal> spendingByCategory(YearMonth month) {
        return transactionDao.spendingByCategory(month);
    }

    /** The given number of months ending with lastMonth, oldest first. Months without data are zero. */
    public List<MonthlyTotal> monthlyTotals(YearMonth lastMonth, int months) {
        YearMonth first = lastMonth.minusMonths(months - 1);
        Map<YearMonth, MonthlyTotal> found = transactionDao.monthlyTotals(first, lastMonth).stream()
                .collect(Collectors.toMap(MonthlyTotal::month, Function.identity()));
        return IntStream.range(0, months)
                .mapToObj(first::plusMonths)
                .map(month -> found.getOrDefault(month,
                        new MonthlyTotal(month, BigDecimal.ZERO, BigDecimal.ZERO)))
                .toList();
    }
}
