package pl.uekat.kakuteshop.service.review;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uekat.kakuteshop.model.review.dto.ReviewDto;
import pl.uekat.kakuteshop.repository.review.ReviewRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> getPublishedReviewsForProduct(Long productId) {
        if (productId == null) {
            return List.of();
        }
        return reviewRepository.findPublishedByProductId(productId);
    }

    @Transactional(readOnly = true)
    public BigDecimal getAverageRatingForProduct(Long productId) {
        if (productId == null) {
            return null;
        }
        Double avg = reviewRepository.findAverageRatingByProductId(productId);
        if (avg == null) {
            return null;
        }
        return BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);
    }
}
