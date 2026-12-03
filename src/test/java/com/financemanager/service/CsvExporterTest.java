package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.financemanager.model.Account;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Transaction;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvExporterTest {

    private static final String HEADER = "Date,Type,Category,Account,Note,Amount\r\n";

    private static Transaction transaction(CategoryType type, String amount, String note) {
        return new Transaction(1, new Account(1, "Cash", BigDecimal.ZERO), new Category(1, "Food", type),
                new BigDecimal(amount), LocalDate.of(2026, 1, 5), note);
    }

    @Test
    void writesSignedAmountsInTheGivenOrder() {
        assertEquals(HEADER
                        + "2026-01-05,Expense,\"Food\",\"Cash\",\"lunch\",-1234.500\r\n"
                        + "2026-01-05,Income,\"Food\",\"Cash\",\"\",2.000\r\n",
                CsvExporter.toCsv(List.of(
                        transaction(CategoryType.EXPENSE, "1234.500", "lunch"),
                        transaction(CategoryType.INCOME, "2.000", ""))));
    }

    @Test
    void escapesQuotesCommasAndLineBreaks() {
        assertEquals(HEADER + "2026-01-05,Expense,\"Food\",\"Cash\",\"a, \"\"b\"\"\nc\",-1.000\r\n",
                CsvExporter.toCsv(List.of(transaction(CategoryType.EXPENSE, "1.000", "a, \"b\"\nc"))));
    }

    @Test
    void neutralisesFormulas() {
        for (String start : List.of("=", "+", "-", "@", "\t")) {
            assertEquals(HEADER + "2026-01-05,Expense,\"Food\",\"Cash\",\"'" + start + "1\",-1.000\r\n",
                    CsvExporter.toCsv(List.of(transaction(CategoryType.EXPENSE, "1.000", start + "1"))));
        }
    }

    @Test
    void writesUtf8WithBom(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("out.csv");
        Transaction arabic = transaction(CategoryType.EXPENSE, "1.000", "قهوة");
        CsvExporter.export(List.of(arabic), file);
        assertEquals("﻿" + CsvExporter.toCsv(List.of(arabic)), Files.readString(file));
    }

    @Test
    void reportsUnwritableFile(@TempDir Path dir) {
        assertThrows(UncheckedIOException.class, () -> CsvExporter.export(List.of(), dir)); // a folder, not a file
    }
}
