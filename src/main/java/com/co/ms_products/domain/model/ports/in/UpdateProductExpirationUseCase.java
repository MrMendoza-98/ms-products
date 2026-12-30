package com.co.ms_products.domain.model.ports.in;

import java.time.LocalDate;

import com.co.ms_products.domain.model.Product;

import reactor.core.publisher.Mono;

public interface UpdateProductExpirationUseCase {
    Mono<Product> updateExpiration(Long productId, LocalDate newExpirationDate);
}
