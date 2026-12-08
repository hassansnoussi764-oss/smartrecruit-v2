package tn.iset.smartrecruit.auth.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import tn.iset.smartrecruit.auth.model.ApplicationNotification;
import tn.iset.smartrecruit.auth.repository.ApplicationNotificationRepository;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApplicationNotificationListenerTest {

    @Test
    void storesTheReceivedApplicationEventForItsCandidate() {
        ApplicationNotificationRepository repository = mock(ApplicationNotificationRepository.class);
        ApplicationNotificationListener listener =
                new ApplicationNotificationListener(Jackson2ObjectMapperBuilder.json().build(), repository);

        listener.onApplicationCreated("""
                {"applicationId":"application-7","candidateId":"candidate@example.com",
                 "offerId":"offer-3","submittedAt":"2026-01-01T10:00:00Z"}
                """);

        verify(repository).save(argThat((ApplicationNotification notification) ->
                "candidate@example.com".equals(notification.candidateId())
                        && "application-7".equals(notification.applicationId())
                        && "offer-3".equals(notification.offerId())
                        && Instant.parse("2026-01-01T10:00:00Z").equals(notification.submittedAt())
                        && notification.receivedAt() != null));
    }

    @Test
    void rejectsMalformedApplicationEvents() {
        ApplicationNotificationRepository repository = mock(ApplicationNotificationRepository.class);
        ApplicationNotificationListener listener =
                new ApplicationNotificationListener(Jackson2ObjectMapperBuilder.json().build(), repository);

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> listener.onApplicationCreated("{not-json"));
    }

    @Test
    void ignoresRedeliveredApplicationEvents() {
        ApplicationNotificationRepository repository = mock(ApplicationNotificationRepository.class);
        when(repository.existsByApplicationId("application-7")).thenReturn(true);
        ApplicationNotificationListener listener =
                new ApplicationNotificationListener(Jackson2ObjectMapperBuilder.json().build(), repository);

        listener.onApplicationCreated("""
                {"applicationId":"application-7","candidateId":"candidate@example.com",
                 "offerId":"offer-3","submittedAt":"2026-01-01T10:00:00Z"}
                """);

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
