package edu.uok.repository;

import edu.uok.model.AvailablePost;
import edu.uok.model.PostStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for {@link AvailablePost} documents.
 */
public interface AvailablePostRepository extends MongoRepository<AvailablePost, String> {

    List<AvailablePost> findByStudentIdOrderByCreatedAtDesc(String studentId);

    Optional<AvailablePost> findByIdAndStudentId(String id, String studentId);

    long countByStudentIdAndStatusAndExpiresAtAfter(String studentId, PostStatus status, Instant now);
}
