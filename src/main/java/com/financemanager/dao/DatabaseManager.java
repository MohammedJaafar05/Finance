package com.financemanager.dao;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.sqlite.SQLiteConfig;

/**
 * Opens the database and creates the tables on first run.
 *
 * <p>Holds one connection for the app's lifetime: there is a single user, and an in-memory
 * SQLite database (used in tests) disappears as soon as its connection closes.
 */
public class DatabaseManager implements AutoCloseable {

    private final Connection connection;

    private DatabaseManager(String url) throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true); // SQLite ignores foreign keys by default
        connection = config.createConnection(url);
        try {
            createSchemaIfNew();
        } catch (SQLException | RuntimeException e) {
            connection.close();
            throw e;
        }
    }

    /** Opens the database file, creating it and its parent folder if needed. */
    public static DatabaseManager openFile(Path file) throws SQLException, IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        return new DatabaseManager("jdbc:sqlite:" + file);
    }

    public static DatabaseManager openInMemory() throws SQLException {
        return new DatabaseManager("jdbc:sqlite::memory:");
    }

    /** The shared connection. Callers must not close it. */
    public Connection getConnection() {
        return connection;
    }

    private void createSchemaIfNew() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            if (isInitialised(statement)) {
                return;
            }
            // All or nothing: a failure halfway must not leave a partial schema behind
            connection.setAutoCommit(false);
            // A plain Statement is safe here: the script is fixed and contains no user input
            statement.executeUpdate(readSchema());
            connection.commit();
            connection.setAutoCommit(true);
        }
    }

    private boolean isInitialised(Statement statement) throws SQLException {
        try (ResultSet rs = statement.executeQuery("PRAGMA user_version")) {
            return rs.getInt(1) > 0;
        }
    }

    private String readSchema() {
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/com/financemanager/db/schema.sql")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
