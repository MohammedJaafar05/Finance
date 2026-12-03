package com.financemanager.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The amount is always positive; the category type says whether it is income or expense. */
public record Transaction(long id, Account account, Category category,
                          BigDecimal amount, LocalDate date, String note) {

    /** Negative for expenses. */
    public BigDecimal signedAmount() {
        return category.type() == CategoryType.INCOME ? amount : amount.negate();
    }
}
