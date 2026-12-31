package com.scotiabank.products.infrastructure.adapter.in.web;

import com.scotiabank.products.domain.model.Product;
import com.scotiabank.products.domain.port.in.ProductUseCase;
import com.scotiabank.products.infrastructure.adapter.in.web.dto.ProductRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductUseCase productUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> create(@Valid @RequestBody ProductRequest request) {
        return productUseCase.create(request.toDomain());
    }

    @GetMapping("/{id}")
    public Mono<Product> getById(@PathVariable Integer id) {
        return productUseCase.getById(id);
    }

    @GetMapping
    public Flux<Product> getAll() {
        return productUseCase.getAll();
    }

    @PutMapping("/{id}")
    public Mono<Product> update(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return productUseCase.update(id, request.toDomain());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Integer id) {
        return productUseCase.delete(id);
    }
}
