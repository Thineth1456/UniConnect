package edu.uok.repository;

import edu.uok.model.AdminAction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AdminActionRepository extends MongoRepository<AdminAction, String> {

    List<AdminAction> findByTargetUserIdOrderByCreatedAtDesc(String targetUserId);
}
