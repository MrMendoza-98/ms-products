package com.co.ms_product_stock.domain.model.ports.out;

import com.co.ms_product_stock.domain.model.ProductStockResponse;

import reactor.core.publisher.Mono;

public interface ProductStockGatewayPort {
    Mono<ProductStockResponse> updateStock(Long productId, Integer newQuantity);
}
