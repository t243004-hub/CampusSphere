package com.campussphere.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record BatchAnnouncementResponse(
        UUID id,
        UUID batchId,
        String title,
        String announcementType,
        String topic,
        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        String syllabus,
        String details,
        String status,
        String createdByName,
        Instant createdAt
) { }
