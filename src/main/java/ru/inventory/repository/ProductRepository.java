package ru.inventory.repository;

import ru.inventory.db.DatabaseManager;
import ru.inventory.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductRepository {

    private final Connection connection = DatabaseManager.getInstance().getConnection();

    public Product add(String sku, String name, long purchasePrice, long salePrice, int minQuantity) {
        String sql = """
            INSERT INTO products
                (sku, name, purchase_price_kopecks, sale_price_kopecks, quantity, min_quantity)
            VALUES (?, ?, ?, ?, 0, ?)
            """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sku);
            statement.setString(2, name);
            statement.setLong(3, purchasePrice);
            statement.setLong(4, salePrice);
            statement.setInt(5, minQuantity);
            statement.executeUpdate();
            return findBySku(sku).orElseThrow(
                    () -> new SQLException("Добавленный товар не найден")
            );
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось добавить товар: " + e.getMessage(), e);
        }
    }

    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY name";
        try (Statement statement = connection.createStatement(); ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                products.add(map(result));
            }
            return products;
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось получить список товаров", e);
        }
    }

    private Optional<Product> findBySku(String sku) throws SQLException {
        String sql = "SELECT * FROM products WHERE sku = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sku);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public Optional<Product> findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось найти товар", e);
        }
    }

    public static Product map(ResultSet result) throws SQLException {
        return new Product(
                result.getInt("id"),
                result.getString("sku"),
                result.getString("name"),
                result.getLong("purchase_price_kopecks"),
                result.getLong("sale_price_kopecks"),
                result.getInt("quantity"),
                result.getInt("min_quantity")
        );
    }
}
