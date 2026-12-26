package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.Product;
import pl.uekat.kakuteshop.model.catalog.dto.ProductDetailsDto;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Override
    @EntityGraph(attributePaths = {"manufacturer", "category"})
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);

    @Query("""
            select new pl.uekat.kakuteshop.model.catalog.dto.ProductDetailsDto(
                p.id,
                p.name,
                p.slug,
                p.ean,
                p.shortDescription,
                p.description,
                p.price,
                p.vatRate,
                p.stockQuantity,
                p.status,
                c.id,
                c.name,
                c.slug,
                m.id,
                m.name
            )
            from Product p
            join p.category c
            join p.manufacturer m
            where p.slug = :slug
              and p.status = pl.uekat.kakuteshop.model.catalog.ProductStatus.ACTIVE
              and c.active = true
            """)
    Optional<ProductDetailsDto> findActiveDetailsBySlug(@Param("slug") String slug);
}
