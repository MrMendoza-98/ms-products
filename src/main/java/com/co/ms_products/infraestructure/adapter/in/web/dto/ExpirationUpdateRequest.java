package com.co.ms_products.infraestructure.adapter.in.web.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record ExpirationUpdateRequest(
    @NotNull(message = "New expiration date cannot be null")
    LocalDate newExpirationDate
) {
}
