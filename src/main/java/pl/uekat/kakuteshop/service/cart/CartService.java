package pl.uekat.kakuteshop.service.cart;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.uekat.kakuteshop.model.cart.Cart;
import pl.uekat.kakuteshop.model.cart.CartItem;
import pl.uekat.kakuteshop.model.cart.dto.CartDto;
import pl.uekat.kakuteshop.model.cart.dto.CartItemDto;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.catalog.ProductStatus;
import pl.uekat.kakuteshop.model.user.User;
import pl.uekat.kakuteshop.repository.cart.CartItemRepository;
import pl.uekat.kakuteshop.repository.cart.CartRepository;
import pl.uekat.kakuteshop.repository.catalog.ProductRepository;
import pl.uekat.kakuteshop.repository.user.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartDto getCart(Long userId, String sessionKey) {
        Optional<Cart> cartOpt = resolveExistingCart(userId, sessionKey);
        if (cartOpt.isEmpty()) {
            return CartDto.empty();
        }
        return toCartDto(cartItemRepository.findAllByCartIdOrderByCreatedAtAsc(cartOpt.get().getId()));
    }

    @Transactional
    public void addItem(Long userId, String sessionKey, Long productId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Ilość musi wynosić co najmniej 1.");
        }

        Product product = productRepository.findById(productId)
                .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produkt nie jest dostępny."));

        Cart cart = getOrCreateCart(userId, sessionKey);
        Optional<CartItem> existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        int targetQuantity = existingItemOpt.map(i -> i.getQuantity() + quantity).orElse(quantity);
        if (targetQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Brak wystarczającej liczby sztuk w magazynie (dostępne: " + product.getStockQuantity() + ")."
            );
        }

        if (existingItemOpt.isPresent()) {
            existingItemOpt.get().setQuantity(targetQuantity);
        } else {
            cartItemRepository.save(new CartItem(cart, product, targetQuantity));
        }
    }

    @Transactional
    public void updateItemQuantity(Long userId, String sessionKey, Long productId, int quantity) {
        Optional<Cart> cartOpt = resolveExistingCart(userId, sessionKey);
        if (cartOpt.isEmpty()) {
            return;
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cartOpt.get().getId(), productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono produktu w koszyku."));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }

        int stock = item.getProduct().getStockQuantity();
        if (quantity > stock) {
            throw new IllegalArgumentException(
                    "Maksymalna dostępna liczba sztuk dla tego produktu to: " + stock + "."
            );
        }

        item.setQuantity(quantity);
    }

    @Transactional
    public void removeItem(Long userId, String sessionKey, Long productId) {
        resolveExistingCart(userId, sessionKey)
                .flatMap(cart -> cartItemRepository.findByCartIdAndProductId(cart.getId(), productId))
                .ifPresent(cartItemRepository::delete);
    }

    @Transactional
    public void clearCart(Long userId, String sessionKey) {
        resolveExistingCart(userId, sessionKey).ifPresent(cart -> {
            List<CartItem> items = cartItemRepository.findAllByCartIdOrderByCreatedAtAsc(cart.getId());
            cartItemRepository.deleteAll(items);
        });
    }

    @Transactional
    public List<CartItem> getCartItemsForCheckout(Long userId, String sessionKey) {
        Optional<Cart> cartOpt = resolveExistingCart(userId, sessionKey);
        if (cartOpt.isEmpty()) {
            return List.of();
        }
        return cartItemRepository.findAllByCartIdOrderByCreatedAtAsc(cartOpt.get().getId());
    }

    private Optional<Cart> resolveExistingCart(Long userId, String sessionKey) {
        if (userId != null) {
            Optional<Cart> userCart = cartRepository.findByUserId(userId);
            Optional<Cart> guestCart = (sessionKey != null && !sessionKey.isBlank())
                    ? cartRepository.findBySessionId(sessionKey)
                    : Optional.empty();

            if (guestCart.isPresent()) {
                Cart target = userCart.orElseGet(() -> createUserCart(userId));
                mergeGuestCartIntoUserCart(guestCart.get(), target);
                return Optional.of(target);
            }
            return userCart;
        }

        if (sessionKey == null || sessionKey.isBlank()) {
            return Optional.empty();
        }
        return cartRepository.findBySessionId(sessionKey);
    }

    private Cart getOrCreateCart(Long userId, String sessionKey) {
        return resolveExistingCart(userId, sessionKey).orElseGet(() -> {
            if (userId != null) {
                return createUserCart(userId);
            }
            Cart guestCart = new Cart(sessionKey);
            guestCart.setExpiresAt(Instant.now().plus(14, ChronoUnit.DAYS));
            return cartRepository.save(guestCart);
        });
    }

    private Cart createUserCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika."));
        return cartRepository.save(new Cart(user));
    }

    private void mergeGuestCartIntoUserCart(Cart guestCart, Cart userCart) {
        if (guestCart.getId().equals(userCart.getId())) {
            return;
        }
        List<CartItem> guestItems = cartItemRepository.findAllByCartIdOrderByCreatedAtAsc(guestCart.getId());
        for (CartItem guestItem : guestItems) {
            Product product = guestItem.getProduct();
            if (product.getStatus() != ProductStatus.ACTIVE || product.getStockQuantity() <= 0) {
                continue;
            }
            Optional<CartItem> existing = cartItemRepository.findByCartIdAndProductId(userCart.getId(), product.getId());
            if (existing.isPresent()) {
                int mergedQty = Math.min(existing.get().getQuantity() + guestItem.getQuantity(), product.getStockQuantity());
                existing.get().setQuantity(mergedQty);
            } else {
                int safeQty = Math.min(guestItem.getQuantity(), product.getStockQuantity());
                cartItemRepository.save(new CartItem(userCart, product, safeQty));
            }
        }
        cartItemRepository.deleteAll(guestItems);
        cartItemRepository.flush();
        cartRepository.delete(guestCart);
    }

    private CartDto toCartDto(List<CartItem> items) {
        List<CartItemDto> itemDtos = items.stream()
                .map(item -> {
                    Product p = item.getProduct();
                    BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new CartItemDto(
                            item.getId(),
                            p.getId(),
                            p.getName(),
                            p.getSlug(),
                            p.getPrice(),
                            item.getQuantity(),
                            p.getStockQuantity(),
                            lineTotal
                    );
                })
                .toList();

        int totalItems = itemDtos.stream().mapToInt(CartItemDto::quantity).sum();
        BigDecimal totalAmount = itemDtos.stream()
                .map(CartItemDto::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartDto(itemDtos, totalItems, totalAmount);
    }
}
