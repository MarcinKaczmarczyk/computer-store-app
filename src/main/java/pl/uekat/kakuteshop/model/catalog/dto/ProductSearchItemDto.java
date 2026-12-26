package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.ProductStatus;

import java.math.BigDecimal;

public record ProductSearchItemDto(
        Long id,
        String name,
        String slug,
        String shortDescription,
        BigDecimal price,
        int stockQuantity,
        ProductStatus status,
        Long categoryId,
        String categoryName,
        String categorySlug,
        Long manufacturerId,
        String manufacturerName
) {
}
