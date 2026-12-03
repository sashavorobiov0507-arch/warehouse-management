package ru.inventory.patterns.strategy;

import ru.inventory.model.Product;

import java.util.List;

public class LowStockReport implements ReportStrategy {
    @Override
    public String getName() {
        return "Товары с низким остатком";
    }

    @Override
    public List<Product> generate(List<Product> products) {
        return products.stream()
                .filter(product -> product.quantity() <= product.minQuantity())
                .toList();
    }
}
