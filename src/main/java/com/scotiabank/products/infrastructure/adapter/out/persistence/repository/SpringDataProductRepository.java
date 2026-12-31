package com.scotiabank.products.infrastructure.adapter.out.persistence.repository;

import com.scotiabank.products.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataProductRepository extends ReactiveCrudRepository<ProductEntity, Integer> {
}
