package com.co.ms_products.application.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;
import com.co.ms_products.domain.model.ports.in.UpdateProductExpirationUseCase;
import com.co.ms_products.domain.model.ports.out.ClockPort;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;

@Service
public class ProductExpirationUpdateService implements UpdateProductExpirationUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final ClockPort clockPort;

    public ProductExpirationUpdateService(ProductRepositoryPort productRepositoryPort, ClockPort clockPort) {
        this.productRepositoryPort = productRepositoryPort;
        this.clockPort = clockPort;
    }

    @Override
    @Transactional
    public Mono<Product> updateExpiration(Long productId, LocalDate newExpirationDate) {
        return productRepositoryPort.findById(productId)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)))
                .flatMap(product -> {
                    Product updated = product.applyExpirationUpdate(newExpirationDate, clockPort.today());
                    return productRepositoryPort.update(productId, updated);
                });
    }
}
