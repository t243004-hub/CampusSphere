package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateAnnouncementRequest(
        @NotBlank String courseCode,
        @NotBlank String type,
        String topic,
        String referenceLabel,
        @NotNull LocalDate eventDate,
        String startTime,
        String endTime,
        String syllabus,
        String details
) { }
