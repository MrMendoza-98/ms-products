package com.co.ms_products.infraestructure.adapter.out.persistence;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("tbl_products")
public record ProductEntity(
    @Id Long id,
    String name,
    String description,
    Double price,
    LocalDate expirationDate,
    String status,
    Integer stockQuantity
) {
}
