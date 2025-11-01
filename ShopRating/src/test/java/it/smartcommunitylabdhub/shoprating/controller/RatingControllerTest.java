package it.smartcommunitylabdhub.shoprating.controller;

import it.smartcommunitylabdhub.shoprating.service.RatingService;
import it.smartcommunitylabdhub.shoprating.web.dto.RatingResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RatingController.class)
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RatingService ratingService;

    @Test
    void shouldReturnPagedRatingsForProduct() throws Exception {
        Instant firstCreatedAt = Instant.parse("2024-03-01T10:15:30Z");
        List<RatingResponse> content = List.of(
                new RatingResponse(1L, 5, "Great", firstCreatedAt),
                new RatingResponse(2L, 4, "Good", firstCreatedAt.minusSeconds(60))
        );
        Page<RatingResponse> page = new PageImpl<>(content, PageRequest.of(0, 10), content.size());

        given(ratingService.getRatingsForProduct(eq(10L), any(Pageable.class))).willReturn(page);

        mockMvc.perform(get("/api/ratings/{productId}", 10L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].voto").value(5))
                .andExpect(jsonPath("$.content[0].commento").value("Great"))
                .andExpect(jsonPath("$.content[0].userId").value(1L))
                .andExpect(jsonPath("$.content[0].createdAt").value(firstCreatedAt.toString()));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(ratingService).getRatingsForProduct(eq(10L), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(0);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        Sort.Order order = pageable.getSort().getOrderFor("createdAt");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void shouldReturnEmptyPageWhenNoRatings() throws Exception {
        Page<RatingResponse> emptyPage = Page.empty(PageRequest.of(0, 10));
        given(ratingService.getRatingsForProduct(eq(15L), any(Pageable.class))).willReturn(emptyPage);

        mockMvc.perform(get("/api/ratings/{productId}", 15L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    void shouldApplyPaginationParameters() throws Exception {
        Instant createdAt = Instant.parse("2024-03-02T12:00:00Z");
        List<RatingResponse> content = List.of(new RatingResponse(3L, 3, "Ok", createdAt));
        Page<RatingResponse> page = new PageImpl<>(content, PageRequest.of(1, 5, Sort.by("userId").ascending()), 6);
        given(ratingService.getRatingsForProduct(eq(5L), any(Pageable.class))).willReturn(page);

        mockMvc.perform(get("/api/ratings/{productId}", 5L)
                        .queryParam("page", "1")
                        .queryParam("size", "5")
                        .queryParam("sort", "userId,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(5));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(ratingService, Mockito.times(1)).getRatingsForProduct(eq(5L), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        Sort.Order order = pageable.getSort().getOrderFor("userId");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
    }
}
