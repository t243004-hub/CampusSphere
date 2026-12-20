package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record BatchMaterialResponse(
        UUID id,
        UUID batchId,
        UUID courseId,
        String courseCode,
        String courseName,
        String title,
        String category,
        String description,
        String fileName,
        String mimeType,
        long sizeBytes,
        String storagePath,
        String batchName,
        String uploadedByName,
        Instant createdAt,
        boolean savedToMyNotes
) { }
