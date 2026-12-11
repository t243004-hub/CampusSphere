package com.campussphere.controller;

import com.campussphere.model.Announcement;
import com.campussphere.model.Course;
import com.campussphere.model.CreateAnnouncementRequest;
import com.campussphere.service.DemoCampusService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final DemoCampusService service;

    public ApiController(DemoCampusService service) { this.service = service; }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "application", "CampusSphere API", "time", Instant.now().toString(), "mode", "starter-demo");
    }

    @GetMapping("/courses")
    public List<Course> courses() { return service.getCourses(); }

    @GetMapping("/announcements")
    public List<Announcement> announcements() { return service.getAnnouncements(); }

    @PostMapping("/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public Announcement createAnnouncement(@Valid @RequestBody CreateAnnouncementRequest request) {
        try {
            return service.createAnnouncement(request);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
