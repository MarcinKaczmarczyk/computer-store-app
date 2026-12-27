package pl.uekat.kakuteshop.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import pl.uekat.kakuteshop.model.catalog.dto.AttributeFilterDto;
import pl.uekat.kakuteshop.model.catalog.dto.CategoryDto;
import pl.uekat.kakuteshop.model.catalog.dto.ProductDetailsDto;
import pl.uekat.kakuteshop.model.catalog.dto.ProductSearchItemDto;
import pl.uekat.kakuteshop.service.catalog.CategoryAttributeService;
import pl.uekat.kakuteshop.service.catalog.CategoryService;
import pl.uekat.kakuteshop.service.catalog.ManufacturerService;
import pl.uekat.kakuteshop.service.catalog.ProductService;
import pl.uekat.kakuteshop.service.review.ReviewService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class CatalogController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CategoryAttributeService categoryAttributeService;
    private final ManufacturerService manufacturerService;
    private final ReviewService reviewService;

    public CatalogController(ProductService productService,
                             CategoryService categoryService,
                             CategoryAttributeService categoryAttributeService,
                             ManufacturerService manufacturerService,
                             ReviewService reviewService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.categoryAttributeService = categoryAttributeService;
        this.manufacturerService = manufacturerService;
        this.reviewService = reviewService;
    }

    @GetMapping("/")
    public String home(@PageableDefault(size = 12) Pageable pageable, Model model) {
        Page<ProductSearchItemDto> products = productService.getActiveProducts(pageable);
        List<Long> productIds = products.getContent().stream()
                .map(ProductSearchItemDto::id)
                .toList();

        model.addAttribute("categories", categoryService.getCategories());
        model.addAttribute("products", products);
        model.addAttribute("primaryImages", productService.getPrimaryImageUrls(productIds));
        return "index";
    }

    @GetMapping("/kategorie/{slug}")
    public String showCategory(@PathVariable String slug,
                               @RequestParam(required = false) Long manufacturerId,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam MultiValueMap<String, String> allParams,
                               @PageableDefault(size = 12) Pageable pageable,
                               Model model) {

        CategoryDto category = categoryService.getActiveCategoryBySlug(slug);
        List<Long> categoryTreeIds = categoryService.getActiveCategoryTreeIds(category.id());
        List<AttributeFilterDto> filterableAttributes =
                categoryAttributeService.getFilterableAttributes(category.id(), categoryTreeIds);
        Map<Long, Set<String>> selectedAttributes =
                productService.extractAllowedAttributeFilters(filterableAttributes, allParams);

        Page<ProductSearchItemDto> products = productService.findFilteredProducts(
                categoryTreeIds, manufacturerId, minPrice, maxPrice, selectedAttributes, pageable);
        List<Long> productIds = products.getContent().stream()
                .map(ProductSearchItemDto::id)
                .toList();

        model.addAttribute("category", category);
        model.addAttribute("subcategories", categoryService.getActiveSubcategories(category.id()));
        model.addAttribute("breadcrumbs", categoryService.getBreadcrumbs(category));
        model.addAttribute("filterableAttributes", filterableAttributes);
        model.addAttribute("selectedAttributes", selectedAttributes);
        model.addAttribute("manufacturers", manufacturerService.getManufacturersForCategories(categoryTreeIds));
        model.addAttribute("products", products);
        model.addAttribute("primaryImages", productService.getPrimaryImageUrls(productIds));

        return "catalog/category";
    }

    @GetMapping("/produkty/{slug}")
    public String showProduct(@PathVariable String slug, Model model) {
        ProductDetailsDto product = productService.getActiveProductBySlug(slug);

        model.addAttribute("product", product);
        model.addAttribute("images", productService.getProductImages(product.id()));
        model.addAttribute("attributes", productService.getProductAttributes(product.id()));
        model.addAttribute("reviews", reviewService.getPublishedReviewsForProduct(product.id()));
        model.addAttribute("averageRating", reviewService.getAverageRatingForProduct(product.id()));
        model.addAttribute("breadcrumbs", categoryService.getBreadcrumbsByCategoryId(product.categoryId()));

        return "catalog/product";
    }

    @GetMapping("/szukaj")
    public String search(@RequestParam(name = "q", defaultValue = "") String query,
                         @PageableDefault(size = 12) Pageable pageable,
                         Model model) {
        String trimmedQuery = query.trim();
        Page<ProductSearchItemDto> products = productService.searchActiveProducts(trimmedQuery, pageable);
        List<Long> productIds = products.getContent().stream()
                .map(ProductSearchItemDto::id)
                .toList();

        model.addAttribute("query", trimmedQuery);
        model.addAttribute("products", products);
        model.addAttribute("primaryImages", productService.getPrimaryImageUrls(productIds));
        return "catalog/search";
    }
}
