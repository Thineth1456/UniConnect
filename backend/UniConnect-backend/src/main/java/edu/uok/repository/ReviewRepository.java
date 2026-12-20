package edu.uok.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import edu.uok.model.Review;

public interface ReviewRepository extends MongoRepository<Review, String> {
    List<Review> findByReviewedUserId(String reviewedUserId);

    List<Review> findByReviewerId(String reviewerId);
}
