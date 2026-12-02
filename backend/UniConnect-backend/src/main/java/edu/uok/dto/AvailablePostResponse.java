package edu.uok.dto;

import edu.uok.model.AvailabilityWindow;
import edu.uok.model.AvailablePost;
import edu.uok.model.PostStatus;
import edu.uok.model.RateType;
import edu.uok.model.Student;

import java.time.Instant;
import java.util.List;

/**
 * Privacy-safe availability post view for employers and other job givers.
 * Excludes studentId, email, address, CV, and timetable lecture details.
 */
public record AvailablePostResponse(
        String id,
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
        Instant createdAt,
        Instant expiresAt,
        String studentName,
        String degree,
        String faculty) {

    public static AvailablePostResponse from(AvailablePost post, Student student) {
        return new AvailablePostResponse(
                post.getId(),
                post.getTitle(),
                post.getDescription(),
                post.getSkills(),
                post.getPreferredCategories(),
                post.getPreferredLocations(),
                post.getWorkMode(),
                post.getExpectedRate(),
                post.getRateType(),
                post.getAvailableTimes(),
                post.getStatus(),
                post.getCreatedAt(),
                post.getExpiresAt(),
                student != null ? student.getName() : null,
                student != null ? student.getDegree() : null,
                student != null ? student.getFaculty() : null
        );
    }
}
