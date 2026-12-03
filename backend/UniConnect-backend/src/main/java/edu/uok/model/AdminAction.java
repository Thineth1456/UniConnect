package edu.uok.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** One line of the audit trail: who did what to which account, and why. */
@Getter
@Setter
@Document(collection = "admin_actions")
public class AdminAction {

    @Id
    private String id;

    private String adminId;

    @Indexed
    private String targetUserId;

    private AdminActionType action;
    private String reason;
    private Instant createdAt = Instant.now();
}
