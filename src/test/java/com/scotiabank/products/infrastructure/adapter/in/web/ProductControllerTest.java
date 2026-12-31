package com.scotiabank.products.infrastructure.adapter.in.web;

import com.scotiabank.products.domain.model.Product;
import com.scotiabank.products.domain.port.in.ProductUseCase;
import com.scotiabank.products.infrastructure.adapter.in.web.dto.ProductRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProductUseCase productUseCase;

    @Test
    void getAll_ShouldReturn200() {
        Product p = Product.builder()
                .id(1)
                .code("FM-001")
                .name("Fondo 1")
                .price(new BigDecimal("100.00"))
                .category("Renta Fija")
                .regDate(LocalDateTime.now())
                .state(true)
                .build();

        when(productUseCase.getAll()).thenReturn(Flux.just(p));

        webTestClient.get()
                .uri("/api/products")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Product.class)
                .hasSize(1);
    }

    @Test
    void create_ShouldReturn201() {
        ProductRequest req = ProductRequest.builder()
                .code("FM-005")
                .name("Fondo Nuevo")
                .price(new BigDecimal("300.00"))
                .category("Mixto")
                .build();

        Product saved = req.toDomain();
        saved.setId(5);
        saved.setState(true);

        when(productUseCase.create(any(Product.class))).thenReturn(Mono.just(saved));

        webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(5)
                .jsonPath("$.code").isEqualTo("FM-005");
    }
}
