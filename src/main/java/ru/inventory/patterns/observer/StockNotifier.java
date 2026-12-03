package ru.inventory.patterns.observer;

import ru.inventory.model.Product;

import java.util.ArrayList;
import java.util.List;

/** Издатель Observer: уведомляет всех зарегистрированных подписчиков. */
public class StockNotifier {
    private final List<StockObserver> observers = new ArrayList<>();

    public void subscribe(StockObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Наблюдатель не может быть null");
        }
        observers.add(observer);
    }

    public void notifyLowStock(Product product) {
        for (StockObserver observer : observers) {
            observer.onLowStock(product);
        }
    }
}
