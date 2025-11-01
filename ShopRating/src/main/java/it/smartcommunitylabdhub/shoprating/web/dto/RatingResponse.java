package it.smartcommunitylabdhub.shoprating.web.dto;

import java.time.Instant;

public record RatingResponse(Long userId, int voto, String commento, Instant createdAt) {
}
