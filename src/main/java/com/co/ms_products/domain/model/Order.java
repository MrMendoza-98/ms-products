package com.co.ms_products.domain.model;

public record Order(
    Long id,
    Long productId,
    Integer requestedQuantity
) {
    public Order {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Product ID must be a positive number");
        }
        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new IllegalArgumentException("Requested quantity must be a positive number");
        }
    }
}