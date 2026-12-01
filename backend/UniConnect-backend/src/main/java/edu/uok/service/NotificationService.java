package edu.uok.service;

import edu.uok.model.Notification;
import edu.uok.repository.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(String recipientId, String title, String message) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setCreatedAt(Instant.now());
        return notificationRepository.save(notification);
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