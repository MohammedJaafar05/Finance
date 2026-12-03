package com.financemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.financemanager.model.Account;
import com.financemanager.model.Transaction;
import org.junit.jupiter.api.Test;

class AccountServiceTest extends ServiceTestBase {

    @Test
    void balanceFollowsTransactions() {
        Account cash = account("Cash", "100.500");
        account("Bank", "-20"); // no transactions, overdrawn
        add(cash, salary(), "50.250", "2026-01-01");
        Transaction meal = add(cash, food(), "0.125", "2026-01-02");

        assertEquals(money("-20.000"), accounts.findAllWithBalances().get(0).balance());
        assertEquals(money("150.625"), accounts.findAllWithBalances().get(1).balance());

        transactions.delete(meal);
        assertEquals(money("150.750"), accounts.findAllWithBalances().get(1).balance());
    }

    @Test
    void editsAnAccount() {
        Account cash = account("Cash", "1");
        accounts.save(new Account(cash.id(), "  Wallet ", money("2"))); // also trims the name
        assertEquals(new Account(cash.id(), "Wallet", money("2.000")), accounts.findAll().get(0));
    }

    @Test
    void keepingTheSameNameIsNotADuplicate() {
        Account cash = account("Cash", "1");
        accounts.save(new Account(cash.id(), "cash", money("1")));
        assertEquals("cash", accounts.findAll().get(0).name());
    }

    @Test
    void rejectsInvalidAccounts() {
        account("Cash", "0");
        assertThrows(ValidationException.class, () -> account("CASH", "0"));
        assertThrows(ValidationException.class, () -> account("   ", "0"));
        assertThrows(ValidationException.class, () -> account("x".repeat(51), "0"));
        assertThrows(ValidationException.class, () -> account("Bank", "1.2345"));
        assertThrows(ValidationException.class, () -> accounts.save(new Account(0, "Bank", null)));
    }

    @Test
    void deletesOnlyUnusedAccounts() {
        Account cash = account("Cash", "0");
        Transaction meal = add(cash, food(), "1", "2026-01-01");
        assertThrows(ValidationException.class, () -> accounts.delete(cash));

        transactions.delete(meal);
        accounts.delete(cash);
        assertTrue(accounts.findAll().isEmpty());
    }
}
