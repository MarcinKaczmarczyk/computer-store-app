package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "product_attribute_values", uniqueConstraints = @UniqueConstraint(name = "uk_product_attribute_value", columnNames = {"product_id", "attribute_id"}))
public class ProductAttributeValue extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attribute_id", nullable = false)
    private AttributeDefinition attribute;
    @Column(name = "attribute_value", nullable = false, length = 1000)
    private String value;

    protected ProductAttributeValue() {
    }

    public static ProductAttributeValue create(Product product, AttributeDefinition attribute, String value) {
        ProductAttributeValue productAttributeValue = new ProductAttributeValue();
        productAttributeValue.product = product;
        productAttributeValue.attribute = attribute;
        productAttributeValue.value = value;
        return productAttributeValue;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product v) {
        product = v;
    }

    public AttributeDefinition getAttribute() {
        return attribute;
    }

    public void setAttribute(AttributeDefinition v) {
        attribute = v;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String v) {
        value = v;
    }
}
