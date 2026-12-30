package com.co.ms_products.domain.model.ports.out;

import com.co.ms_products.domain.model.events.ProductExpirationUpdateEvent;

import reactor.core.publisher.Mono;

public interface ProductEventPublisherPort {
    Mono<Void> publish(ProductExpirationUpdateEvent event);
}
