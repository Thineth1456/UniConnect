package edu.uok.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateNotificationRequest(
        @NotBlank String recipientId,
        @NotBlank String title,
        @NotBlank String message,
        @NotBlank boolean sendEmail
) {
}
