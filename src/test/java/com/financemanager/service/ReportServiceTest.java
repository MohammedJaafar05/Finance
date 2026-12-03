package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.financemanager.model.Account;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.MonthlyTotal;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportServiceTest extends ServiceTestBase {

    @Test
    void totalBalanceAddsAllAccounts() {
        assertEquals(BigDecimal.ZERO, reports.totalBalance());
        Account cash = account("Cash", "10");
        account("Bank", "-2.500");
        add(cash, food(), "1", "2026-01-01");
        assertEquals(money("6.500"), reports.totalBalance());
    }

    @Test
    void spendingIsGroupedLargestFirst() {
        Account cash = account("Cash", "0");
        Category bills = category("Bills", CategoryType.EXPENSE);
        add(cash, food(), "1", "2026-01-01");
        add(cash, food(), "2", "2026-01-31");
        add(cash, bills, "5", "2026-01-10");
        add(cash, salary(), "100", "2026-01-10");
        add(cash, food(), "50", "2026-02-01");

        var spending = reports.spendingByCategory(YearMonth.of(2026, 1));
        assertEquals(List.of(bills, food()), List.copyOf(spending.keySet()));
        assertEquals(money("3.000"), spending.get(food()));
    }

    @Test
    void monthlyTotalsFillGapsAndCrossYears() {
        Account cash = account("Cash", "0");
        add(cash, salary(), "9", "2025-10-31"); // just outside the range
        add(cash, salary(), "100", "2025-11-01");
        add(cash, food(), "30", "2026-01-31");

        BigDecimal zero = BigDecimal.ZERO;
        assertEquals(List.of(
                new MonthlyTotal(YearMonth.of(2025, 11), money("100.000"), money("0.000")),
                new MonthlyTotal(YearMonth.of(2025, 12), zero, zero),
                new MonthlyTotal(YearMonth.of(2026, 1), money("0.000"), money("30.000"))),
                reports.monthlyTotals(YearMonth.of(2026, 1), 3));
    }
}
