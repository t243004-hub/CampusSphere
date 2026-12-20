package com.campussphere.model;

import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BatchMaterialRequest(
        @NotNull UUID courseId,
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 40) String category,
        @Size(max = 2000) String description,
        @NotBlank @Size(max = 255) String fileName,
        @NotBlank @Size(max = 150) String mimeType,
        @NotNull @Positive Long sizeBytes,
        @NotBlank @Size(max = 600) String storagePath
) { }
