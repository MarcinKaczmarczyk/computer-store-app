package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.Category;
import pl.uekat.kakuteshop.model.catalog.dto.CategoryDto;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByName(String name);

    Category findCategoryByName(String name);

    @Query("""
            select new pl.uekat.kakuteshop.model.catalog.dto.CategoryDto(c.id, c.name, c.slug, p.id)
            from Category c
            left join c.parent p
            where c.slug = :slug and c.active = true
            """)
    Optional<CategoryDto> findActiveBySlug(@Param("slug") String slug);

    @Query("""
            select new pl.uekat.kakuteshop.model.catalog.dto.CategoryDto(c.id, c.name, c.slug, p.id)
            from Category c
            left join c.parent p
            where c.active = true
            """)
    List<CategoryDto> findAllByActiveTrue();

    @Query("""
            select new pl.uekat.kakuteshop.model.catalog.dto.CategoryDto(c.id, c.name, c.slug, p.id)
            from Category c
            join c.parent p
            where c.active = true and p.id = :parentId
            """)
    List<CategoryDto> findAllByParentIdAndActiveTrue(@Param("parentId") Long id);
}
