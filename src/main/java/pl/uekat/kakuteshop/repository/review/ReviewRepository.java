package pl.uekat.kakuteshop.repository.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.review.Review;
import pl.uekat.kakuteshop.model.review.dto.ReviewDto;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("""
            select new pl.uekat.kakuteshop.model.review.dto.ReviewDto(
                r.id,
                u.firstName,
                u.lastName,
                r.rating,
                r.title,
                r.content,
                r.verifiedPurchase,
                r.createdAt
            )
            from Review r
            join r.user u
            where r.product.id = :productId
              and r.status = pl.uekat.kakuteshop.model.review.ReviewStatus.PUBLISHED
            order by r.createdAt desc
            """)
    List<ReviewDto> findPublishedByProductId(@Param("productId") Long productId);

    @Query("""
            select avg(r.rating)
            from Review r
            where r.product.id = :productId
              and r.status = pl.uekat.kakuteshop.model.review.ReviewStatus.PUBLISHED
            """)
    Double findAverageRatingByProductId(@Param("productId") Long productId);
}
