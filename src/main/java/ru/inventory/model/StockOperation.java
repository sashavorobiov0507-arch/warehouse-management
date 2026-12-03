package ru.inventory.model;

public record StockOperation(
        OperationType type,
        int productId,
        int quantity,
        Integer counterpartyId,
        long unitPriceKopecks
) {
    public StockOperation {
        if (type == null) {
            throw new IllegalArgumentException("Не указан тип операции");
        }
        if (productId <= 0) {
            throw new IllegalArgumentException("Некорректный ID товара");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }
        if (unitPriceKopecks < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
    }
}
