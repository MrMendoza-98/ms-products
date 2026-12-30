package com.co.ms_products.application.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.co.ms_products.domain.model.OrderResult;
import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ProductStatusEnum;
import com.co.ms_products.domain.model.exceptions.InsufficientStockException;
import com.co.ms_products.domain.model.exceptions.ProductExpiredException;
import com.co.ms_products.domain.model.exceptions.ProductInactiveException;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;
import com.co.ms_products.domain.model.ports.out.ClockPort;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);

    @Mock
    private ProductRepositoryPort repository;

    @Mock
    private ClockPort clock;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(repository, clock);
    }

    private Product product(ProductStatusEnum status, LocalDate expiration, int stock) {
        return new Product(1L, "Laptop", "Gamer", 1200.0, expiration, status, stock);
    }

    @Test
    void placeOrderDecreasesStockAndReturnsOrderResult() {
        Product stored = product(ProductStatusEnum.ACTIVE, TODAY.plusDays(10), 5);
        when(clock.today()).thenReturn(TODAY);
        when(repository.findById(1L)).thenReturn(Mono.just(stored));
        when(repository.update(eq(1L), any(Product.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(1)));

        Mono<OrderResult> result = orderService.placeOrder(1L, 2);

        StepVerifier.create(result)
                .expectNextMatches(order -> order.productId().equals(1L)
                        && order.requestedQuantity().equals(2)
                        && order.remainingStock().equals(3)
                        && "Order placed successfully".equals(order.message()))
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).update(eq(1L), captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(3, captor.getValue().stockQuantity());
    }

    @Test
    void placeOrderFailsWhenProductDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(orderService.placeOrder(99L, 1))
                .expectError(ProductNotFoundException.class)
                .verify();
        verify(repository, never()).update(any(), any());
    }

    @Test
    void placeOrderUsesDomainRulesForAllRejections() {
        when(clock.today()).thenReturn(TODAY);

        when(repository.findById(1L)).thenReturn(Mono.just(product(ProductStatusEnum.INACTIVE, TODAY.plusDays(1), 5)));
        StepVerifier.create(orderService.placeOrder(1L, 1))
                .expectError(ProductInactiveException.class)
                .verify();

        when(repository.findById(1L)).thenReturn(Mono.just(product(ProductStatusEnum.ACTIVE, TODAY.minusDays(1), 5)));
        StepVerifier.create(orderService.placeOrder(1L, 1))
                .expectError(ProductExpiredException.class)
                .verify();

        when(repository.findById(1L)).thenReturn(Mono.just(product(ProductStatusEnum.ACTIVE, TODAY.plusDays(1), 0)));
        StepVerifier.create(orderService.placeOrder(1L, 1))
                .expectError(InsufficientStockException.class)
                .verify();

        verify(repository, never()).update(any(), any());
    }
}
