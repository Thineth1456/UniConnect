
package edu.uok.repository;

import edu.uok.model.Complaint;
import edu.uok.model.ComplaintStatus;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends MongoRepository<Complaint, String> {

    List<Complaint> findByComplainantId(String complainantId);

    Optional<Complaint> findByTicketNumber(String ticketNumber);

    List<Complaint> findByStatus(ComplaintStatus status);
}