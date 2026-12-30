package com.co.ms_product_stock.domain.model;


public record ProductStockResponse(
    Long id,
    String name,
    Integer stockQuantity
) {
}
