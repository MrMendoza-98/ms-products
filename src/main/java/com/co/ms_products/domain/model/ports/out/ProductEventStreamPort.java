package com.co.ms_products.domain.model.ports.out;

import com.co.ms_products.domain.model.events.ProductExpirationUpdateEvent;

import reactor.core.publisher.Flux;

public interface ProductEventStreamPort {
    Flux<ProductExpirationUpdateEvent> expirationUpdateEvents();
}
