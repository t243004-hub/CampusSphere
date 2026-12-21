package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.StudyGroupAttachmentRequest;
import com.campussphere.model.StudyGroupAttachmentResponse;
import com.campussphere.service.StudyGroupAttachmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study-groups/{groupId}/posts/{postId}/attachments")
public class StudyGroupAttachmentController {
    private final StudyGroupAttachmentService service;

    public StudyGroupAttachmentController(StudyGroupAttachmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<StudyGroupAttachmentResponse> list(@AuthenticationPrincipal Jwt jwt,
                                                    @PathVariable UUID groupId,
                                                    @PathVariable UUID postId) {
        return service.list(jwt, groupId, postId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudyGroupAttachmentResponse create(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable UUID groupId,
                                               @PathVariable UUID postId,
                                               @Valid @RequestBody StudyGroupAttachmentRequest request) {
        return service.create(jwt, groupId, postId, request);
    }
}
