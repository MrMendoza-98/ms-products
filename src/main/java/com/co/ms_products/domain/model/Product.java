package com.co.ms_products.domain.model;

import java.time.LocalDate;

import com.co.ms_products.domain.model.exceptions.InsufficientStockException;
import com.co.ms_products.domain.model.exceptions.ProductExpiredException;
import com.co.ms_products.domain.model.exceptions.ProductInactiveException;

public record Product(
    Long id,
    String name,
    String description,
    Double price,
    LocalDate expirationDate,
    ProductStatusEnum status,
    Integer stockQuantity
) {
    public Product {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be null or blank");
        }
        if (price == null || price < 0) {
            throw new IllegalArgumentException("Product price cannot be null or negative");
        }
        if (stockQuantity == null || stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be null or negative");
        }
        if (expirationDate == null) {
            throw new IllegalArgumentException("Expiration date cannot be null");
        }
        if (status == null) {
            throw new IllegalArgumentException("Product status cannot be null");
        }
    }

    public boolean isExpired(LocalDate today) {
        return expirationDate.isBefore(today);
    }

    public boolean isActive() {
        return ProductStatusEnum.ACTIVE.equals(status);
    }

    public boolean hasStock(int requestedQuantity) {
        return stockQuantity >= requestedQuantity;
    }

    public void validateOrderable(int requestedQuantity, LocalDate today) {
        if (!isActive()) {
            throw new ProductInactiveException(id);
        }
        if (isExpired(today)) {
            throw new ProductExpiredException(id, expirationDate);
        }
        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException("Requested quantity must be greater than zero");
        }
        if (!hasStock(requestedQuantity)) {
            throw new InsufficientStockException(id, stockQuantity, requestedQuantity);
        }
    }

    public Product decreaseStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount to decrease must be greater than zero");
        }
        if (!hasStock(amount)) {
            throw new InsufficientStockException(id, stockQuantity, amount);
        }
        return new Product(id, name, description, price, expirationDate, status, stockQuantity - amount);
    }

    public Product updateStockQuantity(int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        return new Product(id, name, description, price, expirationDate, status, newQuantity);
    }

    public Product updateExpirationDate(LocalDate newExpirationDate) {
        if (newExpirationDate == null) {
            throw new IllegalArgumentException("Expiration date cannot be null");
        }
        return new Product(id, name, description, price, newExpirationDate, status, stockQuantity);
    }

    public Product applyExpirationUpdate(LocalDate newExpirationDate, LocalDate today) {
        Product withNewDate = updateExpirationDate(newExpirationDate);
        if (withNewDate.isExpired(today)) {
            return new Product(
                    withNewDate.id(),
                    withNewDate.name(),
                    withNewDate.description(),
                    withNewDate.price(),
                    withNewDate.expirationDate(),
                    ProductStatusEnum.INACTIVE,
                    withNewDate.stockQuantity()
            );
        }
        return withNewDate;
    }
}
