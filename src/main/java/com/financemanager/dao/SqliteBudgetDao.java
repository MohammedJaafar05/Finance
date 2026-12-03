package com.financemanager.dao;

import com.financemanager.model.Budget;
import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import com.financemanager.model.Money;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.YearMonth;
import java.util.List;

public class SqliteBudgetDao implements BudgetDao {

    private final Jdbc jdbc;

    public SqliteBudgetDao(Connection connection) {
        this.jdbc = new Jdbc(connection);
    }

    @Override
    public List<Budget> findByMonth(YearMonth month) {
        String sql = """
                SELECT b.id, b.month, b.amount_minor, c.id AS category_id, c.name, c.type
                FROM budgets b
                JOIN categories c ON c.id = b.category_id
                WHERE b.month = ?
                ORDER BY c.name
                """;
        return jdbc.query(sql, rs -> new Budget(
                rs.getLong("id"),
                new Category(rs.getLong("category_id"), rs.getString("name"),
                        CategoryType.valueOf(rs.getString("type"))),
                YearMonth.parse(rs.getString("month")),
                Money.fromMinor(rs.getLong("amount_minor"))), month.toString());
    }

    @Override
    public void save(Category category, YearMonth month, BigDecimal amount) {
        String sql = """
                INSERT INTO budgets (category_id, month, amount_minor) VALUES (?, ?, ?)
                ON CONFLICT (category_id, month) DO UPDATE SET amount_minor = excluded.amount_minor
                """;
        jdbc.update(sql, category.id(), month.toString(), Money.toMinor(amount));
    }

    @Override
    public void delete(long id) {
        jdbc.update("DELETE FROM budgets WHERE id = ?", id);
    }
}
