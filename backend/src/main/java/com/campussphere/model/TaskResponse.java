package com.campussphere.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TaskResponse(UUID id, String title, String courseCode, String description,
                           LocalDate dueDate, String priority, boolean done,
                           Instant createdAt, Instant updatedAt) {
    public static TaskResponse from(PersonalTask task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.getCourseCode(),
                task.getDescription(), task.getDueDate(), task.getPriority(), task.isDone(),
                task.getCreatedAt(), task.getUpdatedAt());
    }
}