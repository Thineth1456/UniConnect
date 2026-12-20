
package edu.uok.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewRequest(

        @NotBlank(message = "Reviewed user ID is required")
        String reviewedUserId,

        @Min(1)
        @Max(5)
        int rating,

        @NotBlank(message = "Comment is required")
        @Size(max = 500, message = "Comment cannot exceed 500 characters")
        String comment

) {}
