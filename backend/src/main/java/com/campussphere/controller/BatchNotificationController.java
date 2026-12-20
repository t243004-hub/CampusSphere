package com.campussphere.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.campussphere.model.BatchNotificationResponse;
import com.campussphere.service.BatchNotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class BatchNotificationController {
    private final BatchNotificationService service;

    public BatchNotificationController(BatchNotificationService service) {
        this.service = service;
    }

    @GetMapping
    public List<BatchNotificationResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(jwt);
    }

    @PatchMapping("/{notificationId}/read")
    public BatchNotificationResponse markRead(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable UUID notificationId) {
        return service.markRead(jwt, notificationId);
    }

    @PatchMapping("/read-all")
    public Map<String, Integer> markAllRead(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("updatedCount", service.markAllRead(jwt));
    }
}
