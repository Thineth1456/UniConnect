
package edu.uok.controller;

import edu.uok.dto.ReviewRequest;
import edu.uok.model.Review;
import edu.uok.service.ReviewService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Create Review
    @PostMapping
    public ResponseEntity<Review> createReview(
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                reviewService.createReview(
                        authentication.getName(), request)
        );
    }

    // Get Reviews
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getReviews(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                reviewService.getReviewsByUser(userId)
        );
    }

    // Get Average Rating
    @GetMapping("/user/{userId}/rating")
    public ResponseEntity<Double> getAverageRating(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                reviewService.getAverageRating(userId)
        );
    }

    // Update Review
    @PutMapping("/{reviewId}")
    public ResponseEntity<Review> updateReview(
            @PathVariable String reviewId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                reviewService.updateReview(
                        reviewId,
                        authentication.getName(),
                        request)
        );
    }

    // Delete Review
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(
            @PathVariable String reviewId,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        reviewService.deleteReview(
                reviewId,
                authentication.getName(),
                isAdmin
        );

        return ResponseEntity.ok("Review deleted successfully");
    }
}
