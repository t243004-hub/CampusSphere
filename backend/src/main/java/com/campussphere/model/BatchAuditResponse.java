package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record BatchAuditResponse(
        UUID id,
        UUID batchId,
        UUID actorId,
        String actorName,
        String action,
        String entityType,
        UUID entityId,
        String summary,
        String metadata,
        Instant createdAt
) { }
