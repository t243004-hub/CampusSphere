package com.campussphere.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "personal_tasks")
public class PersonalTask {
    @Id @Column(name = "id", nullable = false)
    private UUID id;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "title", nullable = false, length = 180)
    private String title;
    @Column(name = "course_code", nullable = false, length = 40)
    private String courseCode;
    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;
    @Column(name = "due_date")
    private LocalDate dueDate;
    @Column(name = "priority", nullable = false, length = 20)
    private String priority;
    @Column(name = "is_done", nullable = false)
    private boolean done;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PersonalTask() { }
    public PersonalTask(UUID userId, String title, String courseCode, String description,
                        LocalDate dueDate, String priority, boolean done) {
        this.userId = userId; this.title = title; this.courseCode = courseCode;
        this.description = description == null ? "" : description;
        this.dueDate = dueDate; this.priority = priority; this.done = done;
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
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public String getPriority() { return priority; }
    public boolean isDone() { return done; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void update(String title, String courseCode, String description,
                       LocalDate dueDate, String priority, boolean done) {
        this.title = title; this.courseCode = courseCode; this.description = description == null ? "" : description;
        this.dueDate = dueDate; this.priority = priority; this.done = done;
    }
}