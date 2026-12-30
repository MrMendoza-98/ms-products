package com.co.ms_products.domain.model.exceptions;

public class ProductNotFoundException extends DomainException {
    public ProductNotFoundException(Long id) {
        super("Product not found with id: " + id);
    }
}
