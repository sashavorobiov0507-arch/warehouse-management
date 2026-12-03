package ru.inventory.util;

import ru.inventory.model.Product;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvExporter {
    private CsvExporter() {
    }

    public static void export(List<Product> products, Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("Артикул;Название;Количество;Минимальный остаток;Закупочная цена;Розничная цена");
            writer.newLine();
            for (Product product : products) {
                writer.write(csv(product.sku()) + ";"
                        + csv(product.name()) + ";"
                        + product.quantity() + ";"
                        + product.minQuantity() + ";"
                        + MoneyUtils.format(product.purchasePriceKopecks()) + ";"
                        + MoneyUtils.format(product.salePriceKopecks()));
                writer.newLine();
            }
        }
    }

    private static String csv(String value) {
        String escaped = value.replace("\"", "\"\"");
        return escaped.contains(";") || escaped.contains("\"")
                || escaped.contains("\n") || escaped.contains("\r")
                ? "\"" + escaped + "\"" : escaped;
    }
}
