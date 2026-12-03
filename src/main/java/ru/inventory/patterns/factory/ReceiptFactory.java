package ru.inventory.patterns.factory;

import ru.inventory.model.OperationType;
import ru.inventory.model.StockOperation;

public class ReceiptFactory extends OperationFactory {
    @Override
    public StockOperation create(int productId, int quantity, Integer counterpartyId,
                                 long unitPriceKopecks) {
        if (counterpartyId == null) {
            throw new IllegalArgumentException("Для прихода нужно выбрать поставщика");
        }
        return new StockOperation(OperationType.RECEIPT, productId, quantity,
                counterpartyId, unitPriceKopecks);
    }
}
