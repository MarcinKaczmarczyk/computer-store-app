package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.ProductStatus;

import java.math.BigDecimal;

public record ProductDetailsDto(
        Long id,
        String name,
        String slug,
        String ean,
        String shortDescription,
        String description,
        BigDecimal price,
        BigDecimal vatRate,
        int stockQuantity,
        ProductStatus status,
        Long categoryId,
        String categoryName,
        String categorySlug,
        Long manufacturerId,
        String manufacturerName
) {
}
