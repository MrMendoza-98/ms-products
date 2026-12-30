package com.co.ms_products.infraestructure.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.co.ms_products.domain.model.Product;
import com.co.ms_products.domain.model.ProductStatusEnum;

@Component
public class ProductMapper {

    public Product toDomain(ProductEntity entity) {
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

    public ProductEntity toEntity(Product product) {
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

    public ProductEntity toEntityWithId(Long id, Product product) {
        return new ProductEntity(
                id,
                product.name(),
                product.description(),
                product.price(),
                product.expirationDate(),
                product.status().name(),
                product.stockQuantity()
        );
    }
}
