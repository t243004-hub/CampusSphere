package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupPostRequest(@NotBlank @Size(max = 4000) String content) { }
