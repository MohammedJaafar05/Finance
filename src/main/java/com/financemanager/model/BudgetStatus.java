package com.financemanager.model;

import java.math.BigDecimal;

/** A budget compared with what was actually spent. */
public record BudgetStatus(Budget budget, BigDecimal spent) {

    public boolean isOverBudget() {
        return spent.compareTo(budget.amount()) > 0;
    }

    /** Negative when over budget. */
    public BigDecimal remaining() {
        return budget.amount().subtract(spent);
    }

    /** 1.0 means fully spent. A double is fine here: it only sizes a progress bar. */
    public double progress() {
        return spent.doubleValue() / budget.amount().doubleValue();
    }
}
