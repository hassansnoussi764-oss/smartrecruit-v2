package tn.iset.smartrecruit.offers.events;

import java.time.Instant;

public record ApplicationCreatedEvent(
        String applicationId,
        String candidateId,
        String offerId,
        Instant submittedAt
) {
}
