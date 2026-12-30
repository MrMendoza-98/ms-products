package com.co.ms_products.infraestructure.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.co.ms_products.domain.model.ports.in.RequestProductExpirationUpdateUseCase;
import com.co.ms_products.infraestructure.adapter.in.web.dto.ExpirationUpdateRequest;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/products")
public class ProductExpirationController {

    private final RequestProductExpirationUpdateUseCase requestProductExpirationUpdateUseCase;

    public ProductExpirationController(RequestProductExpirationUpdateUseCase requestProductExpirationUpdateUseCase) {
        this.requestProductExpirationUpdateUseCase = requestProductExpirationUpdateUseCase;
    }

    @PatchMapping("/{id}/expiration")
    public Mono<ResponseEntity<Void>> requestExpirationUpdate(@PathVariable Long id,
            @Valid @RequestBody ExpirationUpdateRequest request) {
        return requestProductExpirationUpdateUseCase
                .requestExpirationUpdate(id, request.newExpirationDate())
                .then(Mono.just(ResponseEntity.status(HttpStatus.ACCEPTED).<Void>build()));
    }
}
