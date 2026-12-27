package pl.uekat.kakuteshop.model.order.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        Long productId,
        String productName,
        String productSlug,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal vatRate,
        BigDecimal totalAmount
) {
}
