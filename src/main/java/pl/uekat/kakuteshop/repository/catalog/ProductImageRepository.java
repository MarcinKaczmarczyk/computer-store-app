package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.ProductImage;
import pl.uekat.kakuteshop.model.catalog.dto.ProductImageDto;
import pl.uekat.kakuteshop.model.catalog.dto.ProductPrimaryImageView;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    @Query("""
            select new pl.uekat.kakuteshop.model.catalog.dto.ProductImageDto(
                pi.id,
                pi.url,
                pi.altText,
                pi.displayOrder,
                pi.primaryImage
            )
            from ProductImage pi
            where pi.product.id = :productId
            order by pi.primaryImage desc, pi.displayOrder asc, pi.id asc
            """)
    List<ProductImageDto> findAllByProductIdOrdered(@Param("productId") Long productId);

    @Query("""
        select new pl.uekat.kakuteshop.model.catalog.dto.ProductPrimaryImageView(
            pi.product.id,
            pi.url
        )
        from ProductImage pi
        where pi.product.id in :productIds
        order by pi.primaryImage desc, pi.displayOrder asc, pi.id asc
        """)
    List<ProductPrimaryImageView> findImagesByProductIds(@Param("productIds") Collection<Long> productIds);

}
