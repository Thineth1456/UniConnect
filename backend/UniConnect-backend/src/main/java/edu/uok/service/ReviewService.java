
package edu.uok.service;

import edu.uok.dto.ReviewRequest;
import edu.uok.model.Review;
import edu.uok.model.User;
import edu.uok.repository.ReviewRepository;
import edu.uok.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository) {

        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    // Find user by email
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    // Create Review
    public Review createReview(String reviewerEmail, ReviewRequest request) {

        User reviewer = getUserByEmail(reviewerEmail);

        User reviewedUser = userRepository.findById(request.reviewedUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reviewed user not found"));

        String reviewerId = reviewer.getId();

        if (reviewerId.equals(reviewedUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot review your own account");
        }

        boolean alreadyReviewed = reviewRepository
                .findByReviewerId(reviewerId)
                .stream()
                .anyMatch(review ->
                        review.getReviewedUserId().equals(reviewedUser.getId()));

        if (alreadyReviewed) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already reviewed this user");
        }

        Review review = new Review();
        review.setReviewerId(reviewerId);
        review.setReviewedUserId(reviewedUser.getId());
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setCreatedAt(Instant.now());

        return reviewRepository.save(review);
    }

    // Get Reviews by User ID
    public List<Review> getReviewsByUser(String userId) {

        return reviewRepository.findByReviewedUserId(userId);
    }

    // Calculate Average Rating
    public double getAverageRating(String userId) {

        List<Review> reviews =
                reviewRepository.findByReviewedUserId(userId);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        double average = reviews.stream()
            .mapToInt(review -> review.getRating())
            .average()
            .orElse(0.0);

        return Math.round(average * 10.0) / 10.0;
    }

    // Update Review
    public Review updateReview(
            String reviewId,
            String reviewerEmail,
            ReviewRequest request) {

        User reviewer = getUserByEmail(reviewerEmail);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!review.getReviewerId().equals(reviewer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot edit this review");
        }

        if (!review.getReviewedUserId().equals(request.reviewedUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Reviewed user cannot be changed");
        }

        review.setRating(request.rating());
        review.setComment(request.comment());

        return reviewRepository.save(review);
    }

    // Delete Review
    public void deleteReview(String reviewId, String reviewerEmail) {
        deleteReview(reviewId, reviewerEmail, false);
    }

    public void deleteReview(
            String reviewId,
            String reviewerEmail,
            boolean isAdmin) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!isAdmin) {
            User reviewer = getUserByEmail(reviewerEmail);

            if (!review.getReviewerId().equals(reviewer.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot delete this review");
            }
        }

        reviewRepository.delete(review);
    }
}
