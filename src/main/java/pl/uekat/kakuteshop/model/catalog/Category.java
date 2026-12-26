package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "categories", uniqueConstraints = @UniqueConstraint(name = "uk_category_slug", columnNames = "slug"))
public class Category extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;
    @Column(nullable = false, length = 180)
    private String slug;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private Category parent;
    @Column(nullable = false)
    private boolean active = true;

    protected Category() {
    }
    public static Category create(String name, Category parent) {
        Category category = new Category();
        category.name = name;
        category.slug = SlugGenerator.generateSlug(name);
        category.parent = parent;
        return category;
    }
    public static Category create(String name) {
        Category category = new Category();
        category.name = name;
        category.slug = SlugGenerator.generateSlug(name);
        return category;
    }


    public String getName() {
        return name;
    }

    public String getSlug() {
        return slug;
    }

    public Category getParent() {
        return parent;
    }

    public void setParent(Category v) {
        parent = v;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean v) {
        active = v;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof Category category)) return false;

        return name.equals(category.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
