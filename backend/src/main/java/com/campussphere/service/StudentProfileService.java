package com.campussphere.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import com.campussphere.config.RlsContext;
import com.campussphere.model.StudentProfile;
import com.campussphere.model.StudentProfileResponse;
import com.campussphere.repository.StudentProfileRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class StudentProfileService {
    private final StudentProfileRepository profiles;
    private final RlsContext rlsContext;

    public StudentProfileService(StudentProfileRepository profiles, RlsContext rlsContext) {
        this.profiles = profiles;
        this.rlsContext = rlsContext;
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