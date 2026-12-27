package pl.uekat.kakuteshop.model.order.dto;

import pl.uekat.kakuteshop.model.order.OrderAddressType;

public record OrderAddressDto(
        OrderAddressType type,
        String recipientName,
        String street,
        String buildingNumber,
        String apartmentNumber,
        String postalCode,
        String city,
        String countryCode,
        String phoneNumber
) {
}
