
package edu.uok.controller;

import edu.uok.dto.EmailRequest;
import edu.uok.service.EmailService;
import edu.uok.dto.UserEmailRequest;
import edu.uok.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final EmailService emailService;
    private final UserRepository userRepository;

    public EmailController(
            EmailService emailService,
            UserRepository userRepository) {
        this.emailService = emailService;
        this.userRepository = userRepository;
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

    @PostMapping("/send-to-user")
    public ResponseEntity<String> sendEmailToUser(
            @Valid @RequestBody UserEmailRequest request) {

        var user = userRepository.findById(request.recipientId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"));

        emailService.sendUserEmail(
            user.getEmail(),
            request.subject(),
            request.body()
    );

        return ResponseEntity.ok("Email sent successfully");
    }
}
