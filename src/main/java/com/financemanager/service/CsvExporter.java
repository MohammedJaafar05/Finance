package com.financemanager.service;

import com.financemanager.model.Transaction;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Writes transactions as CSV (RFC 4180). */
public final class CsvExporter {

    private static final String BOM = "﻿"; // tells Excel the file is UTF-8
    private static final String NEW_LINE = "\r\n";

    private CsvExporter() {
    }

    public static void export(List<Transaction> transactions, Path file) {
        try {
            Files.writeString(file, BOM + toCsv(transactions));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String toCsv(List<Transaction> transactions) {
        StringBuilder csv = new StringBuilder("Date,Type,Category,Account,Note,Amount").append(NEW_LINE);
        for (Transaction t : transactions) {
            csv.append(String.join(",",
                    t.date().toString(),
                    t.category().type().toString(),
                    text(t.category().name()),
                    text(t.account().name()),
                    text(t.note()),
                    // No thousands separator, so spreadsheets read it as a number
                    t.signedAmount().toPlainString())).append(NEW_LINE);
        }
        return csv.toString();
    }

    private static String text(String value) {
        // Spreadsheets run text starting with these as a formula ("CSV injection"); ' prevents that
        String safe = value.matches("(?s)[=+\\-@\\t\\r].*") ? "'" + value : value;
        // Quotes allow commas and line breaks inside; a quote itself is doubled
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
