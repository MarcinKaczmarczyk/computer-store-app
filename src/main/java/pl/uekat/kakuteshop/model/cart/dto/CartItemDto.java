package pl.uekat.kakuteshop.model.cart.dto;

import java.math.BigDecimal;

public record CartItemDto(
        Long itemId,
        Long productId,
        String productName,
        String productSlug,
        BigDecimal unitPrice,
        int quantity,
        int availableStock,
        BigDecimal lineTotal
) {
}

