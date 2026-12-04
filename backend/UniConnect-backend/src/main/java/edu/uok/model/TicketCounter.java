
package edu.uok.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Document(collection = "ticket_counters")
public class TicketCounter {

    @Id
    private String id;

    private long sequence;
}
