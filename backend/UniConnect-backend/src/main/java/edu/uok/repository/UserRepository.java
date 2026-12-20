package edu.uok.repository;

import edu.uok.model.Role;
import edu.uok.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    @org.springframework.data.mongodb.repository.Query(
            value = "{ 'studentId': ?0 }",
            exists = true
    )
    boolean existsByStudentId(String studentId);
}
