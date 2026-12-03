package com.financemanager.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseManagerTest {

    @Test
    void reopeningKeepsDataAndDoesNotSeedTwice(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("new-folder").resolve("test.db");
        int seeded;
        try (DatabaseManager db = DatabaseManager.openFile(file)) {
            seeded = count(db, "categories");
            assertTrue(seeded > 0);
            execute(db, "INSERT INTO accounts (name) VALUES ('Cash')");
        }
        try (DatabaseManager db = DatabaseManager.openFile(file)) {
            assertEquals(seeded, count(db, "categories"));
            assertEquals(1, count(db, "accounts"));
        }
    }

    @Test
    void blocksDeletingUsedAccountsAndCategories() throws Exception {
        try (DatabaseManager db = DatabaseManager.openInMemory()) {
            execute(db, "INSERT INTO accounts (id, name) VALUES (1, 'Cash')");
            execute(db, "INSERT INTO transactions (account_id, category_id, amount_minor, date) "
                    + "VALUES (1, 1, 500, '2026-01-15')");
            assertThrows(SQLException.class, () -> execute(db, "DELETE FROM accounts WHERE id = 1"));
            assertThrows(SQLException.class, () -> execute(db, "DELETE FROM categories WHERE id = 1"));
        }
    }

    @Test
    void deletingUnusedCategoryRemovesItsBudgets() throws Exception {
        try (DatabaseManager db = DatabaseManager.openInMemory()) {
            execute(db, "INSERT INTO budgets (category_id, month, amount_minor) VALUES (1, '2026-01', 500)");
            execute(db, "DELETE FROM categories WHERE id = 1");
            assertEquals(0, count(db, "budgets"));
        }
    }

    @Test
    void rejectsBadRows() throws Exception {
        try (DatabaseManager db = DatabaseManager.openInMemory()) {
            execute(db, "INSERT INTO accounts (id, name) VALUES (1, 'Cash')");
            assertThrows(SQLException.class, () -> execute(db, "INSERT INTO accounts (name) VALUES ('CASH')"));
            assertThrows(SQLException.class, () -> execute(db,
                    "INSERT INTO categories (name, type) VALUES ('Gift', 'WRONG')"));
            assertThrows(SQLException.class, () -> execute(db,
                    "INSERT INTO transactions (account_id, category_id, amount_minor, date) "
                            + "VALUES (1, 1, 0, '2026-01-15')"));
        }
    }

    // Fixed test SQL only; the DAOs use PreparedStatement
    private static void execute(DatabaseManager db, String sql) throws SQLException {
        try (Statement statement = db.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private static int count(DatabaseManager db, String table) throws SQLException {
        try (Statement statement = db.getConnection().createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.getInt(1);
        }
    }
}
