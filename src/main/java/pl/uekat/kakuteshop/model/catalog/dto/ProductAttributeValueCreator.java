package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.AttributeDefinition;
import pl.uekat.kakuteshop.model.catalog.Product;

public record ProductAttributeValueCreator(Product product, AttributeDefinition attribute, String value) {
}
