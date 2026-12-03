package com.financemanager.dao;

import com.financemanager.model.Account;
import com.financemanager.model.AccountBalance;
import com.financemanager.model.Money;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SqliteAccountDao implements AccountDao {

    private final Jdbc jdbc;

    public SqliteAccountDao(Connection connection) {
        this.jdbc = new Jdbc(connection);
    }

    @Override
    public List<Account> findAll() {
        return jdbc.query("SELECT id, name, initial_balance_minor FROM accounts ORDER BY name",
                SqliteAccountDao::mapAccount);
    }

    @Override
    public List<AccountBalance> findAllWithBalances() {
        // LEFT JOIN keeps accounts that have no transactions yet; their SUM is NULL, hence COALESCE
        String sql = """
                SELECT a.id, a.name, a.initial_balance_minor,
                       a.initial_balance_minor + COALESCE(SUM(
                           CASE c.type WHEN 'INCOME' THEN t.amount_minor ELSE -t.amount_minor END
                       ), 0) AS balance_minor
                FROM accounts a
                LEFT JOIN transactions t ON t.account_id = a.id
                LEFT JOIN categories c ON c.id = t.category_id
                GROUP BY a.id
                ORDER BY a.name
                """;
        return jdbc.query(sql, rs ->
                new AccountBalance(mapAccount(rs), Money.fromMinor(rs.getLong("balance_minor"))));
    }

    @Override
    public Account insert(Account account) {
        long id = jdbc.insert("INSERT INTO accounts (name, initial_balance_minor) VALUES (?, ?)",
                account.name(), Money.toMinor(account.initialBalance()));
        return new Account(id, account.name(), account.initialBalance());
    }

    @Override
    public void update(Account account) {
        jdbc.update("UPDATE accounts SET name = ?, initial_balance_minor = ? WHERE id = ?",
                account.name(), Money.toMinor(account.initialBalance()), account.id());
    }

    @Override
    public void delete(long id) {
        jdbc.update("DELETE FROM accounts WHERE id = ?", id);
    }

    @Override
    public boolean hasTransactions(long id) {
        return !jdbc.query("SELECT 1 FROM transactions WHERE account_id = ? LIMIT 1", rs -> true, id).isEmpty();
    }

    private static Account mapAccount(ResultSet rs) throws SQLException {
        return new Account(rs.getLong("id"), rs.getString("name"),
                Money.fromMinor(rs.getLong("initial_balance_minor")));
    }
}
