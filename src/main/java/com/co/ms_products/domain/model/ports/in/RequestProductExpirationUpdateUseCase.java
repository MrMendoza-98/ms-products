package com.co.ms_products.domain.model.ports.in;

import java.time.LocalDate;

import reactor.core.publisher.Mono;

public interface RequestProductExpirationUpdateUseCase {
    Mono<Void> requestExpirationUpdate(Long productId, LocalDate newExpirationDate);
}
