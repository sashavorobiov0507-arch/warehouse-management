package ru.inventory.model;

public record Counterparty(
        int id,
        String name,
        CounterpartyType type,
        String phone
) {
}
