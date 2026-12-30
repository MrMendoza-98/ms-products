package com.co.ms_products.domain.model.exceptions;

public class ProductExpiredException extends DomainException {
    public ProductExpiredException(Long id, java.time.LocalDate expirationDate) {
        super("Product with id " + id + " is expired since " + expirationDate);
    }
}
