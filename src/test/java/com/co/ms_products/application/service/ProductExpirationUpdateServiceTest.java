package com.co.ms_products.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ProductStatusEnum;
import com.co.ms_products.domain.model.ports.out.ClockPort;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductExpirationUpdateServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);

    @Mock
    private ProductRepositoryPort repository;

    @Mock
    private ClockPort clock;

    @Test
    void pastExpirationDeactivatesProduct() {
        Product original = new Product(1L, "Laptop", "Gamer", 1200.0,
                TODAY.plusDays(10), ProductStatusEnum.ACTIVE, 5);
        when(clock.today()).thenReturn(TODAY);
        when(repository.findById(1L)).thenReturn(Mono.just(original));
        when(repository.update(eq(1L), any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(1)));

        StepVerifier.create(new ProductExpirationUpdateService(repository, clock)
                        .updateExpiration(1L, TODAY.minusDays(1)))
                .expectNextMatches(product -> product.status().equals(ProductStatusEnum.INACTIVE)
                        && product.expirationDate().equals(TODAY.minusDays(1)))
                .verifyComplete();
    }

    @Test
    void futureExpirationKeepsActiveStatus() {
        Product original = new Product(1L, "Laptop", "Gamer", 1200.0,
                TODAY.plusDays(10), ProductStatusEnum.ACTIVE, 5);
        when(clock.today()).thenReturn(TODAY);
        when(repository.findById(1L)).thenReturn(Mono.just(original));
        when(repository.update(eq(1L), any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(1)));

        StepVerifier.create(new ProductExpirationUpdateService(repository, clock)
                        .updateExpiration(1L, TODAY.plusDays(60)))
                .expectNextMatches(product -> product.status().equals(ProductStatusEnum.ACTIVE)
                        && product.expirationDate().equals(TODAY.plusDays(60)))
                .verifyComplete();
    }
}
