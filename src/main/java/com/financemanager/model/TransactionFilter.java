package com.financemanager.model;

import java.time.LocalDate;

/** Search criteria; a null field means "any". Both dates are inclusive. */
public record TransactionFilter(LocalDate from, LocalDate to, Long accountId,
                                Long categoryId, CategoryType type) {

    public static final TransactionFilter ALL = new TransactionFilter(null, null, null, null, null);
}
