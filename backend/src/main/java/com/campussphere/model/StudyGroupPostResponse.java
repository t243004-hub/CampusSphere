package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record StudyGroupPostResponse(
        UUID id,
        UUID groupId,
        UUID authorId,
        String authorName,
        String content,
        Instant createdAt,
        Instant updatedAt
) { }
