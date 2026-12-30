package com.co.ms_products.infraestructure.adapter.in.web.dto;

import java.time.LocalDate;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ProductStatusEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ProductRequest(
    @NotBlank(message = "Product name cannot be null or blank")
    String name,
    @NotBlank(message = "Product description cannot be null or blank")
    String description,
    @NotNull(message = "Product price cannot be null")
    @Positive(message = "Product price must be positive")
    Double price,
    @NotNull(message = "Expiration date cannot be null")
    LocalDate expirationDate,
    @NotNull(message = "Product status cannot be null")
    ProductStatusEnum status,
    @NotNull(message = "Stock quantity cannot be null")
    @PositiveOrZero(message = "Stock quantity cannot be negative")
    Integer stockQuantity
) {
    public Product toDomain() {
        return new Product(null, name, description, price, expirationDate, status, stockQuantity);
    }
}
