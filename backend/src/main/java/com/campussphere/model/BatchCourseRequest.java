package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BatchCourseRequest(
        @NotBlank @Size(max = 40) String courseCode,
        @NotBlank @Size(max = 180) String courseName,
        @Size(max = 2000) String description
) { }
