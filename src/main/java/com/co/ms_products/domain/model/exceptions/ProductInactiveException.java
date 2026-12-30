package com.co.ms_products.domain.model.exceptions;

public class ProductInactiveException extends DomainException {
    public ProductInactiveException(Long id) {
        super("Product with id " + id + " is inactive and cannot be ordered");
    }
}
