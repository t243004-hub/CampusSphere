package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record StudyGroupReportResponse(
        UUID id,
        UUID groupId,
        UUID postId,
        UUID commentId,
        UUID reporterId,
        String reporterName,
        String reason,
        String details,
        String status,
        String resolutionNote,
        String contentExcerpt,
        Instant createdAt,
        Instant reviewedAt,
        String reviewerName
) { }
