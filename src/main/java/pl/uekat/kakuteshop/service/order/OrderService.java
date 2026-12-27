package pl.uekat.kakuteshop.service.order;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.uekat.kakuteshop.model.cart.CartItem;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.catalog.ProductStatus;
import pl.uekat.kakuteshop.model.order.*;
import pl.uekat.kakuteshop.model.order.dto.*;
import pl.uekat.kakuteshop.model.payment.Payment;
import pl.uekat.kakuteshop.model.payment.PaymentProvider;
import pl.uekat.kakuteshop.model.payment.dto.PaymentDto;
import pl.uekat.kakuteshop.model.user.User;
import pl.uekat.kakuteshop.repository.order.OrderAddressRepository;
import pl.uekat.kakuteshop.repository.order.OrderItemRepository;
import pl.uekat.kakuteshop.repository.order.OrderRepository;
import pl.uekat.kakuteshop.repository.user.UserRepository;
import pl.uekat.kakuteshop.service.cart.CartService;
import pl.uekat.kakuteshop.service.payment.PaymentService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderAddressRepository orderAddressRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final DeliveryMethodService deliveryMethodService;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        OrderAddressRepository orderAddressRepository,
                        UserRepository userRepository,
                        CartService cartService,
                        DeliveryMethodService deliveryMethodService,
                        PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderAddressRepository = orderAddressRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.deliveryMethodService = deliveryMethodService;
        this.paymentService = paymentService;
    }

    @Transactional
    public PlaceOrderResult placeOrder(Long userId, String sessionKey, CheckoutRequest request) {
        List<CartItem> cartItems = cartService.getCartItemsForCheckout(userId, sessionKey);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Twój koszyk jest pusty.");
        }

        DeliveryMethod deliveryMethod = deliveryMethodService.getActiveDeliveryMethodEntity(request.getDeliveryMethodId());
        User user = (userId != null)
                ? userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono użytkownika."))
                : null;

        BigDecimal productsAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new IllegalStateException("Produkt „" + product.getName() + "” nie jest już dostępny.");
            }
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalStateException(
                        "Brak wystarczającej ilości produktu „" + product.getName()
                                + "” (dostępne: " + product.getStockQuantity() + ")."
                );
            }
            productsAmount = productsAmount.add(
                    product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()))
            );
        }

        BigDecimal deliveryAmount = deliveryMethod.getPrice();
        BigDecimal totalAmount = productsAmount.add(deliveryAmount);
        boolean cashOnDelivery = request.getPaymentProvider() == PaymentProvider.CASH_ON_DELIVERY;

        Order order = Order.create(
                generateUniqueOrderNumber(),
                user,
                User.normalizeEmail(request.getCustomerEmail()),
                deliveryMethod,
                productsAmount,
                deliveryAmount,
                BigDecimal.ZERO,
                totalAmount,
                trimToNull(request.getCustomerComment())
        );
        order.setStatus(cashOnDelivery ? OrderStatus.PROCESSING : OrderStatus.AWAITING_PAYMENT);
        Order savedOrder = orderRepository.save(order);

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            orderItemRepository.save(OrderItem.create(savedOrder, product, cartItem.getQuantity()));
        }

        OrderAddress shippingAddress = OrderAddress.create(
                savedOrder,
                OrderAddressType.SHIPPING,
                request.getRecipientName().trim(),
                request.getStreet().trim(),
                request.getBuildingNumber().trim(),
                trimToNull(request.getApartmentNumber()),
                request.getPostalCode().trim(),
                request.getCity().trim(),
                request.getCountryCode().trim().toUpperCase(Locale.ROOT),
                trimToNull(request.getPhoneNumber())
        );
        orderAddressRepository.save(shippingAddress);

        Payment payment = paymentService.createMockPayment(savedOrder, request.getPaymentProvider());
        cartService.clearCart(userId, sessionKey);

        return new PlaceOrderResult(savedOrder.getOrderNumber(), payment.getId(), cashOnDelivery);
    }

    @Transactional(readOnly = true)
    public OrderDetailsDto getOrderDetails(String orderNumber,
                                           Long currentUserId,
                                           boolean isStaff,
                                           Set<String> guestOrderNumbers) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono zamówienia."));

        checkAccess(order, currentUserId, isStaff, guestOrderNumbers);

        List<OrderItemDto> items = orderItemRepository.findAllByOrderIdOrderByIdAsc(order.getId()).stream()
                .map(i -> new OrderItemDto(
                        i.getProduct().getId(),
                        i.getProductName(),
                        i.getProduct().getSlug(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getVatRate(),
                        i.getTotalAmount()
                ))
                .toList();

        List<OrderAddressDto> addresses = orderAddressRepository.findAllByOrderId(order.getId()).stream()
                .map(a -> new OrderAddressDto(
                        a.getType(),
                        a.getRecipientName(),
                        a.getStreet(),
                        a.getBuildingNumber(),
                        a.getApartmentNumber(),
                        a.getPostalCode(),
                        a.getCity(),
                        a.getCountryCode(),
                        a.getPhoneNumber()
                ))
                .toList();

        PaymentDto latestPayment = paymentService.getLatestPaymentForOrder(order.getId());

        return new OrderDetailsDto(
                order.getOrderNumber(),
                order.getCustomerEmail(),
                order.getStatus(),
                order.getDeliveryMethod().getName(),
                order.getProductsAmount(),
                order.getDeliveryAmount(),
                order.getDiscountAmount(),
                order.getTotalAmount(),
                order.getPlacedAt(),
                order.getCustomerComment(),
                items,
                addresses,
                latestPayment
        );
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryDto> getUserOrders(Long userId) {
        return orderRepository.findAllByUserIdOrderByPlacedAtDesc(userId).stream()
                .map(o -> new OrderSummaryDto(
                        o.getOrderNumber(),
                        o.getStatus(),
                        o.getTotalAmount(),
                        o.getPlacedAt()
                ))
                .toList();
    }

    private void checkAccess(Order order, Long currentUserId, boolean isStaff, Set<String> guestOrderNumbers) {
        if (isStaff) {
            return;
        }
        if (order.getUser() != null) {
            if (currentUserId == null || !order.getUser().getId().equals(currentUserId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Brak dostępu do tego zamówienia.");
            }
            return;
        }
        if (guestOrderNumbers == null || !guestOrderNumbers.contains(order.getOrderNumber())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Brak dostępu do tego zamówienia.");
        }
    }

    private String generateUniqueOrderNumber() {
        String datePart = ORDER_DATE_FMT.format(LocalDate.now());
        String candidate;
        do {
            String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
            candidate = "KAK-" + datePart + "-" + randomPart;
        } while (orderRepository.existsByOrderNumber(candidate));
        return candidate;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
