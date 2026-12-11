package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record StudentProfileResponse(UUID id, String email, String fullName, String studentId,
                                      String department, String semester, String role, Instant createdAt) { }