package pl.uekat.kakuteshop.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pl.uekat.kakuteshop.model.catalog.dto.CategoryDto;
import pl.uekat.kakuteshop.security.CustomUserDetails;
import pl.uekat.kakuteshop.service.cart.CartService;
import pl.uekat.kakuteshop.service.catalog.CategoryService;

import java.util.List;

@ControllerAdvice
public class GlobalLayoutModelAdvice {

    private final CartService cartService;
    private final CategoryService categoryService;
    private final ShopSessionHelper sessionHelper;

    public GlobalLayoutModelAdvice(CartService cartService,
                                   CategoryService categoryService,
                                   ShopSessionHelper sessionHelper) {
        this.cartService = cartService;
        this.categoryService = categoryService;
        this.sessionHelper = sessionHelper;
    }

    @ModelAttribute("cartItemCount")
    public int cartItemCount(@AuthenticationPrincipal CustomUserDetails userDetails,
                             HttpSession session) {
        return cartService.getCart(
                sessionHelper.getUserId(userDetails),
                sessionHelper.getCartKeyIfPresent(session)
        ).totalItems();
    }

    @ModelAttribute("rootCategories")
    public List<CategoryDto> rootCategories() {
        return categoryService.getCategories().stream()
                .filter(c -> c.parentId() == null)
                .toList();
    }
}
