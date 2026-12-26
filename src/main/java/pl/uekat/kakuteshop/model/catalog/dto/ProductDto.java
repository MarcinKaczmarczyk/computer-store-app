package pl.uekat.kakuteshop.model.catalog.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import pl.uekat.kakuteshop.model.catalog.ProductStatus;

import java.math.BigDecimal;



public record ProductDto(
        Long categoryId,

        @NotNull
        Long manufacturerId,

        @NotBlank
        @Size(max = 250)
        String name,

        @NotBlank
        @Size(max = 200)
        String slug,

        @Size(max = 13)
        String ean,

        @Size(max = 1000)
        String shortDescription,

        String description,

        @NotNull
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @NotNull
        @PositiveOrZero
        @Digits(integer = 3, fraction = 2)
        BigDecimal vatRate,

        @PositiveOrZero
        int stockQuantity,

        @NotNull
        ProductStatus status
) {
    public ProductDto {
        if (vatRate == null) {
            vatRate = new BigDecimal("23.00");
        }
        if (status == null) {
            status = ProductStatus.ACTIVE;
        }
    }
}