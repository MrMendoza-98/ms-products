package com.co.ms_products.infraestructure.adapter.in.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.events.ProductExpirationUpdateEvent;
import com.co.ms_products.domain.model.ports.out.ClockPort;
import com.co.ms_products.domain.model.ports.out.ProductEventPublisherPort;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;

/**
 * Adaptador de entrada (driving) programado: detecta productos activos vencidos
 * y publica eventos para que el listener actualice su estado/fecha.
 * SRP: solo detecta y publica; no persiste ni decide el nuevo estado.
 */
@Component
public class ProductExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ProductExpirationScheduler.class);

    private final ProductRepositoryPort productRepositoryPort;
    private final ProductEventPublisherPort eventPublisherPort;
    private final ClockPort clockPort;

    public ProductExpirationScheduler(ProductRepositoryPort productRepositoryPort,
            ProductEventPublisherPort eventPublisherPort, ClockPort clockPort) {
        this.productRepositoryPort = productRepositoryPort;
        this.eventPublisherPort = eventPublisherPort;
        this.clockPort = clockPort;
    }

    @Scheduled(fixedDelayString = "${app.expiration-scan.delay-ms:60000}")
    public void scanExpiredProducts() {
        var today = clockPort.today();
        productRepositoryPort.findAll()
                .filter(product -> product.isActive() && product.isExpired(today))
                .flatMap(product -> eventPublisherPort.publish(
                        new ProductExpirationUpdateEvent(product.id(), product.expirationDate())))
                .then(Mono.fromRunnable(() -> log.debug("Escaneo de expiraciones finalizado")))
                .subscribe(
                        ignored -> {},
                        error -> log.error("Error al escanear productos vencidos", error)
                );
    }
}
