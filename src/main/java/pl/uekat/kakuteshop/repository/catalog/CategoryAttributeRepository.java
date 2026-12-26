package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.CategoryAttribute;
import pl.uekat.kakuteshop.model.catalog.dto.CategoryAttView;

import java.util.List;

@Repository
public interface CategoryAttributeRepository extends JpaRepository<CategoryAttribute, Long> {

    boolean existsByCategory_NameAndAttribute_Name(String categoryName, String attributeDefinitionName);

    @Query("""
           select new pl.uekat.kakuteshop.model.catalog.dto.CategoryAttView(a.id, a.name, a.dataType, a.unit)
           from CategoryAttribute ca
           join ca.attribute a
           where ca.category.id = :categoryId
             and ca.filterable = true
           order by ca.displayOrder asc
           """)
    List<CategoryAttView> findFilterableAttributeViewsByCategoryId(@Param("categoryId") Long categoryId);
}

