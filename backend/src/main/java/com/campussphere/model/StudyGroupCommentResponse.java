package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record StudyGroupCommentResponse(
        UUID id,
        UUID postId,
        UUID authorId,
        String authorName,
        String body,
        Instant createdAt
) { }
