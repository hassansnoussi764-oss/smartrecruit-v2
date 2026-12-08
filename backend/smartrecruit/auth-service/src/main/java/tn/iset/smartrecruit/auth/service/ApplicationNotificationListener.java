package tn.iset.smartrecruit.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tn.iset.smartrecruit.auth.model.ApplicationNotification;
import tn.iset.smartrecruit.auth.repository.ApplicationNotificationRepository;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationNotificationListener {

    private final ObjectMapper objectMapper;
    private final ApplicationNotificationRepository notifications;

    @KafkaListener(
            topics = "${app.kafka.application-created-topic:applications.created}",
            groupId = "${spring.application.name}-application-notifications")
    public void onApplicationCreated(String payload) {
        final ApplicationCreatedEvent event;
        try {
            event = objectMapper.readValue(payload, ApplicationCreatedEvent.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid application-created event payload", e);
        }

        if (notifications.existsByApplicationId(event.applicationId())) {
            return;
        }
        try {
            notifications.save(new ApplicationNotification(
                    null,
                    event.candidateId(),
                    event.applicationId(),
                    event.offerId(),
                    event.submittedAt(),
                    Instant.now()));
        } catch (DuplicateKeyException e) {
            log.debug("Application notification {} was already stored", event.applicationId());
            return;
        }
        log.info("Stored application notification for candidate {}", event.candidateId());
    }

    private record ApplicationCreatedEvent(
            String applicationId,
            String candidateId,
            String offerId,
            Instant submittedAt
    ) {
    }
}
