package pl.uekat.kakuteshop.repository.catalog;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.catalog.ProductAttributeValue;
import pl.uekat.kakuteshop.model.catalog.ProductStatus;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Locale;

public final class ProductSpecifications {

    private ProductSpecifications() {}

    public static Specification<Product> isActive() {
        return (root, query, cb) -> cb.equal(root.get("status"), ProductStatus.ACTIVE);
    }

    public static Specification<Product> hasActiveCategory() {
        return (root, query, cb) -> cb.isTrue(root.get("category").get("active"));
    }

    public static Specification<Product> hasCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> hasCategoryIn(Collection<Long> categoryIds) {
        return (root, query, cb) -> {
            if (categoryIds == null || categoryIds.isEmpty()) {
                return cb.disjunction();
            }
            return root.get("category").get("id").in(categoryIds);
        };
    }

    public static Specification<Product> hasManufacturer(Long manufacturerId) {
        return (root, query, cb) -> cb.equal(root.get("manufacturer").get("id"), manufacturerId);
    }

    public static Specification<Product> priceGreaterThanOrEqual(BigDecimal minPrice) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Product> priceLessThanOrEqual(BigDecimal maxPrice) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    public static Specification<Product> hasAttributeValues(Long attributeId, Collection<String> values) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<ProductAttributeValue> pav = subquery.from(ProductAttributeValue.class);
            subquery.select(cb.literal(1L))
                    .where(
                            cb.equal(pav.get("product"), root),
                            cb.equal(pav.get("attribute").get("id"), attributeId),
                            pav.get("value").in(values)
                    );
            return cb.exists(subquery);
        };
    }

    public static Specification<Product> matchesSearchQuery(String rawQuery) {
        return (root, query, cb) -> {
            String escaped = rawQuery.trim()
                    .toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
            String pattern = "%" + escaped + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern, '\\'),
                    cb.like(cb.lower(root.get("shortDescription")), pattern, '\\'),
                    cb.like(cb.lower(root.get("ean")), pattern, '\\'),
                    cb.like(cb.lower(root.get("manufacturer").get("name")), pattern, '\\'),
                    cb.like(cb.lower(root.get("category").get("name")), pattern, '\\')
            );
        };
    }
}
