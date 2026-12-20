package edu.uok.dto;

import jakarta.validation.constraints.NotBlank;

public record UserEmailRequest(

    @NotBlank(message = "Recipient ID is required")
    String recipientId,

    @NotBlank(message = "Email subject is required")
    String subject,

    @NotBlank(message = "Email body is required")
    String body

) {}