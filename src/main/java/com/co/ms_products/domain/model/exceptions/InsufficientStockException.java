package com.co.ms_products.domain.model.exceptions;

public class InsufficientStockException extends DomainException {
    public InsufficientStockException(Long id, Integer available, Integer requested) {
        super("Product with id " + id + " has insufficient stock. Available: " + available + ", requested: " + requested);
    }
}
