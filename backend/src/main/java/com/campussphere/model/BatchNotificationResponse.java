package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record BatchNotificationResponse(
        UUID id,
        UUID batchId,
        UUID announcementId,
        String title,
        String body,
        String batchName,
        Instant createdAt,
        Instant readAt
) { }
