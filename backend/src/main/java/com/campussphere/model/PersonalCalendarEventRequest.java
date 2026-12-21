package com.campussphere.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PersonalCalendarEventRequest(
        @NotBlank @Size(max = 180) String title,
        @Size(max = 2000) String description,
        @NotNull LocalDate eventDate,
        LocalTime startTime,
        LocalTime endTime,
        @Size(max = 180) String location,
        @Size(max = 24) String category
) { }
