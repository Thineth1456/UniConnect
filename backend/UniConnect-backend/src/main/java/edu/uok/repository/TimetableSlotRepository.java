package edu.uok.repository;

import edu.uok.model.SlotType;
import edu.uok.model.TimetableSlot;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB repository for {@link TimetableSlot} documents.
 */
public interface TimetableSlotRepository extends MongoRepository<TimetableSlot, String> {

    List<TimetableSlot> findByStudentId(String studentId);

    List<TimetableSlot> findByStudentIdAndSlotType(String studentId, SlotType slotType);

    Optional<TimetableSlot> findByIdAndStudentId(String id, String studentId);

    long countByStudentId(String studentId);

    long deleteByStudentIdAndSlotType(String studentId, SlotType slotType);
}
