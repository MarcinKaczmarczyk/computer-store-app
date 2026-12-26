package pl.uekat.kakuteshop.service.importcatalog;

import pl.uekat.kakuteshop.model.catalog.AttributeDataType;
import pl.uekat.kakuteshop.model.catalog.ProductStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

record CatalogImportDto(
        List<ManufacturerDto> manufacturers,
        List<AttributeDefinitionDto> attributes,
        List<CategoryDto> categories,
        List<ProductImportDto> products
) {
    public record ManufacturerDto(String name,
                                  String description,
                                  String logoUrl,
                                  String websiteUrl) {}

    public record AttributeDefinitionDto(String name,
                                         AttributeDataType dataType,
                                         String unit) {}

    public record CategoryDto(
            String name,
            String slug,
            String parentSlug,
            List<CategoryAttributeDto> attributes
    ) {}

    public record CategoryAttributeDto(
            String attributeName,
            boolean required,
            boolean filterable,
            int displayOrder
    ) {}

    public record ProductImportDto(
            String name,
            String slug,
            String ean,
            String shortDescription,
            String description,
            BigDecimal price,
            BigDecimal vatRate,
            Integer stockQuantity,
            ProductStatus status,
            String categorySlug,
            String manufacturerName,
            Map<String, String> attributes,
            List<String> images
    ) {}
}