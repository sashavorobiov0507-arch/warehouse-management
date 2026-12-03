package ru.inventory.model;

public record Product(
        int id,
        String sku,
        String name,
        long purchasePriceKopecks,
        long salePriceKopecks,
        int quantity,
        int minQuantity
) {
}
