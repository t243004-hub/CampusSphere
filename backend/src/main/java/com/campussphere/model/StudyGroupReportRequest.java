package com.campussphere.model;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupReportRequest(
        UUID commentId,
        @NotBlank @Size(max = 32) String reason,
        @Size(max = 1000) String details
) { }
