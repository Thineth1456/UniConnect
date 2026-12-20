package edu.uok.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection="notifications")
@Getter
@Setter

public class Notification {
    @Id
    private String id;
    private String recipientId;
    private String title;
    private String message;
    private boolean isRead;
    private Instant createdAt = Instant.now();
}