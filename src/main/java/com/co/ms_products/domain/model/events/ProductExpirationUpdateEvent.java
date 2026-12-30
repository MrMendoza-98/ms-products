package com.co.ms_products.domain.model.events;

import java.time.LocalDate;

public record ProductExpirationUpdateEvent(
    Long productId,
    LocalDate newExpirationDate
) {
    public ProductExpirationUpdateEvent {
        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException("Product id must be positive");
        }
        if (newExpirationDate == null) {
            throw new IllegalArgumentException("New expiration date cannot be null");
        }
    }
}
