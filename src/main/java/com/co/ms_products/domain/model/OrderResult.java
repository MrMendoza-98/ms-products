package com.co.ms_products.domain.model;

public record OrderResult(
    Long productId,
    String productName,
    Integer requestedQuantity,
    Integer remainingStock,
    String message
) {
}
