package pl.uekat.kakuteshop.model.catalog.dto;

public record ProductImageDto(
        Long id,
        String url,
        String altText,
        int displayOrder,
        boolean primaryImage
) {
}
