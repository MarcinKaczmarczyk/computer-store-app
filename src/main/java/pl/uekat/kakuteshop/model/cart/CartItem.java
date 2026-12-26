package pl.uekat.kakuteshop.model.cart;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.common.BaseEntity;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(name = "uk_cart_product", columnNames = {"cart_id", "product_id"}))
public class CartItem extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false)
    private int quantity;

    protected CartItem() {
    }

    public CartItem(Cart c, Product p, int q) {
        cart = c;
        product = p;
        setQuantity(q);
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart v) {
        cart = v;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product v) {
        product = v;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int v) {
        if (v < 1) throw new IllegalArgumentException("Quantity must be positive");
        quantity = v;
    }
}
