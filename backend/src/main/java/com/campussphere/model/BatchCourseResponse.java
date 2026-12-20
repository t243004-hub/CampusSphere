package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record BatchCourseResponse(
        UUID id,
        UUID batchId,
        String courseCode,
        String courseName,
        String description,
        String createdByName,
        Instant createdAt
) { }
