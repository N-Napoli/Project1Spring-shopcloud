package it.smartcommunitylabdhub.shoprating.service;

import it.smartcommunitylabdhub.shoprating.entity.Rating;
import it.smartcommunitylabdhub.shoprating.repository.RatingRepository;
import it.smartcommunitylabdhub.shoprating.web.dto.RatingResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldSaveNewRatingWhenNotExisting() {
        when(ratingRepository.findByProductIdAndUserId(1L, 2L)).thenReturn(Optional.empty());
        Rating saved = new Rating();
        saved.setId(100L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        Rating result = ratingService.saveOrUpdateRating(1L, 2L, 5, "Great");

        assertThat(result).isSameAs(saved);
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        verify(ratingRepository).save(ratingCaptor.capture());
        Rating persisted = ratingCaptor.getValue();
        assertThat(persisted.getProductId()).isEqualTo(1L);
        assertThat(persisted.getUserId()).isEqualTo(2L);
        assertThat(persisted.getVoto()).isEqualTo(5);
        assertThat(persisted.getCommento()).isEqualTo("Great");
    }

    @Test
    void shouldReturnPagedRatingResponses() {
        Rating rating = new Rating();
        rating.setId(1L);
        rating.setProductId(50L);
        rating.setUserId(5L);
        rating.setVoto(4);
        rating.setCommento("Nice");
        Instant createdAt = Instant.parse("2024-03-04T09:30:00Z");
        rating.setCreatedAt(createdAt);

        Page<Rating> ratingPage = new PageImpl<>(List.of(rating), PageRequest.of(0, 10), 1);
        when(ratingRepository.findByProductId(eq(50L), any(Pageable.class))).thenReturn(ratingPage);

        Page<RatingResponse> result = ratingService.getRatingsForProduct(50L, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        RatingResponse response = result.getContent().getFirst();
        assertThat(response.userId()).isEqualTo(5L);
        assertThat(response.voto()).isEqualTo(4);
        assertThat(response.commento()).isEqualTo("Nice");
        assertThat(response.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldReturnAverageRatingsAsMap() {
        when(ratingRepository.findAverageRatings()).thenReturn(List.of(new Object[]{1L, 4.5d}));

        List<Map<String, Object>> results = ratingService.getPopularProducts();

        assertThat(results).hasSize(1);
        Map<String, Object> entry = results.getFirst();
        assertThat(entry.get("productId")).isEqualTo(1L);
        assertThat(entry.get("averageRating")).isEqualTo(4.5d);
    }
}
