package pl.uekat.kakuteshop.model.catalog;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "product_images", uniqueConstraints = @UniqueConstraint(name = "uk_product_image_position", columnNames = {"product_id", "display_order"}))
public class ProductImage extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false, length = 1000)
    private String url;
    @Column(length = 255)
    private String altText;
    @Column(name = "display_order", nullable = false)
    private int displayOrder;
    @Column(nullable = false)
    private boolean primaryImage;

    protected ProductImage() {
    }

    public static ProductImage create(Product product, String url, String altText, int displayOrder, boolean primaryImage) {
        ProductImage productImage = new ProductImage();
        productImage.product = product;
        productImage.url = url;
        productImage.altText = altText;
        productImage.displayOrder = displayOrder;
        productImage.primaryImage = primaryImage;
        return productImage;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product v) {
        product = v;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String v) {
        url = v;
    }

    public String getAltText() {
        return altText;
    }

    public void setAltText(String v) {
        altText = v;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int v) {
        displayOrder = v;
    }

    public boolean isPrimaryImage() {
        return primaryImage;
    }

    public void setPrimaryImage(boolean v) {
        primaryImage = v;
    }
}
