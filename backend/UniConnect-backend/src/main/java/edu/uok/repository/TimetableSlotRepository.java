package edu.uok.repository;

import edu.uok.model.SlotType;
import edu.uok.model.TimetableSlot;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * MongoDB repository for {@link TimetableSlot} documents.
 */
public interface TimetableSlotRepository extends MongoRepository<TimetableSlot, String> {

    List<TimetableSlot> findByStudentIdAndSlotType(String studentId, SlotType slotType);

    long countByStudentId(String studentId);
}
