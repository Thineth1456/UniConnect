package edu.uok.dto;

import edu.uok.model.AvailabilityWindow;
import edu.uok.model.AvailablePost;
import edu.uok.model.PostStatus;
import edu.uok.model.RateType;

import java.time.Instant;
import java.util.List;

/**
 * Owner view of an availability post, computing effective status and expiry state on read.
 */
public record StudentAvailablePostResponse(
        String id,
        String studentId,
        String title,
        String description,
        List<String> skills,
        List<String> preferredCategories,
        List<String> preferredLocations,
        List<String> workMode,
        Double expectedRate,
        RateType rateType,
        List<AvailabilityWindow> availableTimes,
        PostStatus status,
        boolean expired,
        Instant createdAt,
        Instant updatedAt,
        Instant expiresAt) {

    public static StudentAvailablePostResponse from(AvailablePost post, Instant now) {
        boolean isExpired = post.getExpiresAt() != null && !post.getExpiresAt().isAfter(now);
        PostStatus effectiveStatus = (post.getStatus() == PostStatus.ACTIVE && isExpired)
                ? PostStatus.CLOSED
                : post.getStatus();
        return new StudentAvailablePostResponse(
                post.getId(),
                post.getStudentId(),
                post.getTitle(),
                post.getDescription(),
                post.getSkills(),
                post.getPreferredCategories(),
                post.getPreferredLocations(),
                post.getWorkMode(),
                post.getExpectedRate(),
                post.getRateType(),
                post.getAvailableTimes(),
                effectiveStatus,
                isExpired,
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getExpiresAt()
        );
    }
}
