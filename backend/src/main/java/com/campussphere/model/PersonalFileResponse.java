package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record PersonalFileResponse(
        UUID id,
        String fileName,
        String mimeType,
        long sizeBytes,
        String category,
        String description,
        String storagePath,
        Instant createdAt
) { }
