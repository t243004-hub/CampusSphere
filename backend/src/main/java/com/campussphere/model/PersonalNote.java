package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "personal_notes")
public class PersonalNote {
    @Id @Column(name = "id", nullable = false)
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "title", nullable = false, length = 180)
    private String title;
    @Column(name = "course_code", nullable = false, length = 40)
    private String courseCode;
    @Column(name = "body", nullable = false, columnDefinition = "text")
    private String body;
    @Column(name = "source_material_id")
    private UUID sourceMaterialId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PersonalNote() { }
    public PersonalNote(UUID userId, String title, String courseCode, String body) {
        this.userId = userId; this.title = title; this.courseCode = courseCode; this.body = body == null ? "" : body;
    }
    @PrePersist void beforeInsert() {
        Instant now = Instant.now();
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }
    @PreUpdate void beforeUpdate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getCourseCode() { return courseCode; }
    public String getBody() { return body; }
    public UUID getSourceMaterialId() { return sourceMaterialId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void update(String title, String courseCode, String body) {
        this.title = title; this.courseCode = courseCode; this.body = body == null ? "" : body;
    }
}