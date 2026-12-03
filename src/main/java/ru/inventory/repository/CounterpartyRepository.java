package ru.inventory.repository;

import ru.inventory.db.DatabaseManager;
import ru.inventory.model.Counterparty;
import ru.inventory.model.CounterpartyType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CounterpartyRepository {

    private final Connection connection = DatabaseManager.getInstance().getConnection();

    public void add(String name, CounterpartyType type, String phone) {
        String sql = "INSERT INTO counterparties (name, type, phone) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, type.name());
            statement.setString(3, phone);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось добавить контрагента", e);
        }
    }

    public List<Counterparty> findAll(CounterpartyType type) {
        List<Counterparty> counterparties = new ArrayList<>();
        String sql = "SELECT id, name, type, phone FROM counterparties WHERE type = ? ORDER BY name";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type.name());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    counterparties.add(new Counterparty(
                            result.getInt("id"),
                            result.getString("name"),
                            CounterpartyType.valueOf(result.getString("type")),
                            result.getString("phone")
                    ));
                }
            }
            return counterparties;
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось получить список контрагентов", e);
        }
    }
}
