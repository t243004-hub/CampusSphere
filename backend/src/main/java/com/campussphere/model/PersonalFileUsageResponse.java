package com.campussphere.model;

public record PersonalFileUsageResponse(
        long fileCount,
        long usedBytes,
        long quotaBytes,
        long availableBytes,
        double usagePercent
) { }
