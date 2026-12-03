package edu.uok.model;

import org.springframework.data.mongodb.core.mapping.Document;

/** University staff who manage the platform. Stored in the same "users" collection. */
@Document(collection = "users")
public class Admin extends User {
}
