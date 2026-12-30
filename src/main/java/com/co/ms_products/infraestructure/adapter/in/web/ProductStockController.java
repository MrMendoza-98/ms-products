package com.co.ms_products.infraestructure.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ports.in.UpdateProductStockUseCase;
import com.co.ms_products.infraestructure.adapter.in.web.dto.StockUpdateRequest;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/products")
public class ProductStockController {

    private final UpdateProductStockUseCase updateProductStockUseCase;

    public ProductStockController(UpdateProductStockUseCase updateProductStockUseCase) {
        this.updateProductStockUseCase = updateProductStockUseCase;
    }

    @PatchMapping("/{id}/stock")
    public Mono<ResponseEntity<Product>> updateStock(@PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {
        return updateProductStockUseCase.updateStock(id, request.quantity())
                .map(ResponseEntity::ok);
    }
}
