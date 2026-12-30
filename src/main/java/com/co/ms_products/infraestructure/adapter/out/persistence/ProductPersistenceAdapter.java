package com.co.ms_products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ProductStatusEnum;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ProductPersistenceAdapter implements ProductRepositoryPort {
    private final ProductR2dbcRepository productR2dbcRepository;

    public ProductPersistenceAdapter(ProductR2dbcRepository productR2dbcRepository) {
        this.productR2dbcRepository = productR2dbcRepository;
    }

    @Override
    public Flux<Product> findAll() {
        return productR2dbcRepository.findAll()
                .map(this::toDomain);
    }

    @Override
    public Mono<Product> findById(Long id) {
        return productR2dbcRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Mono<Product> save(Product product) {
        return productR2dbcRepository.save(toEntity(product))
                .map(this::toDomain);
    }

    @Override
    public Mono<Product> update(Long id, Product product) {
        return productR2dbcRepository.findById(id)
                .flatMap(existingEntity -> {
                    ProductEntity updatedEntity = new ProductEntity(
                            existingEntity.id(),
                            product.name(),
                            product.description(),
                            product.price(),
                            product.expirationDate(),
                            product.status().name(),
                            product.stockQuantity()
                    );
                    return productR2dbcRepository.save(updatedEntity);
                })
                .map(this::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return productR2dbcRepository.deleteById(id);
    }

    private Product toDomain(ProductEntity entity) {
        return new Product(
                entity.id(),
                entity.name(),
                entity.description(),
                entity.price(),
                entity.expirationDate(),
                ProductStatusEnum.valueOf(entity.status()),
                entity.stockQuantity()
        );
    }

    private ProductEntity toEntity(Product product) {
        return new ProductEntity(
                product.id(),
                product.name(),
                product.description(),
                product.price(),
                product.expirationDate(),
                product.status().name(),
                product.stockQuantity()
        );
    }
}
