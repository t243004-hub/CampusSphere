package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;

public record NoteResponse(UUID id, String title, String courseCode, String body,
                           Instant createdAt, Instant updatedAt) {
    public static NoteResponse from(PersonalNote note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getCourseCode(),
                note.getBody(), note.getCreatedAt(), note.getUpdatedAt());
    }
}