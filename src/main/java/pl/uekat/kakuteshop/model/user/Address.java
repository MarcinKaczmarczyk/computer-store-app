package pl.uekat.kakuteshop.model.user;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "addresses")
public class Address extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AddressType type;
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
    private String countryCode = "PL";
    @Column(length = 30)
    private String phoneNumber;
    @Column(nullable = false)
    private boolean defaultAddress;

    protected Address() {
    }

    public Address(User user, AddressType type) {
        this.user = user;
        this.type = type;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User v) {
        user = v;
    }

    public AddressType getType() {
        return type;
    }

    public void setType(AddressType v) {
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

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(boolean v) {
        defaultAddress = v;
    }
}
