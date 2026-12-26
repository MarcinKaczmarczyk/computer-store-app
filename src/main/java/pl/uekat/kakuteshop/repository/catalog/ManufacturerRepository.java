package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.Manufacturer;
import pl.uekat.kakuteshop.model.catalog.dto.ManufacturerFilterDto;

import java.util.List;
import java.util.Collection;

@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {

    @Query("""
            select distinct new pl.uekat.kakuteshop.model.catalog.dto.ManufacturerFilterDto(m.id, m.name)
            from Product p
            join p.manufacturer m
            where p.category.id in :categoryIds
              and p.status = pl.uekat.kakuteshop.model.catalog.ProductStatus.ACTIVE
            order by m.name asc
            """)
    List<ManufacturerFilterDto> findAllActiveByCategoryIds(@Param("categoryIds") Collection<Long> categoryIds);
}

