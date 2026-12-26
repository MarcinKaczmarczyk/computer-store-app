package pl.uekat.kakuteshop.model.payment;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;
import pl.uekat.kakuteshop.model.order.Order;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(name = "uk_payment_external_id", columnNames = "external_transaction_id"))
public class Payment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentProvider provider;
    @Column(name = "external_transaction_id", length = 200)
    private String externalTransactionId;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency = "PLN";
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus status = PaymentStatus.CREATED;
    private Instant paidAt;

    protected Payment() {
    }

    public Payment(Order o, PaymentProvider p, BigDecimal a) {
        order = o;
        provider = p;
        amount = a;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order v) {
        order = v;
    }

    public PaymentProvider getProvider() {
        return provider;
    }

    public void setProvider(PaymentProvider v) {
        provider = v;
    }

    public String getExternalTransactionId() {
        return externalTransactionId;
    }

    public void setExternalTransactionId(String v) {
        externalTransactionId = v;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal v) {
        amount = v;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String v) {
        currency = v;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus v) {
        status = v;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Instant v) {
        paidAt = v;
    }
}
