package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "attribute_definitions", uniqueConstraints = @UniqueConstraint(name = "uk_attribute_name", columnNames = "name"))
public class AttributeDefinition extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttributeDataType dataType;
    @Column(length = 30)
    private String unit;

    protected AttributeDefinition() {
    }

    public static AttributeDefinition create(String name, AttributeDataType dataType, String unit) {
        AttributeDefinition attributeDefinition = new AttributeDefinition();
        attributeDefinition.name = name;
        attributeDefinition.dataType = dataType;
        attributeDefinition.unit = unit;
        return attributeDefinition;
    }


    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public AttributeDataType getDataType() {
        return dataType;
    }

    public void setDataType(AttributeDataType v) {
        dataType = v;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String v) {
        unit = v;
    }
}
