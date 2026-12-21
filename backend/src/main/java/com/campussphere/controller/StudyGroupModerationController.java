package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.StudyGroupReportDecisionRequest;
import com.campussphere.model.StudyGroupReportRequest;
import com.campussphere.model.StudyGroupReportResponse;
import com.campussphere.service.StudyGroupAttachmentService;
import com.campussphere.service.StudyGroupModerationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study-groups/{groupId}")
public class StudyGroupModerationController {
    private final StudyGroupModerationService moderation;
    private final StudyGroupAttachmentService attachments;

    public StudyGroupModerationController(StudyGroupModerationService moderation,
                                          StudyGroupAttachmentService attachments) {
        this.moderation = moderation;
        this.attachments = attachments;
    }

    @PostMapping("/posts/{postId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void report(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                       @PathVariable UUID postId, @Valid @RequestBody StudyGroupReportRequest request) {
        moderation.report(jwt, groupId, postId, request);
    }

    @GetMapping("/reports")
    public List<StudyGroupReportResponse> reports(@AuthenticationPrincipal Jwt jwt,
                                                  @PathVariable UUID groupId) {
        return moderation.list(jwt, groupId);
    }

    @PatchMapping("/reports/{reportId}")
    public void decide(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                       @PathVariable UUID reportId,
                       @Valid @RequestBody StudyGroupReportDecisionRequest request) {
        moderation.decide(jwt, groupId, reportId, request);
    }

    @DeleteMapping("/posts/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePost(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                           @PathVariable UUID postId) {
        moderation.removeOwnOrModeratePost(jwt, groupId, postId);
    }

    @DeleteMapping("/posts/{postId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeComment(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                              @PathVariable UUID postId, @PathVariable UUID commentId) {
        moderation.removeOwnOrModerateComment(jwt, groupId, postId, commentId);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAttachment(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                                 @PathVariable UUID attachmentId) {
        attachments.delete(jwt, groupId, attachmentId);
    }
}
