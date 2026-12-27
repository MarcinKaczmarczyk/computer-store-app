package pl.uekat.kakuteshop.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uekat.kakuteshop.security.CustomUserDetails;
import pl.uekat.kakuteshop.service.cart.CartService;

@Controller
@RequestMapping("/koszyk")
public class CartController {

    private final CartService cartService;
    private final ShopSessionHelper sessionHelper;

    public CartController(CartService cartService, ShopSessionHelper sessionHelper) {
        this.cartService = cartService;
        this.sessionHelper = sessionHelper;
    }

    @GetMapping
    public String showCart(@AuthenticationPrincipal CustomUserDetails userDetails,
                           HttpSession session,
                           Model model) {
        Long userId = sessionHelper.getUserId(userDetails);
        String cartKey = sessionHelper.getCartKeyIfPresent(session);

        model.addAttribute("cart", cartService.getCart(userId, cartKey));
        return "cart/cart";
    }

    @PostMapping("/dodaj")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(required = false) String returnUrl,
                            @AuthenticationPrincipal CustomUserDetails userDetails,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Long userId = sessionHelper.getUserId(userDetails);
        String cartKey = (userId == null)
                ? sessionHelper.getOrCreateCartKey(session)
                : sessionHelper.getCartKeyIfPresent(session);

        try {
            cartService.addItem(userId, cartKey, productId, quantity);
            redirectAttributes.addFlashAttribute("message", "Produkt został dodany do koszyka.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        if (returnUrl != null && returnUrl.startsWith("/") && !returnUrl.startsWith("//")) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/koszyk";
    }

    @PostMapping("/aktualizuj")
    public String updateQuantity(@RequestParam Long productId,
                                 @RequestParam int quantity,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Long userId = sessionHelper.getUserId(userDetails);
        String cartKey = sessionHelper.getCartKeyIfPresent(session);

        try {
            cartService.updateItemQuantity(userId, cartKey, productId, quantity);
            redirectAttributes.addFlashAttribute("message", "Zaktualizowano koszyk.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/koszyk";
    }

    @PostMapping("/usun")
    public String removeItem(@RequestParam Long productId,
                             @AuthenticationPrincipal CustomUserDetails userDetails,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        cartService.removeItem(sessionHelper.getUserId(userDetails), sessionHelper.getCartKeyIfPresent(session), productId);
        redirectAttributes.addFlashAttribute("message", "Usunięto produkt z koszyka.");
        return "redirect:/koszyk";
    }

    @PostMapping("/wyczysc")
    public String clearCart(@AuthenticationPrincipal CustomUserDetails userDetails,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        cartService.clearCart(sessionHelper.getUserId(userDetails), sessionHelper.getCartKeyIfPresent(session));
        redirectAttributes.addFlashAttribute("message", "Koszyk został wyczyszczony.");
        return "redirect:/koszyk";
    }
}
