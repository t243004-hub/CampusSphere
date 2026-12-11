package com.campussphere.model;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TaskRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 40) String courseCode,
        @Size(max = 5000) String description,
        LocalDate dueDate,
        String priority,
        boolean done
) { }