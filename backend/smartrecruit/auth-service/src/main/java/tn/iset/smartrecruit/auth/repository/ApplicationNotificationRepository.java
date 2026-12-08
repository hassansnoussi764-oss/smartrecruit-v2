package tn.iset.smartrecruit.auth.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.iset.smartrecruit.auth.model.ApplicationNotification;

import java.util.List;

public interface ApplicationNotificationRepository extends MongoRepository<ApplicationNotification, String> {
    List<ApplicationNotification> findByCandidateIdOrderByReceivedAtDesc(String candidateId);
    boolean existsByApplicationId(String applicationId);
}
