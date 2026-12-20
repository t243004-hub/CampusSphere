package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record StudyGroupResponse(
        UUID id,
        UUID batchId,
        String name,
        String description,
        String groupType,
        String visibility,
        String inviteCode,
        String memberRole,
        int memberCount,
        String createdByName,
        Instant createdAt
) { }
