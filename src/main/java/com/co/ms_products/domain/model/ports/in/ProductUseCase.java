package com.co.ms_products.domain.model.ports.in;
import com.co.ms_products.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductUseCase {
    Flux<Product> getAllProducts();
    Mono<Product> getProductById(Long id);
    Mono<Product> createProduct(Product product);
    Mono<Product> updateProduct(Long id, Product product);
    Mono<Void> deleteProduct(Long id);

}
