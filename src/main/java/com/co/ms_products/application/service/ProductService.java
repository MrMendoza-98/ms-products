package com.co.ms_products.application.service;

import org.springframework.stereotype.Service;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.exceptions.ProductNotFoundException;
import com.co.ms_products.domain.model.ports.in.ProductUseCase;
import com.co.ms_products.domain.model.ports.out.ProductRepositoryPort;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort productRepositoryPort;

    public ProductService(ProductRepositoryPort productRepositoryPort) {
        this.productRepositoryPort = productRepositoryPort;
    }

    @Override
    public Flux<Product> getAllProducts() {
        return productRepositoryPort.findAll();
    }

    @Override
    public Mono<Product> getProductById(Long id) {
        return productRepositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)));
    }

    @Override
    public Mono<Product> createProduct(Product product) {
        return productRepositoryPort.save(product);
    }

    @Override
    public Mono<Product> updateProduct(Long id, Product product) {
        return productRepositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(existingProduct -> {
                    Product updatedProduct = new Product(
                            existingProduct.id(),
                            product.name(),
                            product.description(),
                            product.price(),
                            product.expirationDate(),
                            product.status(),
                            product.stockQuantity()
                    );
                    return productRepositoryPort.update(id, updatedProduct);
                });
    }

    @Override
    public Mono<Void> deleteProduct(Long id) {
        return productRepositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(existing -> productRepositoryPort.deleteById(id));
    }
}
