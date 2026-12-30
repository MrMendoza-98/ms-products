package com.co.ms_product_stock.infraestructure.adapter.in.web;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.co.ms_product_stock.domain.model.ProductStockResponse;
import com.co.ms_product_stock.domain.model.ports.out.ProductStockGatewayPort;

import reactor.core.publisher.Mono;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class StockControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private ProductStockGatewayPort gateway;

    @Test
    void delegatesAbsoluteStockUpdateToGateway() {
        when(gateway.updateStock(5L, 20))
                .thenReturn(Mono.just(new ProductStockResponse(5L, "Laptop", 20)));

        webTestClient.patch().uri("/api/v1/products/5/stock")
                .bodyValue(Map.of("quantity", 20))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(5)
                .jsonPath("$.name").isEqualTo("Laptop")
                .jsonPath("$.stockQuantity").isEqualTo(20);

        verify(gateway).updateStock(5L, 20);
    }

    @Test
    void rejectsNegativeQuantityBeforeCallingGateway() {
        webTestClient.patch().uri("/api/v1/products/5/stock")
                .bodyValue(Map.of("quantity", -1))
                .exchange()
                .expectStatus().isBadRequest();

        verify(gateway, never()).updateStock(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void propagatesUpstreamHttpError() {
        when(gateway.updateStock(99L, 10))
                .thenReturn(Mono.error(WebClientResponseException.create(
                        404, "Not Found", HttpHeaders.EMPTY, new byte[0], null)));

        webTestClient.patch().uri("/api/v1/products/99/stock")
                .bodyValue(Map.of("quantity", 10))
                .exchange()
                .expectStatus().isNotFound();
    }
}
