package pl.uekat.kakuteshop.model.order;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "delivery_methods", uniqueConstraints = @UniqueConstraint(name = "uk_delivery_method_name", columnNames = "name"))
public class DeliveryMethod extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    private Integer estimatedDeliveryDays;
    @Column(nullable = false)
    private boolean active = true;

    protected DeliveryMethod() {
    }

    public DeliveryMethod(String n, BigDecimal p) {
        name = n;
        price = p;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal v) {
        price = v;
    }

    public Integer getEstimatedDeliveryDays() {
        return estimatedDeliveryDays;
    }

    public void setEstimatedDeliveryDays(Integer v) {
        estimatedDeliveryDays = v;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean v) {
        active = v;
    }
}
