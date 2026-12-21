package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentProfileUpdateRequest(
        @NotBlank @Size(max = 100) String fullName
) { }
