
package edu.uok.dto;

import edu.uok.model.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

public record ComplaintStatusUpdateRequest(

    @NotNull(message = "Status is required")
    ComplaintStatus status,

    String adminNote
) {}
