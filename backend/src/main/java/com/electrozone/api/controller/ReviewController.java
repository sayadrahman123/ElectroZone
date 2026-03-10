package com.electrozone.api.controller;

import com.electrozone.api.dto.ApiResponse;
import com.electrozone.api.dto.PagedResponse;
import com.electrozone.api.entity.Product;
import com.electrozone.api.entity.Review;
import com.electrozone.api.entity.User;
import com.electrozone.api.exception.BadRequestException;
import com.electrozone.api.exception.ResourceNotFoundException;
import com.electrozone.api.repository.ProductRepository;
import com.electrozone.api.repository.ReviewRepository;
import com.electrozone.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<PagedResponse<Map<String, Object>>>> getProductReviews(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Review> reviews = reviewRepository.findByProductIdAndIsApprovedTrueOrderByCreatedAtDesc(
                productId, PageRequest.of(page, size));

        List<Map<String, Object>> content = reviews.getContent().stream()
                .map(this::mapReview)
                .collect(Collectors.toList());

        PagedResponse<Map<String, Object>> response = PagedResponse.<Map<String, Object>>builder()
                .content(content)
                .page(reviews.getNumber())
                .size(reviews.getSize())
                .totalElements(reviews.getTotalElements())
                .totalPages(reviews.getTotalPages())
                .last(reviews.isLast())
                .first(reviews.isFirst())
                .build();

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestBody Map<String, Object> request) {
        Long userId = getUserId(userDetails);

        if (reviewRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new BadRequestException("You have already reviewed this product");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        int rating = Integer.parseInt(request.get("rating").toString());
        if (rating < 1 || rating > 5)
            throw new BadRequestException("Rating must be between 1 and 5");

        Review review = Review.builder()
                .rating(rating)
                .title(request.get("title") != null ? request.get("title").toString() : null)
                .comment(request.get("comment") != null ? request.get("comment").toString() : null)
                .user(user)
                .product(product)
                .build();

        review = reviewRepository.save(review);

        // Update product avg rating
        BigDecimal avgRating = reviewRepository.findAverageRatingByProductId(productId);
        int reviewCount = reviewRepository.countByProductId(productId);
        product.setAvgRating(avgRating != null ? avgRating : BigDecimal.ZERO);
        product.setReviewCount(reviewCount);
        productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review submitted", mapReview(review)));
    }

    private Map<String, Object> mapReview(Review review) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", review.getId());
        map.put("rating", review.getRating());
        map.put("title", review.getTitle());
        map.put("comment", review.getComment());
        map.put("userName", review.getUser().getFullName());
        map.put("userAvatar", review.getUser().getAvatarUrl());
        map.put("isVerifiedPurchase", review.getIsVerifiedPurchase());
        map.put("createdAt", review.getCreatedAt());
        return map;
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found")).getId();
    }
}
