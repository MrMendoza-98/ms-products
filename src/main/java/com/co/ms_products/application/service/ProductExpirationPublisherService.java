package com.co.ms_products.application.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.co.ms_products.domain.model.events.ProductExpirationUpdateEvent;
import com.co.ms_products.domain.model.ports.in.RequestProductExpirationUpdateUseCase;
import com.co.ms_products.domain.model.ports.out.ProductEventPublisherPort;

import reactor.core.publisher.Mono;

@Service
public class ProductExpirationPublisherService implements RequestProductExpirationUpdateUseCase {

    private final ProductEventPublisherPort eventPublisherPort;

    public ProductExpirationPublisherService(ProductEventPublisherPort eventPublisherPort) {
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    public Mono<Void> requestExpirationUpdate(Long productId, LocalDate newExpirationDate) {
        ProductExpirationUpdateEvent event = new ProductExpirationUpdateEvent(productId, newExpirationDate);
        return eventPublisherPort.publish(event);
    }
}
