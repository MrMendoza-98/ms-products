package com.co.ms_products.infraestructure.adapter.out.persistence;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface ProductR2dbcRepository extends ReactiveCrudRepository<ProductEntity, Long> { 
    
}
