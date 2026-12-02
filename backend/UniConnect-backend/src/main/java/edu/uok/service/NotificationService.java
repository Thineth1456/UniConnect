package edu.uok.service;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import edu.uok.model.User;
import edu.uok.model.Notification;
import edu.uok.repository.NotificationRepository;
import edu.uok.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository,UserRepository userRepository,EmailService emailService) {
            this.notificationRepository = notificationRepository;
            this.userRepository = userRepository;
            this.emailService = emailService;
        }

    public Notification createNotification(String recipientId, String title, String message,boolean sendEmail) {
        // Find the recipient user
        User user = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // Create notification
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setCreatedAt(Instant.now());

        // Save notification to MongoDB
        Notification savedNotification = notificationRepository.save(notification);

        // Send notification through email
        if (sendEmail) {
            try {
                emailService.sendEmail(
                        user.getEmail(),
                        title,
                        message
                );
            } catch (RuntimeException exception) {
                System.err.println("Email sending failed: " + exception.getMessage());
            }
        }

        return savedNotification;
    }

    public List<Notification> getNotificationsByRecipientId(String recipientId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
    }

    public List<Notification> getUnreadNotificationsByRecipientId(String recipientId) {
        return notificationRepository.findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(recipientId);
    }

    public Notification getNotificationById(String id, String recipientId) {
        return getNotificationForRecipient(id, recipientId);
    }

    public Notification markAsRead(String id, String recipientId) {
        Notification notification = getNotificationForRecipient(id, recipientId);
        if (!notification.isRead()) {
            notification.setRead(true);
            return notificationRepository.save(notification);
        }
        return notification;
    }

    public void deleteNotification(String id, String recipientId) {
        Notification notification = getNotificationForRecipient(id, recipientId);
        notificationRepository.delete(notification);
    }

    private Notification getNotificationForRecipient(String id, String recipientId) {
        return notificationRepository.findById(id)
                .filter(notification -> recipientId.equals(notification.getRecipientId()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));
    }
}