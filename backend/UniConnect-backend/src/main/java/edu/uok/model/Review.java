package edu.uok.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Document(collection = "reviews")
public class Review {
    @Id
    private String id;

    private String reviewerId;
    private String reviewedUserId;

    @Min(1)
    @Max(5)
    private int rating;

    private String comment;
    private Instant createdAt = Instant.now();
}
