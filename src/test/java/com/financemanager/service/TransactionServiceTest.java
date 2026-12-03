package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.financemanager.model.Account;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Transaction;
import com.financemanager.model.TransactionFilter;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransactionServiceTest extends ServiceTestBase {

    private static final LocalDate DAY = LocalDate.parse("2026-01-15");

    @Test
    void savesAndEdits() {
        Account cash = account("Cash", "0.000");
        Account bank = account("Bank", "0.000");
        Transaction saved = add(cash, food(), "1.5", "2026-01-15");

        transactions.save(new Transaction(saved.id(), bank, salary(), money("2.250"), DAY.plusDays(1), " bonus "));

        assertEquals(
                List.of(new Transaction(saved.id(), bank, salary(), money("2.250"), DAY.plusDays(1), "bonus")),
                transactions.find(TransactionFilter.ALL));
    }

    @Test
    void filtersByEachCriterionAndCombined() {
        Account cash = account("Cash", "0");
        Account bank = account("Bank", "0");
        long jan = add(cash, food(), "1", "2026-01-31").id();
        long feb = add(bank, food(), "2", "2026-02-01").id();
        long pay = add(bank, salary(), "3", "2026-02-28").id();

        assertFinds(TransactionFilter.ALL, pay, feb, jan); // newest first
        assertFinds(filter("2026-02-01", null, null, null, null), pay, feb);
        assertFinds(filter(null, "2026-01-31", null, null, null), jan);
        assertFinds(filter("2026-02-01", "2026-02-01", null, null, null), feb); // both ends inclusive
        assertFinds(filter(null, null, cash.id(), null, null), jan);
        assertFinds(filter(null, null, null, food().id(), null), feb, jan);
        assertFinds(filter(null, null, null, null, CategoryType.INCOME), pay);
        assertFinds(filter("2026-02-01", "2026-12-31", bank.id(), food().id(), CategoryType.EXPENSE), feb);
    }

    @Test
    void rejectsReversedDateRange() {
        assertThrows(ValidationException.class,
                () -> transactions.find(filter("2026-02-01", "2026-01-01", null, null, null)));
    }

    @Test
    void rejectsInvalidTransactions() {
        Account cash = account("Cash", "0");
        assertInvalid(new Transaction(0, null, food(), money("1"), DAY, ""));
        assertInvalid(new Transaction(0, cash, null, money("1"), DAY, ""));
        assertInvalid(new Transaction(0, cash, food(), null, DAY, ""));
        assertInvalid(new Transaction(0, cash, food(), money("0"), DAY, ""));
        assertInvalid(new Transaction(0, cash, food(), money("-1"), DAY, ""));
        assertInvalid(new Transaction(0, cash, food(), money("1.2345"), DAY, ""));
        assertInvalid(new Transaction(0, cash, food(), money("1000000000.001"), DAY, ""));
        assertInvalid(new Transaction(0, cash, food(), money("1"), null, ""));
        assertInvalid(new Transaction(0, cash, food(), money("1"), LocalDate.of(10000, 1, 1), ""));
        assertInvalid(new Transaction(0, cash, food(), money("1"), DAY, "x".repeat(256)));
        assertEquals(List.of(), transactions.find(TransactionFilter.ALL));
    }

    @Test
    void textIsStoredLiterally() {
        String injection = "'); DROP TABLE transactions; --";
        transactions.save(new Transaction(0, account("Cash", "0"), food(), money("1"), DAY, injection));
        assertEquals(injection, transactions.find(TransactionFilter.ALL).get(0).note());
    }

    private void assertInvalid(Transaction transaction) {
        assertThrows(ValidationException.class, () -> transactions.save(transaction));
    }

    private void assertFinds(TransactionFilter filter, Long... ids) {
        assertEquals(List.of(ids), transactions.find(filter).stream().map(Transaction::id).toList());
    }

    private static TransactionFilter filter(String from, String to, Long accountId, Long categoryId,
                                            CategoryType type) {
        return new TransactionFilter(from == null ? null : LocalDate.parse(from),
                to == null ? null : LocalDate.parse(to), accountId, categoryId, type);
    }
}
