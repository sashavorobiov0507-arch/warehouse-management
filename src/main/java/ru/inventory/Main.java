package ru.inventory;

import ru.inventory.db.DatabaseManager;
import ru.inventory.model.*;
import ru.inventory.patterns.observer.ConsoleStockObserver;
import ru.inventory.patterns.strategy.AllProductsReport;
import ru.inventory.patterns.strategy.LowStockReport;
import ru.inventory.patterns.strategy.ReportStrategy;
import ru.inventory.service.WarehouseService;
import ru.inventory.util.CsvExporter;
import ru.inventory.util.MoneyUtils;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final WarehouseService service = new WarehouseService();

    public static void main(String[] args) {
        Main app = new Main();
        try {
            app.run();
        } finally {
            DatabaseManager.getInstance().close();
            app.scanner.close();
        }
    }

    private void run() {
        service.addObserver(new ConsoleStockObserver());
        System.out.println("=== Система управления складом ===");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Выберите действие: ");
            try {
                switch (choice) {
                    case 1 -> showProducts();
                    case 2 -> addProduct();
                    case 3 -> addCounterparty(CounterpartyType.SUPPLIER);
                    case 4 -> addCounterparty(CounterpartyType.CUSTOMER);
                    case 5 -> performOperation(OperationType.RECEIPT);
                    case 6 -> performOperation(OperationType.SHIPMENT);
                    case 7 -> performOperation(OperationType.WRITE_OFF);
                    case 8 -> showReport(new AllProductsReport());
                    case 9 -> showReport(new LowStockReport());
                    case 10 -> exportReport();
                    case 0 -> running = false;
                    default -> System.out.println("Нет такого пункта меню.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Работа программы завершена.");
    }

    private void printMenu() {
        System.out.println("""

                1. Просмотреть товары
                2. Добавить товар
                3. Добавить поставщика
                4. Добавить покупателя
                5. Оформить приход
                6. Оформить расход
                7. Списать товар
                8. Отчёт по всем товарам
                9. Отчёт по товарам ниже минимума
                10. Экспорт отчёта в CSV
                0. Выход
                """);
    }

    private void showProducts() {
        List<Product> products = service.getProducts();
        if (products.isEmpty()) {
            System.out.println("Список товаров пуст.");
            return;
        }
        for (Product p : products) {
            System.out.printf("ID: %d | %s | %s | Остаток: %d | Минимум: %d | Закупка: %s | Продажа: %s%n",
                    p.id(), p.sku(), p.name(), p.quantity(), p.minQuantity(),
                    MoneyUtils.format(p.purchasePriceKopecks()),
                    MoneyUtils.format(p.salePriceKopecks()));
        }
    }

    private void addProduct() {
        String sku = readText("Артикул: ");
        String name = readText("Название: ");
        long purchasePrice = readMoney("Закупочная цена: ");
        long salePrice = readMoney("Розничная цена: ");
        int minQuantity = readInt("Минимальный остаток: ");
        Product product = service.addProduct(sku, name, purchasePrice, salePrice, minQuantity);
        System.out.println("Товар добавлен. ID: " + product.id());
    }

    private void addCounterparty(CounterpartyType type) {
        String title = type == CounterpartyType.SUPPLIER ? "поставщика" : "покупателя";
        String name = readText("Название " + title + ": ");
        String phone = readText("Телефон (можно указать -): ");
        service.addCounterparty(name, type, phone.equals("-") ? "" : phone);
        System.out.println("Контрагент добавлен.");
    }

    private void performOperation(OperationType type) {
        if (service.getProducts().isEmpty()) {
            System.out.println("Сначала добавьте товар.");
            return;
        }
        showProducts();
        int productId = readInt("ID товара: ");
        int quantity = readInt("Количество: ");
        Integer counterpartyId = null;

        if (type != OperationType.WRITE_OFF) {
            CounterpartyType required = type == OperationType.RECEIPT
                    ? CounterpartyType.SUPPLIER : CounterpartyType.CUSTOMER;
            List<Counterparty> list = service.getCounterparties(required);
            if (list.isEmpty()) {
                System.out.println(required == CounterpartyType.SUPPLIER
                        ? "Сначала добавьте поставщика." : "Сначала добавьте покупателя.");
                return;
            }
            System.out.println("Доступные контрагенты:");
            for (Counterparty c : list) {
                System.out.printf("%d. %s (%s)%n", c.id(), c.name(), c.phone());
            }
            counterpartyId = readInt("ID контрагента: ");
        }

        Product updated = service.performOperation(type, productId, quantity, counterpartyId);
        System.out.println("Операция проведена. Новый остаток: " + updated.quantity());
    }

    private void showReport(ReportStrategy strategy) {
        List<Product> report = service.generateReport(strategy);
        System.out.println("=== " + strategy.getName() + " ===");
        if (report.isEmpty()) {
            System.out.println("Нет данных для отображения.");
            return;
        }
        for (Product p : report) {
            System.out.printf("%s | %s | Количество: %d | Минимум: %d%n",
                    p.sku(), p.name(), p.quantity(), p.minQuantity());
        }
    }

    private void exportReport() throws Exception {
        System.out.println("1. Все товары\n2. Товары ниже минимума");
        int choice = readInt("Выберите отчёт: ");
        ReportStrategy strategy;
        String filename;
        if (choice == 1) {
            strategy = new AllProductsReport();
            filename = "stock-report.csv";
        } else if (choice == 2) {
            strategy = new LowStockReport();
            filename = "low-stock-report.csv";
        } else {
            throw new IllegalArgumentException("Неверный тип отчёта");
        }
        Path path = Path.of("exports", filename);
        CsvExporter.export(service.generateReport(strategy), path);
        System.out.println("Отчёт сохранён: " + path.toAbsolutePath());
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Поле не может быть пустым");
        }
        return value;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private long readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return MoneyUtils.toKopecks(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
