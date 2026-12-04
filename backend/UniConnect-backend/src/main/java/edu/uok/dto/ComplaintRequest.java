
package edu.uok.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import edu.uok.model.ComplaintType;

public record ComplaintRequest(

    @NotNull(message = "Complaint type is required")
    ComplaintType complaintType,

    String reportedUserId,

    @NotBlank(message = "Subject is required")
    @Size(max = 150)
    String subject,

    @NotBlank(message = "Description is required")
    @Size(max = 1000)
    String description

) {}
