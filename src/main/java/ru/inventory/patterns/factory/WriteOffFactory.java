package ru.inventory.patterns.factory;

import ru.inventory.model.OperationType;
import ru.inventory.model.StockOperation;

public class WriteOffFactory extends OperationFactory {
    @Override
    public StockOperation create(int productId, int quantity, Integer counterpartyId,
                                 long unitPriceKopecks) {
        return new StockOperation(OperationType.WRITE_OFF, productId, quantity,
                null, unitPriceKopecks);
    }
}
