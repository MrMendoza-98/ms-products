package com.co.ms_products.infraestructure.adapter.in.web;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.co.ms_products.domain.model.ProductStatusEnum;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;
import com.co.ms_products.infraestructure.adapter.out.persistence.ProductEntity;
import com.co.ms_products.infraestructure.adapter.out.persistence.ProductR2dbcRepository;

import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.expiration-scan.delay-ms=3600000")
@AutoConfigureWebTestClient
class ProductsApiWebTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ProductRepositoryPort repository;

    @Autowired
    private ProductR2dbcRepository r2dbcRepository;

    private Long laptopId;
    private Long mouseId;
    private Long keyboardId;
    private Long monitorId;

    /**
     * H2 con DB_CLOSE_DELAY=-1 comparte la BD en memoria entre contextos del JVM,
     * por eso se siembra un estado determinista antes de cada test (sin recrear el contexto).
     * Los IDs se capturan de la secuencia real para no depender de valores fijos.
     */
    @BeforeEach
    void resetSeedData() {
        List<ProductEntity> seed = List.of(
                new ProductEntity(null, "Laptop", "Laptop Gamer 16GB RAM", 1200.0,
                        LocalDate.of(2027, 6, 30), "ACTIVE", 10),
                new ProductEntity(null, "Mouse", "Mouse inalambrico ergonomico", 25.5,
                        LocalDate.of(2027, 1, 15), "ACTIVE", 0),
                new ProductEntity(null, "Teclado", "Teclado mecanico RGB", 75.0,
                        LocalDate.of(2026, 1, 10), "ACTIVE", 5),
                new ProductEntity(null, "Monitor", "Monitor 24 pulgadas", 300.0,
                        LocalDate.of(2027, 3, 20), "INACTIVE", 7)
        );

        AtomicReference<List<ProductEntity>> savedRef = new AtomicReference<>();
        StepVerifier.create(r2dbcRepository.deleteAll()
                        .thenMany(r2dbcRepository.saveAll(seed))
                        .collectList())
                .assertNext(savedRef::set)
                .verifyComplete();

        List<ProductEntity> saved = savedRef.get();
        laptopId = saved.get(0).id();
        mouseId = saved.get(1).id();
        keyboardId = saved.get(2).id();
        monitorId = saved.get(3).id();
    }

    @Test
    void getAllProductsReturnsSeededData() {
        webTestClient.get().uri("/api/v1/products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(4)
                .jsonPath("$[0].name").isEqualTo("Laptop");
    }

    @Test
    void placeOrderDecreasesStockAndRespectsBusinessRules() {
        // Caso válido: Laptop tiene stock 10 -> quedan 8
        webTestClient.post().uri("/api/v1/orders")
                .bodyValue(Map.of("productId", laptopId, "quantity", 2))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.productId").isEqualTo(laptopId)
                .jsonPath("$.requestedQuantity").isEqualTo(2)
                .jsonPath("$.remainingStock").isEqualTo(8);

        webTestClient.get().uri("/api/v1/products/{id}", laptopId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stockQuantity").isEqualTo(8);

        // Stock 0 -> 409
        webTestClient.post().uri("/api/v1/orders")
                .bodyValue(Map.of("productId", mouseId, "quantity", 1))
                .exchange()
                .expectStatus().isEqualTo(409);

        // Vencido -> 409
        webTestClient.post().uri("/api/v1/orders")
                .bodyValue(Map.of("productId", keyboardId, "quantity", 1))
                .exchange()
                .expectStatus().isEqualTo(409);

        // Inactivo -> 409
        webTestClient.post().uri("/api/v1/orders")
                .bodyValue(Map.of("productId", monitorId, "quantity", 1))
                .exchange()
                .expectStatus().isEqualTo(409);

        // Validación HTTP: cantidad 0 -> 400
        webTestClient.post().uri("/api/v1/orders")
                .bodyValue(Map.of("productId", laptopId, "quantity", 0))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void stockEndpointAndExpirationEventFlow() {
        // Set absoluto de cantidad: Mouse pasa de 0 a 15
        webTestClient.patch().uri("/api/v1/products/{id}/stock", mouseId)
                .bodyValue(Map.of("quantity", 15))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.stockQuantity").isEqualTo(15)
                .jsonPath("$.name").isEqualTo("Mouse");

        // Publicar evento de expiración: 202 Accepted (procesamiento asíncrono)
        webTestClient.patch().uri("/api/v1/products/{id}/expiration", laptopId)
                .bodyValue(Map.of("newExpirationDate", "2026-01-01"))
                .exchange()
                .expectStatus().isAccepted();

        // Verificar que el suscriptor aplicó el evento (publish -> Sinks -> subscribe -> BD)
        StepVerifier.create(Flux.interval(Duration.ofMillis(20))
                        .flatMap(tick -> repository.findById(laptopId))
                        .filter(product -> ProductStatusEnum.INACTIVE.equals(product.status()))
                        .next())
                .expectNextMatches(product -> "2026-01-01".equals(product.expirationDate().toString()))
                .expectComplete()
                .verify(Duration.ofSeconds(3));

        // Como quedó inactivo/vencido, el pedido ahora se rechaza
        webTestClient.post().uri("/api/v1/orders")
                .bodyValue(Map.of("productId", laptopId, "quantity", 1))
                .exchange()
                .expectStatus().isEqualTo(409);
    }
}
