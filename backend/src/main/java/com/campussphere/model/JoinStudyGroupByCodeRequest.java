package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinStudyGroupByCodeRequest(@NotBlank @Size(max = 16) String inviteCode) { }
