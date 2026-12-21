package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record StudyGroupAttachmentResponse(
        UUID id,
        UUID groupId,
        UUID postId,
        UUID uploaderId,
        String fileName,
        String mimeType,
        long sizeBytes,
        String storagePath,
        Instant createdAt
) { }
