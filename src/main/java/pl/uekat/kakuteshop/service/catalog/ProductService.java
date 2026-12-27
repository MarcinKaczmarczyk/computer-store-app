package pl.uekat.kakuteshop.service.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ResponseStatusException;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.catalog.dto.*;
import pl.uekat.kakuteshop.repository.catalog.ProductAttributeValueRepository;
import pl.uekat.kakuteshop.repository.catalog.ProductImageRepository;
import pl.uekat.kakuteshop.repository.catalog.ProductRepository;
import pl.uekat.kakuteshop.repository.catalog.ProductSpecifications;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductService {

    private static final int MAX_PAGE_SIZE = 60;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("price", "name", "createdAt");

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductAttributeValueRepository productAttributeValueRepository;

    public ProductService(ProductRepository productRepository,
                          ProductImageRepository productImageRepository,
                          ProductAttributeValueRepository productAttributeValueRepository) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.productAttributeValueRepository = productAttributeValueRepository;
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Product not found with id: " + id));
    }

    public void deleteProductById(Long id) {
        productRepository.deleteById(id);
    }

    public void updateProduct(Product product) {
        productRepository.save(product);
    }

    public void createProduct(Product product) {
        productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ProductDetailsDto getActiveProductBySlug(String slug) {
        return productRepository.findActiveDetailsBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nie znaleziono produktu: " + slug
                ));
    }

    @Transactional(readOnly = true)
    public List<ProductImageDto> getProductImages(Long productId) {
        if (productId == null) {
            return List.of();
        }
        return productImageRepository.findAllByProductIdOrdered(productId);
    }

    @Transactional(readOnly = true)
    public List<ProductAttributeDto> getProductAttributes(Long productId) {
        if (productId == null) {
            return List.of();
        }
        return productAttributeValueRepository.findProductAttributesByProductId(productId);
    }

    @Transactional(readOnly = true)
    public Page<ProductSearchItemDto> searchActiveProducts(String query, Pageable pageable) {
        Pageable safePageable = sanitizePageable(pageable);
        if (query == null || query.isBlank()) {
            return Page.empty(safePageable);
        }

        Specification<Product> spec = Specification.allOf(
                ProductSpecifications.isActive(),
                ProductSpecifications.hasActiveCategory(),
                ProductSpecifications.matchesSearchQuery(query)
        );

        return productRepository.findAll(spec, safePageable)
                .map(this::toSearchItemDto);
    }

    @Transactional(readOnly = true)
    public Page<ProductSearchItemDto> findFilteredProducts(Collection<Long> categoryIds,
                                                 Long manufacturerId,
                                                 BigDecimal minPrice,
                                                 BigDecimal maxPrice,
                                                 Map<Long, Set<String>> attributeFilters,
                                                 Pageable pageable) {

        Pageable safePageable = sanitizePageable(pageable);
        if (categoryIds == null || categoryIds.isEmpty()) {
            return Page.empty(safePageable);
        }

        List<Specification<Product>> specs = new ArrayList<>();
        specs.add(ProductSpecifications.isActive());
        specs.add(ProductSpecifications.hasCategoryIn(categoryIds));

        if (manufacturerId != null) {
            specs.add(ProductSpecifications.hasManufacturer(manufacturerId));
        }
        if (minPrice != null) {
            specs.add(ProductSpecifications.priceGreaterThanOrEqual(minPrice));
        }
        if (maxPrice != null) {
            specs.add(ProductSpecifications.priceLessThanOrEqual(maxPrice));
        }

        if (attributeFilters != null) {
            attributeFilters.forEach((attributeId, values) -> {
                if (values != null && !values.isEmpty()) {
                    specs.add(ProductSpecifications.hasAttributeValues(attributeId, values));
                }
            });
        }

        Specification<Product> combinedSpec = Specification.allOf(specs);
        return productRepository.findAll(combinedSpec, safePageable)
                .map(this::toSearchItemDto);
    }

    public Map<Long, Set<String>> extractAllowedAttributeFilters(List<AttributeFilterDto> filterableAttributes,
                                                                 MultiValueMap<String, String> allParams) {
        if (filterableAttributes == null || filterableAttributes.isEmpty()
                || allParams == null || allParams.isEmpty()) {
            return Map.of();
        }

        Map<String, Long> allowedParamToAttributeId = new HashMap<>();
        for (AttributeFilterDto attr : filterableAttributes) {
            allowedParamToAttributeId.put("attr_" + attr.id(), attr.id());
            allowedParamToAttributeId.putIfAbsent(attr.name(), attr.id());
        }

        Map<Long, Set<String>> result = new HashMap<>();
        allParams.forEach((paramName, rawValues) -> {
            Long attributeId = allowedParamToAttributeId.get(paramName);
            if (attributeId == null || rawValues == null) {
                return;
            }
            List<String> cleanedValues = rawValues.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(v -> !v.isEmpty())
                    .toList();
            if (!cleanedValues.isEmpty()) {
                result.computeIfAbsent(attributeId, k -> new LinkedHashSet<>())
                        .addAll(cleanedValues);
            }
        });

        return result;
    }

    private Pageable sanitizePageable(Pageable pageable) {
        int pageNumber = Math.max(0, pageable.getPageNumber());
        int pageSize = Math.min(Math.max(1, pageable.getPageSize()), MAX_PAGE_SIZE);

        List<Sort.Order> safeOrders = pageable.getSort().stream()
                .filter(order -> ALLOWED_SORT_FIELDS.contains(order.getProperty()))
                .toList();

        Sort safeSort = safeOrders.isEmpty()
                ? Sort.by(Sort.Direction.ASC, "name")
                : Sort.by(safeOrders);

        return PageRequest.of(pageNumber, pageSize, safeSort);
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(
                product.getCategory().getId(),
                product.getManufacturer().getId(),
                product.getName(),
                product.getSlug(),
                product.getEan(),
                product.getShortDescription(),
                product.getDescription(),
                product.getPrice(),
                product.getVatRate(),
                product.getStockQuantity(),
                product.getStatus()
        );
    }

    private ProductSearchItemDto toSearchItemDto(Product product) {
        return new ProductSearchItemDto(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getShortDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getStatus(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getCategory().getSlug(),
                product.getManufacturer().getId(),
                product.getManufacturer().getName()
        );
    }
    @Transactional(readOnly = true)
    public Page<ProductSearchItemDto> getActiveProducts(Pageable pageable) {
        Pageable safePageable = sanitizePageable(pageable);
        Specification<Product> spec = Specification.allOf(
                ProductSpecifications.isActive(),
                ProductSpecifications.hasActiveCategory()
        );
        return productRepository.findAll(spec, safePageable)
                .map(this::toSearchItemDto);
    }

    @Transactional(readOnly = true)
    public Map<Long, String> getPrimaryImageUrls(Collection<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> result = new HashMap<>();
        for (ProductPrimaryImageView row : productImageRepository.findImagesByProductIds(productIds)) {
            result.putIfAbsent(row.productId(), row.url());
        }
        return result;
    }
}
