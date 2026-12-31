package com.scotiabank.products.application.service;

import com.scotiabank.products.domain.model.Product;
import com.scotiabank.products.domain.port.in.ProductUseCase;
import com.scotiabank.products.domain.port.out.ProductRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort repositoryPort;

    @Override
    public Mono<Product> create(Product product) {
        product.setRegDate(LocalDateTime.now());
        product.setState(product.getState() != null ? product.getState() : true);
        return repositoryPort.save(product);
    }

    @Override
    public Mono<Product> getById(Integer id) {
        return repositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado con id: " + id)));
    }

    @Override
    public Flux<Product> getAll() {
        return repositoryPort.findAll();
    }

    @Override
    public Mono<Product> update(Integer id, Product product) {
        return getById(id)
                .flatMap(existing -> {
                    existing.setCode(product.getCode());
                    existing.setName(product.getName());
                    existing.setDescription(product.getDescription());
                    existing.setPrice(product.getPrice());
                    existing.setCategory(product.getCategory());
                    if (product.getState() != null) {
                        existing.setState(product.getState());
                    }
                    existing.setModDate(LocalDateTime.now());
                    return repositoryPort.save(existing);
                });
    }

    @Override
    public Mono<Void> delete(Integer id) {
        return getById(id)
                .flatMap(existing -> repositoryPort.deleteById(existing.getId()));
    }
}
