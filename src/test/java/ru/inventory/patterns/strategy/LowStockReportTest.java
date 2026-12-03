package ru.inventory.patterns.strategy;

import org.junit.jupiter.api.Test;
import ru.inventory.model.Product;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LowStockReportTest {

    @Test
    void returnsProductsAtOrBelowMinimum() {
        Product low = new Product(1, "MON-01", "Монитор", 100000, 150000, 2, 5);
        Product normal = new Product(2, "KEY-01", "Клавиатура", 20000, 35000, 10, 3);

        List<Product> result = new LowStockReport().generate(List.of(low, normal));

        assertEquals(1, result.size());
        assertEquals("MON-01", result.get(0).sku());
    }
}
