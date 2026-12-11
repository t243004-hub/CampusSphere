package com.campussphere.model;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;
    @Column(name = "email", nullable = false)
    private String email;
    @Column(name = "full_name", nullable = false)
    private String fullName;
    @Column(name = "student_id")
    private String studentId;
    @Column(name = "department")
    private String department;
    @Column(name = "semester")
    private String semester;
    @Column(name = "role", nullable = false, insertable = false, updatable = false)
    private String role;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected StudentProfile() { }

    public StudentProfile(UUID id, String email, String fullName, String studentId,
                          String department, String semester, Instant now) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.studentId = studentId;
        this.department = department;
        this.semester = semester;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getStudentId() { return studentId; }
    public String getDepartment() { return department; }
    public String getSemester() { return semester; }
    public String getRole() { return role == null ? "STUDENT" : role; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}