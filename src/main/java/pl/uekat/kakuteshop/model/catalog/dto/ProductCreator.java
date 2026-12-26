package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.Category;
import pl.uekat.kakuteshop.model.catalog.Manufacturer;

import java.math.BigDecimal;

public record ProductCreator(String name,
                             Category category,
                             Manufacturer manufacturer,
                             String slug,
                             BigDecimal price,
                             int stockQuantity) {
}
