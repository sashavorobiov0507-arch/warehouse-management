package ru.inventory.patterns.strategy;

import ru.inventory.model.Product;

import java.util.List;

/** Strategy: общий интерфейс алгоритма формирования отчёта. */
public interface ReportStrategy {
    String getName();
    List<Product> generate(List<Product> products);
}
