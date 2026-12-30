package com.co.ms_product_stock.domain.model.ports.in;

import com.co.ms_product_stock.domain.model.ProductStockResponse;

import reactor.core.publisher.Mono;

public interface UpdateExternalProductStockUseCase {
    Mono<ProductStockResponse> updateStock(Long productId, Integer newQuantity);
}
