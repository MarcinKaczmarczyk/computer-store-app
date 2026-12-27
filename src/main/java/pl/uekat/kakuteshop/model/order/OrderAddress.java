package pl.uekat.kakuteshop.model.order;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "order_addresses", uniqueConstraints = @UniqueConstraint(name = "uk_order_address_type", columnNames = {"order_id", "type"}))
public class OrderAddress extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderAddressType type;
    @Column(nullable = false, length = 200)
    private String recipientName;
    @Column(nullable = false, length = 150)
    private String street;
    @Column(nullable = false, length = 20)
    private String buildingNumber;
    @Column(length = 20)
    private String apartmentNumber;
    @Column(nullable = false, length = 20)
    private String postalCode;
    @Column(nullable = false, length = 100)
    private String city;
    @Column(nullable = false, length = 2)
    private String countryCode;
    @Column(length = 30)
    private String phoneNumber;

    protected OrderAddress() {
    }

    public static OrderAddress create(Order order,
                                      OrderAddressType type,
                                      String recipientName,
                                      String street,
                                      String buildingNumber,
                                      String apartmentNumber,
                                      String postalCode,
                                      String city,
                                      String countryCode,
                                      String phoneNumber) {
        OrderAddress address = new OrderAddress();
        address.order = order;
        address.type = type;
        address.recipientName = recipientName;
        address.street = street;
        address.buildingNumber = buildingNumber;
        address.apartmentNumber = apartmentNumber;
        address.postalCode = postalCode;
        address.city = city;
        address.countryCode = countryCode;
        address.phoneNumber = phoneNumber;
        return address;
    }


    public Order getOrder() {
        return order;
    }

    public void setOrder(Order v) {
        order = v;
    }

    public OrderAddressType getType() {
        return type;
    }

    public void setType(OrderAddressType v) {
        type = v;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String v) {
        recipientName = v;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String v) {
        street = v;
    }

    public String getBuildingNumber() {
        return buildingNumber;
    }

    public void setBuildingNumber(String v) {
        buildingNumber = v;
    }

    public String getApartmentNumber() {
        return apartmentNumber;
    }

    public void setApartmentNumber(String v) {
        apartmentNumber = v;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String v) {
        postalCode = v;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String v) {
        city = v;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String v) {
        countryCode = v;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String v) {
        phoneNumber = v;
    }
}
