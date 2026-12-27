package pl.uekat.kakuteshop.model.order.dto;

import pl.uekat.kakuteshop.model.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryDto(
        String orderNumber,
        OrderStatus status,
        BigDecimal totalAmount,
        Instant placedAt
) {
}
