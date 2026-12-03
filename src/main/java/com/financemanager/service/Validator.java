package com.financemanager.service;

import com.financemanager.model.Money;
import java.math.BigDecimal;

/** Input checks shared by the services. */
final class Validator {

    private static final int MAX_NAME_LENGTH = 50;
    // Keeps the database's 64-bit sums far from overflowing
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000000");

    private Validator() {
    }

    /** Returns the trimmed name. */
    static String name(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Please enter a name.");
        }
        String trimmed = name.strip();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("The name can be at most " + MAX_NAME_LENGTH + " characters.");
        }
        return trimmed;
    }

    static void positiveAmount(BigDecimal amount) {
        amount(amount);
        if (amount.signum() <= 0) {
            throw new ValidationException("The amount must be greater than zero.");
        }
    }

    /** May be zero or negative, e.g. the initial balance of an overdrawn account. */
    static void amount(BigDecimal amount) {
        if (amount == null) {
            throw new ValidationException("Please enter an amount.");
        }
        if (amount.abs().compareTo(MAX_AMOUNT) > 0) {
            throw new ValidationException("The amount is too large.");
        }
        // stripTrailingZeros so that 1.5000 is accepted
        if (amount.stripTrailingZeros().scale() > Money.SCALE) {
            throw new ValidationException("The amount can have at most " + Money.SCALE + " decimal places.");
        }
    }

    static void required(Object value, String message) {
        if (value == null) {
            throw new ValidationException(message);
        }
    }
}
