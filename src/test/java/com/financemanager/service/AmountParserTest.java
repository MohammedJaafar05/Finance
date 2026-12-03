package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class AmountParserTest {

    @Test
    void parsesPlainNumbers() {
        assertEquals(new BigDecimal("12.345"), AmountParser.parse(" 12.345 "));
        assertEquals(new BigDecimal("-0.5"), AmountParser.parse("-.5"));
        assertEquals(0, new BigDecimal("7").compareTo(AmountParser.parse("7.")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  ", "abc", "1,500", "1e9", "1.2.3", "-", "."})
    void rejectsAnythingElse(String text) {
        assertThrows(ValidationException.class, () -> AmountParser.parse(text));
    }
}
