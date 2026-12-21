package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupReportDecisionRequest(
        @NotBlank @Size(max = 16) String status,
        boolean removeContent,
        @Size(max = 1000) String resolutionNote
) { }
