package pl.uekat.kakuteshop.service.importcatalog;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import pl.uekat.kakuteshop.model.catalog.*;
import pl.uekat.kakuteshop.repository.catalog.*;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CatalogImportService {

    private final Resource catalogResource;
    private final ObjectMapper objectMapper;
    private final CategoryRepository categoryRepository;
    private final AttributeDefinitionRepository attributeDefinitionRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final CategoryAttributeRepository categoryAttributeRepository;
    private final ProductRepository productRepository;
    private final ProductAttributeValueRepository productAttributeValueRepository;
    private final ProductImageRepository productImageRepository;

    public CatalogImportService(@Value("${app.catalog.seed-file}") Resource catalogResource,
                                ObjectMapper objectMapper,
                                CategoryRepository categoryRepository,
                                AttributeDefinitionRepository attributeDefinitionRepository,
                                ManufacturerRepository manufacturerRepository,
                                CategoryAttributeRepository categoryAttributeRepository,
                                ProductRepository productRepository,
                                ProductAttributeValueRepository productAttributeValueRepository,
                                ProductImageRepository productImageRepository) {
        this.catalogResource = catalogResource;
        this.objectMapper = objectMapper;
        this.categoryRepository = categoryRepository;
        this.attributeDefinitionRepository = attributeDefinitionRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.categoryAttributeRepository = categoryAttributeRepository;
        this.productRepository = productRepository;
        this.productAttributeValueRepository = productAttributeValueRepository;
        this.productImageRepository = productImageRepository;
    }

    private CatalogImportDto importCatalog() {
        if (catalogResource.exists()) {
            try (InputStream is = catalogResource.getInputStream()) {
                return objectMapper.readValue(is, CatalogImportDto.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    public void saveJsonInDb() {
        CatalogImportDto catalogImportDto = importCatalog();
        if (catalogImportDto != null) {
            List<AttributeDefinition> attributeDefinitions = attributesFromJsonToEntitySet(catalogImportDto);
            List<Manufacturer> manufacturers = manufacturersFromJsonToEntitySet(catalogImportDto);
            List<Category> categoriesWithoutParent = categoriesFromJsonToEntitySetWithoutParent(catalogImportDto);

            List<AttributeDefinition> savedAttributeDefinitions = attributeDefinitionRepository.saveAll(attributeDefinitions);
            List<Manufacturer> savedManufacturers = manufacturerRepository.saveAll(manufacturers);
            List<Category> savedCategories = categoryRepository.saveAll(categoriesWithoutParent);
            categoryRepository.saveAll(setParentToCategory(savedCategories, catalogImportDto));
            categoryAttributeRepository.saveAll(categoryAttributesFromJsonToEntitySet(catalogImportDto, savedAttributeDefinitions, savedCategories));
            List<Product> savedProducts = productRepository.saveAll(productsFromJsonToEntitySet(catalogImportDto, savedManufacturers, savedCategories));
            productAttributeValueRepository.saveAll(productsAttributeValuesFromJsonToEntitySet(catalogImportDto, savedAttributeDefinitions, savedProducts));
            productImageRepository.saveAll(productImagesFromJsonToEntitySet(catalogImportDto, savedProducts));
        }
    }

    private List<AttributeDefinition> attributesFromJsonToEntitySet(CatalogImportDto catalogImportDto) {
        return catalogImportDto.attributes()
                .stream()
                .map(CatalogImportService::fromImportDto)
                .toList();
    }

    private List<Manufacturer> manufacturersFromJsonToEntitySet(CatalogImportDto catalogImportDto) {
        return catalogImportDto.manufacturers()
                .stream()
                .map(CatalogImportService::fromImportDto)
                .toList();
    }

    private List<Category> categoriesFromJsonToEntitySetWithoutParent(CatalogImportDto catalogImportDto) {
        return catalogImportDto.categories()
                .stream()
                .map(CatalogImportService::fromImportDto)
                .toList();
    }

    private static List<Category> setParentToCategory(List<Category> categories, CatalogImportDto dto) {
        Map<String, Category> categoriesBySlug = categories.stream()
                .collect(Collectors.toMap(Category::getSlug, category -> category));
        return dto.categories().stream()
                .filter(category -> category.parentSlug() != null)
                .map(category -> {
                    Category parentCategory = categoriesBySlug.get(category.parentSlug());
                    Category childCategory = categoriesBySlug.get(category.slug());
                    childCategory.setParent(parentCategory);
                    return childCategory;
                })
                .toList();
    }

    private static List<CategoryAttribute> categoryAttributesFromJsonToEntitySet(
            CatalogImportDto catalogImportDto,
            List<AttributeDefinition> savedAttDef,
            List<Category> savedCategories) {

        Map<String, AttributeDefinition> attDefByName = savedAttDef.stream()
                .collect(Collectors.toMap(AttributeDefinition::getName, attDef -> attDef));

        Map<String, Category> categoriesByName = savedCategories.stream()
                .collect(Collectors.toMap(Category::getName, category -> category));

        return catalogImportDto.categories().stream()
                .flatMap(catDto -> {
                    Category category = categoriesByName.get(catDto.name());
                    return catDto.attributes().stream()
                            .map(attrDto -> CategoryAttribute.create(
                                    category,
                                    attDefByName.get(attrDto.attributeName()),
                                    attrDto.required(),
                                    attrDto.filterable(),
                                    attrDto.displayOrder()
                            ));
                })
                .toList();
    }

    private static List<Product> productsFromJsonToEntitySet(
            CatalogImportDto catalogImportDto,
            List<Manufacturer> savedManufacturers,
            List<Category> savedCategories) {

        Map<String, Manufacturer> manufacturersByName = savedManufacturers.stream()
                .collect(Collectors.toMap(Manufacturer::getName, manufacturer -> manufacturer));

        Map<String, Category> categoriesBySlug = savedCategories.stream()
                .collect(Collectors.toMap(Category::getSlug, category -> category));

        return catalogImportDto.products().stream()
                .map(productDto -> {
                    Product product = Product.create(
                            productDto.name(),
                            productDto.price(),
                            categoriesBySlug.get(productDto.categorySlug()),
                            manufacturersByName.get(productDto.manufacturerName()),
                            productDto.stockQuantity());
                    product.setEan(productDto.ean());
                    product.setShortDescription(productDto.shortDescription());
                    product.setDescription(productDto.description());
                    product.setSlug(productDto.slug());
                    product.setVatRate(productDto.vatRate());
                    if (productDto.status() != null) {
                        product.setStatus(productDto.status());
                    }
                    return product;
                }).toList();
    }

    private static List<ProductAttributeValue> productsAttributeValuesFromJsonToEntitySet(
            CatalogImportDto catalogImportDto,
            List<AttributeDefinition> savedAttributeDefinitions,
            List<Product> savedProducts) {

        Map<String, AttributeDefinition> attributeDefinitionsByName = savedAttributeDefinitions.stream()
                .collect(Collectors.toMap(AttributeDefinition::getName, attributeDefinition -> attributeDefinition));

        Map<String, Product> productsByName = savedProducts.stream()
                .collect(Collectors.toMap(Product::getName, product -> product));

        return catalogImportDto.products().stream()
                .flatMap(productDto -> productDto.attributes().entrySet().stream()
                        .map(entry -> ProductAttributeValue.create(
                                productsByName.get(productDto.name()),
                                attributeDefinitionsByName.get(entry.getKey()),
                                entry.getValue())))
                .toList();
    }

    private static List<ProductImage> productImagesFromJsonToEntitySet(
            CatalogImportDto catalogImportDto,
            List<Product> savedProducts) {

        Map<String, Product> productsBySlug = savedProducts.stream()
                .collect(Collectors.toMap(Product::getSlug, product -> product));

        List<ProductImage> images = new ArrayList<>();
        for (CatalogImportDto.ProductImportDto productDto : catalogImportDto.products()) {
            if (productDto.images() == null || productDto.images().isEmpty()) {
                continue;
            }
            Product product = productsBySlug.get(productDto.slug());
            if (product == null) {
                continue;
            }
            int order = 0;
            for (String url : productDto.images()) {
                if (url == null || url.isBlank()) {
                    continue;
                }
                images.add(ProductImage.create(
                        product,
                        url.trim(),
                        product.getName(),
                        order,
                        order == 0
                ));
                order++;
            }
        }
        return images;
    }

    private static Manufacturer fromImportDto(CatalogImportDto.ManufacturerDto dto) {
        Manufacturer manufacturer = Manufacturer.create(dto.name(), dto.description());
        manufacturer.setLogoUrl(dto.logoUrl());
        return manufacturer;
    }

    private static AttributeDefinition fromImportDto(CatalogImportDto.AttributeDefinitionDto dto) {
        return AttributeDefinition.create(dto.name(), dto.dataType(), dto.unit());
    }

    private static Category fromImportDto(CatalogImportDto.CategoryDto dto) {
        return Category.create(dto.name());
    }
}
