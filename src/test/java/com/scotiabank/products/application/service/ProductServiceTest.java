package com.scotiabank.products.application.service;

import com.scotiabank.products.domain.model.Product;
import com.scotiabank.products.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort repositoryPort;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1)
                .code("FM-001")
                .name("Fondo Conservador")
                .description("Renta fija")
                .price(new BigDecimal("100.50"))
                .category("Renta Fija")
                .regDate(LocalDateTime.now())
                .state(true)
                .build();
    }

    @Test
    void create_ShouldSetRegDateAndSave() {
        Product input = Product.builder()
                .code("FM-003")
                .name("Fondo Mixto")
                .price(new BigDecimal("150.00"))
                .category("Mixto")
                .build();

        when(repositoryPort.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(3);
            return Mono.just(p);
        });

        StepVerifier.create(productService.create(input))
                .expectNextMatches(p -> p.getId().equals(3) && p.getRegDate() != null && Boolean.TRUE.equals(p.getState()))
                .verifyComplete();
    }

    @Test
    void getById_WhenExists_ShouldReturnProduct() {
        when(repositoryPort.findById(1)).thenReturn(Mono.just(sampleProduct));

        StepVerifier.create(productService.getById(1))
                .expectNext(sampleProduct)
                .verifyComplete();
    }

    @Test
    void getById_WhenNotFound_ShouldThrow404() {
        when(repositoryPort.findById(99)).thenReturn(Mono.empty());

        StepVerifier.create(productService.getById(99))
                .expectError(ResponseStatusException.class)
                .verify();
    }

    @Test
    void getAll_ShouldReturnFluxOfProducts() {
        when(repositoryPort.findAll()).thenReturn(Flux.just(sampleProduct));

        StepVerifier.create(productService.getAll())
                .expectNext(sampleProduct)
                .verifyComplete();
    }

    @Test
    void update_WhenExists_ShouldUpdateFieldsAndModDate() {
        Product updates = Product.builder()
                .code("FM-001-U")
                .name("Fondo Actualizado")
                .description("Nueva desc")
                .price(new BigDecimal("200.00"))
                .category("Renta Variable")
                .state(false)
                .build();

        when(repositoryPort.findById(1)).thenReturn(Mono.just(sampleProduct));
        when(repositoryPort.save(any(Product.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(productService.update(1, updates))
                .expectNextMatches(p -> p.getName().equals("Fondo Actualizado")
                        && p.getModDate() != null
                        && Boolean.FALSE.equals(p.getState()))
                .verifyComplete();
    }

    @Test
    void delete_WhenExists_ShouldDeleteProduct() {
        when(repositoryPort.findById(1)).thenReturn(Mono.just(sampleProduct));
        when(repositoryPort.deleteById(1)).thenReturn(Mono.empty());

        StepVerifier.create(productService.delete(1))
                .verifyComplete();

        verify(repositoryPort, times(1)).deleteById(1);
    }
}
