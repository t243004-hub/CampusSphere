package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 40) String courseCode,
        @Size(max = 30000) String body
) { }