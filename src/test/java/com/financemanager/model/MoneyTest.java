package com.financemanager.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void convertsBothWays() {
        assertEquals(12345, Money.toMinor(new BigDecimal("12.345")));
        assertEquals(5000, Money.toMinor(new BigDecimal("5")));
        assertEquals(new BigDecimal("-0.050"), Money.fromMinor(-50));
    }

    @Test
    void formatsWithThousandsSeparator() {
        assertEquals("-1,234.500", Money.format(new BigDecimal("-1234.5")));
    }

    @Test
    void refusesToRound() {
        assertThrows(ArithmeticException.class, () -> Money.toMinor(new BigDecimal("1.2345")));
    }
}
