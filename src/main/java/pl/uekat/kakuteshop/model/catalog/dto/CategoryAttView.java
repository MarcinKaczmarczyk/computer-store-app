package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.AttributeDataType;

public record CategoryAttView(Long id, String name, AttributeDataType dataType, String unit) {
}
