package tn.iset.smartrecruit.auth.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "application_notifications")
public record ApplicationNotification(
        @Id String id,
        @Indexed String candidateId,
        @Indexed(unique = true) String applicationId,
        String offerId,
        Instant submittedAt,
        Instant receivedAt
) {
}
