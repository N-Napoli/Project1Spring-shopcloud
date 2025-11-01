package it.smartcommunitylabdhub.shoprating.service;

import it.smartcommunitylabdhub.shoprating.entity.Rating;
import it.smartcommunitylabdhub.shoprating.repository.RatingRepository;
import it.smartcommunitylabdhub.shoprating.web.dto.RatingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;

    public Rating saveOrUpdateRating(Long productId, Long userId, int voto, String commento) {
        Rating rating = ratingRepository.findByProductIdAndUserId(productId, userId)
                .orElse(new Rating());
        rating.setProductId(productId);
        rating.setUserId(userId);
        rating.setVoto(voto);
        rating.setCommento(commento);
        return ratingRepository.save(rating);
    }

    public Page<RatingResponse> getRatingsForProduct(Long productId, Pageable pageable) {
        return ratingRepository.findByProductId(productId, pageable)
                .map(this::toRatingResponse);
    }

    public List<Map<String, Object>> getPopularProducts() {
        List<Object[]> results = ratingRepository.findAverageRatings();

        return results.stream()
                .map(r -> Map.of(
                        "productId", r[0],
                        "averageRating", ((Double) r[1])
                ))
                .collect(Collectors.toList());
    }

    private RatingResponse toRatingResponse(Rating rating) {
        return new RatingResponse(
                rating.getUserId(),
                rating.getVoto(),
                rating.getCommento(),
                rating.getCreatedAt()
        );
    }
}
