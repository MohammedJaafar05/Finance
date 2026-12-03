package com.financemanager.service;

import java.math.BigDecimal;

/** Turns text typed by the user into an amount. Limits such as "greater than zero" are checked by the services. */
public final class AmountParser {

    private AmountParser() {
    }

    public static BigDecimal parse(String text) {
        String trimmed = text == null ? "" : text.strip();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Please enter an amount.");
        }
        // Stricter than new BigDecimal(text), which also accepts "1e9". Commas are rejected because
        // 1,500 means different amounts in different countries.
        if (!trimmed.matches("[+-]?([0-9]+([.][0-9]*)?|[.][0-9]+)")) {
            throw new ValidationException("Please enter the amount as a number, for example 12.500.");
        }
        return new BigDecimal(trimmed);
    }
}
