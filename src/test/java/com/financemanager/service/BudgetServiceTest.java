package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.financemanager.model.Account;
import com.financemanager.model.BudgetStatus;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class BudgetServiceTest extends ServiceTestBase {

    private static final YearMonth JAN = YearMonth.of(2026, 1);

    @Test
    void comparesBudgetWithSpendingOfThatMonthOnly() {
        Account cash = account("Cash", "0");
        budgets.save(food(), JAN, money("10"));
        add(cash, food(), "10", "2026-01-31");
        add(cash, food(), "99", "2026-02-01");
        add(cash, salary(), "99", "2026-01-15");

        BudgetStatus exact = budgets.findStatuses(JAN).get(0);
        assertEquals(money("10.000"), exact.spent());
        assertEquals(1.0, exact.progress());
        assertFalse(exact.isOverBudget()); // spending exactly the limit is still fine

        add(cash, food(), "0.001", "2026-01-01");
        BudgetStatus over = budgets.findStatuses(JAN).get(0);
        assertTrue(over.isOverBudget());
        assertEquals(money("-0.001"), over.remaining());
    }

    @Test
    void savingAgainChangesTheAmount() {
        budgets.save(food(), JAN, money("10"));
        budgets.save(food(), JAN, money("20"));
        assertEquals(1, budgets.findStatuses(JAN).size());
        assertEquals(money("20.000"), budgets.findStatuses(JAN).get(0).remaining());
    }

    @Test
    void deletes() {
        budgets.save(food(), JAN, money("10"));
        budgets.delete(budgets.findStatuses(JAN).get(0).budget());
        assertTrue(budgets.findStatuses(JAN).isEmpty());
    }

    @Test
    void rejectsInvalidBudgets() {
        assertThrows(ValidationException.class, () -> budgets.save(salary(), JAN, money("10")));
        assertThrows(ValidationException.class, () -> budgets.save(food(), JAN, money("0")));
        assertThrows(ValidationException.class, () -> budgets.save(null, JAN, money("10")));
        assertThrows(ValidationException.class, () -> budgets.save(food(), null, money("10")));
    }
}
