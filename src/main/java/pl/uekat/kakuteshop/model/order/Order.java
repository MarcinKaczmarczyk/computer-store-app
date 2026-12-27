package pl.uekat.kakuteshop.model.order;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;
import pl.uekat.kakuteshop.model.user.User;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orders", uniqueConstraints = @UniqueConstraint(name = "uk_order_number", columnNames = "order_number"), indexes = {@Index(name = "idx_order_user", columnList = "user_id"), @Index(name = "idx_order_status", columnList = "status")})
public class Order extends BaseEntity {
    @Column(name = "order_number", nullable = false, length = 50)
    private String orderNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(nullable = false, length = 320)
    private String customerEmail;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status = OrderStatus.NEW;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_method_id", nullable = false)
    private DeliveryMethod deliveryMethod;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal productsAmount;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal deliveryAmount;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;
    @Column(nullable = false)
    private Instant placedAt;
    @Column(length = 1000)
    private String customerComment;

    protected Order() {
    }

    public static Order create(String orderNumber,
                               User user,
                               String customerEmail,
                               DeliveryMethod deliveryMethod,
                               BigDecimal productsAmount,
                               BigDecimal deliveryAmount,
                               BigDecimal discountAmount,
                               BigDecimal totalAmount,
                               String customerComment) {
        Order order = new Order();
        order.orderNumber = orderNumber;
        order.user = user;
        order.customerEmail = customerEmail;
        order.deliveryMethod = deliveryMethod;
        order.productsAmount = productsAmount;
        order.deliveryAmount = deliveryAmount;
        order.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        order.totalAmount = totalAmount;
        order.placedAt = Instant.now();
        order.customerComment = customerComment;
        order.status = OrderStatus.NEW;
        return order;
    }


    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String v) {
        orderNumber = v;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User v) {
        user = v;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String v) {
        customerEmail = v;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus v) {
        status = v;
    }

    public DeliveryMethod getDeliveryMethod() {
        return deliveryMethod;
    }

    public void setDeliveryMethod(DeliveryMethod v) {
        deliveryMethod = v;
    }

    public BigDecimal getProductsAmount() {
        return productsAmount;
    }

    public void setProductsAmount(BigDecimal v) {
        productsAmount = v;
    }

    public BigDecimal getDeliveryAmount() {
        return deliveryAmount;
    }

    public void setDeliveryAmount(BigDecimal v) {
        deliveryAmount = v;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal v) {
        discountAmount = v;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal v) {
        totalAmount = v;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(Instant v) {
        placedAt = v;
    }

    public String getCustomerComment() {
        return customerComment;
    }

    public void setCustomerComment(String v) {
        customerComment = v;
    }
}
