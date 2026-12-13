package com.campussphere.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateBatchMemberRoleRequest(
        @NotBlank @Pattern(regexp = "STUDENT|CR|ACR") String role
) { }
