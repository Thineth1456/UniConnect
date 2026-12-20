package edu.uok.repository;

import edu.uok.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface StudentRepository extends MongoRepository<Student, String> {

    boolean existsByStudentId(String studentId);
}
