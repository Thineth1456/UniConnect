package edu.uok.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Student-published work availability post stored in the {@code available_posts} collection.
 */
@Getter
@Setter
@Document(collection = "available_posts")
public class AvailablePost {

    @Id
    private String id;

    @Indexed
    private String studentId;

    private String title;
    private String description;

    private List<String> skills = new ArrayList<>();
    private List<String> preferredCategories = new ArrayList<>();
    private List<String> preferredLocations = new ArrayList<>();
    private List<String> workMode = new ArrayList<>();

    private Double expectedRate;
    private RateType rateType;

    private List<AvailabilityWindow> availableTimes = new ArrayList<>();

    @Indexed
    private PostStatus status = PostStatus.ACTIVE;

    private Instant createdAt;
    private Instant updatedAt;

    @Indexed
    private Instant expiresAt;
}
