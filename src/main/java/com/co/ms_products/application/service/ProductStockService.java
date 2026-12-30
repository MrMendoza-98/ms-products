package com.co.ms_products.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;
import com.co.ms_products.domain.model.ports.in.UpdateProductStockUseCase;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;

@Service
public class ProductStockService implements UpdateProductStockUseCase {

    private final ProductRepositoryPort productRepositoryPort;

    public ProductStockService(ProductRepositoryPort productRepositoryPort) {
        this.productRepositoryPort = productRepositoryPort;
    }

    @Override
    @Transactional
    public Mono<Product> updateStock(Long productId, Integer newQuantity) {
        return productRepositoryPort.findById(productId)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(productId)))
                .flatMap(product -> {
                    Product updatedProduct = product.updateStockQuantity(newQuantity);
                    return productRepositoryPort.update(productId, updatedProduct);
                });
    }
}
