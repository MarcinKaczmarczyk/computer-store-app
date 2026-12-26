package pl.uekat.kakuteshop.service.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uekat.kakuteshop.model.catalog.AttributeDataType;
import pl.uekat.kakuteshop.model.catalog.AttributeDefinition;
import pl.uekat.kakuteshop.model.catalog.Category;
import pl.uekat.kakuteshop.model.catalog.CategoryAttribute;
import pl.uekat.kakuteshop.model.catalog.dto.*;
import pl.uekat.kakuteshop.repository.catalog.AttributeDefinitionRepository;
import pl.uekat.kakuteshop.repository.catalog.CategoryAttributeRepository;
import pl.uekat.kakuteshop.repository.catalog.CategoryRepository;
import pl.uekat.kakuteshop.repository.catalog.ProductAttributeValueRepository;

import java.math.BigDecimal;
import java.text.Collator;
import java.util.*;

@Service
public class CategoryAttributeService {

    private final CategoryAttributeRepository catAttRepository;
    private final AttributeDefinitionRepository attDefRepository;
    private final CategoryRepository catRepository;
    private final ProductAttributeValueRepository productAttributeValueRepository;

    public CategoryAttributeService(CategoryAttributeRepository catAttRepository,
                                    AttributeDefinitionRepository attDefRepository,
                                    CategoryRepository catRepository,
                                    ProductAttributeValueRepository productAttributeValueRepository) {
        this.catAttRepository = catAttRepository;
        this.attDefRepository = attDefRepository;
        this.catRepository = catRepository;
        this.productAttributeValueRepository = productAttributeValueRepository;
    }

    @Transactional
    public void createCategoryAttribute(CategoryAttributeCreator creator) {
        if (catRepository.existsByName(creator.categoryName())
                && attDefRepository.existsByName(creator.attributeDefinitionName())) {
            Category category = catRepository.findCategoryByName(creator.categoryName());
            AttributeDefinition attDef = attDefRepository.findByName(creator.attributeDefinitionName());
            CategoryAttribute categoryAttribute = CategoryAttribute.create(
                    category, attDef, creator.required(), creator.filterable(), creator.displayOrder());
            catAttRepository.save(categoryAttribute);
        }
    }

    @Transactional(readOnly = true)
    public List<AttributeFilterDto> getFilterableAttributes(Long categoryId, Collection<Long> categoryTreeIds) {
        if (categoryId == null || categoryTreeIds == null || categoryTreeIds.isEmpty()) {
            return List.of();
        }

        List<CategoryAttView> attributes = catAttRepository.findFilterableAttributeViewsByCategoryId(categoryId);
        if (attributes.isEmpty()) {
            return List.of();
        }

        List<Long> attributeIds = attributes.stream()
                .map(CategoryAttView::id)
                .toList();

        Map<Long, Set<String>> valuesByAttrId = new HashMap<>();
        for (AttributeValueView row : productAttributeValueRepository
                .findDistinctValuesForActiveProducts(categoryTreeIds, attributeIds)) {
            if (row.value() != null && !row.value().isBlank()) {
                valuesByAttrId
                        .computeIfAbsent(row.attributeId(), k -> new LinkedHashSet<>())
                        .add(row.value().trim());
            }
        }

        List<AttributeFilterDto> result = new ArrayList<>();
        for (CategoryAttView attr : attributes) {
            Set<String> rawValues = valuesByAttrId.get(attr.id());
            if (rawValues == null || rawValues.isEmpty()) {
                continue;
            }

            List<AttributeOptionDto> options = rawValues.stream()
                    .sorted(comparatorFor(attr.dataType()))
                    .map(val -> new AttributeOptionDto(val, formatLabel(val, attr.dataType(), attr.unit())))
                    .toList();

            result.add(new AttributeFilterDto(
                    attr.id(),
                    attr.name(),
                    attr.dataType(),
                    attr.unit(),
                    options
            ));
        }

        return result;
    }

    private Comparator<String> comparatorFor(AttributeDataType dataType) {
        if (dataType == AttributeDataType.INTEGER || dataType == AttributeDataType.DECIMAL) {
            return Comparator.comparing(this::parseNumberOrNull, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(String.CASE_INSENSITIVE_ORDER);
        }
        if (dataType == AttributeDataType.BOOLEAN) {
            return Comparator.comparing((String v) -> !"true".equalsIgnoreCase(v))
                    .thenComparing(String.CASE_INSENSITIVE_ORDER);
        }
        Collator plCollator = Collator.getInstance(Locale.of("pl", "PL"));
        plCollator.setStrength(Collator.PRIMARY);
        return plCollator::compare;
    }

    private BigDecimal parseNumberOrNull(String value) {
        try {
            return new BigDecimal(value.replace(",", ".").trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String formatLabel(String rawValue, AttributeDataType dataType, String unit) {
        if (dataType == AttributeDataType.BOOLEAN) {
            if ("true".equalsIgnoreCase(rawValue)) return "Tak";
            if ("false".equalsIgnoreCase(rawValue)) return "Nie";
            return rawValue;
        }
        if (unit != null && !unit.isBlank()) {
            return rawValue + " " + unit;
        }
        return rawValue;
    }
}
