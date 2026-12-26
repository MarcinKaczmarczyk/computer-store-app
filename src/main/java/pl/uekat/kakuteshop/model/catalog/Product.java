package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

@Entity
@Table(name = "products",
        uniqueConstraints = {@UniqueConstraint(name = "uk_product_slug", columnNames = "slug"),
                @UniqueConstraint(name = "uk_product_ean", columnNames = "ean")},
        indexes = {@Index(name = "idx_product_category", columnList = "category_id"),
                @Index(name = "idx_product_status", columnList = "status")})
public class Product extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private Manufacturer manufacturer;
    @Column(nullable = false, length = 250)
    private String name;
    @Column(nullable = false, length = 200)
    /** tekst używany do tworzenia czytelnego adresu produktu w sklepie **/
    private String slug;
    @Column(length = 13)
    private String ean;
    @Column(length = 1000)
    private String shortDescription;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal vatRate = new BigDecimal("23.00");
    @Column(nullable = false)
    private int stockQuantity;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProductStatus status = ProductStatus.ACTIVE;

    protected Product() {
    }

public static Product create(String name, BigDecimal price, Category category, Manufacturer manufacturer, int stockQuantity) {
        Product product = new Product();
        product.name = name;
        product.slug = SlugGenerator.generateSlug(name);
        product.price = price;
        product.category = category;
        product.manufacturer = manufacturer;
        product.stockQuantity = stockQuantity;
        return product;
    }



    public Category getCategory() {
        return category;
    }

    public void setCategory(Category v) {
        category = v;
    }

    public Manufacturer getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(Manufacturer v) {
        manufacturer = v;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String v) {
        slug = v;
    }

    public String getEan() {
        return ean;
    }

    public void setEan(String v) {
        ean = v;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String v) {
        shortDescription = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal v) {
        price = v;
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public void setVatRate(BigDecimal v) {
        vatRate = v;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int v) {
        stockQuantity = v;
    }

    public ProductStatus getStatus() {
        return status;
    }

    public void setStatus(ProductStatus v) {
        status = v;
    }


}
