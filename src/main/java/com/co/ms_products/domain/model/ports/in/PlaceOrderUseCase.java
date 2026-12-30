package com.co.ms_products.domain.model.ports.in;

import com.co.ms_products.domain.model.OrderResult;

import reactor.core.publisher.Mono;

public interface PlaceOrderUseCase {
    Mono<OrderResult> placeOrder(Long productId, Integer requestedQuantity);
}
