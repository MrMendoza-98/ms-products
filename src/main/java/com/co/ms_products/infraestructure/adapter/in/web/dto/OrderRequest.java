package com.co.ms_products.infraestructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(
    @NotNull(message = "Product id cannot be null")
    @Positive(message = "Product id must be positive")
    Long productId,
    @NotNull(message = "Requested quantity cannot be null")
    @Positive(message = "Requested quantity must be greater than zero")
    Integer quantity
) {
}
