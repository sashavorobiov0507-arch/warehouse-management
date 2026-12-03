package ru.inventory.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtils {
    private MoneyUtils() {
    }

    public static long toKopecks(String value) {
        try {
            BigDecimal amount = new BigDecimal(value.trim().replace(',', '.'));
            if (amount.signum() < 0) {
                throw new IllegalArgumentException("Сумма не может быть отрицательной");
            }
            return amount.setScale(2, RoundingMode.HALF_UP)
                    .movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalArgumentException("Введите корректную сумму, например 1250.50", e);
        }
    }

    public static String format(long kopecks) {
        return BigDecimal.valueOf(kopecks, 2).toPlainString();
    }
}
