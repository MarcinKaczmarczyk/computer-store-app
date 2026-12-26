package pl.uekat.kakuteshop.model.cart;

import jakarta.persistence.*;
import pl.uekat.kakuteshop.model.common.BaseEntity;
import pl.uekat.kakuteshop.model.user.User;

import java.time.Instant;

@Entity
@Table(name = "carts", uniqueConstraints = {@UniqueConstraint(name = "uk_cart_user", columnNames = "user_id"), @UniqueConstraint(name = "uk_cart_session", columnNames = "session_id")})
public class Cart extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "session_id", length = 100)
    private String sessionId;
    private Instant expiresAt;

    protected Cart() {
    }

    public Cart(User u) {
        user = u;
    }

    public Cart(String s) {
        sessionId = s;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User v) {
        user = v;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String v) {
        sessionId = v;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant v) {
        expiresAt = v;
    }
}
