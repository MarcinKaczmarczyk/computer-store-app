package pl.uekat.kakuteshop.model.review;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.common.BaseEntity;
import pl.uekat.kakuteshop.model.user.User;

@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(name = "uk_review_user_product", columnNames = {"user_id", "product_id"}), indexes = @Index(name = "idx_review_product_status", columnList = "product_id,status"))
public class Review extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false)
    private int rating;
    @Column(length = 200)
    private String title;
    @Column(length = 5000)
    private String content;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewStatus status = ReviewStatus.PENDING;
    @Column(nullable = false)
    private boolean verifiedPurchase;

    protected Review() {
    }

    public Review(User u, Product p, int r) {
        user = u;
        product = p;
        setRating(r);
    }

    public User getUser() {
        return user;
    }

    public void setUser(User v) {
        user = v;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product v) {
        product = v;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int v) {
        if (v < 1 || v > 5) throw new IllegalArgumentException("Rating must be between 1 and 5");
        rating = v;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String v) {
        title = v;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String v) {
        content = v;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ReviewStatus v) {
        status = v;
    }

    public boolean isVerifiedPurchase() {
        return verifiedPurchase;
    }

    public void setVerifiedPurchase(boolean v) {
        verifiedPurchase = v;
    }
}
