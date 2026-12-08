package tn.iset.smartrecruit.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iset.smartrecruit.auth.dto.ApplicationNotificationResponse;
import tn.iset.smartrecruit.auth.model.ApplicationNotification;
import tn.iset.smartrecruit.auth.repository.ApplicationNotificationRepository;

import java.util.List;

@RestController
@RequestMapping("/api/notifications/applications")
@RequiredArgsConstructor
public class ApplicationNotificationController {

    private final ApplicationNotificationRepository notifications;

    @GetMapping
    public List<ApplicationNotificationResponse> list(Authentication authentication) {
        return notifications.findByCandidateIdOrderByReceivedAtDesc(authentication.getName()).stream()
                .map(ApplicationNotificationResponse::from)
                .toList();
    }
}
