
package edu.uok.controller;

import edu.uok.dto.EmailRequest;
import edu.uok.service.EmailService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(
            @Valid @RequestBody EmailRequest request) {

        emailService.sendEmail(
                request.to(),
                request.subject(),
                request.body()
        );

        return ResponseEntity.ok("Email sent successfully");
    }
}
