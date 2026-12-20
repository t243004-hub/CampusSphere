package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudyGroupCommentRequest(@NotBlank @Size(max = 2000) String body) { }
