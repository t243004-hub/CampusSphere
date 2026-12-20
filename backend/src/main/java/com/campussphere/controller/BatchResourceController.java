package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.BatchCourseRequest;
import com.campussphere.model.BatchCourseResponse;
import com.campussphere.model.BatchMaterialRequest;
import com.campussphere.model.BatchMaterialResponse;
import com.campussphere.model.NoteResponse;
import com.campussphere.service.BatchResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
public class BatchResourceController {
    private final BatchResourceService service;

    public BatchResourceController(BatchResourceService service) {
        this.service = service;
    }

    @GetMapping("/api/batches/{batchId}/courses")
    public List<BatchCourseResponse> courses(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable UUID batchId) {
        return service.listCourses(jwt, batchId);
    }

    @PostMapping("/api/batches/{batchId}/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchCourseResponse createCourse(@AuthenticationPrincipal Jwt jwt,
                                            @PathVariable UUID batchId,
                                            @Valid @RequestBody BatchCourseRequest request) {
        return service.createCourse(jwt, batchId, request);
    }

    @GetMapping("/api/batches/{batchId}/materials")
    public List<BatchMaterialResponse> materials(@AuthenticationPrincipal Jwt jwt,
                                                 @PathVariable UUID batchId) {
        return service.listMaterials(jwt, batchId);
    }

    @PostMapping("/api/batches/{batchId}/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchMaterialResponse publishMaterial(@AuthenticationPrincipal Jwt jwt,
                                                 @PathVariable UUID batchId,
                                                 @Valid @RequestBody BatchMaterialRequest request) {
        return service.createMaterial(jwt, batchId, request);
    }

    @PostMapping("/api/batches/{batchId}/materials/{materialId}/save")
    public NoteResponse saveMaterial(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable UUID batchId,
                                     @PathVariable UUID materialId) {
        return service.saveMaterialToNotes(jwt, batchId, materialId);
    }

    @GetMapping("/api/materials/{materialId}")
    public BatchMaterialResponse material(@AuthenticationPrincipal Jwt jwt,
                                          @PathVariable UUID materialId) {
        return service.getMaterial(jwt, materialId);
    }
}
