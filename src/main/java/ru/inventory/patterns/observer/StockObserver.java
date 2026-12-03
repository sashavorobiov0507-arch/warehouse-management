package ru.inventory.patterns.observer;

import ru.inventory.model.Product;

/** Observer: подписчик, получающий уведомление о низком остатке. */
public interface StockObserver {
    void onLowStock(Product product);
}
