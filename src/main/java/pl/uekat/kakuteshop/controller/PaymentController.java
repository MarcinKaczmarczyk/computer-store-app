package pl.uekat.kakuteshop.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uekat.kakuteshop.model.payment.PaymentProvider;
import pl.uekat.kakuteshop.model.payment.PaymentStatus;
import pl.uekat.kakuteshop.model.payment.dto.PaymentDto;
import pl.uekat.kakuteshop.security.CustomUserDetails;
import pl.uekat.kakuteshop.service.payment.PaymentService;

@Controller
@RequestMapping("/platnosci")
public class PaymentController {

    private final PaymentService paymentService;
    private final ShopSessionHelper sessionHelper;

    public PaymentController(PaymentService paymentService, ShopSessionHelper sessionHelper) {
        this.paymentService = paymentService;
        this.sessionHelper = sessionHelper;
    }

    @GetMapping("/{paymentId}")
    public String showMockGateway(@PathVariable Long paymentId,
                                  @AuthenticationPrincipal CustomUserDetails userDetails,
                                  HttpSession session,
                                  Model model) {
        PaymentDto payment = paymentService.getPaymentForCheckoutView(
                paymentId,
                sessionHelper.getUserId(userDetails),
                sessionHelper.isStaff(userDetails),
                sessionHelper.getGuestOrders(session)
        );

        if (payment.status() != PaymentStatus.CREATED && payment.status() != PaymentStatus.PENDING) {
            return "redirect:/zamowienie/" + payment.orderNumber();
        }

        model.addAttribute("payment", payment);
        return "payment/mock-gateway";
    }

    @PostMapping("/{paymentId}/sukces")
    public String simulateSuccess(@PathVariable Long paymentId,
                                  @AuthenticationPrincipal CustomUserDetails userDetails,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            String orderNumber = paymentService.simulateSuccess(
                    paymentId,
                    sessionHelper.getUserId(userDetails),
                    sessionHelper.isStaff(userDetails),
                    sessionHelper.getGuestOrders(session)
            );
            redirectAttributes.addFlashAttribute("message", "Płatność zakończona sukcesem (symulacja).");
            return "redirect:/zamowienie/" + orderNumber;
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/{paymentId}/blad")
    public String simulateFailure(@PathVariable Long paymentId,
                                  @AuthenticationPrincipal CustomUserDetails userDetails,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            String orderNumber = paymentService.simulateFailure(
                    paymentId,
                    sessionHelper.getUserId(userDetails),
                    sessionHelper.isStaff(userDetails),
                    sessionHelper.getGuestOrders(session)
            );
            redirectAttributes.addFlashAttribute("error", "Płatność odrzucona (symulacja). Możesz spróbować ponownie.");
            return "redirect:/zamowienie/" + orderNumber;
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/{paymentId}/anuluj")
    public String simulateCancel(@PathVariable Long paymentId,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        try {
            String orderNumber = paymentService.simulateCancel(
                    paymentId,
                    sessionHelper.getUserId(userDetails),
                    sessionHelper.isStaff(userDetails),
                    sessionHelper.getGuestOrders(session)
            );
            redirectAttributes.addFlashAttribute("message", "Płatność i zamówienie zostały anulowane.");
            return "redirect:/zamowienie/" + orderNumber;
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/";
        }
    }

    @PostMapping("/zamowienie/{orderNumber}/ponow")
    public String retryPayment(@PathVariable String orderNumber,
                               @RequestParam(required = false) PaymentProvider provider,
                               @AuthenticationPrincipal CustomUserDetails userDetails,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        try {
            Long newPaymentId = paymentService.retryPayment(
                    orderNumber,
                    provider,
                    sessionHelper.getUserId(userDetails),
                    sessionHelper.isStaff(userDetails),
                    sessionHelper.getGuestOrders(session)
            );
            return "redirect:/platnosci/" + newPaymentId;
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/zamowienie/" + orderNumber;
        }
    }
}
