package com.financemanager.dao;

import com.financemanager.model.Category;
import com.financemanager.model.CategoryType;
import java.sql.Connection;
import java.util.List;

public class SqliteCategoryDao implements CategoryDao {

    private final Jdbc jdbc;

    public SqliteCategoryDao(Connection connection) {
        this.jdbc = new Jdbc(connection);
    }

    @Override
    public List<Category> findAll() {
        return jdbc.query("SELECT id, name, type FROM categories ORDER BY type, name", rs ->
                new Category(rs.getLong("id"), rs.getString("name"), CategoryType.valueOf(rs.getString("type"))));
    }

    @Override
    public Category insert(Category category) {
        long id = jdbc.insert("INSERT INTO categories (name, type) VALUES (?, ?)",
                category.name(), category.type().name());
        return new Category(id, category.name(), category.type());
    }

    @Override
    public void rename(long id, String name) {
        jdbc.update("UPDATE categories SET name = ? WHERE id = ?", name, id);
    }

    @Override
    public void delete(long id) {
        jdbc.update("DELETE FROM categories WHERE id = ?", id);
    }

    @Override
    public boolean hasTransactions(long id) {
        return !jdbc.query("SELECT 1 FROM transactions WHERE category_id = ? LIMIT 1", rs -> true, id).isEmpty();
    }
}
