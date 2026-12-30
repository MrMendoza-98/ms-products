package com.co.ms_products.infraestructure.adapter.in.web.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

import com.co.ms_products.domain.model.exceptions.DomainException;
import com.co.ms_products.domain.model.exceptions.InsufficientStockException;
import com.co.ms_products.domain.model.exceptions.ProductExpiredException;
import com.co.ms_products.domain.model.exceptions.ProductInactiveException;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;

import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleValidationException(WebExchangeBindException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
        });
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleDomainInvariants(IllegalArgumentException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage())));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleNotFound(ProductNotFoundException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage())));
    }

    @ExceptionHandler({ProductExpiredException.class, ProductInactiveException.class, InsufficientStockException.class})
    public Mono<ResponseEntity<Map<String, String>>> handleBusinessRule(DomainException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage())));
    }

    @ExceptionHandler(DomainException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleDomain(DomainException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage())));
    }
}
