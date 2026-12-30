package com.co.ms_products.infraestructure.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.co.ms_products.domain.model.OrderResult;
import com.co.ms_products.domain.model.ports.in.PlaceOrderUseCase;
import com.co.ms_products.infraestructure.adapter.in.web.dto.OrderRequest;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;

    public OrderController(PlaceOrderUseCase placeOrderUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
    }

    @PostMapping
    public Mono<ResponseEntity<OrderResult>> placeOrder(@Valid @RequestBody OrderRequest request) {
        return placeOrderUseCase.placeOrder(request.productId(), request.quantity())
                .map(result -> ResponseEntity.status(HttpStatus.CREATED).body(result));
    }
}
