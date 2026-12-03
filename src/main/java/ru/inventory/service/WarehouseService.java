package ru.inventory.service;

import ru.inventory.model.*;
import ru.inventory.repository.CounterpartyRepository;
import ru.inventory.repository.ProductRepository;
import ru.inventory.repository.StockRepository;
import ru.inventory.patterns.factory.OperationFactory;
import ru.inventory.patterns.factory.ReceiptFactory;
import ru.inventory.patterns.factory.ShipmentFactory;
import ru.inventory.patterns.factory.WriteOffFactory;
import ru.inventory.patterns.observer.StockNotifier;
import ru.inventory.patterns.observer.StockObserver;
import ru.inventory.patterns.strategy.ReportStrategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Facade: единый интерфейс к репозиториям и паттернам складской системы. */
public class WarehouseService {
    private final ProductRepository products = new ProductRepository();
    private final CounterpartyRepository counterparties = new CounterpartyRepository();
    private final StockRepository stock = new StockRepository();
    private final StockNotifier notifier = new StockNotifier();
    private final Map<OperationType, OperationFactory> factories = new EnumMap<>(OperationType.class);

    public WarehouseService() {
        factories.put(OperationType.RECEIPT, new ReceiptFactory());
        factories.put(OperationType.SHIPMENT, new ShipmentFactory());
        factories.put(OperationType.WRITE_OFF, new WriteOffFactory());
    }

    public void addObserver(StockObserver observer) {
        notifier.subscribe(observer);
    }

    public Product addProduct(String sku, String name, long purchasePriceKopecks,
                              long salePriceKopecks, int minQuantity) {
        if (sku == null || sku.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Артикул и название обязательны");
        }
        if (purchasePriceKopecks < 0 || salePriceKopecks < 0 || minQuantity < 0) {
            throw new IllegalArgumentException("Цена и минимальный остаток не могут быть отрицательными");
        }
        return products.add(sku.trim(), name.trim(), purchasePriceKopecks,
                salePriceKopecks, minQuantity);
    }

    public List<Product> getProducts() {
        return products.findAll();
    }

    public Optional<Product> findProduct(int id) {
        return products.findById(id);
    }

    public void addCounterparty(String name, CounterpartyType type, String phone) {
        if (name == null || name.isBlank() || type == null) {
            throw new IllegalArgumentException("Название и тип контрагента обязательны");
        }
        counterparties.add(name.trim(), type, phone == null ? "" : phone.trim());
    }

    public List<Counterparty> getCounterparties(CounterpartyType type) {
        return counterparties.findAll(type);
    }

    public Product performOperation(OperationType type, int productId, int quantity,
                                    Integer counterpartyId) {
        if (type == null) {
            throw new IllegalArgumentException("Не указан вид операции");
        }
        Product current = products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
        long price = switch (type) {
            case RECEIPT, WRITE_OFF -> current.purchasePriceKopecks();
            case SHIPMENT -> current.salePriceKopecks();
        };
        OperationFactory factory = factories.get(type);
        StockOperation operation = factory.create(productId, quantity, counterpartyId, price);
        Product updated = stock.apply(operation);
        if (updated.quantity() <= updated.minQuantity()) {
            notifier.notifyLowStock(updated);
        }
        return updated;
    }

    public List<Product> generateReport(ReportStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Не выбрана стратегия отчёта");
        }
        return strategy.generate(products.findAll());
    }
}
