package com.campussphere.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.campussphere.config.RlsContext;
import com.campussphere.model.StudentProfile;
import com.campussphere.model.StudentProfileResponse;
import com.campussphere.model.StudentProfileUpdateRequest;
import com.campussphere.repository.StudentProfileRepository;
import jakarta.transaction.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class StudentProfileService {
    private final StudentProfileRepository profiles;
    private final RlsContext rlsContext;
    private final JdbcTemplate jdbc;

    public StudentProfileService(StudentProfileRepository profiles, RlsContext rlsContext,
                                 JdbcTemplate jdbc) {
        this.profiles = profiles;
        this.rlsContext = rlsContext;
        this.jdbc = jdbc;
    }

    @Transactional
    public StudentProfileResponse getOrCreate(Jwt jwt) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        String email = jwt.getClaimAsString("email");
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("The authenticated account does not contain an email address.");
        }
        Map<?, ?> metadata = jwt.getClaim("user_metadata") instanceof Map<?, ?> map ? map : Map.of();
        String fullName = firstNonBlank(metadata.get("full_name"), metadata.get("name"), email);
        String studentId = value(metadata.get("student_id"));
        String department = value(metadata.get("department"));
        String semester = value(metadata.get("semester"));

        StudentProfile profile = profiles.findById(userId).orElseGet(() ->
                profiles.save(new StudentProfile(userId, email, fullName, studentId,
                        department, semester, Instant.now())));
        return toResponse(profile);
    }

    @Transactional
    public StudentProfileResponse updateFullName(Jwt jwt, StudentProfileUpdateRequest request) {
        UUID userId = rlsContext.userIdFromSubject(jwt.getSubject());
        rlsContext.apply(userId);
        String fullName = request.fullName() == null ? "" : request.fullName().trim();
        if (fullName.isBlank() || fullName.length() > 100) {
            throw new IllegalArgumentException("Full name must contain between 1 and 100 characters.");
        }

        int updated = jdbc.update("""
                UPDATE public.student_profiles
                   SET full_name = ?, updated_at = now()
                 WHERE id = ?
                """, fullName, userId);
        if (updated != 1) {
            throw new IllegalArgumentException("Student profile not found.");
        }
        StudentProfile profile = profiles.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Student profile not found."));
        return toResponse(profile);
    }

    private StudentProfileResponse toResponse(StudentProfile profile) {
        return new StudentProfileResponse(profile.getId(), profile.getEmail(), profile.getFullName(),
                profile.getStudentId(), profile.getDepartment(), profile.getSemester(),
                profile.getRole(), profile.getCreatedAt());
    }

    private String firstNonBlank(Object... values) {
        for (Object value : values) {
            String text = value == null ? "" : value.toString().trim();
            if (!text.isBlank()) return text;
        }
        return "CampusSphere Student";
    }

    private String value(Object value) {
        String text = value == null ? "" : value.toString().trim();
        return text.isBlank() ? null : text;
    }
}
