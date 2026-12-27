package pl.uekat.kakuteshop.model.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(
        List<CartItemDto> items,
        int totalItems,
        BigDecimal totalAmount
) {
    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }

    public static CartDto empty() {
        return new CartDto(List.of(), 0, BigDecimal.ZERO);
    }
}
