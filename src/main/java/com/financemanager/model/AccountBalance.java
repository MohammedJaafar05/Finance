package com.financemanager.model;

import java.math.BigDecimal;

/** An account with its current running balance. */
public record AccountBalance(Account account, BigDecimal balance) {
}
