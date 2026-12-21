package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record BatchCommunityResponse(
        UUID id,
        String name,
        String department,
        String semester,
        String description,
        String inviteCode,
        String membershipRole,
        int memberCount,
        Instant createdAt,
        UUID academicDepartmentId,
        UUID academicProgramId,
        UUID academicTermId,
        boolean official
) { }
