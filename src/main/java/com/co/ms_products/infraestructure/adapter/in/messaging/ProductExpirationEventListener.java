package com.co.ms_products.infraestructure.adapter.in.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.events.ProductExpirationUpdateEvent;
import com.co.ms_products.domain.model.ports.in.UpdateProductExpirationUseCase;
import com.co.ms_products.domain.model.ports.out.ProductEventStreamPort;
import com.co.ms_products.domain.model.Product;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;

@Component
public class ProductExpirationEventListener {

    private static final Logger log = LoggerFactory.getLogger(ProductExpirationEventListener.class);

    private final ProductEventStreamPort eventStreamPort;
    private final UpdateProductExpirationUseCase updateProductExpirationUseCase;

    public ProductExpirationEventListener(ProductEventStreamPort eventStreamPort,
            UpdateProductExpirationUseCase updateProductExpirationUseCase) {
        this.eventStreamPort = eventStreamPort;
        this.updateProductExpirationUseCase = updateProductExpirationUseCase;
    }

    @PostConstruct
    public void subscribe() {
        eventStreamPort.expirationUpdateEvents()
                .concatMap(this::handle)
                .subscribe(
                        product -> log.info("Expiración actualizada para producto id={}", product.id()),
                        error -> log.error("Error en el flujo de eventos de expiración", error)
                );
    }

    private Mono<Product> handle(ProductExpirationUpdateEvent event) {
        return updateProductExpirationUseCase
                .updateExpiration(event.productId(), event.newExpirationDate())
                .onErrorResume(error -> {
                    log.error("No se pudo aplicar evento de expiración para producto id={}", event.productId(), error);
                    return Mono.empty();
                });
    }
}
