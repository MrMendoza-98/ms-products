package com.co.ms_products.domain.model.ports.out;
import com.co.ms_products.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono; 
public interface ProductRepositoryPort {
    Flux<Product> findAll();
    Mono<Product> findById(Long id);
    Mono<Product> save(Product product);
    Mono<Product> update(Long id, Product product);
    Mono<Void> deleteById(Long id);
}
