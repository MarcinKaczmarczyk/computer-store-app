package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "manufacturers",
        uniqueConstraints = @UniqueConstraint(name = "uk_manufacturer_name",
                columnNames = "name"))
public class Manufacturer extends BaseEntity {
    @Column(nullable = false, length = 150)
    private String name;
    @Column(length = 2000)
    private String description;
    @Column(length = 500)
    private String logoUrl;

    protected Manufacturer() {
    }

    public static Manufacturer create(String name, String description) {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.name = name;
        manufacturer.description = description;
        return manufacturer;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String v) {
        logoUrl = v;
    }
}
