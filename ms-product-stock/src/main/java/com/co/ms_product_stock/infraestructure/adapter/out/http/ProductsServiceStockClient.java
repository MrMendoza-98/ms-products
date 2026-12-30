package com.co.ms_product_stock.infraestructure.adapter.out.http;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.co.ms_product_stock.domain.model.ProductStockResponse;
import com.co.ms_product_stock.domain.model.ports.out.ProductStockGatewayPort;

import reactor.core.publisher.Mono;


@Component
public class ProductsServiceStockClient implements ProductStockGatewayPort {

    private final WebClient webClient;

    public ProductsServiceStockClient(@Value("${products.service.base-url}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public Mono<ProductStockResponse> updateStock(Long productId, Integer newQuantity) {
        return webClient.patch()
                .uri("/api/v1/products/{id}/stock", productId)
                .bodyValue(Map.of("quantity", newQuantity))
                .retrieve()
                .bodyToMono(ProductStockResponse.class);
    }
}
