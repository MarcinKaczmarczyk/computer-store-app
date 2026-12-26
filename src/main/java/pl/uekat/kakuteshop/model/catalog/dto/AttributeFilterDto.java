package pl.uekat.kakuteshop.model.catalog.dto;

import pl.uekat.kakuteshop.model.catalog.AttributeDataType;

import java.util.List;

public record AttributeFilterDto(
        Long id,
        String name,
        AttributeDataType dataType,
        String unit,
        List<AttributeOptionDto> options
) {
}