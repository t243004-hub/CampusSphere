package com.campussphere.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Announcement(
        long id,
        String courseCode,
        String type,
        String title,
        String topic,
        String referenceLabel,
        LocalDate eventDate,
        String startTime,
        String endTime,
        String syllabus,
        String details,
        String status,
        LocalDateTime createdAt
) { }
