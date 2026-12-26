package pl.uekat.kakuteshop.model.catalog.dto;

public record CategoryAttributeCreator(String categoryName, String attributeDefinitionName, boolean required, boolean filterable, int displayOrder) {
}
