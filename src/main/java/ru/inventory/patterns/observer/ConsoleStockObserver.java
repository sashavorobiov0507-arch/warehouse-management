package ru.inventory.patterns.observer;

import ru.inventory.model.Product;

public class ConsoleStockObserver implements StockObserver {
    @Override
    public void onLowStock(Product product) {
        System.out.printf("ВНИМАНИЕ: товар «%s» (%s). Остаток: %d, минимум: %d.%n",
                product.name(), product.sku(), product.quantity(), product.minQuantity());
    }
}
