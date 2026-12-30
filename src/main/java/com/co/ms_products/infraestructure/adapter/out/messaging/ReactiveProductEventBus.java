package com.co.ms_products.infraestructure.adapter.out.messaging;

import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.events.ProductExpirationUpdateEvent;
import com.co.ms_products.domain.model.ports.out.ProductEventPublisherPort;
import com.co.ms_products.domain.model.ports.out.ProductEventStreamPort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Component
public class ReactiveProductEventBus implements ProductEventPublisherPort, ProductEventStreamPort {

    private final Sinks.Many<ProductExpirationUpdateEvent> sink =
            Sinks.many().multicast().onBackpressureBuffer();

    @Override
    public Mono<Void> publish(ProductExpirationUpdateEvent event) {
        return Mono.fromRunnable(() -> {
            Sinks.EmitResult result = sink.tryEmitNext(event);
            if (result.isFailure()) {
                throw new IllegalStateException("No se pudo publicar el evento: " + result);
            }
        });
    }

    @Override
    public Flux<ProductExpirationUpdateEvent> expirationUpdateEvents() {
        return sink.asFlux();
    }
}
