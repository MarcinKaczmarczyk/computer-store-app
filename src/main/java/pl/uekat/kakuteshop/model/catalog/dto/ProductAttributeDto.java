package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.AttributeDataType;

public record ProductAttributeDto(
        Long attributeId,
        String name,
        String value,
        AttributeDataType dataType,
        String unit
) {
    public String formattedValue() {
        if (value == null) {
            return "";
        }
        if (dataType == AttributeDataType.BOOLEAN) {
            if ("true".equalsIgnoreCase(value)) {
                return "Tak";
            }
            if ("false".equalsIgnoreCase(value)) {
                return "Nie";
            }
        }
        if (unit != null && !unit.isBlank()) {
            return value + " " + unit;
        }
        return value;
    }
}
