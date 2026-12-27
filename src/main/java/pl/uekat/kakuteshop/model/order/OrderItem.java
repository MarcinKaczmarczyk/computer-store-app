package pl.uekat.kakuteshop.model.order;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.common.BaseEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items", uniqueConstraints = @UniqueConstraint(name = "uk_order_item_product", columnNames = {"order_id", "product_id"}))
public class OrderItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false, length = 250)
    private String productName;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal vatRate;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    protected OrderItem() {
    }

    public static OrderItem create(Order order, Product product, int quantity) {
        OrderItem item = new OrderItem();
        item.order = order;
        item.product = product;
        item.productName = product.getName();
        item.setQuantity(quantity);
        item.unitPrice = product.getPrice();
        item.vatRate = product.getVatRate();
        item.discountAmount = BigDecimal.ZERO;
        item.totalAmount = product.getPrice().multiply(BigDecimal.valueOf(quantity));
        return item;
    }


    public Order getOrder() {
        return order;
    }

    public void setOrder(Order v) {
        order = v;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product v) {
        product = v;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String v) {
        productName = v;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int v) {
        if (v < 1) throw new IllegalArgumentException("Quantity must be positive");
        quantity = v;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal v) {
        unitPrice = v;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public void setVatRate(BigDecimal v) {
        vatRate = v;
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
}
