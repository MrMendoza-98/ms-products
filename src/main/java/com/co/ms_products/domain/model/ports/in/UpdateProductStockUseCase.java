package com.co.ms_products.domain.model.ports.in;

import com.co.ms_products.domain.model.Product;

import reactor.core.publisher.Mono;

public interface UpdateProductStockUseCase {
    Mono<Product> updateStock(Long productId, Integer newQuantity);
}
