package com.co.ms_products.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.co.ms_products.domain.model.OrderResult;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;
import com.co.ms_products.domain.model.ports.in.PlaceOrderUseCase;
import com.co.ms_products.domain.model.ports.out.ClockPort;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;

@Service
public class OrderService implements PlaceOrderUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final ClockPort clockPort;

    public OrderService(ProductRepositoryPort productRepositoryPort, ClockPort clockPort) {
        this.productRepositoryPort = productRepositoryPort;
        this.clockPort = clockPort;
    }

    @Override
    @Transactional
    public Mono<OrderResult> placeOrder(Long productId, Integer requestedQuantity) {
        return productRepositoryPort.findById(productId)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)))
                .flatMap(product -> {
                    product.validateOrderable(requestedQuantity, clockPort.today());

                    var updatedProduct = product.decreaseStock(requestedQuantity);

                    return productRepositoryPort.update(productId, updatedProduct)
                            .map(saved -> new OrderResult(
                                    saved.id(),
                                    saved.name(),
                                    requestedQuantity,
                                    saved.stockQuantity(),
                                    "Order placed successfully"
                            ));
                });
    }
}
