package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record BatchMemberResponse(
        UUID userId,
        String fullName,
        String studentId,
        String department,
        String semester,
        String membershipRole,
        Instant joinedAt
) { }
