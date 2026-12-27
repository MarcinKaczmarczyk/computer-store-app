package pl.uekat.kakuteshop.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uekat.kakuteshop.model.cart.dto.CartDto;
import pl.uekat.kakuteshop.model.order.dto.CheckoutRequest;
import pl.uekat.kakuteshop.model.order.dto.PlaceOrderResult;
import pl.uekat.kakuteshop.model.payment.PaymentProvider;
import pl.uekat.kakuteshop.model.user.User;
import pl.uekat.kakuteshop.security.CustomUserDetails;
import pl.uekat.kakuteshop.service.cart.CartService;
import pl.uekat.kakuteshop.service.order.DeliveryMethodService;
import pl.uekat.kakuteshop.service.order.OrderService;

@Controller
@RequestMapping("/zamowienie")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final DeliveryMethodService deliveryMethodService;
    private final ShopSessionHelper sessionHelper;

    public OrderController(OrderService orderService,
                           CartService cartService,
                           DeliveryMethodService deliveryMethodService,
                           ShopSessionHelper sessionHelper) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.deliveryMethodService = deliveryMethodService;
        this.sessionHelper = sessionHelper;
    }

    @GetMapping("/kasa")
    public String showCheckout(@AuthenticationPrincipal CustomUserDetails userDetails,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Long userId = sessionHelper.getUserId(userDetails);
        String cartKey = sessionHelper.getCartKeyIfPresent(session);
        CartDto cart = cartService.getCart(userId, cartKey);

        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Koszyk jest pusty — dodaj produkty przed złożeniem zamówienia.");
            return "redirect:/koszyk";
        }

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        if (userDetails != null) {
            User user = userDetails.getUser();
            checkoutRequest.setCustomerEmail(user.getEmail());
            checkoutRequest.setRecipientName(user.getFirstName() + " " + user.getLastName());
            checkoutRequest.setPhoneNumber(user.getPhoneNumber());
        }

        populateCheckoutModel(model, cart, checkoutRequest);
        return "order/checkout";
    }

    @PostMapping("/zloz")
    public String placeOrder(@Valid @ModelAttribute("checkoutRequest") CheckoutRequest checkoutRequest,
                             BindingResult bindingResult,
                             @AuthenticationPrincipal CustomUserDetails userDetails,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Long userId = sessionHelper.getUserId(userDetails);
        String cartKey = sessionHelper.getCartKeyIfPresent(session);

        if (bindingResult.hasErrors()) {
            CartDto cart = cartService.getCart(userId, cartKey);
            populateCheckoutModel(model, cart, checkoutRequest);
            return "order/checkout";
        }

        try {
            PlaceOrderResult result = orderService.placeOrder(userId, cartKey, checkoutRequest);
            if (userId == null) {
                sessionHelper.rememberGuestOrder(session, result.orderNumber());
            }

            if (result.cashOnDelivery()) {
                redirectAttributes.addFlashAttribute("message", "Zamówienie złożone (płatność przy odbiorze).");
                return "redirect:/zamowienie/" + result.orderNumber();
            }
            return "redirect:/platnosci/" + result.paymentId();
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/koszyk";
        }
    }

    @GetMapping("/moje")
    public String myOrders(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        model.addAttribute("orders", orderService.getUserOrders(userDetails.getUserId()));
        return "order/list";
    }

    @GetMapping("/{orderNumber}")
    public String showOrderDetails(@PathVariable String orderNumber,
                                   @AuthenticationPrincipal CustomUserDetails userDetails,
                                   HttpSession session,
                                   Model model) {
        model.addAttribute("order", orderService.getOrderDetails(
                orderNumber,
                sessionHelper.getUserId(userDetails),
                sessionHelper.isStaff(userDetails),
                sessionHelper.getGuestOrders(session)
        ));
        model.addAttribute("onlineProviders", new PaymentProvider[]{
                PaymentProvider.PAYU, PaymentProvider.PRZELEWY24, PaymentProvider.STRIPE, PaymentProvider.BANK_TRANSFER
        });
        return "order/details";
    }

    private void populateCheckoutModel(Model model, CartDto cart, CheckoutRequest checkoutRequest) {
        var deliveryMethods = deliveryMethodService.getActiveDeliveryMethods();
        if (checkoutRequest.getDeliveryMethodId() == null && !deliveryMethods.isEmpty()) {
            checkoutRequest.setDeliveryMethodId(deliveryMethods.getFirst().id());
        }
        model.addAttribute("cart", cart);
        model.addAttribute("checkoutRequest", checkoutRequest);
        model.addAttribute("deliveryMethods", deliveryMethodService.getActiveDeliveryMethods());
        model.addAttribute("paymentProviders", PaymentProvider.values());
    }
}
