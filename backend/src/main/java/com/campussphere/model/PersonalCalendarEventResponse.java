package com.campussphere.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record PersonalCalendarEventResponse(
        UUID id,
        String title,
        String description,
        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        String location,
        String category,
        Instant createdAt,
        Instant updatedAt
) { }
