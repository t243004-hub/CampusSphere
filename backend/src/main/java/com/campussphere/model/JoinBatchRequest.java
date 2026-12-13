package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinBatchRequest(
        @NotBlank @Size(min = 6, max = 16) String inviteCode
) { }
