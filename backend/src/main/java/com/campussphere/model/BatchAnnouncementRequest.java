package com.campussphere.model;

import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BatchAnnouncementRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 40) String announcementType,
        @Size(max = 180) String topic,
        LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        @Size(max = 4000) String syllabus,
        @Size(max = 5000) String details
) { }
