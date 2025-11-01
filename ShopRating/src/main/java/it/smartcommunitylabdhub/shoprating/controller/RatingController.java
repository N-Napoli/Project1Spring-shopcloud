package it.smartcommunitylabdhub.shoprating.controller;

import it.smartcommunitylabdhub.shoprating.entity.Rating;
import it.smartcommunitylabdhub.shoprating.service.RatingService;
import it.smartcommunitylabdhub.shoprating.web.dto.RatingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    public record RatingRequest(int voto, String commento) {}

    @PostMapping("/{productId}/{userId}")
    public ResponseEntity<Rating> addOrUpdateRating(
            @PathVariable Long productId,
            @PathVariable Long userId,
            @RequestBody RatingRequest request) {

        Rating rating = ratingService.saveOrUpdateRating(productId, userId, request.voto(), request.commento());
        return ResponseEntity.ok(rating);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Page<RatingResponse>> getRatings(
            @PathVariable Long productId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(ratingService.getRatingsForProduct(productId, pageable));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<Map<String, Object>>> getPopularProducts() {
        return ResponseEntity.ok(ratingService.getPopularProducts());
    }
}
