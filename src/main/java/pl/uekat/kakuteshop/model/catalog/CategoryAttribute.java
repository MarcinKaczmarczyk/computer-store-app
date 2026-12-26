package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "category_attributes", uniqueConstraints = @UniqueConstraint(name = "uk_category_attribute", columnNames = {"category_id", "attribute_id"}))
public class CategoryAttribute extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attribute_id", nullable = false)
    private AttributeDefinition attribute;
    private boolean required;
    private boolean filterable;
    private int displayOrder;

    protected CategoryAttribute() {
    }

   public static CategoryAttribute create(Category category, AttributeDefinition attribute, boolean required, boolean filterable, int displayOrder) {
        CategoryAttribute categoryAttribute = new CategoryAttribute();
        categoryAttribute.category = category;
        categoryAttribute.attribute = attribute;
        categoryAttribute.required = required;
        categoryAttribute.filterable = filterable;
        categoryAttribute.displayOrder = displayOrder;
        return categoryAttribute;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category v) {
        category = v;
    }

    public AttributeDefinition getAttribute() {
        return attribute;
    }

    public void setAttribute(AttributeDefinition v) {
        attribute = v;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean v) {
        required = v;
    }

    public boolean isFilterable() {
        return filterable;
    }

    public void setFilterable(boolean v) {
        filterable = v;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int v) {
        displayOrder = v;
    }

    @Override
    public String toString() {
        return "CategoryAttribute{" +
                "\ncategory=" + category.getName() +
                ",\n attribute=" + attribute.getName() +
                ",\n required=" + required +
                ",\n filterable=" + filterable +
                ",\n displayOrder=" + displayOrder +
                '}';
    }
}
