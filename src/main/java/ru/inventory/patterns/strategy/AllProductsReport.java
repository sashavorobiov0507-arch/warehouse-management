package ru.inventory.patterns.strategy;

import ru.inventory.model.Product;

import java.util.List;

public class AllProductsReport implements ReportStrategy {
    @Override
    public String getName() {
        return "Остатки по всем товарам";
    }

    @Override
    public List<Product> generate(List<Product> products) {
        return List.copyOf(products);
    }
}
