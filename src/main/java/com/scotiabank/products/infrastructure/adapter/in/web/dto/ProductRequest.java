package com.scotiabank.products.infrastructure.adapter.in.web.dto;

import com.scotiabank.products.domain.model.Product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 10, message = "El código no debe exceder los 10 caracteres")
    private String code;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no debe exceder los 100 caracteres")
    private String name;

    @Size(max = 200, message = "La descripción no debe exceder los 200 caracteres")
    private String description;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @Digits(integer = 8, fraction = 2, message = "Formato de precio inválido (máx 8 enteros, 2 decimales)")
    private BigDecimal price;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 100, message = "La categoría no debe exceder los 100 caracteres")
    private String category;

    private Boolean state;

    public Product toDomain() {
        return Product.builder()
                .code(this.code)
                .name(this.name)
                .description(this.description)
                .price(this.price)
                .category(this.category)
                .state(this.state)
                .build();
    }
}
