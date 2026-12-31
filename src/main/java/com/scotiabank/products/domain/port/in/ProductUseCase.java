package com.scotiabank.products.domain.port.in;

import com.scotiabank.products.domain.model.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductUseCase {
    Mono<Product> create(Product product);
    Mono<Product> getById(Integer id);
    Flux<Product> getAll();
    Mono<Product> update(Integer id, Product product);
    Mono<Void> delete(Integer id);
}
