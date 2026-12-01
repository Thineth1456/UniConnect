package edu.uok.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import edu.uok.dto.CreateNotificationRequest;
import edu.uok.model.Notification;
import edu.uok.repository.UserRepository;
import edu.uok.service.NotificationService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService,
                                  UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Notification> getMyNotifications(
            @AuthenticationPrincipal UserDetails principal) {
        return notificationService.getNotificationsByRecipientId(getCurrentUserId(principal));
    }

    @GetMapping("/unread")
    public List<Notification> getMyUnreadNotifications(
            @AuthenticationPrincipal UserDetails principal) {
        return notificationService.getUnreadNotificationsByRecipientId(getCurrentUserId(principal));
    }

    @GetMapping("/{id}")
    public Notification getMyNotificationById(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails principal) {
        return notificationService.getNotificationById(id, getCurrentUserId(principal));
    }

    @PatchMapping("/{id}/read")
    public Notification markAsRead(@PathVariable String id,
                                   @AuthenticationPrincipal UserDetails principal) {
        return notificationService.markAsRead(id, getCurrentUserId(principal));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails principal) {
        notificationService.deleteNotification(id, getCurrentUserId(principal));
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<Notification> createNotification(
            @Valid @RequestBody CreateNotificationRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        requireAdmin(principal);
        if (!userRepository.existsById(request.recipientId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found");
        }

        Notification notification = notificationService.createNotification(
                request.recipientId(),
                request.title(),
                request.message(),
                request.sendEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(notification);
    }

    private String getCurrentUserId(UserDetails principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }

        return userRepository.findByEmail(principal.getUsername())
            .map(user -> user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Authenticated user not found"));
    }

    private void requireAdmin(UserDetails principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access is required");
        }

        boolean isAdmin = false;
        for (GrantedAuthority authority : principal.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_ADMIN".equals(role) || "ADMIN".equals(role)) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access is required");
        }
    }
}
