package com.scotiabank.products.infrastructure.adapter.out.persistence.mapper;

import com.scotiabank.products.domain.model.Product;
import com.scotiabank.products.infrastructure.adapter.out.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toDomain(ProductEntity entity) {
        if (entity == null) return null;
        return Product.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .category(entity.getCategory())
                .regDate(entity.getRegDate())
                .modDate(entity.getModDate())
                .state(entity.getState())
                .build();
    }

    public ProductEntity toEntity(Product domain) {
        if (domain == null) return null;
        return ProductEntity.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .description(domain.getDescription())
                .price(domain.getPrice())
                .category(domain.getCategory())
                .regDate(domain.getRegDate())
                .modDate(domain.getModDate())
                .state(domain.getState())
                .build();
    }
}
