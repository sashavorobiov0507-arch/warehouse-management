package ru.inventory.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Singleton: единая точка подключения к локальной базе SQLite. */
public final class DatabaseManager implements AutoCloseable {

    private final Connection connection;

    private static class Holder {
        private static final DatabaseManager INSTANCE = new DatabaseManager();
    }

    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:warehouse.db");
            initializeSchema();
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось открыть базу данных warehouse.db", e);
        }
    }

    public static DatabaseManager getInstance() {
        return Holder.INSTANCE;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    sku TEXT NOT NULL UNIQUE,
                    name TEXT NOT NULL,
                    purchase_price_kopecks INTEGER NOT NULL CHECK (purchase_price_kopecks >= 0),
                    sale_price_kopecks INTEGER NOT NULL CHECK (sale_price_kopecks >= 0),
                    quantity INTEGER NOT NULL DEFAULT 0 CHECK (quantity >= 0),
                    min_quantity INTEGER NOT NULL DEFAULT 0 CHECK (min_quantity >= 0)
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS counterparties (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL CHECK (type IN ('SUPPLIER', 'CUSTOMER')),
                    phone TEXT
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS stock_operations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    operation_type TEXT NOT NULL,
                    product_id INTEGER NOT NULL,
                    counterparty_id INTEGER,
                    quantity INTEGER NOT NULL CHECK (quantity > 0),
                    unit_price_kopecks INTEGER NOT NULL CHECK (unit_price_kopecks >= 0),
                    created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (product_id) REFERENCES products(id),
                    FOREIGN KEY (counterparty_id) REFERENCES counterparties(id)
                )
                """);
        }
    }

    @Override
    public void close() {
        try {
            if (!connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка закрытия базы данных", e);
        }
    }
}
