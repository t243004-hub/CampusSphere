package com.campussphere.controller;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.campussphere.model.Announcement;
import com.campussphere.model.Course;
import com.campussphere.model.CreateAnnouncementRequest;
import com.campussphere.model.StudentProfileResponse;
import com.campussphere.service.DemoCampusService;
import com.campussphere.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
    private static final Set<String> ANNOUNCEMENT_ROLES =
            Set.of("CR", "ACR", "DEPARTMENT_ADMIN", "PLATFORM_ADMIN");
    private final DemoCampusService service;
    private final StudentProfileService profiles;

    public ApiController(DemoCampusService service, StudentProfileService profiles) {
        this.service = service;
        this.profiles = profiles;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "application", "CampusSphere API",
                "time", Instant.now().toString(), "mode", "supabase-auth-postgres-mvp");
    }

    @GetMapping("/courses")
    public List<Course> courses() { return service.getCourses(); }

    @GetMapping("/announcements")
    public List<Announcement> announcements() { return service.getAnnouncements(); }

    @PostMapping("/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public Announcement createAnnouncement(@AuthenticationPrincipal Jwt jwt,
                                           @Valid @RequestBody CreateAnnouncementRequest request) {
        StudentProfileResponse profile = profiles.getOrCreate(jwt);
        if (!ANNOUNCEMENT_ROLES.contains(profile.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only an appointed CR, ACR or administrator can publish announcements.");
        }
        try {
            return service.createAnnouncement(request);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
