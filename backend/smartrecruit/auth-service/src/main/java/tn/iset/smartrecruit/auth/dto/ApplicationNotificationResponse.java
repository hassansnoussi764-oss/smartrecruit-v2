package tn.iset.smartrecruit.auth.dto;

import tn.iset.smartrecruit.auth.model.ApplicationNotification;

import java.time.Instant;

public record ApplicationNotificationResponse(
        String id,
        String applicationId,
        String offerId,
        Instant submittedAt,
        Instant receivedAt
) {
    public static ApplicationNotificationResponse from(ApplicationNotification notification) {
        return new ApplicationNotificationResponse(
                notification.id(),
                notification.applicationId(),
                notification.offerId(),
                notification.submittedAt(),
                notification.receivedAt());
    }
}
