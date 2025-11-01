package it.smartcommunitylabdhub.shoprating.repository;

import it.smartcommunitylabdhub.shoprating.entity.Rating;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class RatingRepositoryTest {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldFindRatingsByProductIdWithPagination() {
        Rating rating1 = Rating.builder().productId(1L).userId(1L).voto(5).commento("Excellent").build();
        Rating rating2 = Rating.builder().productId(1L).userId(2L).voto(4).commento("Good").build();
        Rating ratingOtherProduct = Rating.builder().productId(2L).userId(3L).voto(3).commento("Ok").build();
        entityManager.persist(rating1);
        entityManager.persist(rating2);
        entityManager.persist(ratingOtherProduct);
        entityManager.flush();

        PageRequest pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id"));
        Page<Rating> page = ratingRepository.findByProductId(1L, pageable);

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Rating::getProductId).containsOnly(1L);
        assertThat(page.getContent().getFirst().getId()).isGreaterThan(page.getContent().getLast().getId());
    }
}
