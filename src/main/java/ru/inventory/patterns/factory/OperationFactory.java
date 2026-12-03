package ru.inventory.patterns.factory;

import ru.inventory.model.StockOperation;

/** Factory Method: базовый класс для создания складских операций. */
public abstract class OperationFactory {
    public abstract StockOperation create(
            int productId, int quantity, Integer counterpartyId, long unitPriceKopecks);
}
