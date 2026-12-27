package pl.uekat.kakuteshop.model.order.dto;

public record PlaceOrderResult(
        String orderNumber,
        Long paymentId,
        boolean cashOnDelivery
) {
}
