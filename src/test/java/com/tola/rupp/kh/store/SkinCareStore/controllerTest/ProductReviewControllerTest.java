package com.tola.rupp.kh.store.SkinCareStore.controllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.controller.ProductReviewController;
import com.tola.rupp.kh.store.SkinCareStore.dto.ProductRatingSummary;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.ReviewCreateRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.ReviewResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.ProductReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User.UserBuilder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for ProductReviewController using a standalone MockMvc setup.
 * AuthenticationPrincipalArgumentResolver is registered manually so that
 * @AuthenticationPrincipal resolves correctly without booting a full
 * Spring Security filter chain. Authentication is injected per-request via
 * SecurityMockMvcRequestPostProcessors.user(...), which requires the
 * spring-security-test dependency.
 */
@ExtendWith(MockitoExtension.class)
class ProductReviewControllerTest {

    @Mock
    private ProductReviewService reviewService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductReviewController controller;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final UUID productId = UUID.randomUUID();
    private final UUID reviewId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    private UserDetails principal(String username) {
        UserBuilder builder = org.springframework.security.core.userdetails.User.withUsername(username)
                .password("password")
                .authorities(Collections.emptyList());
        return builder.build();
    }

    private User domainUser(String email) {
        User u = new User();
        u.setId(userId);
        u.setEmail(email);
        return u;
    }

    @Test
    void createOrUpdateReview_unauthenticated_returns401() throws Exception {
        String body = objectMapper.writeValueAsString(new ReviewCreateRequest(productId, (short) 5, "Great product"));

        mockMvc.perform(post("/products/{productId}/reviews", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(reviewService);
    }

    @Test
    void createOrUpdateReview_authenticatedByEmail_delegatesToService() throws Exception {
        String email = "jane@example.com";
        User user = domainUser(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        String body = objectMapper.writeValueAsString(new ReviewCreateRequest(productId, (short) 5, "Great product"));

        mockMvc.perform(post("/products/{productId}/reviews", productId)
                        .with(user(principal(email)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(reviewService).createOrUpdateReview(eq(userId), any(ReviewCreateRequest.class));
    }

    @Test
    void createOrUpdateReview_authenticatedByPhoneFallback_delegatesToService() throws Exception {
        String phone = "0123456789";
        User user = domainUser(null);

        when(userRepository.findByEmail(phone)).thenReturn(Optional.empty());
        when(userRepository.findByPhoneNumber(phone)).thenReturn(Optional.of(user));

        String body = objectMapper.writeValueAsString(new ReviewCreateRequest(productId, (short) 4, "Good"));

        mockMvc.perform(post("/products/{productId}/reviews", productId)
                        .with(user(principal(phone)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(reviewService).createOrUpdateReview(eq(userId), any(ReviewCreateRequest.class));
    }

    @Test
    void createOrUpdateReview_userNotFound_throwsIllegalArgumentException() {
        String email = "ghost@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.findByPhoneNumber(email)).thenReturn(Optional.empty());

        // Calling the controller method directly to assert the exception,
        // since MockMvc would otherwise just surface it as a 500 without a handler.
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () ->
                controller.createOrUpdateReview(productId,
                        new ReviewCreateRequest(productId, (short) 5, "x"),
                        principal(email)));
    }

    // ---------- getReviews ----------

    @Test
    void getReviews_returnsPagedResult() throws Exception {
        Page<ReviewResponse> page = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(reviewService.getReviewsForProduct(eq(productId), any())).thenReturn(page);

        mockMvc.perform(get("/products/{productId}/reviews", productId))
                .andExpect(status().isOk());

        verify(reviewService).getReviewsForProduct(eq(productId), any());
    }

    // ---------- getRatingSummary ----------

    @Test
    void getRatingSummary_returnsSummary() throws Exception {
        when(reviewService.getRatingSummary(productId)).thenReturn(mock(ProductRatingSummary.class));

        mockMvc.perform(get("/products/{productId}/reviews/summary", productId))
                .andExpect(status().isOk());

        verify(reviewService).getRatingSummary(productId);
    }

    // ---------- voteHelpful ----------

    @Test
    void voteHelpful_unauthenticated_returns401() throws Exception {
        Map<String, Boolean> body = Map.of("helpful", true);

        mockMvc.perform(post("/products/{productId}/reviews/{reviewId}/helpful", productId, reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(reviewService);
    }

    @Test
    void voteHelpful_authenticated_delegatesToServiceAndReturnsNoContent() throws Exception {
        String email = "jane@example.com";
        User user = domainUser(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        Map<String, Boolean> body = Map.of("helpful", false);

        mockMvc.perform(post("/products/{productId}/reviews/{reviewId}/helpful", productId, reviewId)
                        .with(user(principal(email)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNoContent());

        verify(reviewService).voteHelpful(reviewId, userId, false);
    }

    @Test
    void voteHelpful_missingHelpfulField_defaultsToTrue() throws Exception {
        String email = "jane@example.com";
        User user = domainUser(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        mockMvc.perform(post("/products/{productId}/reviews/{reviewId}/helpful", productId, reviewId)
                        .with(user(principal(email)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNoContent());

        verify(reviewService).voteHelpful(reviewId, userId, true);
    }
}