
package edu.uok.service;

import edu.uok.dto.ComplaintRequest;
import edu.uok.dto.ComplaintStatusUpdateRequest;
import edu.uok.model.Complaint;
import edu.uok.model.ComplaintStatus;
import edu.uok.model.ComplaintType;
import edu.uok.model.TicketCounter;
import edu.uok.model.User;
import edu.uok.repository.ComplaintRepository;
import edu.uok.repository.UserRepository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;
    private final NotificationService notificationService;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            MongoTemplate mongoTemplate,
            NotificationService notificationService) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
        this.notificationService = notificationService;
    }

    // Create a complaint
    public Complaint createComplaint(
            String userEmail,
            ComplaintRequest request) {

        User complainant = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        String reportedUserId = null;

        if (request.complaintType() == ComplaintType.USER) {

            if (request.reportedUserId() == null ||
                    request.reportedUserId().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Reported user is required");
            }

            User reportedUser = userRepository
                    .findById(request.reportedUserId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Reported user not found"));

            if (complainant.getId().equals(reportedUser.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "You cannot report yourself");
            }

            reportedUserId = reportedUser.getId();
        }

        String ticketNumber = generateTicketNumber();

        Complaint complaint = new Complaint();

        complaint.setTicketNumber(ticketNumber);
        complaint.setComplainantId(complainant.getId());
        complaint.setComplaintType(request.complaintType());
        complaint.setReportedUserId(reportedUserId);
        complaint.setSubject(request.subject());
        complaint.setDescription(request.description());
        complaint.setStatus(ComplaintStatus.PENDING);
        complaint.setCreatedAt(Instant.now());
        complaint.setUpdatedAt(Instant.now());

        return complaintRepository.save(complaint);
    }

    // Generate unique ticket number
    private String generateTicketNumber() {

        Query query = new Query(
                Criteria.where("id").is("complaint_ticket_counter"));

        Update update = new Update().inc("sequence", 1);

        FindAndModifyOptions options = FindAndModifyOptions.options()
                .upsert(true)
                .returnNew(true);

        TicketCounter counter = mongoTemplate.findAndModify(
                query,
                update,
                options,
                TicketCounter.class
        );

        return String.format("UC-%06d", counter.getSequence());
    }

    // Get complaints submitted by a user
    public List<Complaint> getMyComplaints(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return complaintRepository.findByComplainantId(user.getId());
    }

    // Admin: Get all complaints
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    // Admin: Update complaint status
    public Complaint updateComplaintStatus(
            String complaintId,
            ComplaintStatusUpdateRequest request) {

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"));

        ComplaintStatus oldStatus = complaint.getStatus();
        ComplaintStatus newStatus = request.status();

        // Validate status transition
        if (oldStatus == ComplaintStatus.RESOLVED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Resolved complaints cannot be updated");
        }

        if (oldStatus == newStatus) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Complaint already has this status");
        }

        boolean validTransition =
                (oldStatus == ComplaintStatus.PENDING &&
                        (newStatus == ComplaintStatus.IN_PROGRESS ||
                                newStatus == ComplaintStatus.RESOLVED))
                ||
                (oldStatus == ComplaintStatus.IN_PROGRESS &&
                        newStatus == ComplaintStatus.RESOLVED);

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid complaint status transition");
        }

        complaint.setStatus(newStatus);
        complaint.setAdminNote(request.adminNote());
        complaint.setUpdatedAt(Instant.now());

        Complaint updatedComplaint = complaintRepository.save(complaint);

        // Send notification when status changes
        if (newStatus == ComplaintStatus.IN_PROGRESS) {

            notificationService.createNotification(
                    complaint.getComplainantId(),
                    "Complaint Under Review",
                    "Your complaint " + complaint.getTicketNumber()
                            + " is now being investigated.",
                    true
            );

        } else if (newStatus == ComplaintStatus.RESOLVED) {

            notificationService.createNotification(
                    complaint.getComplainantId(),
                    "Complaint Resolved",
                    "Your complaint " + complaint.getTicketNumber()
                            + " has been resolved.",
                    true
            );
        }

        return updatedComplaint;
    }
}
