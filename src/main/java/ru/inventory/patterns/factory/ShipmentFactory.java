package ru.inventory.patterns.factory;

import ru.inventory.model.OperationType;
import ru.inventory.model.StockOperation;

public class ShipmentFactory extends OperationFactory {
    @Override
    public StockOperation create(int productId, int quantity, Integer counterpartyId,
                                 long unitPriceKopecks) {
        if (counterpartyId == null) {
            throw new IllegalArgumentException("Для расхода нужно выбрать покупателя");
        }
        return new StockOperation(OperationType.SHIPMENT, productId, quantity,
                counterpartyId, unitPriceKopecks);
    }
}
