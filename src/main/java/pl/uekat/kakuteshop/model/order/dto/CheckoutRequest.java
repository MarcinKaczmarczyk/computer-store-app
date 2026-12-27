package pl.uekat.kakuteshop.model.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.uekat.kakuteshop.model.payment.PaymentProvider;

public class CheckoutRequest {

    @NotBlank(message = "Adres e-mail jest wymagany")
    @Email(message = "Niepoprawny format adresu e-mail")
    @Size(max = 320)
    private String customerEmail;

    @NotNull(message = "Wybierz metodę dostawy")
    private Long deliveryMethodId;

    @NotNull(message = "Wybierz metodę płatności")
    private PaymentProvider paymentProvider = PaymentProvider.PAYU;

    @Size(max = 1000)
    private String customerComment;

    // Adres dostawy (SHIPPING)
    @NotBlank(message = "Imię i nazwisko odbiorcy jest wymagane")
    @Size(max = 200)
    private String recipientName;

    @NotBlank(message = "Ulica jest wymagana")
    @Size(max = 150)
    private String street;

    @NotBlank(message = "Numer budynku jest wymagany")
    @Size(max = 20)
    private String buildingNumber;

    @Size(max = 20)
    private String apartmentNumber;

    @NotBlank(message = "Kod pocztowy jest wymagany")
    @Size(max = 20)
    private String postalCode;

    @NotBlank(message = "Miasto jest wymagane")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "Kod kraju jest wymagany")
    @Size(min = 2, max = 2, message = "Kod kraju musi mieć 2 znaki, np. PL")
    private String countryCode = "PL";

    @Size(max = 30)
    private String phoneNumber;

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public Long getDeliveryMethodId() { return deliveryMethodId; }
    public void setDeliveryMethodId(Long deliveryMethodId) { this.deliveryMethodId = deliveryMethodId; }

    public PaymentProvider getPaymentProvider() { return paymentProvider; }
    public void setPaymentProvider(PaymentProvider paymentProvider) { this.paymentProvider = paymentProvider; }

    public String getCustomerComment() { return customerComment; }
    public void setCustomerComment(String customerComment) { this.customerComment = customerComment; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getBuildingNumber() { return buildingNumber; }
    public void setBuildingNumber(String buildingNumber) { this.buildingNumber = buildingNumber; }

    public String getApartmentNumber() { return apartmentNumber; }
    public void setApartmentNumber(String apartmentNumber) { this.apartmentNumber = apartmentNumber; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}
