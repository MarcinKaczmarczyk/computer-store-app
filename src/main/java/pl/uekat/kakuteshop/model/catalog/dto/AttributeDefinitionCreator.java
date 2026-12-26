package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.AttributeDataType;

public record AttributeDefinitionCreator(String name, AttributeDataType dataType, String unit) {
}
