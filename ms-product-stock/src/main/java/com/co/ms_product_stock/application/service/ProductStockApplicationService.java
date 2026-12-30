package com.co.ms_product_stock.application.service;

import org.springframework.stereotype.Service;

import com.co.ms_product_stock.domain.model.ProductStockResponse;
import com.co.ms_product_stock.domain.model.ports.in.UpdateExternalProductStockUseCase;
import com.co.ms_product_stock.domain.model.ports.out.ProductStockGatewayPort;

import reactor.core.publisher.Mono;

@Service
public class ProductStockApplicationService implements UpdateExternalProductStockUseCase {

    private final ProductStockGatewayPort productStockGatewayPort;

    public ProductStockApplicationService(ProductStockGatewayPort productStockGatewayPort) {
        this.productStockGatewayPort = productStockGatewayPort;
    }

    @Override
    public Mono<ProductStockResponse> updateStock(Long productId, Integer newQuantity) {
        return productStockGatewayPort.updateStock(productId, newQuantity);
    }
}
