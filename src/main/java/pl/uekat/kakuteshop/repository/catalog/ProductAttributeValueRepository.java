package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.ProductAttributeValue;
import pl.uekat.kakuteshop.model.catalog.dto.AttributeValueView;
import pl.uekat.kakuteshop.model.catalog.dto.ProductAttributeDto;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProductAttributeValueRepository extends JpaRepository<ProductAttributeValue, Long> {

    @Query("""
            select distinct new pl.uekat.kakuteshop.model.catalog.dto.AttributeValueView(pav.attribute.id, pav.value)
            from ProductAttributeValue pav
            join pav.product p
            where p.category.id in :categoryIds
              and p.status = pl.uekat.kakuteshop.model.catalog.ProductStatus.ACTIVE
              and pav.attribute.id in :attributeIds
            """)
    List<AttributeValueView> findDistinctValuesForActiveProducts(
            @Param("categoryIds") Collection<Long> categoryIds,
            @Param("attributeIds") Collection<Long> attributeIds
    );

    @Query("""
            select new pl.uekat.kakuteshop.model.catalog.dto.ProductAttributeDto(
                a.id,
                a.name,
                pav.value,
                a.dataType,
                a.unit
            )
            from ProductAttributeValue pav
            join pav.attribute a
            join pav.product p
            left join CategoryAttribute ca
                on ca.category = p.category and ca.attribute = a
            where p.id = :productId
            order by coalesce(ca.displayOrder, 9999) asc, a.name asc
            """)
    List<ProductAttributeDto> findProductAttributesByProductId(@Param("productId") Long productId);
}
