package com.campussphere.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.campussphere.model.AcademicModels.AcademicCommunityRequest;
import com.campussphere.model.AcademicModels.CourseEnrollmentRequest;
import com.campussphere.model.AcademicModels.CourseRequest;
import com.campussphere.model.AcademicModels.DepartmentAdministratorRequest;
import com.campussphere.model.AcademicModels.DepartmentRequest;
import com.campussphere.model.AcademicModels.OfferingRequest;
import com.campussphere.model.AcademicModels.ProgramRequest;
import com.campussphere.model.AcademicModels.TermRequest;
import com.campussphere.model.AcademicModels.UniversityRequest;
import com.campussphere.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/academic")
public class AcademicController {
    private final AcademicService service;

    public AcademicController(AcademicService service) {
        this.service = service;
    }

    @GetMapping("/universities")
    public List<Map<String, Object>> universities(@AuthenticationPrincipal Jwt jwt) {
        return service.universities(jwt);
    }

    @PostMapping("/universities")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createUniversity(@AuthenticationPrincipal Jwt jwt,
                                                @Valid @RequestBody UniversityRequest request) {
        return service.createUniversity(jwt, request);
    }

    @GetMapping("/departments")
    public List<Map<String, Object>> departments(@AuthenticationPrincipal Jwt jwt,
                                                 @RequestParam(required = false) UUID universityId) {
        return service.departments(jwt, universityId);
    }

    @PostMapping("/departments")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createDepartment(@AuthenticationPrincipal Jwt jwt,
                                                @Valid @RequestBody DepartmentRequest request) {
        return service.createDepartment(jwt, request);
    }

    @GetMapping("/departments/{departmentId}/administrators")
    public List<Map<String, Object>> departmentAdministrators(@AuthenticationPrincipal Jwt jwt,
                                                                @PathVariable UUID departmentId) {
        return service.departmentAdministrators(jwt, departmentId);
    }

    @PostMapping("/departments/{departmentId}/administrators")
    @ResponseStatus(HttpStatus.CREATED)
    public void assignDepartmentAdministrator(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable UUID departmentId,
                                              @Valid @RequestBody DepartmentAdministratorRequest request) {
        service.assignDepartmentAdministrator(jwt, departmentId, request);
    }

    @DeleteMapping("/departments/{departmentId}/administrators/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeDepartmentAdministrator(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable UUID departmentId,
                                              @PathVariable UUID userId) {
        service.revokeDepartmentAdministrator(jwt, departmentId, userId);
    }

    @GetMapping("/programs")
    public List<Map<String, Object>> programs(@AuthenticationPrincipal Jwt jwt,
                                              @RequestParam UUID departmentId) {
        return service.programs(jwt, departmentId);
    }

    @PostMapping("/programs")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createProgram(@AuthenticationPrincipal Jwt jwt,
                                             @Valid @RequestBody ProgramRequest request) {
        return service.createProgram(jwt, request);
    }

    @GetMapping("/terms")
    public List<Map<String, Object>> terms(@AuthenticationPrincipal Jwt jwt,
                                           @RequestParam UUID departmentId) {
        return service.terms(jwt, departmentId);
    }

    @PostMapping("/terms")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createTerm(@AuthenticationPrincipal Jwt jwt,
                                          @Valid @RequestBody TermRequest request) {
        return service.createTerm(jwt, request);
    }

    @PostMapping("/terms/{termId}/community")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createOfficialCommunity(@AuthenticationPrincipal Jwt jwt,
                                                       @PathVariable UUID termId,
                                                       @Valid @RequestBody AcademicCommunityRequest request) {
        return service.createOfficialCommunity(jwt, termId, request);
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses(@AuthenticationPrincipal Jwt jwt,
                                             @RequestParam UUID departmentId) {
        return service.courses(jwt, departmentId);
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createCourse(@AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody CourseRequest request) {
        return service.createCourse(jwt, request);
    }

    @GetMapping("/offerings")
    public List<Map<String, Object>> offerings(@AuthenticationPrincipal Jwt jwt,
                                               @RequestParam UUID termId) {
        return service.offerings(jwt, termId);
    }

    @PostMapping("/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createOffering(@AuthenticationPrincipal Jwt jwt,
                                              @Valid @RequestBody OfferingRequest request) {
        return service.createOffering(jwt, request);
    }

    @PostMapping("/offerings/{offeringId}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> enroll(@AuthenticationPrincipal Jwt jwt,
                                      @PathVariable UUID offeringId,
                                      @Valid @RequestBody CourseEnrollmentRequest request) {
        return service.enroll(jwt, offeringId, request);
    }

    @DeleteMapping("/offerings/{offeringId}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void dropEnrollment(@AuthenticationPrincipal Jwt jwt,
                               @PathVariable UUID offeringId) {
        service.dropEnrollment(jwt, offeringId);
    }

    @GetMapping("/enrollments/me")
    public List<Map<String, Object>> myEnrollments(@AuthenticationPrincipal Jwt jwt) {
        return service.myEnrollments(jwt);
    }
}
