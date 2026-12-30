package com.co.ms_products.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ProductStatusEnum;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductStockServiceTest {

    @Mock
    private ProductRepositoryPort repository;

    @Test
    void updateStockChangesOnlyQuantity() {
        Product original = new Product(2L, "Mouse", "Ergonomico", 25.5,
                LocalDate.of(2027, 1, 15), ProductStatusEnum.ACTIVE, 0);
        when(repository.findById(2L)).thenReturn(Mono.just(original));
        when(repository.update(eq(2L), any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(1)));

        StepVerifier.create(new ProductStockService(repository).updateStock(2L, 15))
                .expectNextMatches(product -> product.stockQuantity().equals(15)
                        && product.name().equals(original.name())
                        && product.price().equals(original.price())
                        && product.status().equals(original.status())
                        && product.expirationDate().equals(original.expirationDate()))
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).update(eq(2L), captor.capture());
        assertEquals(15, captor.getValue().stockQuantity());
    }

    @Test
    void updateStockFailsWhenProductDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(new ProductStockService(repository).updateStock(99L, 10))
                .expectError(ProductNotFoundException.class)
                .verify();
        verify(repository, never()).update(any(), any());
    }
}
