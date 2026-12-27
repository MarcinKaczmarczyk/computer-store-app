package pl.uekat.kakuteshop.service.payment;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.order.Order;
import pl.uekat.kakuteshop.model.order.OrderItem;
import pl.uekat.kakuteshop.model.order.OrderStatus;
import pl.uekat.kakuteshop.model.payment.Payment;
import pl.uekat.kakuteshop.model.payment.PaymentProvider;
import pl.uekat.kakuteshop.model.payment.PaymentStatus;
import pl.uekat.kakuteshop.model.payment.dto.PaymentDto;
import pl.uekat.kakuteshop.repository.order.OrderItemRepository;
import pl.uekat.kakuteshop.repository.order.OrderRepository;
import pl.uekat.kakuteshop.repository.payment.PaymentRepository;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          OrderItemRepository orderItemRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public Payment createMockPayment(Order order, PaymentProvider provider) {
        Payment payment = new Payment(order, provider, order.getTotalAmount());
        payment.setExternalTransactionId("MOCK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT));
        payment.setStatus(PaymentStatus.PENDING);
        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public PaymentDto getPaymentForCheckoutView(Long paymentId,
                                                Long currentUserId,
                                                boolean isStaff,
                                                Set<String> guestOrderNumbers) {
        Payment payment = getAuthorizedPayment(paymentId, currentUserId, isStaff, guestOrderNumbers);
        return toDto(payment);
    }

    @Transactional
    public String simulateSuccess(Long paymentId,
                                  Long currentUserId,
                                  boolean isStaff,
                                  Set<String> guestOrderNumbers) {
        Payment payment = getAuthorizedPayment(paymentId, currentUserId, isStaff, guestOrderNumbers);
        ensurePaymentCanBeProcessed(payment);

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(Instant.now());
        payment.getOrder().setStatus(OrderStatus.PAID);

        return payment.getOrder().getOrderNumber();
    }

    @Transactional
    public String simulateFailure(Long paymentId,
                                  Long currentUserId,
                                  boolean isStaff,
                                  Set<String> guestOrderNumbers) {
        Payment payment = getAuthorizedPayment(paymentId, currentUserId, isStaff, guestOrderNumbers);
        ensurePaymentCanBeProcessed(payment);

        payment.setStatus(PaymentStatus.FAILED);
        // Zamówienie zostaje w AWAITING_PAYMENT, aby można było ponowić płatność
        return payment.getOrder().getOrderNumber();
    }

    @Transactional
    public String simulateCancel(Long paymentId,
                                 Long currentUserId,
                                 boolean isStaff,
                                 Set<String> guestOrderNumbers) {
        Payment payment = getAuthorizedPayment(paymentId, currentUserId, isStaff, guestOrderNumbers);
        ensurePaymentCanBeProcessed(payment);

        payment.setStatus(PaymentStatus.CANCELLED);
        Order order = payment.getOrder();
        if (order.getStatus() != OrderStatus.CANCELLED) {
            order.setStatus(OrderStatus.CANCELLED);
            restoreStock(order.getId());
        }

        return order.getOrderNumber();
    }

    @Transactional
    public Long retryPayment(String orderNumber,
                             PaymentProvider provider,
                             Long currentUserId,
                             boolean isStaff,
                             Set<String> guestOrderNumbers) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono zamówienia."));

        checkOrderAccess(order, currentUserId, isStaff, guestOrderNumbers);

        if (order.getStatus() != OrderStatus.AWAITING_PAYMENT) {
            throw new IllegalStateException("Dla tego zamówienia nie można ponowić płatności.");
        }

        PaymentProvider selectedProvider = (provider != null && provider != PaymentProvider.CASH_ON_DELIVERY)
                ? provider
                : PaymentProvider.PAYU;

        Payment newPayment = createMockPayment(order, selectedProvider);
        return newPayment.getId();
    }

    @Transactional(readOnly = true)
    public PaymentDto getLatestPaymentForOrder(Long orderId) {
        return paymentRepository.findFirstByOrderIdOrderByCreatedAtDesc(orderId)
                .map(this::toDto)
                .orElse(null);
    }

    private Payment getAuthorizedPayment(Long paymentId,
                                         Long currentUserId,
                                         boolean isStaff,
                                         Set<String> guestOrderNumbers) {
        Payment payment = paymentRepository.findWithOrderById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono płatności."));
        checkOrderAccess(payment.getOrder(), currentUserId, isStaff, guestOrderNumbers);
        return payment;
    }

    private void checkOrderAccess(Order order, Long currentUserId, boolean isStaff, Set<String> guestOrderNumbers) {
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

    private void ensurePaymentCanBeProcessed(Payment payment) {
        if (payment.getStatus() != PaymentStatus.CREATED && payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Ta płatność została już zakończona (status: " + payment.getStatus() + ").");
        }
    }

    private void restoreStock(Long orderId) {
        for (OrderItem item : orderItemRepository.findAllByOrderIdOrderByIdAsc(orderId)) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
    }

    private PaymentDto toDto(Payment payment) {
        return new PaymentDto(
                payment.getId(),
                payment.getOrder().getOrderNumber(),
                payment.getProvider(),
                payment.getExternalTransactionId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getPaidAt()
        );
    }
}
