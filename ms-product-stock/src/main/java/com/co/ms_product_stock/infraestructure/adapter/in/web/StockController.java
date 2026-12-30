package com.co.ms_product_stock.infraestructure.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.co.ms_product_stock.domain.model.ProductStockResponse;
import com.co.ms_product_stock.domain.model.ports.in.UpdateExternalProductStockUseCase;
import com.co.ms_product_stock.infraestructure.adapter.in.web.dto.StockUpdateRequest;

import jakarta.validation.Valid;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/api/v1/products")
public class StockController {

    private final UpdateExternalProductStockUseCase updateExternalProductStockUseCase;

    public StockController(UpdateExternalProductStockUseCase updateExternalProductStockUseCase) {
        this.updateExternalProductStockUseCase = updateExternalProductStockUseCase;
    }

    @PatchMapping("/{id}/stock")
    public Mono<ResponseEntity<ProductStockResponse>> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {
        return updateExternalProductStockUseCase.updateStock(id, request.quantity())
                .map(ResponseEntity::ok);
    }
}
