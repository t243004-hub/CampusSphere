package com.campussphere.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.campussphere.model.BatchMemberResponse;
import com.campussphere.model.JoinStudyGroupRequest;
import com.campussphere.model.JoinStudyGroupByCodeRequest;
import com.campussphere.model.StudyGroupCommentRequest;
import com.campussphere.model.StudyGroupCommentResponse;
import com.campussphere.model.StudyGroupPostRequest;
import com.campussphere.model.StudyGroupPostResponse;
import com.campussphere.model.StudyGroupRequest;
import com.campussphere.model.StudyGroupResponse;
import com.campussphere.service.StudyGroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
public class StudyGroupController {
    private final StudyGroupService service;

    public StudyGroupController(StudyGroupService service) { this.service = service; }

    @GetMapping("/api/batches/{batchId}/study-groups")
    public List<StudyGroupResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID batchId) {
        return service.list(jwt, batchId);
    }

    @PostMapping("/api/batches/{batchId}/study-groups")
    @ResponseStatus(HttpStatus.CREATED)
    public StudyGroupResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID batchId,
                                     @Valid @RequestBody StudyGroupRequest request) {
        return service.create(jwt, batchId, request);
    }

    @PostMapping("/api/study-groups/{groupId}/join")
    public StudyGroupResponse join(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                                   @RequestBody(required = false) JoinStudyGroupRequest request) {
        return service.join(jwt, groupId, request);
    }

    @PostMapping("/api/batches/{batchId}/study-groups/join")
    public StudyGroupResponse joinByInviteCode(@AuthenticationPrincipal Jwt jwt,
                                                @PathVariable UUID batchId,
                                                @Valid @RequestBody JoinStudyGroupByCodeRequest request) {
        return service.joinByInviteCode(jwt, batchId, request);
    }

    @GetMapping("/api/study-groups/{groupId}/members")
    public List<BatchMemberResponse> members(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        return service.members(jwt, groupId);
    }

    @GetMapping("/api/study-groups/{groupId}/posts")
    public List<StudyGroupPostResponse> posts(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        return service.posts(jwt, groupId);
    }

    @PostMapping("/api/study-groups/{groupId}/posts")
    @ResponseStatus(HttpStatus.CREATED)
    public StudyGroupPostResponse createPost(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId,
                                              @Valid @RequestBody StudyGroupPostRequest request) {
        return service.createPost(jwt, groupId, request);
    }

    @GetMapping("/api/study-groups/{groupId}/posts/{postId}/comments")
    public List<StudyGroupCommentResponse> comments(@AuthenticationPrincipal Jwt jwt,
                                                    @PathVariable UUID groupId, @PathVariable UUID postId) {
        return service.comments(jwt, groupId, postId);
    }

    @PostMapping("/api/study-groups/{groupId}/posts/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public StudyGroupCommentResponse createComment(@AuthenticationPrincipal Jwt jwt,
                                                    @PathVariable UUID groupId, @PathVariable UUID postId,
                                                    @Valid @RequestBody StudyGroupCommentRequest request) {
        return service.createComment(jwt, groupId, postId, request);
    }

    @PostMapping("/api/study-groups/{groupId}/leave")
    public Map<String, String> leave(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        service.leave(jwt, groupId);
        return Map.of("status", "left");
    }

    @DeleteMapping("/api/study-groups/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID groupId) {
        service.delete(jwt, groupId);
    }
}
