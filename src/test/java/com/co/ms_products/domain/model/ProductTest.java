package com.co.ms_products.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.co.ms_products.domain.model.exceptions.InsufficientStockException;
import com.co.ms_products.domain.model.exceptions.ProductExpiredException;
import com.co.ms_products.domain.model.exceptions.ProductInactiveException;

class ProductTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);

    private Product sampleProduct(LocalDate expirationDate, ProductStatusEnum status, int stock) {
        return new Product(1L, "Laptop", "Gamer", 1200.0, expirationDate, status, stock);
    }

    @Test
    void constructorRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, " ", "desc", 10.0, TODAY, ProductStatusEnum.ACTIVE, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Laptop", "desc", -1.0, TODAY, ProductStatusEnum.ACTIVE, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Laptop", "desc", 10.0, TODAY, ProductStatusEnum.ACTIVE, -1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Laptop", "desc", 10.0, null, ProductStatusEnum.ACTIVE, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, "Laptop", "desc", 10.0, TODAY, null, 1));
    }

    @Test
    void expirationAndStatusQueries() {
        Product valid = sampleProduct(TODAY, ProductStatusEnum.ACTIVE, 5);
        assertFalse(valid.isExpired(TODAY)); // vence hoy: aún no está vencido
        assertTrue(valid.isActive());
        assertTrue(valid.hasStock(5));
        assertFalse(valid.hasStock(6));
    }

    @Test
    void validateOrderablePassesWhenAllRulesHold() {
        Product product = sampleProduct(TODAY.plusDays(1), ProductStatusEnum.ACTIVE, 3);
        product.validateOrderable(3, TODAY);
    }

    @Test
    void validateOrderableRejectsInactiveExpiredAndWithoutStock() {
        assertThrows(ProductInactiveException.class,
                () -> sampleProduct(TODAY.plusDays(1), ProductStatusEnum.INACTIVE, 5).validateOrderable(1, TODAY));

        assertThrows(ProductExpiredException.class,
                () -> sampleProduct(TODAY.minusDays(1), ProductStatusEnum.ACTIVE, 5).validateOrderable(1, TODAY));

        assertThrows(InsufficientStockException.class,
                () -> sampleProduct(TODAY.plusDays(1), ProductStatusEnum.ACTIVE, 0).validateOrderable(1, TODAY));

        assertThrows(InsufficientStockException.class,
                () -> sampleProduct(TODAY.plusDays(1), ProductStatusEnum.ACTIVE, 2).validateOrderable(3, TODAY));

        assertThrows(IllegalArgumentException.class,
                () -> sampleProduct(TODAY.plusDays(1), ProductStatusEnum.ACTIVE, 5).validateOrderable(0, TODAY));
    }

    @Test
    void decreaseStockReturnsNewImmutableInstance() {
        Product original = sampleProduct(TODAY.plusDays(1), ProductStatusEnum.ACTIVE, 5);
        Product decreased = original.decreaseStock(2);

        assertEquals(5, original.stockQuantity());
        assertEquals(3, decreased.stockQuantity());
        assertNotEquals(original, decreased);
        assertThrows(InsufficientStockException.class, () -> original.decreaseStock(6));
    }

    @Test
    void updateStockQuantityAndApplyExpirationUpdate() {
        Product original = sampleProduct(TODAY.plusDays(10), ProductStatusEnum.ACTIVE, 5);

        Product withNewStock = original.updateStockQuantity(20);
        assertEquals(20, withNewStock.stockQuantity());
        assertThrows(IllegalArgumentException.class, () -> original.updateStockQuantity(-1));

        Product futureExpiration = original.applyExpirationUpdate(TODAY.plusDays(30), TODAY);
        assertEquals(ProductStatusEnum.ACTIVE, futureExpiration.status());
        assertEquals(TODAY.plusDays(30), futureExpiration.expirationDate());

        Product expiredUpdate = original.applyExpirationUpdate(TODAY.minusDays(1), TODAY);
        assertEquals(ProductStatusEnum.INACTIVE, expiredUpdate.status());
        assertEquals(TODAY.minusDays(1), expiredUpdate.expirationDate());
    }

    @Test
    void orderRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new Order(null, 0L, 1));
        assertThrows(IllegalArgumentException.class, () -> new Order(null, 1L, 0));
        assertEquals(1L, new Order(null, 1L, 1).productId());
    }
}
