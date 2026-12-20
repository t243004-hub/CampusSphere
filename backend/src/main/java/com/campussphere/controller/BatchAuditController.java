package com.campussphere.controller;

import java.util.List;
import java.util.UUID;

import com.campussphere.model.BatchAuditResponse;
import com.campussphere.service.BatchAuditService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/batches/{batchId}/audit-log")
public class BatchAuditController {
    private final BatchAuditService service;

    public BatchAuditController(BatchAuditService service) {
        this.service = service;
    }

    @GetMapping
    public List<BatchAuditResponse> list(@AuthenticationPrincipal Jwt jwt,
                                         @PathVariable UUID batchId,
                                         @RequestParam(defaultValue = "50") int limit) {
        return service.list(jwt, batchId, limit);
    }
}
