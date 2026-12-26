package pl.uekat.kakuteshop.service.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.uekat.kakuteshop.model.catalog.Category;
import pl.uekat.kakuteshop.model.catalog.dto.CategoryCreator;
import pl.uekat.kakuteshop.model.catalog.dto.CategoryDto;
import pl.uekat.kakuteshop.repository.catalog.CategoryRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public Category createCategory(CategoryCreator creator) {
        Category category;
        if (creator.parent() != null && categoryRepository.existsByName(creator.parent())) {
            Category categoryParentFromDb = categoryRepository.findCategoryByName(creator.parent());
            category = Category.create(creator.name(), categoryParentFromDb);
        } else {
            category = Category.create(creator.name(), null);
        }
        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getCategories() {
        return categoryRepository.findAllByActiveTrue();
    }

    @Transactional(readOnly = true)
    public CategoryDto getActiveCategoryBySlug(String slug) {
        return categoryRepository.findActiveBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nie znaleziono kategorii: " + slug
                ));
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getActiveSubcategories(Long id) {
        return categoryRepository.findAllByParentIdAndActiveTrue(id);
    }

    @Transactional(readOnly = true)
    public List<Long> getActiveCategoryTreeIds(Long rootCategoryId) {
        if (rootCategoryId == null) {
            return List.of();
        }

        Map<Long, List<Long>> childrenByParentId = new HashMap<>();
        for (CategoryDto cat : categoryRepository.findAllByActiveTrue()) {
            if (cat.parentId() != null) {
                childrenByParentId
                        .computeIfAbsent(cat.parentId(), k -> new ArrayList<>())
                        .add(cat.id());
            }
        }

        List<Long> result = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        Deque<Long> queue = new ArrayDeque<>();

        visited.add(rootCategoryId);
        queue.add(rootCategoryId);

        while (!queue.isEmpty()) {
            Long currentId = queue.poll();
            result.add(currentId);

            for (Long childId : childrenByParentId.getOrDefault(currentId, List.of())) {
                if (visited.add(childId)) {
                    queue.add(childId);
                }
            }
        }

        return List.copyOf(result);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getBreadcrumbs(CategoryDto category) {
        if (category == null) {
            return List.of();
        }

        Map<Long, CategoryDto> categories = categoryRepository.findAllByActiveTrue().stream()
                .collect(Collectors.toMap(CategoryDto::id, c -> c));

        Deque<CategoryDto> breadcrumbs = new ArrayDeque<>();
        Set<Long> visitedIds = new HashSet<>();

        breadcrumbs.addFirst(category);
        visitedIds.add(category.id());

        Long parentId = category.parentId();
        while (parentId != null && visitedIds.add(parentId)) {
            CategoryDto parent = categories.get(parentId);
            if (parent == null) {
                break;
            }
            breadcrumbs.addFirst(parent);
            parentId = parent.parentId();
        }

        return List.copyOf(breadcrumbs);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getBreadcrumbsByCategoryId(Long categoryId) {
        if (categoryId == null) {
            return List.of();
        }

        Map<Long, CategoryDto> categories = categoryRepository.findAllByActiveTrue().stream()
                .collect(Collectors.toMap(CategoryDto::id, c -> c));

        CategoryDto current = categories.get(categoryId);
        if (current == null) {
            return List.of();
        }

        Deque<CategoryDto> breadcrumbs = new ArrayDeque<>();
        Set<Long> visitedIds = new HashSet<>();

        breadcrumbs.addFirst(current);
        visitedIds.add(current.id());

        Long parentId = current.parentId();
        while (parentId != null && visitedIds.add(parentId)) {
            CategoryDto parent = categories.get(parentId);
            if (parent == null) {
                break;
            }
            breadcrumbs.addFirst(parent);
            parentId = parent.parentId();
        }

        return List.copyOf(breadcrumbs);
    }
}
