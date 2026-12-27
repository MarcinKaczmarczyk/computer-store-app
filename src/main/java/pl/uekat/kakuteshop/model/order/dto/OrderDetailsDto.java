package pl.uekat.kakuteshop.model.order.dto;

import pl.uekat.kakuteshop.model.order.OrderStatus;
import pl.uekat.kakuteshop.model.payment.dto.PaymentDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDetailsDto(
        String orderNumber,
        String customerEmail,
        OrderStatus status,
        String deliveryMethodName,
        BigDecimal productsAmount,
        BigDecimal deliveryAmount,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        Instant placedAt,
        String customerComment,
        List<OrderItemDto> items,
        List<OrderAddressDto> addresses,
        PaymentDto latestPayment
) {
}
