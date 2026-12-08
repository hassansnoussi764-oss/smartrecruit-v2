package tn.iset.smartrecruit.offers.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.KafkaException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationCreatedPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.application-created-topic:applications.created}")
    private String topic;

    public void publish(ApplicationCreatedEvent event) {
        final String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("Could not serialize application-created event {}", event.applicationId(), e);
            return;
        }

        try {
            kafkaTemplate.send(topic, event.applicationId(), payload)
                    .whenComplete((result, failure) -> {
                        if (failure != null) {
                            log.error("Could not publish application-created event {}", event.applicationId(), failure);
                        } else {
                            log.debug("Published application-created event {}", event.applicationId());
                        }
                    });
        } catch (KafkaException e) {
            log.error("Could not publish application-created event {}", event.applicationId(), e);
        }
    }
}
