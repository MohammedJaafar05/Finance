package com.financemanager.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Spending limit for one category in one month. */
public record Budget(long id, Category category, YearMonth month, BigDecimal amount) {
}
