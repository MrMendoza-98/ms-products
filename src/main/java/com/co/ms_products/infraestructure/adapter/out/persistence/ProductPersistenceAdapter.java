package com.co.ms_products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final ProductR2dbcRepository productR2dbcRepository;
    private final ProductMapper productMapper;

    public ProductPersistenceAdapter(ProductR2dbcRepository productR2dbcRepository, ProductMapper productMapper) {
        this.productR2dbcRepository = productR2dbcRepository;
        this.productMapper = productMapper;
    }

    @Override
    public Flux<Product> findAll() {
        return productR2dbcRepository.findAll()
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> findById(Long id) {
        return productR2dbcRepository.findById(id)
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> save(Product product) {
        return productR2dbcRepository.save(productMapper.toEntity(product))
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Product> update(Long id, Product product) {
        return productR2dbcRepository.existsById(id)
                .flatMap(exists -> exists
                        ? productR2dbcRepository.save(productMapper.toEntityWithId(id, product))
                        : Mono.empty())
                .map(productMapper::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return productR2dbcRepository.deleteById(id);
    }
}
