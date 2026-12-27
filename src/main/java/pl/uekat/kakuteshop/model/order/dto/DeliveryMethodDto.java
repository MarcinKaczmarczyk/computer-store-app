package pl.uekat.kakuteshop.model.order.dto;

import java.math.BigDecimal;

public record DeliveryMethodDto(
        Long id,
        String name,
        BigDecimal price,
        Integer estimatedDeliveryDays
) {
}
