package com.financemanager.dao;

import com.financemanager.model.Account;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Money;
import com.financemanager.model.MonthlyTotal;
import com.financemanager.model.Transaction;
import com.financemanager.model.TransactionFilter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SqliteTransactionDao implements TransactionDao {

    private final Jdbc jdbc;

    public SqliteTransactionDao(Connection connection) {
        this.jdbc = new Jdbc(connection);
    }

    @Override
    public List<Transaction> find(TransactionFilter filter) {
        // One fixed query for every filter combination: a null parameter switches its condition off,
        // so there is no need to build SQL strings. ?1 can be used twice but is bound once.
        String sql = """
                SELECT t.id, t.amount_minor, t.date, t.note,
                       a.id AS account_id, a.name AS account_name, a.initial_balance_minor,
                       c.id AS category_id, c.name AS category_name, c.type
                FROM transactions t
                JOIN accounts a ON a.id = t.account_id
                JOIN categories c ON c.id = t.category_id
                WHERE (?1 IS NULL OR t.date >= ?1)
                  AND (?2 IS NULL OR t.date <= ?2)
                  AND (?3 IS NULL OR t.account_id = ?3)
                  AND (?4 IS NULL OR t.category_id = ?4)
                  AND (?5 IS NULL OR c.type = ?5)
                ORDER BY t.date DESC, t.id DESC
                """;
        return jdbc.query(sql, SqliteTransactionDao::mapTransaction,
                toText(filter.from()), toText(filter.to()), filter.accountId(), filter.categoryId(),
                filter.type() == null ? null : filter.type().name());
    }

    @Override
    public Transaction insert(Transaction t) {
        long id = jdbc.insert("""
                INSERT INTO transactions (account_id, category_id, amount_minor, date, note)
                VALUES (?, ?, ?, ?, ?)
                """, t.account().id(), t.category().id(), Money.toMinor(t.amount()), t.date().toString(), t.note());
        return new Transaction(id, t.account(), t.category(), t.amount(), t.date(), t.note());
    }

    @Override
    public void update(Transaction t) {
        jdbc.update("""
                UPDATE transactions SET account_id = ?, category_id = ?, amount_minor = ?, date = ?, note = ?
                WHERE id = ?
                """, t.account().id(), t.category().id(), Money.toMinor(t.amount()), t.date().toString(), t.note(),
                t.id());
    }

    @Override
    public void delete(long id) {
        jdbc.update("DELETE FROM transactions WHERE id = ?", id);
    }

    @Override
    public Map<Category, BigDecimal> spendingByCategory(YearMonth month) {
        String sql = """
                SELECT c.id, c.name, c.type, SUM(t.amount_minor) AS total
                FROM transactions t
                JOIN categories c ON c.id = t.category_id
                WHERE c.type = 'EXPENSE' AND t.date BETWEEN ? AND ?
                GROUP BY c.id
                ORDER BY total DESC
                """;
        Map<Category, BigDecimal> result = new LinkedHashMap<>(); // keeps the SQL order
        jdbc.query(sql, rs -> result.put(
                        new Category(rs.getLong("id"), rs.getString("name"), CategoryType.valueOf(rs.getString("type"))),
                        Money.fromMinor(rs.getLong("total"))),
                month.atDay(1).toString(), month.atEndOfMonth().toString());
        return result;
    }

    @Override
    public List<MonthlyTotal> monthlyTotals(YearMonth from, YearMonth to) {
        String sql = """
                SELECT substr(t.date, 1, 7) AS month,
                       SUM(CASE c.type WHEN 'INCOME'  THEN t.amount_minor ELSE 0 END) AS income,
                       SUM(CASE c.type WHEN 'EXPENSE' THEN t.amount_minor ELSE 0 END) AS expense
                FROM transactions t
                JOIN categories c ON c.id = t.category_id
                WHERE t.date BETWEEN ? AND ?
                GROUP BY month
                ORDER BY month
                """;
        return jdbc.query(sql, rs -> new MonthlyTotal(
                        YearMonth.parse(rs.getString("month")),
                        Money.fromMinor(rs.getLong("income")),
                        Money.fromMinor(rs.getLong("expense"))),
                from.atDay(1).toString(), to.atEndOfMonth().toString());
    }

    private static String toText(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private static Transaction mapTransaction(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getLong("id"),
                new Account(rs.getLong("account_id"), rs.getString("account_name"),
                        Money.fromMinor(rs.getLong("initial_balance_minor"))),
                new Category(rs.getLong("category_id"), rs.getString("category_name"),
                        CategoryType.valueOf(rs.getString("type"))),
                Money.fromMinor(rs.getLong("amount_minor")),
                LocalDate.parse(rs.getString("date")),
                rs.getString("note"));
    }
}
