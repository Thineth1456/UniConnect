
package edu.uok.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailRequest(

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid email address")
    String to,

    @NotBlank(message = "Email subject is required")
    String subject,

    @NotBlank(message = "Email body is required")
    String body

) {
}
