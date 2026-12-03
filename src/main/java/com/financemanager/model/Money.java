package com.financemanager.model;

import java.math.BigDecimal;
import java.util.Locale;

/** The only place that knows how money maps to the database: whole thousandths of a unit. */
public final class Money {

    public static final int SCALE = 3;

    private Money() {
    }

    /** 12.345 becomes 12345. Throws ArithmeticException rather than silently rounding. */
    public static long toMinor(BigDecimal amount) {
        return amount.movePointRight(SCALE).longValueExact();
    }

    /** 12345 becomes 12.345. */
    public static BigDecimal fromMinor(long minor) {
        return BigDecimal.valueOf(minor, SCALE);
    }

    /** 1234.5 becomes 1,234.500, the same on every computer regardless of its locale. */
    public static String format(BigDecimal amount) {
        return String.format(Locale.ROOT, "%,." + SCALE + "f", amount);
    }
}
