package pl.uekat.kakuteshop.model.payment.dto;

import pl.uekat.kakuteshop.model.payment.PaymentProvider;
import pl.uekat.kakuteshop.model.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentDto(
        Long id,
        String orderNumber,
        PaymentProvider provider,
        String externalTransactionId,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        Instant paidAt
) {
}
