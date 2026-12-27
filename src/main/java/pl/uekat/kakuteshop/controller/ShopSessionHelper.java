package pl.uekat.kakuteshop.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import pl.uekat.kakuteshop.model.user.UserRole;
import pl.uekat.kakuteshop.security.CustomUserDetails;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class ShopSessionHelper {

    private static final String CART_KEY_ATTR = "KAKUTE_CART_SESSION_KEY";
    private static final String GUEST_ORDERS_ATTR = "KAKUTE_GUEST_ORDERS";

    public String getOrCreateCartKey(HttpSession session) {
        Object existing = session.getAttribute(CART_KEY_ATTR);
        if (existing instanceof String key && !key.isBlank()) {
            return key;
        }
        String created = UUID.randomUUID().toString();
        session.setAttribute(CART_KEY_ATTR, created);
        return created;
    }

    public String getCartKeyIfPresent(HttpSession session) {
        Object existing = session.getAttribute(CART_KEY_ATTR);
        return (existing instanceof String key && !key.isBlank()) ? key : null;
    }

    public void rememberGuestOrder(HttpSession session, String orderNumber) {
        Set<String> orders = new HashSet<>(getGuestOrders(session));
        orders.add(orderNumber);
        session.setAttribute(GUEST_ORDERS_ATTR, orders);
    }

    @SuppressWarnings("unchecked")
    public Set<String> getGuestOrders(HttpSession session) {
        Object attr = session.getAttribute(GUEST_ORDERS_ATTR);
        if (attr instanceof Set<?> raw) {
            return (Set<String>) raw;
        }
        return Set.of();
    }

    public Long getUserId(CustomUserDetails userDetails) {
        return userDetails != null ? userDetails.getUserId() : null;
    }

    public boolean isStaff(CustomUserDetails userDetails) {
        if (userDetails == null) {
            return false;
        }
        UserRole role = userDetails.getUser().getRole();
        return role == UserRole.ADMIN || role == UserRole.EMPLOYEE;
    }
}
