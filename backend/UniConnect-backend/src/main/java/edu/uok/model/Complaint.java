
package edu.uok.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Document(collection = "complaints")
public class Complaint {

    @Id
    private String id;

    @Indexed(unique = true)
    private String ticketNumber;

    private String complainantId;

    private ComplaintType complaintType;

    private String reportedUserId;

    private String subject;

    private String description;

    private ComplaintStatus status;

    private String adminNote;

    private Instant createdAt = Instant.now();

    private Instant updatedAt = Instant.now();
}
