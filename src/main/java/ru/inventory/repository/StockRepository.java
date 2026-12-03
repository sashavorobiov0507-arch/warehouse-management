package ru.inventory.repository;

import ru.inventory.db.DatabaseManager;
import ru.inventory.model.OperationType;
import ru.inventory.model.Product;
import ru.inventory.model.StockOperation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StockRepository {

    private final Connection connection = DatabaseManager.getInstance().getConnection();

    public Product apply(StockOperation operation) {
        boolean previousAutoCommit;
        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось начать транзакцию", e);
        }

        try {
            Product product = findProductForUpdate(operation.productId());
            validateCounterparty(operation);

            int newQuantity;
            if (operation.type() == OperationType.RECEIPT) {
                newQuantity = Math.addExact(product.quantity(), operation.quantity());
            } else {
                if (operation.quantity() > product.quantity()) {
                    throw new IllegalArgumentException(
                            "Недостаточно товара на складе. В наличии: " + product.quantity()
                    );
                }
                newQuantity = product.quantity() - operation.quantity();
            }

            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE products SET quantity = ? WHERE id = ?")) {
                update.setInt(1, newQuantity);
                update.setInt(2, product.id());
                update.executeUpdate();
            }

            String insertSql = """
                INSERT INTO stock_operations
                    (operation_type, product_id, counterparty_id, quantity, unit_price_kopecks)
                VALUES (?, ?, ?, ?, ?)
                """;
            try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                insert.setString(1, operation.type().name());
                insert.setInt(2, operation.productId());
                if (operation.counterpartyId() == null) {
                    insert.setNull(3, java.sql.Types.INTEGER);
                } else {
                    insert.setInt(3, operation.counterpartyId());
                }
                insert.setInt(4, operation.quantity());
                insert.setLong(5, operation.unitPriceKopecks());
                insert.executeUpdate();
            }

            connection.commit();
            return findProductForUpdate(operation.productId());
        } catch (SQLException e) {
            rollbackQuietly();
            throw new IllegalStateException("Не удалось провести складскую операцию", e);
        } catch (RuntimeException e) {
            rollbackQuietly();
            throw e;
        } finally {
            try {
                connection.setAutoCommit(previousAutoCommit);
            } catch (SQLException e) {
                throw new IllegalStateException("Не удалось восстановить режим соединения", e);
            }
        }
    }

    private Product findProductForUpdate(int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM products WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Товар с ID " + id + " не найден");
                }
                return ProductRepository.map(result);
            }
        }
    }

    private void validateCounterparty(StockOperation operation) throws SQLException {
        if (operation.type() == OperationType.WRITE_OFF) {
            if (operation.counterpartyId() != null) {
                throw new IllegalArgumentException("Для списания контрагент не требуется");
            }
            return;
        }

        if (operation.counterpartyId() == null) {
            throw new IllegalArgumentException("Не выбран контрагент");
        }

        String requiredType = operation.type() == OperationType.RECEIPT
                ? "SUPPLIER" : "CUSTOMER";
        String sql = "SELECT type FROM counterparties WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, operation.counterpartyId());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Контрагент не найден");
                }
                if (!requiredType.equals(result.getString("type"))) {
                    throw new IllegalArgumentException("Выбран контрагент неправильного типа");
                }
            }
        }
    }

    private void rollbackQuietly() {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // Первоначальная ошибка важнее ошибки отката.
        }
    }
}
