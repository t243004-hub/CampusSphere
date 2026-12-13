package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BatchCommunityRequest(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 120) String department,
        @NotBlank @Size(max = 80) String semester,
        @Size(max = 2000) String description
) { }
