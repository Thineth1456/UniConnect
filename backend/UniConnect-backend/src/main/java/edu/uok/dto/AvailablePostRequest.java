package edu.uok.dto;

import edu.uok.model.AvailabilityWindow;
import edu.uok.model.RateType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request payload for creating or updating a student availability post.
 */
public record AvailablePostRequest(
        @NotBlank @Size(max = 120) String title,
        @Size(max = 1000) String description,
        List<String> skills,
        List<String> preferredCategories,
        List<String> preferredLocations,
        @NotEmpty List<String> workMode,
        @NotNull @PositiveOrZero Double expectedRate,
        @NotNull RateType rateType,
        @Size(max = 14) @Valid List<AvailabilityWindow> availableTimes) {
}
