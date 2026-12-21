package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.BatchAnnouncementRequest;
import com.campussphere.model.BatchAnnouncementResponse;
import com.campussphere.model.BatchCommunityRequest;
import com.campussphere.model.BatchCommunityResponse;
import com.campussphere.model.BatchMemberResponse;
import com.campussphere.model.JoinBatchRequest;
import com.campussphere.model.UpdateBatchMemberRoleRequest;
import com.campussphere.service.BatchCommunityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batches")
public class BatchCommunityController {
    private final BatchCommunityService service;

    public BatchCommunityController(BatchCommunityService service) {
        this.service = service;
    }

    @GetMapping
    public List<BatchCommunityResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(jwt);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BatchCommunityResponse create(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody BatchCommunityRequest request) {
        return service.create(jwt, request);
    }

    @PostMapping("/join")
    public BatchCommunityResponse join(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody JoinBatchRequest request) {
        return service.join(jwt, request);
    }

    @GetMapping("/{batchId}/members")
    public List<BatchMemberResponse> members(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable UUID batchId) {
        return service.members(jwt, batchId);
    }

    @PatchMapping("/{batchId}/members/{userId}/role")
    public BatchMemberResponse appointRole(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable UUID batchId,
                                           @PathVariable UUID userId,
                                           @Valid @RequestBody UpdateBatchMemberRoleRequest request) {
        return service.appointRole(jwt, batchId, userId, request.role());
    }

    @GetMapping("/{batchId}/announcements")
    public List<BatchAnnouncementResponse> announcements(@AuthenticationPrincipal Jwt jwt,
                                                           @PathVariable UUID batchId) {
        return service.announcements(jwt, batchId);
    }

    @PostMapping("/{batchId}/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchAnnouncementResponse createAnnouncement(@AuthenticationPrincipal Jwt jwt,
                                                          @PathVariable UUID batchId,
                                                          @Valid @RequestBody BatchAnnouncementRequest request) {
        return service.createAnnouncement(jwt, batchId, request);
    }

    @PatchMapping("/{batchId}/announcements/{announcementId}")
    public BatchAnnouncementResponse updateAnnouncement(@AuthenticationPrincipal Jwt jwt,
                                                          @PathVariable UUID batchId,
                                                          @PathVariable UUID announcementId,
                                                          @Valid @RequestBody BatchAnnouncementRequest request) {
        return service.updateAnnouncement(jwt, batchId, announcementId, request);
    }

    @PostMapping("/{batchId}/announcements/{announcementId}/cancel")
    public BatchAnnouncementResponse cancelAnnouncement(@AuthenticationPrincipal Jwt jwt,
                                                          @PathVariable UUID batchId,
                                                          @PathVariable UUID announcementId) {
        return service.cancelAnnouncement(jwt, batchId, announcementId);
    }

}
