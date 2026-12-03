package com.financemanager.model;

import java.math.BigDecimal;

/** The running balance is not a field: it is calculated from the transactions. */
public record Account(long id, String name, BigDecimal initialBalance) {
}
