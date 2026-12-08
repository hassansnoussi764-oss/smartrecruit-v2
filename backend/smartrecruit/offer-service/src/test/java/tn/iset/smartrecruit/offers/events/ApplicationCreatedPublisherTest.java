package tn.iset.smartrecruit.offers.events;

import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApplicationCreatedPublisherTest {

    @Test
    void publishesApplicationEventAsJsonUsingApplicationIdAsKey() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
        when(kafka.send(eq("applications.created"), eq("application-7"), contains("\"offerId\":\"offer-3\"")))
                .thenReturn(new CompletableFuture<>());
        ApplicationCreatedPublisher publisher =
                new ApplicationCreatedPublisher(kafka, Jackson2ObjectMapperBuilder.json().build());
        ReflectionTestUtils.setField(publisher, "topic", "applications.created");

        publisher.publish(new ApplicationCreatedEvent(
                "application-7", "candidate@example.com", "offer-3", Instant.parse("2026-01-01T10:00:00Z")));

        verify(kafka).send(eq("applications.created"), eq("application-7"),
                contains("\"candidateId\":\"candidate@example.com\""));
    }
}
